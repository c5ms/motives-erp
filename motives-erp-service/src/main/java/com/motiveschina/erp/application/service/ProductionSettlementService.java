package com.motiveschina.erp.application.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementFeeAllocationConverter;
import com.motiveschina.erp.application.converter.ProductionSettlementFeeConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.command.ProductionSettlementAllocateOtherFeeCommand;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeAllocationStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeCostStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeStatus;
import com.motiveschina.erp.domain.financial.otherfee.SettlementType;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeAllocation;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeAllocationRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.PayeeType;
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
    private final OtherFeeRepository otherFeeRepository;
    private final ProductionSettlementConverter converter;
    private final ProductionSettlementFeeConverter feeConverter;
    private final ProductionSettlementFeeAllocationConverter allocationConverter;
    private final ProductionSettlementFeeAllocationRepository allocationRepository;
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
        // 1. 查询扣补款明细（不含费用分摊）
        var fees = feeRepository.findByProductionSettlement_Id(settlementId);
        var feeMap = fees.stream()
            .filter(f -> f.getShipment() != null)
            .collect(java.util.stream.Collectors.groupingBy(f -> f.getShipment().getId()));

        // 2. 查询费用分摊明细
        var allocations = allocationRepository.findByProductionSettlement_Id(settlementId);
        var allocationMap = allocations.stream()
            .collect(java.util.stream.Collectors.groupingBy(a -> a.getShipment().getId()));

        var shipments = shipmentRepository.findBySettlementId(settlementId);
        return shipments.stream().map(shipment -> {
            var dto = shipmentConverter.toSettlementShipmentDto(shipment);
            // 设置扣补款明细
            var shipmentFees = feeMap.getOrDefault(shipment.getId(), Collections.emptyList());
            dto.setFees(shipmentFees.stream().map(feeConverter::toDto).toList());
            // 设置费用分摊明细
            var shipmentAllocations = allocationMap.getOrDefault(shipment.getId(), Collections.emptyList());
            dto.setAllocations(shipmentAllocations.stream().map(allocationConverter::toDto).toList());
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

        settlement.setShipmentCount(shipmentRepository.countBySettlementId(settlementId));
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

        // 规则：如果走货计划下所有出货单的结算都已撤销，则走货计划标记为未结算
        var schedule = shipment.getProductionSchedule();
        if (schedule != null) {
            var remaining = shipmentRepository.countSettledByScheduleId(schedule.getId(), shipmentId);
            if (remaining == 0) {
                schedule.revokeSettlement();
            }
        }

        feeRepository.deleteByShipment_Id(shipmentId);

        settlement.setShipmentCount(shipmentRepository.countBySettlementId(settlementId));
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

        BigDecimal totalFeeAmountIncluded = BigDecimal.ZERO;
        BigDecimal totalFeeAmountExcluded = BigDecimal.ZERO;
        for (var dto : feeDtos) {
            var fee = BeanUtil.copyProperties(dto, ProductionSettlementFee.class);
            fee.setId(null);
            fee.setVersion(null);
            fee.setProductionSettlement(settlement);
            fee.setShipment(shipment);
            settlement.addSettlementFee(fee);
            if (fee.getAmount() != null) {
                if (Boolean.TRUE.equals(fee.getIncludeInCost())) {
                    totalFeeAmountIncluded = totalFeeAmountIncluded.add(fee.getAmount());
                } else {
                    totalFeeAmountExcluded = totalFeeAmountExcluded.add(fee.getAmount());
                }
            }
        }

        shipment.setTotalFeeAmount(totalFeeAmountIncluded.add(totalFeeAmountExcluded));
        shipment.setFeeAmountForCost(totalFeeAmountIncluded);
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

        // 2. 校验关联费用是否已完全分摊
        if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
            var otherFees = otherFeeRepository.findByIdIn(settlement.getOtherFeeIds());
            for (var otherFee : otherFees) {
                AssertionUtils.must(otherFee.getAllocatedAmount() != null
                    && otherFee.getAllocatedAmount().compareTo(otherFee.getAmount()) == 0,
                    "费用[" + otherFee.getNo() + "]未完全分摊，请先完成分摊");
                otherFee.markSettlementEffective();
            }
            otherFeeRepository.saveAll(otherFees);
        }

        settlement.setStatus(ProductionSettlementStatus.EFFECTIVE);
        settlementRepository.save(settlement);

        return getById(id).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto revoke(Long id) {
        var settlement = settlementRepository.require(id);
        AssertionUtils.must(settlement.getStatus() == ProductionSettlementStatus.EFFECTIVE, "只有生效状态可撤销");
        AssertionUtils.must(!Boolean.TRUE.equals(settlement.getIsPaid()), "已付款结算不可撤销");

        // 1. 出货单只改状态，保留结算数据
        var shipments = shipmentRepository.findBySettlementId(id);
        for (var shipment : shipments) {
            shipment.setIsSettled(false);
            shipmentRepository.save(shipment);
        }

        // 2. 恢复关联费用状态为未关联
        if (CollUtil.isNotEmpty(settlement.getOtherFeeIds())) {
            var otherFees = otherFeeRepository.findByIdIn(settlement.getOtherFeeIds());
            for (var otherFee : otherFees) {
                otherFee.resetSettlementStatus();
            }
            otherFeeRepository.saveAll(otherFees);
        }

        // 3. 恢复合同费用状态
        if (CollUtil.isNotEmpty(settlement.getContractFeeIds())) {
            var fees = contractFeeRepository.findAllById(settlement.getContractFeeIds());
            for (var fee : fees) {
                fee.setIsSettled(false);
            }
            contractFeeRepository.saveAll(fees);
        }

        // 4. 撤销走货计划的结算状态
        for (var shipment : shipments) {
            var schedule = shipment.getProductionSchedule();
            if (schedule != null) {
                var remaining = shipmentRepository.countSettledByScheduleId(schedule.getId(), shipment.getId());
                if (remaining == 0) {
                    schedule.revokeSettlement();
                }
            }
        }

        // 5. 只改状态，不清空数据
        settlement.setStatus(ProductionSettlementStatus.CANCELED);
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

        // 规则：如果走货计划下所有出货单的结算都已删除，则走货计划标记为未结算
        for (var shipment : shipments) {
            var schedule = shipment.getProductionSchedule();
            if (schedule != null) {
                var remaining = shipmentRepository.countSettledByScheduleId(schedule.getId(), shipment.getId());
                if (remaining == 0) {
                    schedule.revokeSettlement();
                }
            }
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

    @Transactional(readOnly = true)
    public List<OtherFeeDto> listAvailableOtherFees(Long settlementId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.getPaymentFactory() != null, "结算单收款工厂不能为空");
        var factoryId = settlement.getPaymentFactory().getId();
        return otherFeeRepository.findAll().stream()
            .filter(f -> f.getStatus() == OtherFeeStatus.SUBMITTED)
            .filter(f -> f.getPayeeType() == PayeeType.FACTORY)
            .filter(f -> f.getFactory() != null && f.getFactory().getId().equals(factoryId))
            .filter(f -> f.getCostStatus() == null || f.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED)
            .filter(f -> f.getSettlementFeeStatus() == OtherFeeSettlementFeeStatus.NOT_ASSOCIATED)
            .filter(f -> f.getProductionSettlementId() == null && f.getPurchaseSettlementId() == null)
            .map(this::toOtherFeeDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto includeOtherFee(Long settlementId, Long otherFeeId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");
        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(otherFee.getStatus() == OtherFeeStatus.SUBMITTED, "费用未提交");
        AssertionUtils.must(otherFee.getPayeeType() == PayeeType.FACTORY, "收款方不是工厂，无法关联加工费结算");
        AssertionUtils.must(otherFee.getCostStatus() == null || otherFee.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED,
            "费用已计入走货成本，不可关联结算");
        AssertionUtils.must(otherFee.getSettlementFeeStatus() == OtherFeeSettlementFeeStatus.NOT_ASSOCIATED, "费用已关联其他结算");
        AssertionUtils.must(otherFee.getProductionSettlementId() == null, "费用已关联加工费结算");
        AssertionUtils.must(otherFee.getPurchaseSettlementId() == null, "费用已关联采购结算，不可关联加工费结算");
        AssertionUtils.must(otherFee.getPaymentRequest() == null, "费用已关联付款申请，不可关联结算");
        AssertionUtils.must(!Boolean.TRUE.equals(otherFee.getIsPaid()), "费用已付款，不可关联结算");
        AssertionUtils.must(settlement.getPaymentFactory() != null && otherFee.getFactory() != null
            && settlement.getPaymentFactory().getId().equals(otherFee.getFactory().getId()), "收款方不一致");
        otherFee.setProductionSettlementId(settlementId);
        otherFee.setSettlementType(SettlementType.PRODUCTION);
        otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.ASSOCIATED_PENDING);
        otherFeeRepository.save(otherFee);
        var otherFeeIds = new ArrayList<>(settlement.getOtherFeeIds());
        otherFeeIds.add(otherFeeId);
        settlement.setOtherFeeIds(otherFeeIds);
        settlement.setTotalOtherFeeAmount(
            settlement.getTotalOtherFeeAmount() != null
                ? settlement.getTotalOtherFeeAmount().add(otherFee.getAmount())
                : otherFee.getAmount());
        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);
        return getById(settlementId).orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto removeOtherFee(Long settlementId, Long otherFeeId) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");
        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(otherFee.getProductionSettlementId() != null
            && otherFee.getProductionSettlementId().equals(settlementId), "费用未含入该结算单");
        AssertionUtils.must(otherFee.getCostStatus() == null || otherFee.getCostStatus() == OtherFeeCostStatus.NOT_ASSOCIATED,
            "费用已计入成本，需先撤销成本计入");

        // 1. 清除费用分摊明细，并重置出货单分摊金额
        var allocationsToRemove = allocationRepository.findByProductionSettlement_IdAndOtherFeeId(settlementId, otherFeeId);
        for (var allocation : allocationsToRemove) {
            if (allocation.getShipment() != null) {
                var shipment = allocation.getShipment();
                shipment.setAllocatedFeeAmount(
                    shipment.getAllocatedFeeAmount() != null && allocation.getAmount() != null
                        ? shipment.getAllocatedFeeAmount().subtract(allocation.getAmount())
                        : BigDecimal.ZERO);
                shipment.calculateSettlementAmount();
                shipment.calculateProcessingCost();
                shipmentRepository.save(shipment);
            }
        }
        allocationRepository.deleteByProductionSettlement_IdAndOtherFeeId(settlementId, otherFeeId);

        // 2. 重置费用状态
        otherFee.setProductionSettlementId(null);
        otherFee.setSettlementType(null);
        otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.NOT_ASSOCIATED);
        otherFee.setAllocatedAmount(BigDecimal.ZERO);
        otherFee.setAllocationStatus(OtherFeeAllocationStatus.UNALLOCATED);
        if (otherFee.getSettlementPaidOffsetAmount() != null) {
            settlement.setPaidOtherFeeOffsetAmount(
                settlement.getPaidOtherFeeOffsetAmount() != null
                    ? settlement.getPaidOtherFeeOffsetAmount().subtract(otherFee.getSettlementPaidOffsetAmount())
                    : BigDecimal.ZERO.subtract(otherFee.getSettlementPaidOffsetAmount()));
            otherFee.setSettlementPaidOffsetAmount(null);
        }
        otherFeeRepository.save(otherFee);

        // 3. 从结算单移除费用关联
        var otherFeeIds = new ArrayList<>(settlement.getOtherFeeIds());
        otherFeeIds.remove(otherFeeId);
        settlement.setOtherFeeIds(otherFeeIds);
        settlement.setTotalOtherFeeAmount(
            settlement.getTotalOtherFeeAmount() != null && otherFee.getAmount() != null
                ? settlement.getTotalOtherFeeAmount().subtract(otherFee.getAmount())
                : BigDecimal.ZERO);

        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);
        return getById(settlementId).orElse(null);
    }

