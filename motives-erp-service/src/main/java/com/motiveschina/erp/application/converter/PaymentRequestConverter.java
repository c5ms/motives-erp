package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.MaterialPurchaseSettlementAction;
import com.motiveschina.erp.application.actions.PaymentRequestAction;
import com.motiveschina.erp.application.actions.ProductionSettlementAction;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestAdvanceOffsetDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.application.model.dto.PaymentRequestLogisticsDeptDto;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.SettlementReceiptGroupDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.DeliveryRequestVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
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
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestDeptRepository;
import com.motiveschina.erp.domain.financial.bill.LogisticsBillRequestRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffset;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFeeRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequest;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffset;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestAdvanceOffsetRepository;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffsetKind;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestSettlementOffsetRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlement;
import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.DeliveryBookingSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFee;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.PayeeType;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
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
    private final MaterialPurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final DeliveryBookingSettlementRepository deliveryBookingSettlementRepository;
    private final LogisticsBillRequestRepository logisticsBillRequestRepository;
    private final LogisticsBillRequestDeptRepository logisticsBillRequestDeptRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseSettlementFeeRepository materialPurchaseSettlementFeeRepository;
    private final MaterialPurchaseContractFeeRepository materialPurchaseContractFeeRepository;
    private final ProductionSettlementFeeRepository productionSettlementFeeRepository;
    private final ProductionContractFeeRepository productionContractFeeRepository;
    private final DeliveryBookingSettlementFeeRepository deliveryBookingSettlementFeeRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final ProductionReportRepository productionReportRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final ActionManager actionManager;

    public PaymentRequestDto toQueryResult(PaymentRequest entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, PaymentRequestDto.class,
            PaymentRequest.Fields.company,
            PaymentRequest.Fields.supplier,
            PaymentRequest.Fields.factory,
            PaymentRequest.Fields.forwarder,
            PaymentRequest.Fields.materialPurchaseContract,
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

        if (entity.getMaterialPurchaseContract() != null) {
            var contractVo = new MaterialPurchaseContractVo();
            contractVo.setId(entity.getMaterialPurchaseContract().getId());
            contractVo.setNo(entity.getMaterialPurchaseContract().getNo());
            dto.setMaterialPurchaseContract(contractVo);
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

        if (entity.getBiz() == PaymentRequestBiz.DELIVERY_BOOKING_SETTLEMENT) {
            var deliveryBookingSettlements = deliveryBookingSettlementRepository.findByPaymentRequestId(entity.getId());
            dto.setDeliveryBookingSettlements(deliveryBookingSettlements.stream()
                .map(this::toDeliveryBookingSettlementDto)
                .toList());
        } else {
            dto.setDeliveryBookingSettlements(Collections.emptyList());
        }

        if (entity.getBiz() == PaymentRequestBiz.OTHER_FEE) {
            var otherFees = otherFeeRepository.findByPaymentRequestId(entity.getId());
            dto.setOtherFees(otherFees.stream()
                .map(this::toOtherFeeDto)
                .toList());
        } else {
            dto.setOtherFees(Collections.emptyList());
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
                    .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            }
        }
        if (dto.getProductionSettlements() != null) {
            for (var r : dto.getProductionSettlements()) {
                BigDecimal alloc = byProduction.getOrDefault(r.getId(), BigDecimal.ZERO);
                r.setAllocatedAdvanceOffsetAmount(alloc);
                r.setNetPayableAfterAdvanceOffset(roundMoney(r.getTotalAmount()).subtract(alloc).max(BigDecimal.ZERO)
                    .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP));
            }
        }
    }

    private Long advanceContractIdOf(PaymentRequest advance, PaymentRequestBiz settlementBiz) {
        if (settlementBiz == PaymentRequestBiz.PURCHASE) {
            return advance.getMaterialPurchaseContract() != null ? advance.getMaterialPurchaseContract().getId() : null;
        }
        return advance.getProductionContract() != null ? advance.getProductionContract().getId() : null;
    }

    private BigDecimal roundMoney(BigDecimal v) {
        if (v == null) {
            return BigDecimal.ZERO;
        }
        return v.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal roundSettlementOffsetAmount(BigDecimal v) {
        if (v == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    private void distributeNetPayableForMaterial(List<MaterialPurchaseSettlementDto> settlements, Map<Long, BigDecimal> offsetByContract) {
        if (settlements == null || settlements.isEmpty()) {
            return;
        }
        var byContract = settlements.stream().collect(Collectors.groupingBy(MaterialPurchaseSettlementDto::getContractId));
        for (var e : byContract.entrySet()) {
            var rows = new ArrayList<>(e.getValue());
            rows.sort(Comparator.comparing(MaterialPurchaseSettlementDto::getId, Comparator.nullsLast(Comparator.naturalOrder())));
            BigDecimal pool = offsetByContract.getOrDefault(e.getKey(), BigDecimal.ZERO);
            BigDecimal gross = rows.stream().map(r -> roundMoney(r.getTotalAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            allocateNetPayableMaterial(rows, gross, pool);
        }
    }

    private void distributeNetPayableForProduction(List<ProductionSettlementDto> settlements, Map<Long, BigDecimal> offsetByContract) {
        if (settlements == null || settlements.isEmpty()) {
            return;
        }
        var byContract = settlements.stream().collect(Collectors.groupingBy(ProductionSettlementDto::getContractId));
        for (var e : byContract.entrySet()) {
            var rows = new ArrayList<>(e.getValue());
            rows.sort(Comparator.comparing(ProductionSettlementDto::getId, Comparator.nullsLast(Comparator.naturalOrder())));
            BigDecimal pool = offsetByContract.getOrDefault(e.getKey(), BigDecimal.ZERO);
            BigDecimal gross = rows.stream().map(r -> roundMoney(r.getTotalAmount())).reduce(BigDecimal.ZERO, BigDecimal::add);
            allocateNetPayableProduction(rows, gross, pool);
        }
    }

    private void allocateNetPayableMaterial(List<MaterialPurchaseSettlementDto> rows, BigDecimal gross, BigDecimal pool) {
        if (gross.compareTo(BigDecimal.ZERO) <= 0) {
            for (MaterialPurchaseSettlementDto r : rows) {
                r.setAllocatedAdvanceOffsetAmount(roundMoney(BigDecimal.ZERO));
                r.setNetPayableAfterAdvanceOffset(roundMoney(r.getTotalAmount()));
            }
            return;
        }
        BigDecimal allocated = BigDecimal.ZERO;
        for (int i = 0; i < rows.size(); i++) {
            MaterialPurchaseSettlementDto r = rows.get(i);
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
        dto.setAdvanceMaterialPurchaseContractId(
            adv.getMaterialPurchaseContract() != null ? adv.getMaterialPurchaseContract().getId() : null);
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

    private MaterialPurchaseSettlementDto toMaterialSettlementDto(MaterialPurchaseSettlement settlement) {
        if (settlement == null) return null;
        var dto = BeanUtil.copyProperties(settlement, MaterialPurchaseSettlementDto.class,
            MaterialPurchaseSettlement.Fields.supplier,
            MaterialPurchaseSettlement.Fields.contract,
            MaterialPurchaseSettlement.Fields.settlementFees);

        dto.setSupplierId(Optional.ofNullable(settlement.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setSupplier(Optional.ofNullable(settlement.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class))
            .orElse(null));

        dto.setContractId(Optional.ofNullable(settlement.getContract()).map(DomainRoot::getId).orElse(null));
        dto.setContract(Optional.ofNullable(settlement.getContract()).map(this::toMaterialContractVo).orElse(null));

        var receipts = materialPurchaseReceiptRepository.findBySettlementId(settlement.getId());
        dto.setReceipts(receipts.stream()
            .map(r -> BeanUtil.copyProperties(r, MaterialPurchaseReceiptVo.class))
            .toList());

        dto.setReceiptGroups(buildMaterialReceiptGroups(receipts));

        dto.setSettlementFees(CollUtil.isNotEmpty(settlement.getSettlementFees())
            ? settlement.getSettlementFees().stream().map(this::toMaterialSettlementFeeDto).toList()
            : Collections.emptyList());

        dto.setAction(actionManager.getPermission(settlement, MaterialPurchaseSettlementAction.class));

        return dto;
    }

    private MaterialPurchaseContractVo toMaterialContractVo(MaterialPurchaseContract contract) {
        var vo = BeanUtil.copyProperties(contract, MaterialPurchaseContractVo.class);
        if (contract.getAmount() != null) {
            BeanUtil.copyProperties(contract.getAmount(), vo);
        }
        return vo;
    }

    private List<SettlementReceiptGroupDto> buildMaterialReceiptGroups(List<MaterialPurchaseReceipt> receipts) {
        if (CollUtil.isEmpty(receipts)) {
            return Collections.emptyList();
        }
        return receipts.stream().map(receipt -> {
            var group = new SettlementReceiptGroupDto();
            group.setReceipt(BeanUtil.copyProperties(receipt, MaterialPurchaseReceiptVo.class));
            if (CollUtil.isNotEmpty(receipt.getItems())) {
                var itemDtos = receipt.getItems().stream()
                    .map(this::toMaterialReceiptItemDto)
                    .toList();
                group.setItems(itemDtos);
                group.setTotalSettledAmount(itemDtos.stream()
                    .map(MaterialPurchaseReceiptItemDto::getSettledAmount)
                    .filter(java.util.Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            } else {
                group.setItems(Collections.emptyList());
                group.setTotalSettledAmount(BigDecimal.ZERO);
            }
            return group;
        }).toList();
    }

    private MaterialPurchaseSettlementFeeDto toMaterialSettlementFeeDto(MaterialPurchaseSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, MaterialPurchaseSettlementFeeDto.class);
        if (fee.getSettlement() != null) {
            dto.setSettlementId(fee.getSettlement().getId());
        }
        if (fee.getReceipt() != null) {
            dto.setReceiptId(fee.getReceipt().getId());
        }
        if (fee.getItem() != null) {
            dto.setItemId(fee.getItem().getId());
        }
        return dto;
    }

    private MaterialPurchaseReceiptItemDto toMaterialReceiptItemDto(MaterialPurchaseReceiptItem item) {
        if (item == null) return null;
        var dto = BeanUtil.copyProperties(item, MaterialPurchaseReceiptItemDto.class);
        if (item.getContractEntry() != null) {
            dto.setContractEntryId(item.getContractEntry().getId());
        }
        if (item.getMaterial() != null) {
            dto.setMaterialId(item.getMaterial().getId());
            dto.setMaterial(BeanUtil.copyProperties(item.getMaterial(), MaterialVo.class));
        }
        if (item.getSupplier() != null) {
            dto.setSupplierId(item.getSupplier().getId());
            dto.setSupplier(BeanUtil.copyProperties(item.getSupplier(), SupplierVo.class));
        }
        if (item.getReceipt() != null) {
            dto.setReceiptId(item.getReceipt().getId());
            dto.setReceiptNo(item.getReceipt().getNo() != null ? item.getReceipt().getNo().toString() : null);
            dto.setReceiptBatchDate(item.getReceipt().getBatchDate());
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

        var fees = productionSettlementFeeRepository.findBySettlementId(entity.getId());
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
            ProductionSettlement.Fields.contract,
            ProductionSettlement.Fields.productionFactory,
            ProductionSettlement.Fields.customer,
            ProductionSettlement.Fields.company,
            ProductionSettlement.Fields.paymentFactory,
            ProductionSettlement.Fields.settlementFees);

        dto.setContractId(entity.getContract() != null ? entity.getContract().getId() : null);
        dto.setContract(entity.getContract() != null
            ? BeanUtil.copyProperties(entity.getContract(), ProductionContractVo.class)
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
        if (entity.getContract() == null) {
            return Collections.emptyList();
        }
        return productionContractFeeRepository.findByScheduleContractId(entity.getContract().getId());
    }

    private ProductionContractFeeDto toProductionContractFeeDto(ProductionContractFee entity) {
        var dto = new ProductionContractFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setScheduleId(entity.getSchedule() != null ? entity.getSchedule().getId() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setRemark(entity.getRemark());
        dto.setIsSettled(entity.getIsSettled());
        return dto;
    }

    private ProductionSettlementFeeDto toProductionSettlementFeeDto(ProductionSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, ProductionSettlementFeeDto.class);
        if (fee.getSettlement() != null) {
            dto.setSettlementId(fee.getSettlement().getId());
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
        dto.setDeliveryRequest(Optional.ofNullable(shipment.getDeliveryRequestId()).flatMap(deliveryRequestRepository::findById).map(d -> BeanUtil.copyProperties(d, DeliveryRequestVo.class)).orElse(null));
        dto.setDeliveryBooking(Optional.ofNullable(shipment.getDeliveryBookingId()).flatMap(deliveryBookingRepository::findById).map(d -> BeanUtil.copyProperties(d, DeliveryBookingVo.class)).orElse(null));

        var schedule = shipment.getProductionSchedule();
        if (schedule != null) {
            dto.setProductionScheduleId(schedule.getId());
            var scheduleVo = BeanUtil.copyProperties(schedule, ProductionScheduleVo.class);
            var producedQty = productionReportRepository.findByScheduleId(schedule.getId()).stream()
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

        var cost = shipment.getShipmentCost();
        if (cost != null) {
            dto.setIsCost(shipment.getIsCost());
            dto.setCostId(cost.getId());
            dto.setCostNo(cost.getNo() != null ? cost.getNo().toString() : null);
            dto.setCostStatus(cost.getStatus() != null ? cost.getStatus().name() : null);
        } else {
            dto.setIsCost(false);
            dto.setCostId(null);
            dto.setCostNo(null);
            dto.setCostStatus(null);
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

    private DeliveryBookingSettlementDto toDeliveryBookingSettlementDto(DeliveryBookingSettlement entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, DeliveryBookingSettlementDto.class,
            DeliveryBookingSettlement.Fields.deliveryBooking,
            DeliveryBookingSettlement.Fields.settlementFees);

        if (entity.getDeliveryBooking() != null) {
            dto.setDeliveryBookingId(entity.getDeliveryBooking().getId());
            dto.setDeliveryBooking(BeanUtil.copyProperties(entity.getDeliveryBooking(), DeliveryBookingVo.class));
        }

        var fees = deliveryBookingSettlementFeeRepository.findBySettlementId(entity.getId());
        if (CollUtil.isNotEmpty(fees)) {
            dto.setSettlementFees(fees.stream().map(this::toDeliveryBookingSettlementFeeDto).toList());
        } else {
            dto.setSettlementFees(Collections.emptyList());
        }

        return dto;
    }

    private DeliveryBookingSettlementFeeDto toDeliveryBookingSettlementFeeDto(DeliveryBookingSettlementFee fee) {
        if (fee == null) return null;
        var dto = BeanUtil.copyProperties(fee, DeliveryBookingSettlementFeeDto.class);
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
