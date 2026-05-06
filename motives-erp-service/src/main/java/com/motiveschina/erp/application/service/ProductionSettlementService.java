package com.motiveschina.erp.application.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementFeeConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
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
public class ProductionSettlementService {

    private final ProductionSettlementRepository settlementRepository;
    private final ProductionSettlementFeeRepository feeRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final ProductionContractRepository contractRepository;
    private final ProductionContractFeeRepository contractFeeRepository;
    private final ProductionSettlementConverter converter;
    private final ProductionSettlementFeeConverter feeConverter;
    private final BulkShipmentConverter shipmentConverter;

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto create(Long contractId) {
        var contract = contractRepository.require(contractId);
        var settlement = ProductionSettlement.create(contract);
        settlement.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_PRODUCTION_SETTLEMENT));
        settlementRepository.save(settlement);

        var contractFees = contractFeeRepository.findByScheduleContractId(contractId);
        return converter.toDtoWithContractFees(settlement, contractFees);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto save(ProductionSettlementDto dto) {
        var settlement = settlementRepository.require(dto.getId());
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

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
        if (settlement.getProductionContract() == null) {
            return Collections.emptyList();
        }
        var contractId = settlement.getProductionContract().getId();
        var shipments = shipmentRepository.findAvailableForSettlementByContractId(contractId);
        return shipments.stream().map(shipmentConverter::toSettlementShipmentDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBoundShipments(Long settlementId) {
        var fees = feeRepository.findByProductionSettlement_Id(settlementId);
        var feeMap = fees.stream()
            .filter(f -> f.getShipment() != null)
            .collect(java.util.stream.Collectors.groupingBy(f -> f.getShipment().getId()));

        var shipments = shipmentRepository.findBySettlementId(settlementId);
        return shipments.stream().map(shipment -> {
            var dto = shipmentConverter.toSettlementShipmentDto(shipment);
            var shipmentFees = feeMap.getOrDefault(shipment.getId(), Collections.emptyList());
            dto.setFees(shipmentFees.stream().map(feeConverter::toDto).toList());
            return dto;
        }).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto addShipment(Long settlementId, Long shipmentId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() == null, "出货单已结算");
        AssertionUtils.must(
            shipment.getProductionSchedule() != null
                && shipment.getProductionSchedule().getContract() != null
                && shipment.getProductionSchedule().getContract().hasTheSameId(settlement.getProductionContract().getId()),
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
    public ProductionSettlementDto removeShipment(Long settlementId, Long shipmentId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() != null && shipment.getSettlementId().equals(settlementId), "出货单未关联该结算单");

        shipment.revokeSettlement();
        shipmentRepository.save(shipment);

        feeRepository.deleteByShipment_Id(shipmentId);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto updateSettlementInfo(Long settlementId, Long shipmentId, BigDecimal settledUnitPrice, String settlementRemark) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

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
    public ProductionSettlementDto updateShipmentFees(Long settlementId, Long shipmentId, List<ProductionSettlementFeeDto> feeDtos) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

        var shipment = shipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getSettlementId() != null && shipment.getSettlementId().equals(settlementId), "出货单未关联该结算单");

        feeRepository.deleteByShipment_Id(shipmentId);
        settlement.removeShipmentFees(shipmentId);

        BigDecimal totalFeeAmount = BigDecimal.ZERO;
        for (var dto : feeDtos) {
            var fee = BeanUtil.copyProperties(dto, ProductionSettlementFee.class);
            fee.setProductionSettlement(settlement);
            fee.setShipment(shipment);
            settlement.addSettlementFee(fee);
            if (fee.getAmount() != null) {
                totalFeeAmount = totalFeeAmount.add(fee.getAmount());
            }
        }

        shipment.setTotalFeeAmount(totalFeeAmount);
        shipment.calculateSettlementAmount();
        shipment.calculateProcessingCost();
        shipmentRepository.save(shipment);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);

        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto selectContractFees(Long settlementId, List<Long> contractFeeIds) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");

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
    public ProductionSettlementDto submit(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可提交");
        AssertionUtils.must(settlement.getProductionContract() != null, "请先关联加工合同");
        AssertionUtils.must(settlement.getCompany() != null
            && StrUtil.isNotBlank(settlement.getCompany().getUnifiedCode()), "请先完善公司开票信息（纳税识别号）");
        AssertionUtils.must(settlement.getSettlementDate() != null, "结算日期不能为空");

        var shipments = shipmentRepository.findBySettlementId(id);
        AssertionUtils.must(CollUtil.isNotEmpty(shipments), "请先添加出货单");

        for (var shipment : shipments) {
            shipment.calculateProcessingCost();
            shipment.markSettled();
            shipmentRepository.save(shipment);
        }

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
    public ProductionSettlementDto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.EFFECTIVE, "只有生效状态可撤销");

        var shipments = shipmentRepository.findBySettlementId(id);
        for (var shipment : shipments) {
            shipment.revokeSettlement();
            shipment.setProcessingCost(BigDecimal.ZERO);
            shipment.calculateTotalCostUsd();
            shipmentRepository.save(shipment);
        }

        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(false);
            }
            contractFeeRepository.saveAll(fees);
        }

        if (Boolean.TRUE.equals(settlement.getIsPaid())) {
            settlement.setIsPaid(false);
            settlement.setPaymentRequest(null);
        }

        settlement.setStatus(ProductionSettlementStatus.CANCELED);
        for (var fee : settlement.getSettlementFees()) {
            fee.setProductionSettlement(null);
        }
        settlement.getSettlementFees().clear();
        settlement.calculateTotalAmount(Collections.emptyList(), Collections.emptyList());
        settlementRepository.save(settlement);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可删除");

        var shipments = shipmentRepository.findBySettlementId(id);
        for (var shipment : shipments) {
            shipment.revokeSettlement();
            shipmentRepository.save(shipment);
        }

        feeRepository.deleteByProductionSettlement_Id(id);
        settlementRepository.delete(settlement);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionSettlementDto> getById(Long id) {
        return settlementRepository.findById(id)
            .map(settlement -> {
                var contractFees = settlement.getProductionContract() != null
                    ? contractFeeRepository.findByScheduleContractId(settlement.getProductionContract().getId())
                    : Collections.<ProductionContractFee>emptyList();
                return converter.toDtoWithContractFees(settlement, contractFees);
            });
    }

    @Transactional(readOnly = true)
    public Page<ProductionSettlementDto> query(ProductionSettlementQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionSettlement.class)
            .and(Objects.nonNull(query.getNo()),
                (root, q, b) -> b.equal(root.get(ProductionSettlement.Fields.no), query.getNo().toString()))
            .and(StrUtil.isNotBlank(query.getKeyword()),
                (root, q, b) -> b.like(root.get(ProductionSettlement.Fields.no).as(String.class), "%" + query.getKeyword() + "%"))
            .and(Objects.nonNull(query.getStatus()),
                (root, q, b) -> b.equal(root.get(ProductionSettlement.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getContractId()),
                (root, q, b) -> b.equal(root.get(ProductionSettlement.Fields.productionContract).get("id"), query.getContractId()))
            .and(StrUtil.isNotBlank(query.getContractNo()),
                (root, q, b) -> b.like(root.get(ProductionSettlement.Fields.productionContract).get("no").as(String.class), "%" + query.getContractNo() + "%"))
            .getSpec();
        return settlementRepository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    private void recalculateTotalAmount(ProductionSettlement settlement) {
        var shipments = shipmentRepository.findBySettlementId(settlement.getId());
        var contractFees = settlement.getProductionContract() != null
            ? contractFeeRepository.findByScheduleContractId(settlement.getProductionContract().getId())
            : Collections.<ProductionContractFee>emptyList();
        settlement.calculateTotalAmount(shipments, contractFees);
    }
}
