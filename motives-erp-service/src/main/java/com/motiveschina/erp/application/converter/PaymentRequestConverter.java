package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.PaymentRequestAction;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.payment.PaymentRequest;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlementRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlementRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class PaymentRequestConverter {

    private final MaterialPurchaseSettlementRepository materialSettlementRepository;
    private final ProductionSettlementRepository productionSettlementRepository;
    private final MaterialPurchaseSettlementConverter materialSettlementConverter;
    private final ProductionSettlementConverter productionSettlementConverter;
    private final ActionManager actionManager;

    public PaymentRequestDto toQueryResult(PaymentRequest entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, PaymentRequestDto.class,
            PaymentRequest.Fields.company,
            PaymentRequest.Fields.supplier,
            PaymentRequest.Fields.factory);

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

        dto.setAction(actionManager.getPermission(entity, PaymentRequestAction.class));

        return dto;
    }
}