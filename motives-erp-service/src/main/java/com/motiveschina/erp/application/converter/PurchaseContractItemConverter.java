package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleItem;
import com.motiveschina.erp.domain.plan.materialv2.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseContractItemConverter {

    public PurchaseContractItemDto toDto(PurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var supplierMaterialConverter = SpringUtil.getBean(SupplierMaterialConverter.class);
        var materialScheduleRepository = SpringUtil.getBean(MaterialScheduleRepository.class);

        var supplierMaterial = materialScheduleRepository.findById(item.getScheduleId())
            .map(schedule -> {
                if (schedule.getSupplierMaterial() != null) {
                    return schedule.getSupplierMaterial();
                }
                if (schedule.getItemLevel() && schedule.getItems() != null && !schedule.getItems().isEmpty()) {
                    return schedule.getItems().stream()
                        .filter(scheduleItem -> scheduleItem.getSupplierMaterial() != null)
                        .findFirst()
                        .map(MaterialScheduleItem::getSupplierMaterial)
                        .orElse(null);
                }
                return null;
            })
            .orElse(null);

        return PurchaseContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseContractId(item.getPurchaseContract() != null ? item.getPurchaseContract().getId() : null)
            .scheduleId(item.getScheduleId())
            .salesOrderId(item.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(item.getSalesOrderId()).orElse(null))
            .deliveryDate(item.getDeliveryDate())
            .supplierMaterialId(supplierMaterial != null ? supplierMaterial.getId() : null)
            .supplierMaterial(supplierMaterialConverter.toVo(supplierMaterial))
            .quantity(item.getQuantity())
            .price(item.getPrice())
            .totalAmountWithTax(item.getPurchaseFee() != null ? item.getPurchaseFee().getTotalAmountWithTax() : null)
            .totalAmount(item.getPurchaseFee() != null ? item.getPurchaseFee().getTotalAmount() : null)
            .taxAmount(item.getPurchaseFee() != null ? item.getPurchaseFee().getTaxAmount() : null)
            .build();
    }
}