@Transactional(rollbackFor = Exception.class)
    public ProductionSettlementDto allocateOtherFee(Long settlementId, Long otherFeeId, List<ProductionSettlementAllocateOtherFeeCommand.Item> allocations) {
        var settlement = settlementRepository.require(settlementId);
        AssertionUtils.must(settlement.canEdit(), "只有草稿或撤销状态可编辑");
        var otherFee = otherFeeRepository.require(otherFeeId);
        AssertionUtils.must(otherFee.getProductionSettlementId() != null
            && otherFee.getProductionSettlementId().equals(settlementId), "费用未含入该结算单");

        // 1. 先清除该费用的旧分摊记录，并重置出货单分摊金额
        var oldAllocations = allocationRepository.findByProductionSettlement_IdAndOtherFeeId(settlementId, otherFeeId);
        for (var oldAllocation : oldAllocations) {
            if (oldAllocation.getShipment() != null && oldAllocation.getAmount() != null) {
                var shipment = oldAllocation.getShipment();
                shipment.setAllocatedFeeAmount(
                    shipment.getAllocatedFeeAmount() != null
                        ? shipment.getAllocatedFeeAmount().subtract(oldAllocation.getAmount())
                        : BigDecimal.ZERO.subtract(oldAllocation.getAmount()));
                shipment.calculateSettlementAmount();
                shipment.calculateProcessingCost();
                shipmentRepository.save(shipment);
            }
        }
        allocationRepository.deleteByProductionSettlement_IdAndOtherFeeId(settlementId, otherFeeId);

        // 2. 创建新分摊记录并累加出货单分摊金额
        BigDecimal totalAllocated = BigDecimal.ZERO;
        for (var dto : allocations) {
            var shipment = dto.getShipmentId() != null ? shipmentRepository.require(dto.getShipmentId()) : null;
            AssertionUtils.must(shipment != null && shipment.getSettlementId() != null
                && shipment.getSettlementId().equals(settlementId), "出货单未关联该结算单");

            var allocation = new ProductionSettlementFeeAllocation();
            allocation.setProductionSettlement(settlement);
            allocation.setShipment(shipment);
            allocation.setOtherFeeId(otherFeeId);
            allocation.setAmount(dto.getAmount() != null ? dto.getAmount() : BigDecimal.ZERO);
            allocationRepository.save(allocation);

            if (allocation.getAmount() != null) {
                totalAllocated = totalAllocated.add(allocation.getAmount());
            }
            shipment.setAllocatedFeeAmount(
                shipment.getAllocatedFeeAmount() != null
                    ? shipment.getAllocatedFeeAmount().add(allocation.getAmount())
                    : allocation.getAmount());
            shipment.calculateSettlementAmount();
            shipment.calculateProcessingCost();
            shipmentRepository.save(shipment);
        }
        AssertionUtils.must(totalAllocated.compareTo(otherFee.getAmount()) == 0, "分摊金额必须等于费用总额");
        otherFee.setAllocatedAmount(totalAllocated);
        otherFee.setAllocationStatus(OtherFeeAllocationStatus.ALLOCATED);
        otherFeeRepository.save(otherFee);
        recalculateTotalAmount(settlement);
        settlementRepository.save(settlement);
        return getById(settlementId).orElse(null);
    }

    private OtherFeeDto toOtherFeeDto(OtherFee otherFee) {
        var dto = new OtherFeeDto();
        dto.setId(otherFee.getId());
        dto.setVersion(otherFee.getVersion());
        dto.setCreateAt(otherFee.getCreateAt());
        dto.setUpdateAt(otherFee.getUpdateAt());
        dto.setNo(otherFee.getNo() != null ? otherFee.getNo().toString() : null);
        dto.setBillDate(otherFee.getBillDate());
        dto.setFeeType(otherFee.getFeeType());
        dto.setAmount(otherFee.getAmount());
        dto.setCurrency(otherFee.getCurrency());
        dto.setBulkOrderId(otherFee.getBulkOrderId());
        dto.setFeeRelationType(otherFee.getFeeRelationType());
        dto.setOwnedCustomerId(otherFee.getOwnedCustomerId());
        dto.setUserId(otherFee.getUserId());
        dto.setDeptId(otherFee.getDeptId());
        dto.setDeptName(otherFee.getDeptName());
        dto.setPayeeType(otherFee.getPayeeType());
        dto.setRemark(otherFee.getRemark());
        dto.setStatus(otherFee.getStatus());
        dto.setIsPaid(otherFee.getIsPaid());
        dto.setCostStatus(otherFee.getCostStatus());
        dto.setCostId(otherFee.getCostId());
        if (otherFee.getPayerCompany() != null) {
            dto.setPayerCompanyId(otherFee.getPayerCompany().getId());
            dto.setPayerCompanyName(otherFee.getPayerCompany().getShortName() != null
                ? otherFee.getPayerCompany().getShortName()
                : otherFee.getPayerCompany().getName());
        }
        if (otherFee.getSupplier() != null) {
            dto.setSupplierId(otherFee.getSupplier().getId());
            dto.setSupplierName(otherFee.getSupplier().getShortName() != null
                ? otherFee.getSupplier().getShortName()
                : otherFee.getSupplier().getName());
        }
        if (otherFee.getFactory() != null) {
            dto.setFactoryId(otherFee.getFactory().getId());
            dto.setFactoryName(otherFee.getFactory().getShortName() != null
                ? otherFee.getFactory().getShortName()
                : otherFee.getFactory().getName());
        }
        if (otherFee.getCustomer() != null) {
            dto.setCustomerId(otherFee.getCustomer().getId());
            dto.setCustomerName(otherFee.getCustomer().getShortName() != null
                ? otherFee.getCustomer().getShortName()
                : otherFee.getCustomer().getName());
        }
        if (otherFee.getForwarder() != null) {
            dto.setForwarderId(otherFee.getForwarder().getId());
            dto.setForwarderName(otherFee.getForwarder().getShortName() != null
                ? otherFee.getForwarder().getShortName()
                : otherFee.getForwarder().getName());
        }
        if (otherFee.getThirdPartyCompany() != null) {
            dto.setThirdPartyCompanyId(otherFee.getThirdPartyCompany().getId());
            dto.setThirdPartyCompanyName(otherFee.getThirdPartyCompany().getShortName() != null
                ? otherFee.getThirdPartyCompany().getShortName()
                : otherFee.getThirdPartyCompany().getName());
        }
        dto.setAllocatedAmount(otherFee.getAllocatedAmount() != null ? otherFee.getAllocatedAmount() : BigDecimal.ZERO);
        return dto;
    }
}
