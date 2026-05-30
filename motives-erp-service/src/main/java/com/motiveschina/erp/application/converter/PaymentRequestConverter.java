package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.PurchaseSettlementAction;
import com.motiveschina.erp.application.actions.PaymentRequestAction;
import com.motiveschina.erp.application.actions.ProductionSettlementAction;
import com.motiveschina.erp.application.converter.TariffSettlementConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.vo.BulkCostVo;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestAdvanceOffsetDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationSimpleDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementDto;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationRepository;
import com.motiveschina.erp.application.model.dto.PaymentRequestLogisticsDeptDto;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.SettlementReceiptGroupDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.LogisticsAcceptanceVo;
import com.motiveschina.erp.application.model.vo.ShipmentOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.application.model.vo.PurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialReceiptVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.ProductionMaterialRequestVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptanceRepository;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDeptRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffset;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFeeRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialReceiptRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffset;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffsetRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffsetKind;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffsetRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlement;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PaymentRequestConverter {

    private final PaymentRequestAdvanceOffsetRepository advanceOffsetRepository;
    private final PaymentRequestSettlementOffsetRepository settlementOffsetRepository;
    private final PurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final LogisticsSettlementRepository logisticsSettlementRepository;
    private final TariffSettlementRepository tariffSettlementRepository;
    private final TariffSettlementFeeRepository tariffSettlementFeeRepository;
    private final LogisticsBillRequestRepository logisticsBillRequestRepository;
    private final LogisticsBillRequestDeptRepository logisticsBillRequestDeptRepository;
    private final MaterialReceiptRepository materialReceiptRepository;
    private final PurchaseSettlementFeeRepository purchaseSettlementFeeRepository;
    private final PurchaseOrderFeeRepository materialPurchaseContractFeeRepository;
    private final ProductionSettlementFeeRepository productionSettlementFeeRepository;
    private final ProductionContractFeeRepository productionContractFeeRepository;
    private final LogisticsSettlementFeeRepository logisticsAcceptanceSettlementFeeRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ShipmentOrderRepository shipmentOrderRepository;
    private final LogisticsAcceptanceRepository logisticsAcceptanceRepository;
    private final ProductionReportRepository productionReportRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final PurchaseSampleApplicationRepository sampleApplicationRepository;
    private final PurchaseSampleApplicationConverter sampleApplicationConverter;
    private final TariffSettlementConverter tariffSettlementConverter;
    private final ActionManager actionManager;

    public PaymentRequestDto toQueryResult(PaymentRequest entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, PaymentRequestDto.class,
            PaymentRequest.Fields.company,
            PaymentRequest.Fields.supplier,
            PaymentRequest.Fields.factory,
            PaymentRequest.Fields.forwarder,
            PaymentRequest.Fields.purchaseOrder,
            PaymentRequest.Fields.productionContract);

        dto.setCompanyId(entity.getCompany() != null ? entity.getCompany().getId() : null);
        dto.setCompany(entity.getCompany() != null
            ? BeanUtil.copyProperties(entity.getCompany(), CompanyVo.class)
            : null);

        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplier(entity.getSupplier() != null
            ? BeanUtil.copyProperties(entity.getSupplier(), SupplierVo.class)
            : null);

        dto.setFactoryId(entity.getFactory() != null ? entity.getFactory().getId() : null);
        dto.setFactory(entity.getFactory() != null
            ? BeanUtil.copyProperties(entity.getFactory(), FactoryVo.class)
            : null);

        dto.setForwarderId(entity.getForwarder() != null ? entity.getForwarder().getId() : null);
        dto.setForwarder(entity.getForwarder() != null
            ? BeanUtil.copyProperties(entity.getForwarder(), ForwarderVo.class)
            : null);

        dto.setPayeeType(entity.getPayeeType());
        if (entity.getPayeeType() != null) {
            dto.setPayeeId(getPayeeIdByType(entity));
            dto.setPayeeName(getPayeeNameByType(entity));
        }

        if (entity.getPurchaseOrder() != null) {
            var contractVo = new PurchaseOrderVo();
            contractVo.setId(entity.getPurchaseOrder().getId());
            contractVo.setNo(entity.getPurchaseOrder().getNo());
            dto.setPurchaseOrder(contractVo);
        }

        if (entity.getProductionContract() != null) {
            var contractVo = new ProductionContractVo();
            contractVo.setId(entity.getProductionContract().getId());
            contractVo.setNo(entity.getProductionContract().getNo());
            dto.setProductionContract(contractVo);
        }

        return dto;
    }

    public PaymentRequestDto toDto(PaymentRequest entity) {
        var dto = toQueryResult(entity);

        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(entity.getId());
        if (!materialSettlements.isEmpty()) {
            dto.setMaterialSettlements(materialSettlements.stream()
                .map(this::toMaterialSettlementDto)
                .toList());
        } else {
            dto.setMaterialSettlements(Collections.emptyList());
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(entity.getId());
        if (!productionSettlements.isEmpty()) {
            dto.setProductionSettlements(productionSettlements.stream()
                .map(this::toProductionSettlementDto)
                .toList());
        } else {
            dto.setProductionSettlements(Collections.emptyList());
        }

        if (entity.getBiz() == PaymentRequestBiz.PURCHASE || entity.getBiz() == PaymentRequestBiz.PRODUCTION) {
            var offsets = advanceOffsetRepository.findBySettlementPaymentRequestIdOrderById(entity.getId());
            dto.setAdvanceOffsets(offsets.stream().map(this::toAdvanceOffsetDto).toList());
            applyAdvanceOffsetDerivedFields(entity.getBiz(), entity.getId(), dto, offsets);
        } else {
            dto.setAdvanceOffsets(Collections.emptyList());
            dto.setAdvanceOffsetTotalAmount(null);
        }

        if (entity.getBiz() == PaymentRequestBiz.LOGISTICS) {
            var logisticsDepts = logisticsBillRequestDeptRepository.findByPaymentRequestId(entity.getId());
            dto.setLogisticsDepts(logisticsDepts.stream()
                .map(this::toLogisticsDeptDto)
                .toList());
        } else {
            dto.setLogisticsDepts(Collections.emptyList());
        }

        if (entity.getBiz() == PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT) {
            var logisticsAcceptanceSettlements = logisticsSettlementRepository.findByPaymentRequestId(entity.getId());
            dto.setLogisticsSettlements(logisticsAcceptanceSettlements.stream()
                .map(this::toLogisticsSettlementDto)
                .toList());
        } else {
            dto.setLogisticsSettlements(Collections.emptyList());
        }

        if (entity.getBiz() == PaymentRequestBiz.OTHER_FEE) {
            var otherFees = otherFeeRepository.findByPaymentRequestId(entity.getId());
            dto.setOtherFees(otherFees.stream()
                .map(this::toOtherFeeDto)
                .toList());
        } else {
            dto.setOtherFees(Collections.emptyList());
        }

        if (entity.getBiz() == PaymentRequestBiz.SAMPLE_FEE) {
            var sampleApplications = sampleApplicationRepository.findByPaymentRequestId(entity.getId());
            dto.setSampleApplications(sampleApplications.stream()
                .map(sampleApplicationConverter::toSimpleDto)
                .toList());
        } else {
            dto.setSampleApplications(Collections.emptyList());
        }

        if (entity.getBiz() == PaymentRequestBiz.TARIFF_SETTLEMENT) {
            var tariffSettlements = tariffSettlementRepository.findByPaymentRequest_Id(entity.getId());
            dto.setTariffSettlements(tariffSettlements.stream()
                .map(ts -> {
                    var shipments = bulkShipmentRepository.findByTariffSettlementId(ts.getId());
                    return tariffSettlementConverter.toDtoWithShipments(ts, shipments);
                })
                .toList());
        } else {
            dto.setTariffSettlements(Collections.emptyList());
        }

        dto.setAction(actionManager.getPermission(entity, PaymentRequestAction.class));

        return dto;
    }

    private void applyAdvanceOffsetDerivedFields(PaymentRequestBiz biz, Long paymentRequestId, PaymentRequestDto dto,
                                                 List<PaymentRequestAdvanceOffset> offsets) {
        BigDecimal total = BigDecimal.ZERO;
        Map<Long, BigDecimal> offsetByContract = new HashMap<>();
        for (var o : offsets) {
            BigDecimal a = roundMoney(o.getAmount());
            total = total.add(a);
            Long cid = advanceContractIdOf(o.getAdvancePaymentRequest(), biz);
            if (cid != null) {
                offsetByContract.merge(cid, a, BigDecimal::add);
            }
        }
        dto.setAdvanceOffsetTotalAmount(roundMoney(total));
        var saved = settlementOffsetRepository.findBySettlementPaymentRequestIdOrderById(paymentRequestId);
        if (!saved.isEmpty()) {
            applySavedSettlementOffsets(dto, saved);
        } else {
            distributeNetPayableForMaterial(dto.getMaterialSettlements(), offsetByContract);
            distributeNetPayableForProduction(dto.getProductionSettlements(), offsetByContract);
        }
    }

    private void applySavedSettlementOffsets(PaymentRequestDto dto, List<PaymentRequestSettlementOffset> saved) {
        Map<Long, BigDecimal> byMaterial = new HashMap<>();
        Map<Long, BigDecimal> byProduction = new HashMap<>();
        for (var s : saved) {
            if (PaymentRequestSettlementOffsetKind.MATERIAL_PURCHASE.equals(s.getSettlementType())) {
                byMaterial.put(s.getSettlementId(), roundSettlementOffsetAmount(s.getOffsetAmount()));
            } else if (PaymentRequestSettlementOffsetKind.PRODUCTION.equals(s.getSettlementType())) {
                byProduction.put(s.getSettlementId(), roundSettlementOffsetAmount(s.getOffsetAmount()));
            }
        }
        if (dto.getMaterialSettlements() != null) {
            for (var r : dto.getMaterialSettlements()) {
                BigDecimal alloc = byMaterial.getOrDefault(r.getId(), BigDecimal.ZERO);
                r.setAllocatedAdvanceOffsetAmount(alloc);
                r.setNetPayableAfterAdvanceOffset(roundMoney(r.getTotalAmount()).subtract(alloc).max(BigDecimal.ZERO)
                    .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
            }
        }
        if (dto.getProductionSettlements() != null) {
            for (var r : dto.getProductionSettlements()) {
                BigDecimal alloc = byProduction.getOrDefault(r.getId(), BigDecimal.ZERO);
                r.setAllocatedAdvanceOffsetAmount(alloc);
                r.setNetPayableAfterAdvanceOffset(roundMoney(r.getTotalAmount()).subtract(alloc).max(BigDecimal.ZERO)
                    .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
            }
        }
    }

    private Long advanceContractIdOf(PaymentRequest advance, PaymentRequestBiz settlementBiz) {
        if (settlementBiz == PaymentRequestBiz.PURCHASE) {
            return advance.getPurchaseOrder() != null ? advance.getPurchaseOrder().getId() : null;
        }
        return advance.getProductionContract() != null ? advance.getProductionContract().getId() : null;
    }

    private BigDecimal roundMoney(BigDecimal v) {
        return AmountUtil.roundMoney(v);
    }

    private BigDecimal roundSettlementOffsetAmount(BigDecimal v) {
        return AmountUtil.roundMoney(v);
    }

    private void distributeNetPayableForMaterial(List<PurchaseSettlementDto> settlements, Map<Long, BigDecimal> offsetByContract) {
        if (settlements == null || settlements.isEmpty()) {
            return;
        }
        var byContract = settlements.stream().collect(Collectors.groupingBy(PurchaseSettlementDto::getPurchaseOrderId));
        for (var e : byContract.entrySet()) {
            var rows = new ArrayList<>(e.getValue());
            rows.sort(Comparator.comparing(PurchaseSettlementDto::getId, Comparator.nullsLast(Comparator.naturalOrder())));
            BigDecimal pool = offsetByContract.getOrDefault(e.getKey(), BigDecimal.ZERO);
            BigDecimal gross = rows.stream().map(r -> roundMoney(r.getTotalAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            allocateNetPayableMaterial(rows, gross, pool);
        }
    }

    private void distributeNetPayableForProduction(List<ProductionSettlementDto> settlements, Map<Long, BigDecimal> offsetByContract) {
        if (settlements == null || settlements.isEmpty()) {
            return;
        }
        var byContract = settlements.stream().collect(Collectors.groupingBy(ProductionSettlementDto::getProductionContractId));
        for (var e : byContract.entrySet()) {
            var rows = new ArrayList<>(e.getValue());
            rows.sort(Comparator.comparing(ProductionSettlementDto::getId, Comparator.nullsLast(Comparator.naturalOrder())));
            BigDecimal pool = offsetByContract.getOrDefault(e.getKey(), BigDecimal.ZERO);
            BigDecimal gross = rows.stream().map(r -> roundMoney(r.getTotalAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            allocateNetPayableProduction(rows, gross, pool);
        }
    }

    private void allocateNetPayableMaterial(List<PurchaseSettlementDto> rows, BigDecimal gross, BigDecimal pool) {
        if (gross.compareTo(BigDecimal.ZERO) <= 0) {
            for (PurchaseSettlementDto r : rows) {
                r.setAllocatedAdvanceOffsetAmount(roundMoney(BigDecimal.ZERO));
                r.setNetPayableAfterAdvanceOffset(roundMoney(r.getTotalAmount()));
            }
            return;
        }
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < rows.size(); i++) {
            PurchaseSettlementDto r = rows.get(i);
            BigDecimal amt = roundMoney(r.getTotalAmount());
            boolean last = i == rows.size() - 1;
            BigDecimal share = last
                ? pool.subtract(allocated)
                : pool.multiply(amt).divide(gross, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            if (!last) {
                allocated = allocated.add(share);
            }
            if (share.compareTo(amt) > 0) {
                share = amt;
            }
            if (share.compareTo(BigDecimal.ZERO) < 0) {
                share = BigDecimal.ZERO;
            }
            share = roundMoney(share);
            r.setAllocatedAdvanceOffsetAmount(share);
            r.setNetPayableAfterAdvanceOffset(amt.subtract(share).max(BigDecimal.ZERO)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
        }
    }

    private void allocateNetPayableProduction(List<ProductionSettlementDto> rows, BigDecimal gross, BigDecimal pool) {
        if (gross.compareTo(BigDecimal.ZERO) <= 0) {
            for (ProductionSettlementDto r : rows) {
                r.setAllocatedAdvanceOffsetAmount(roundMoney(BigDecimal.ZERO));
                r.setNetPayableAfterAdvanceOffset(roundMoney(r.getTotalAmount()));
            }
            return;
        }
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < rows.size(); i++) {
            ProductionSettlementDto r = rows.get(i);
            BigDecimal amt = roundMoney(r.getTotalAmount());
            boolean last = i == rows.size() - 1;
            BigDecimal share = last
                ? pool.subtract(allocated)
                : pool.multiply(amt).divide(gross, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            if (!last) {
                allocated = allocated.add(share);
            }
            if (share.compareTo(amt) > 0) {
                share = amt;
            }
            if (share.compareTo(BigDecimal.ZERO) < 0) {
                share = BigDecimal.ZERO;
            }
            share = roundMoney(share);
            r.setAllocatedAdvanceOffsetAmount(share);
            r.setNetPayableAfterAdvanceOffset(amt.subtract(share).max(BigDecimal.ZERO)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
        }
    }

    public PaymentRequestDto toAdvanceOptionDto(PaymentRequest entity) {
        var dto = new PaymentRequestDto();
        dto.setId(entity.getId());
        dto.setNo(entity.getNo());
        dto.setTotalAmount(entity.getTotalAmount());
        dto.setBiz(entity.getBiz());
        dto.setAdvanceConsumedAmount(entity.getAdvanceConsumedAmount());
        dto.setAdvanceRemainingAmount(entity.getAdvanceRemainingAmount());
        return dto;
    }

    private PaymentRequestAdvanceOffsetDto toAdvanceOffsetDto(PaymentRequestAdvanceOffset o) {
        var dto = new PaymentRequestAdvanceOffsetDto();
        dto.setId(o.getId());
        var adv = o.getAdvancePaymentRequest();
        dto.setAdvancePaymentRequestId(adv.getId());
        dto.setAdvancePurchaseOrderId(
            adv.getPurchaseOrder() != null ? adv.getPurchaseOrder().getId() : null);
        dto.setAdvanceProductionContractId(
            adv.getProductionContract() != null ? adv.getProductionContract().getId() : null);
        dto.setAdvancePaymentNo(adv.getNo());
        dto.setAdvancePaymentTotalAmount(adv.getTotalAmount());
        dto.setAmount(o.getAmount());
        return dto;
    }

    private PaymentRequestLogisticsDeptDto toLogisticsDeptDto(LogisticsBillRequestDept dept) {
        if (dept == null) return null;
        var dto = new PaymentRequestLogisticsDeptDto();
        dto.setId(dept.getId());
        dto.setLogisticsBillRequestDeptId(dept.getId());
        dto.setDeptId(dept.getDeptId());
        dto.setDeptName(dept.getDeptName());
        dto.setAmount(dept.getAmount());
        if (dept.getLogisticsBillRequest() != null) {
            dto.setLogisticsBillRequestId(dept.getLogisticsBillRequest().getId());
            dto.setLogisticsBillRequestNo(dept.getLogisticsBillRequest().getNo() != null
                ? dept.getLogisticsBillRequest().getNo().toString() : null);
        }
        return dto;
    }

    private PurchaseSettlementDto toMaterialSettlementDto(PurchaseSettlement settlement) {
        if (settlement == null) return null;
        var dto = BeanUtil.copyProperties(settlement, PurchaseSettlementDto.class,
            PurchaseSettlement.Fields.supplier,
            PurchaseSettlement.Fields.purchaseOrder,
            PurchaseSettlement.Fields.settlementFees);

        dto.setSupplierId(Optional.ofNullable(settlement.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(settlement.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));

        dto.setPurchaseOrderId(Optional.ofNullable(settlement.getPurchaseOrder()).map(DomainRoot::getId).orElse(null));
        dto.setPurchaseOrder(Optional.ofNullable(settlement.getPurchaseOrder()).map(this::toMaterialContractVo).orElse(null));

        var receipts = materialReceiptRepository.findByPurchaseSettlement_Id(settlement.getId());
        dto.setReceipts(receipts.stream()
            .map(r -> BeanUtil.copyProperties(r, MaterialReceiptVo.class))
            .toList());

        dto.setReceiptGroups(buildMaterialReceiptGroups(receipts));

        dto.setSettlementFees(CollUtil.isNotEmpty(settlement.getSettlementFees())
            ? settlement.getSettlementFees().stream().map(this::toMaterialSettlementFeeDto).toList()
            : Collections.emptyList());

        dto.setAction(actionManager.getPermission(settlement, PurchaseSettlementAction.class));

        return dto;
    }

    private PurchaseOrderVo toMaterialContractVo(PurchaseOrder contract) {
        var vo = BeanUtil.copyProperties(contract, PurchaseOrderVo.class);
        if (contract.getAmount() != null) {
            BeanUtil.copyProperties(contract.getAmount(), vo);
        }
        return vo;
    }

    private List<SettlementReceiptGroupDto> buildMaterialReceiptGroups(List<MaterialReceipt> receipts) {
        if (CollUtil.isEmpty(receipts)) {
            return Collections.emptyList();
        }
        return receipts.stream().map(receipt -> {
            var group = new SettlementReceiptGroupDto();
            group.setReceipt(BeanUtil.copyProperties(receipt, MaterialReceiptVo.class));
            if (CollUtil.isNotEmpty(receipt.getItems())) {
                var itemDtos = receipt.getItems().stream()
                    .map(this::toMaterialBatchDto)
                    .toList();
                group.setItems(itemDtos);
                group.setTotalSettledAmount(itemDtos.stream()
                    .map(MaterialBatchDto::getSettledAmount)
                    .filter(java.util.Objects::nonNull)
                    .map(AmountUtil::roundMoney)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                group.setItems(Collections.emptyList());
                group.setTotalSettledAmount(BigDecimal.ZERO);
            }
            return group;
        }).toList();
    }

    private PurchaseSettlementFeeDto toMaterialSettlementFeeDto(PurchaseSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, PurchaseSettlementFeeDto.class);
        if (fee.getPurchaseSettlement() != null) {
            dto.setPurchaseSettlementId(fee.getPurchaseSettlement().getId());
        }
        if (fee.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(fee.getMaterialReceipt().getId());
        }
        if (fee.getMaterialBatch() != null) {
            dto.setItemId(fee.getMaterialBatch().getId());
        }
        return dto;
    }

    private MaterialBatchDto toMaterialBatchDto(MaterialBatch item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialBatchDto.class);
        if (item.getPurchaseOrderEntry() != null) {
            dto.setPurchaseOrderEntryId(item.getPurchaseOrderEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getMaterialReceipt() != null) {
            dto.setMaterialReceiptId(item.getMaterialReceipt().getId());
            dto.setMaterialReceiptNo(item.getMaterialReceipt().getNo() != null ? item.getMaterialReceipt().getNo().toString() : null);
            dto.setMaterialReceiptBatchDate(item.getMaterialReceipt().getBatchDate());
        }
        if (item.getProductionMaterialRequest() != null) {
            dto.setProductionMaterialRequestId(item.getProductionMaterialRequest().getId());
            dto.setProductionMaterialRequest(BeanUtil.copyProperties(item.getProductionMaterialRequest(), ProductionMaterialRequestVo.class));
        }
        if (item.getProductionSchedule() != null) {
            dto.setProductionScheduleId(item.getProductionSchedule().getId());
            dto.setProductionSchedule(BeanUtil.copyProperties(item.getProductionSchedule(), ProductionScheduleVo.class));
        }
        if (item.getReceiveFactory() != null) {
            dto.setReceiveFactoryId(item.getReceiveFactory().getId());
            dto.setReceiveFactory(BeanUtil.copyProperties(item.getReceiveFactory(), FactoryVo.class));
        }
        if (item.getCustomer() != null) {
            dto.setCustomerId(item.getCustomer().getId());
            dto.setCustomer(BeanUtil.copyProperties(item.getCustomer(), CustomerVo.class));
        }
        if (item.getStyle() != null) {
            dto.setStyleId(item.getStyle().getId());
            dto.setStyle(BeanUtil.copyProperties(item.getStyle(), StyleVo.class));
        }
        if (item.getBulkOrder() != null) {
            dto.setBulkOrderId(item.getBulkOrder().getId());
            dto.setBulkOrder(BeanUtil.copyProperties(item.getBulkOrder(), BulkOrderVo.class));
        }
        dto.setFees(Collections.emptyList());
        return dto;
    }

    private ProductionSettlementDto toProductionSettlementDto(ProductionSettlement entity) {
        var dto = toProductionSettlementQueryResult(entity);

        var shipments = bulkShipmentRepository.findBySettlementId(entity.getId());
        if (CollUtil.isNotEmpty(shipments)) {
            dto.setShipments(shipments.stream().map(this::toBulkShipmentDto).toList());
        } else {
            dto.setShipments(Collections.emptyList());
        }

        var fees = productionSettlementFeeRepository.findByProductionSettlement_Id(entity.getId());
        if (CollUtil.isNotEmpty(fees)) {
            dto.setSettlementFees(fees.stream().map(this::toProductionSettlementFeeDto).toList());
        } else {
            dto.setSettlementFees(Collections.emptyList());
        }

        var contractFees = loadProductionContractFees(entity);
        if (CollUtil.isNotEmpty(contractFees)) {
            dto.setContractFees(contractFees.stream().map(this::toProductionContractFeeDto).toList());
        } else {
            dto.setContractFees(Collections.emptyList());
        }

        return dto;
    }

    private ProductionSettlementDto toProductionSettlementQueryResult(ProductionSettlement entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ProductionSettlementDto.class,
            ProductionSettlement.Fields.productionContract,
            ProductionSettlement.Fields.productionFactory,
            ProductionSettlement.Fields.customer,
            ProductionSettlement.Fields.company,
            ProductionSettlement.Fields.paymentFactory,
            ProductionSettlement.Fields.settlementFees);

        dto.setProductionContractId(entity.getProductionContract() != null ? entity.getProductionContract().getId() : null);
        dto.setProductionContract(entity.getProductionContract() != null
            ? BeanUtil.copyProperties(entity.getProductionContract(), ProductionContractVo.class)
            : null);

        dto.setProductionFactoryId(Optional.ofNullable(entity.getProductionFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setProductionFactory(Optional.ofNullable(entity.getProductionFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompany(Optional.ofNullable(entity.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setPaymentFactoryId(Optional.ofNullable(entity.getPaymentFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setPaymentFactory(Optional.ofNullable(entity.getPaymentFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(entity, ProductionSettlementAction.class));

        return dto;
    }

    private List<ProductionContractFee> loadProductionContractFees(ProductionSettlement entity) {
        if (entity.getProductionContract() == null) {
            return Collections.emptyList();
        }
        return productionContractFeeRepository.findByScheduleContractId(entity.getProductionContract().getId());
    }

    private ProductionContractFeeDto toProductionContractFeeDto(ProductionContractFee entity) {
        var dto = new ProductionContractFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setScheduleId(entity.getProductionSchedule() != null ? entity.getProductionSchedule().getId() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setRemark(entity.getRemark());
        dto.setIsSettled(entity.getIsSettled());
        return dto;
    }

    private ProductionSettlementFeeDto toProductionSettlementFeeDto(ProductionSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, ProductionSettlementFeeDto.class);
        if (fee.getProductionSettlement() != null) {
            dto.setProductionSettlementId(fee.getProductionSettlement().getId());
        }
        if (fee.getShipment() != null) {
            dto.setShipmentId(fee.getShipment().getId());
            if (fee.getShipment().getNo() != null) {
                dto.setShipmentNo(fee.getShipment().getNo().toString());
            }
        }
        return dto;
    }

    private BulkShipmentDto toBulkShipmentDto(BulkShipment shipment) {
        if (shipment == null) return null;
        var outbound = shipment.getOutboundFactory();
        var taking = shipment.getTakingFactory();
        var emlFactory = shipment.getEmlFactory();
        if (emlFactory == null && shipment.getEmlHead() != null) {
            emlFactory = shipment.getEmlHead().getFactory();
        }

        var dto = BeanUtil.copyProperties(shipment, BulkShipmentDto.class);
        dto.setOutboundFactoryId(outbound != null ? outbound.getId() : null);
        dto.setOutboundFactory(Optional.ofNullable(outbound).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setTakingFactoryId(taking != null ? taking.getId() : null);
        dto.setTakingFactory(Optional.ofNullable(taking).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setEmlFactoryId(emlFactory != null ? emlFactory.getId() : null);
        dto.setEmlFactory(Optional.ofNullable(emlFactory).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setShipmentOrder(Optional.ofNullable(shipment.getShipmentOrderId()).flatMap(shipmentOrderRepository::findById).map(d -> BeanUtil.copyProperties(d, ShipmentOrderVo.class)).orElse(null));
        dto.setLogisticsAcceptance(Optional.ofNullable(shipment.getLogisticsAcceptanceId()).flatMap(logisticsAcceptanceRepository::findById).map(d -> BeanUtil.copyProperties(d, LogisticsAcceptanceVo.class)).orElse(null));

        var schedule = shipment.getProductionSchedule();
        if (schedule != null) {
            dto.setProductionScheduleId(schedule.getId());
            var scheduleVo = BeanUtil.copyProperties(schedule, ProductionScheduleVo.class);
            var producedQty = productionReportRepository.findBySchedule_Id(schedule.getId()).stream()
                .mapToInt(report -> report.getPackagingQuantity() != null ? report.getPackagingQuantity() : 0)
                .sum();
            scheduleVo.setProducedQty(producedQty);
            if (CollectionUtils.isNotEmpty(schedule.getItems())) {
                var deliveredSum = schedule.getItems().stream()
                    .mapToInt(i -> i.getDeliveredQty() != null ? i.getDeliveredQty() : 0)
                    .sum();
                scheduleVo.setDeliveredQty(deliveredSum);
            }
            dto.setProductionSchedule(scheduleVo);
            if (schedule.getContract() != null && schedule.getContract().getCompany() != null) {
                dto.setCompany(BeanUtil.copyProperties(schedule.getContract().getCompany(), CompanyVo.class));
            }
        }

        if (shipment.getEmlHead() != null) {
            dto.setEmlHeadId(shipment.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(shipment.getEmlHead().getId());
            emlVo.setEmlNo(shipment.getEmlHead().getEmlNo());
            emlVo.setEmlType(shipment.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(shipment.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }

        dto.setEmlItemNo(shipment.getEmlItemNo());
        dto.setItemNo(shipment.getItemNo());

        var cost = shipment.getBulkCost();
        if (cost != null) {
            dto.setIsCost(shipment.getIsCost());
            var costVo = new BulkCostVo();
            costVo.setId(cost.getId());
            costVo.setNo(cost.getNo());
            costVo.setStatus(cost.getStatus());
            dto.setBulkCost(costVo);
        } else {
            dto.setIsCost(false);
            dto.setBulkCost(null);
        }

        if (shipment.getItems() != null) {
            dto.setItems(shipment.getItems().stream()
                .map(this::toBulkShipmentItemDto)
                .collect(Collectors.toList()));
        }

        dto.setMaterialCostUsd(shipment.getMaterialCostUsd());
        dto.setProcessingCost(shipment.getProcessingCost());
        dto.setShippingCost(shipment.getShippingCost());
        dto.setTotalCostUsd(shipment.getTotalCostUsd());
        dto.setCurrency(shipment.getCurrency());

        return dto;
    }

    private BulkShipmentItemDto toBulkShipmentItemDto(BulkShipmentItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, BulkShipmentItemDto.class);
        if (item.getBulkOrderItem() != null) {
            dto.setBulkOrderItemId(item.getBulkOrderItem().getId());
        }
        return dto;
    }

    private LogisticsSettlementDto toLogisticsSettlementDto(LogisticsSettlement entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, LogisticsSettlementDto.class,
            LogisticsSettlement.Fields.logisticsAcceptance,
            LogisticsSettlement.Fields.settlementFees);

        if (entity.getLogisticsAcceptance() != null) {
            dto.setLogisticsAcceptanceId(entity.getLogisticsAcceptance().getId());
            dto.setLogisticsAcceptance(BeanUtil.copyProperties(entity.getLogisticsAcceptance(), LogisticsAcceptanceVo.class));
        }

        var fees = logisticsAcceptanceSettlementFeeRepository.findBySettlement_Id(entity.getId());
        if (CollUtil.isNotEmpty(fees)) {
            dto.setSettlementFees(fees.stream().map(this::toLogisticsSettlementFeeDto).toList());
        } else {
            dto.setSettlementFees(Collections.emptyList());
        }

        return dto;
    }

    private LogisticsSettlementFeeDto toLogisticsSettlementFeeDto(LogisticsSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, LogisticsSettlementFeeDto.class);
        if (fee.getSettlement() != null) {
            dto.setSettlementId(fee.getSettlement().getId());
        }
        return dto;
    }

    private Long getPayeeIdByType(PaymentRequest entity) {
        if (entity.getPayeeType() == PayeeType.SUPPLIER) return entity.getSupplier() != null ? entity.getSupplier().getId() : null;
        if (entity.getPayeeType() == PayeeType.FACTORY) return entity.getFactory() != null ? entity.getFactory().getId() : null;
        if (entity.getPayeeType() == PayeeType.CUSTOMER) return entity.getCustomer() != null ? entity.getCustomer().getId() : null;
        if (entity.getPayeeType() == PayeeType.FORWARDER) return entity.getForwarder() != null ? entity.getForwarder().getId() : null;
        if (entity.getPayeeType() == PayeeType.THIRD_COMPANY) return entity.getThirdCompany() != null ? entity.getThirdCompany().getId() : null;
        return null;
    }

    private String getPayeeNameByType(PaymentRequest entity) {
        if (entity.getPayeeType() == PayeeType.SUPPLIER) return entity.getSupplier() != null ? entity.getSupplier().getShortName() : null;
        if (entity.getPayeeType() == PayeeType.FACTORY) return entity.getFactory() != null ? entity.getFactory().getShortName() : null;
        if (entity.getPayeeType() == PayeeType.CUSTOMER) return entity.getCustomer() != null ? entity.getCustomer().getShortName() : null;
        if (entity.getPayeeType() == PayeeType.FORWARDER) return entity.getForwarder() != null ? entity.getForwarder().getShortName() : null;
        if (entity.getPayeeType() == PayeeType.THIRD_COMPANY) return entity.getThirdCompany() != null ? entity.getThirdCompany().getShortName() : null;
        return null;
    }

    private OtherFeeDto toOtherFeeDto(OtherFee entity) {
        if (entity == null) return null;
        var dto = new OtherFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setBillDate(entity.getBillDate());
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setCurrency(entity.getCurrency());
        dto.setRemark(entity.getRemark());
        dto.setStatus(entity.getStatus());
        dto.setIsPaid(entity.getIsPaid());
        dto.setCostStatus(entity.getCostStatus());
        dto.setCostId(entity.getCostId());

        if (entity.getPaymentRequest() != null) {
            dto.setPaymentRequestId(entity.getPaymentRequest().getId());
            dto.setPaymentRequestNo(entity.getPaymentRequest().getNo() != null ? entity.getPaymentRequest().getNo().toString() : null);
        }

        if (entity.getPayerCompany() != null) {
            dto.setPayerCompanyId(entity.getPayerCompany().getId());
            dto.setPayerCompanyName(entity.getPayerCompany().getName());
        }

        if (entity.getSupplier() != null) {
            dto.setSupplierId(entity.getSupplier().getId());
            dto.setSupplierName(entity.getSupplier().getShortName() != null ? entity.getSupplier().getShortName() : entity.getSupplier().getName());
        }

        if (entity.getFactory() != null) {
            dto.setFactoryId(entity.getFactory().getId());
            dto.setFactoryName(entity.getFactory().getShortName() != null ? entity.getFactory().getShortName() : entity.getFactory().getName());
        }

        if (entity.getCustomer() != null) {
            dto.setCustomerId(entity.getCustomer().getId());
            dto.setCustomerName(entity.getCustomer().getShortName() != null ? entity.getCustomer().getShortName() : entity.getCustomer().getName());
        }

        if (entity.getForwarder() != null) {
            dto.setForwarderId(entity.getForwarder().getId());
            dto.setForwarderName(entity.getForwarder().getShortName() != null ? entity.getForwarder().getShortName() : entity.getForwarder().getName());
        }

        if (entity.getThirdPartyCompany() != null) {
            dto.setThirdPartyCompanyId(entity.getThirdPartyCompany().getId());
            dto.setThirdPartyCompanyName(entity.getThirdPartyCompany().getShortName() != null ? entity.getThirdPartyCompany().getShortName() : entity.getThirdPartyCompany().getName());
        }

        return dto;
    }
}
