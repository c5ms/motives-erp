package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.PaymentRequestAction;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestAdvanceOffsetDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestLogisticsDeptDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestDept;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestDeptRepository;
import com.motiveschina.erp.domain.financial.LogisticsBillRequestRepository;
import com.motiveschina.erp.domain.payment.PaymentRequest;
import com.motiveschina.erp.domain.payment.PaymentRequestAdvanceOffset;
import com.motiveschina.erp.domain.payment.PaymentRequestAdvanceOffsetRepository;
import com.motiveschina.erp.domain.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.payment.PaymentRequestSettlementOffset;
import com.motiveschina.erp.domain.payment.PaymentRequestSettlementOffsetKind;
import com.motiveschina.erp.domain.payment.PaymentRequestSettlementOffsetRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlementRepository;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    private final MaterialPurchaseSettlementConverter materialSettlementConverter;
    private final ProductionSettlementConverter productionSettlementConverter;
    private final DeliveryBookingSettlementConverter deliveryBookingSettlementConverter;
    private final LogisticsBillRequestConverter logisticsBillRequestConverter;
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
                .map(materialSettlementConverter::toDto)
                .toList());
        } else {
            dto.setMaterialSettlements(Collections.emptyList());
        }

        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(entity.getId());
        if (!productionSettlements.isEmpty()) {
            dto.setProductionSettlements(productionSettlements.stream()
                .map(productionSettlementConverter::toDto)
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
                .map(deliveryBookingSettlementConverter::toDto)
                .toList());
        } else {
            dto.setDeliveryBookingSettlements(Collections.emptyList());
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

    /** 与 payment_request_settlement_offset.offset_amount 一致：保留 2 位小数 */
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
}