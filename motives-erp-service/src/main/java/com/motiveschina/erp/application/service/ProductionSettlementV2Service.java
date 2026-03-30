package com.motiveschina.erp.application.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.ProductionSettlementV2Converter;
import com.motiveschina.erp.application.converter.ProductionSettlementV2FeeConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementV2Dto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.query.ProductionSettlementV2Query;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.settlement.ProductionSettlementFee;
import com.motiveschina.erp.domain.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionSettlementV2Service {

    private final ProductionSettlementRepository settlementRepository;
    private final ProductionSettlementFeeRepository feeRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final ProductionContractRepository contractRepository;
    private final ProductionContractFeeRepository contractFeeRepository;
    private final ProductionSettlementV2Converter converter;
    private final ProductionSettlementV2FeeConverter feeConverter;

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto create(Long contractId) {
        var contract = contractRepository.require(contractId);
        var settlement = ProductionSettlement.create(contract);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PRODUCTION_SETTLEMENT));
        settlementRepository.save(settlement);

        var contractFees = contractFeeRepository.findByScheduleContractId(contractId);
        return converter.toDtoWithContractFees(settlement, contractFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto save(ProductionSettlementV2Dto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        settlement.setSettlementDate(dto.getSettlementDate());
        settlement.setSettler(dto.getSettler());
        settlement.setRemark(dto.getRemark());
        settlement.setInvoiceRemark(dto.getInvoiceRemark());
        settlementRepository.save(settlement);

        return getById(dto.getId()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listAvailableShipments(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        if (settlement.getContract() == null) {
            return Collections.emptyList();
        }
        var contractId = settlement.getContract().getId();
        var shipments = shipmentRepository.findAvailableForSettlementByContractId(contractId);
        return shipments.stream().map(this::toShipmentDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBoundShipments(Long settlementId) {
        var fees = feeRepository.findBySettlementId(settlementId);
        var feeMap = fees.stream()
            .filter(f -> f.getShipment() != null)
            .collect(java.util.stream.Collectors.groupingBy(f -> f.getShipment().getId()));

        var shipments = shipmentRepository.findBySettlementId(settlementId);
        return shipments.stream().map(shipment -> {
            var dto = toShipmentDto(shipment);
            var shipmentFees = feeMap.getOrDefault(shipment.getId(), Collections.emptyList());
            dto.setFees(shipmentFees.stream().map(feeConverter::toDto).toList());
            return dto;
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto addShipment(Long settlementId, Long shipmentId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() == null, "出货单已结算");
        AssertionUtils.must(
            shipment.getProductionSchedule() != null
                && shipment.getProductionSchedule().getContract() != null
                && shipment.getProductionSchedule().getContract().hasTheSameId(settlement.getContract().getId()),
            "出货单合同与结算单不一致");

        var unitPrice = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getUnitPrice()
            : BigDecimal.ZERO;
        shipment.settle(unitPrice, BigDecimal.ZERO, null);
        shipment.setSettlementId(settlement.getId());
        shipmentRepository.save(shipment);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto removeShipment(Long settlementId, Long shipmentId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() != null && shipment.getSettlementId().equals(settlementId), "出货单未关联该结算单");

        shipment.revokeSettlement();
        shipmentRepository.save(shipment);

        feeRepository.deleteByShipmentId(shipmentId);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto updateSettlementInfo(Long settlementId, Long shipmentId, BigDecimal settledUnitPrice, String settlementRemark) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() != null && shipment.getSettlementId().equals(settlementId), "出货单未关联该结算单");

        shipment.setSettledUnitPrice(settledUnitPrice);
        shipment.setSettlementRemark(settlementRemark);
        shipment.calculateSettlementAmount();
        shipmentRepository.save(shipment);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto updateShipmentFees(Long settlementId, Long shipmentId, List<ProductionSettlementFeeDto> feeDtos) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() != null && shipment.getSettlementId().equals(settlementId), "出货单未关联该结算单");

        feeRepository.deleteByShipmentId(shipmentId);
        settlement.removeShipmentFees(shipmentId);

        BigDecimal totalFeeAmount = BigDecimal.ZERO;
        for (var dto : feeDtos) {
            var fee = feeConverter.toEntity(dto);
            fee.setSettlement(settlement);
            fee.setShipment(shipment);
            settlement.addSettlementFee(fee);
            if (fee.getAmount() != null) {
                totalFeeAmount = totalFeeAmount.add(fee.getAmount());
            }
        }

        shipment.setTotalFeeAmount(totalFeeAmount);
        shipment.calculateSettlementAmount();
        shipmentRepository.save(shipment);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto selectContractFees(Long settlementId, List<Long> contractFeeIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可编辑");

        if (CollUtil.isNotEmpty(contractFeeIds)) {
            var fees = contractFeeRepository.findAllById(contractFeeIds);
            for (var fee : fees) {
                AssertionUtils.must(!Boolean.TRUE.equals(fee.getIsSettled()), "费用已被其他结算单结算");
            }
            settlement.setContractFeeIds(new ArrayList<>(contractFeeIds));
        } else {
            settlement.setContractFeeIds(new ArrayList<>());
        }

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto submit(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可提交");
        AssertionUtils.must(settlement.getContract() != null, "请先关联加工合同");
        AssertionUtils.must(settlement.getCompany() != null
            && StrUtil.isNotBlank(settlement.getCompany().getUnifiedCode()), "请先完善公司开票信息（纳税识别号）");
        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");

        var shipments = shipmentRepository.findBySettlementId(id);
        AssertionUtils.must(CollUtil.isNotEmpty(shipments), "请先添加出货单");

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(true);
            }
            contractFeeRepository.saveAll(fees);
        }

        settlement.setStatus(ProductionSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementV2Dto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.EFFECTIVE, "只有生效状态可撤销");

        var shipments = shipmentRepository.findBySettlementId(id);
        for (var shipment : shipments) {
            shipment.revokeSettlement();
            shipmentRepository.save(shipment);
        }

        feeRepository.deleteBySettlementId(id);

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(false);
            }
            contractFeeRepository.saveAll(fees);
        }

        settlement.setStatus(ProductionSettlementStatus.CANCELED);
        settlement.getSettlementFees().clear();
        settlement.calculateTotalAmount(Collections.emptyList(), Collections.emptyList());
        settlementRepository.save(settlement);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.DRAFT
            || settlement.getStatus() == ProductionSettlementStatus.CANCELED, "只有草稿或撤销状态可删除");

        var shipments = shipmentRepository.findBySettlementId(id);
        for (var shipment : shipments) {
            shipment.revokeSettlement();
            shipmentRepository.save(shipment);
        }

        feeRepository.deleteBySettlementId(id);
        settlementRepository.delete(settlement);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionSettlementV2Dto> getById(Long id) {
        return settlementRepository.findById(id)
            .map(settlement -> {
                var contractFees = settlement.getContract() != null
                    ? contractFeeRepository.findByScheduleContractId(settlement.getContract().getId())
                    : Collections.<ProductionContractFee>emptyList();
                return converter.toDtoWithContractFees(settlement, contractFees);
            });
    }

    @Transactional(readOnly = true)
    public Page<ProductionSettlementV2Dto> query(ProductionSettlementV2Query query, Pageable pageable) {
        var spec = Specifications.query(ProductionSettlement.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(ProductionSettlement.Fields.no), query.getNo().toString()))
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(ProductionSettlement.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(ProductionSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getContractId()),
                (root, q, b) -> b.equal(root.get(ProductionSettlement.Fields.contract).get("id"), query.getContractId()))
            .and(StrUtil.isNotBlank(query.getContractNo()),
                (root, q, b) -> b.like(root.get(ProductionSettlement.Fields.contract).get("no").as(String.class), "%" + query.getContractNo() + "%"))
            .getSpec();
        return settlementRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    private void recalculateTotalAmount(ProductionSettlement settlement) {
        var shipments = shipmentRepository.findBySettlementId(settlement.getId());
        var contractFees = settlement.getContract() != null
            ? contractFeeRepository.findByScheduleContractId(settlement.getContract().getId())
            : Collections.<ProductionContractFee>emptyList();
        settlement.calculateTotalAmount(shipments, contractFees);
    }

    private BulkShipmentDto toShipmentDto(BulkShipment shipment) {
        var dto = new BulkShipmentDto();
        dto.setId(shipment.getId());
        dto.setNo(shipment.getNo());
        dto.setShipDate(shipment.getShipDate());
        dto.setShipQuantity(shipment.getShipQuantity());
        dto.setSettlementId(shipment.getSettlementId());
        dto.setSettledQty(shipment.getSettledQty());
        dto.setSettledUnitPrice(shipment.getSettledUnitPrice());
        dto.setSettledAmount(shipment.getSettledAmount());
        dto.setTotalFeeAmount(shipment.getTotalFeeAmount());
        dto.setInvoiceUnitPrice(shipment.getInvoiceUnitPrice());
        dto.setSettlementRemark(shipment.getSettlementRemark());
        if (shipment.getOutboundFactory() != null) {
            dto.setOutboundFactoryId(shipment.getOutboundFactory().getId());
        }
        if (shipment.getStyle() != null) {
            dto.setStyleId(shipment.getStyle().getId());
            var styleVo = new StyleVo();
            styleVo.setId(shipment.getStyle().getId());
            styleVo.setStyleNo(shipment.getStyle().getStyleNo());
            dto.setStyle(styleVo);
        }
        if (shipment.getProductionSchedule() != null) {
            dto.setProductionScheduleId(shipment.getProductionSchedule().getId());
            var scheduleVo = new ProductionScheduleVo();
            scheduleVo.setId(shipment.getProductionSchedule().getId());
            scheduleVo.setUnitPrice(shipment.getProductionSchedule().getUnitPrice());
            dto.setProductionSchedule(scheduleVo);
        }
        return dto;
    }
}