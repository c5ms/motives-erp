package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseOrderConverter {

    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;

    public Optional<MaterialPurchaseOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseOrderRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseOrderDto toDto(MaterialPurchaseOrder order) {
        if (order == null) {
            return null;
        }

        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);

        return MaterialPurchaseOrderDto.builder()
            .id(order.getId())
            .version(order.getVersion())
            .no(order.getNo())
            .supplierId(order.getSupplier() != null ? order.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(order.getSupplier() != null ? order.getSupplier().getId() : null).orElse(null))
            .deliveryDate(order.getDeliveryDate())
            .styleNo(order.getStyleNo())
            .customerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
            .customer(customerConverter.toVo(order.getCustomer() != null ? order.getCustomer().getId() : null).orElse(null))
            .companyProfileId(order.getCompanyProfile() != null ? order.getCompanyProfile().getId() : null)
            .companyProfile(companyProfileConverter.toVo(order.getCompanyProfile() != null ? order.getCompanyProfile().getId() : null).orElse(null))
            .taxRate(order.getTaxRate())
            .customContractNo(order.getCustomContractNo())
            .currency(order.getCurrency())
            .paymentMethod(order.getPaymentMethod())
            .purchaseType(order.getPurchaseType())
            .materialCategory(order.getMaterialCategory())
            .quantity(order.getQuantity())
            .purpose(order.getPurpose())
            .remark(order.getRemark())
            .signingPlace(order.getSigningPlace())
            .clauseId(order.getClause() != null ? order.getClause().getId() : null)
            .clauseContent(order.getClauseContent())
            .status(order.getStatus())
            .contractStatus(order.getContractStatus())
            .totalAmountWithTax(order.getMaterialPurchaseOrderFee() != null ? order.getMaterialPurchaseOrderFee().getTotalAmountWithTax() : null)
            .totalAmount(order.getMaterialPurchaseOrderFee() != null ? order.getMaterialPurchaseOrderFee().getTotalAmount() : null)
            .taxAmount(order.getMaterialPurchaseOrderFee() != null ? order.getMaterialPurchaseOrderFee().getTaxAmount() : null)
            .createAt(order.getCreateAt())
            .updateAt(order.getUpdateAt())
            .build();
    }

    public Optional<MaterialPurchaseOrderVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseOrderRepository.findById(id).map(this::toVo);
    }

    public MaterialPurchaseOrderVo toVo(MaterialPurchaseOrder order) {
        if (order == null) {
            return null;
        }
        return MaterialPurchaseOrderVo.builder()
            .id(order.getId())
            .no(order.getNo())
            .build();
    }
}

