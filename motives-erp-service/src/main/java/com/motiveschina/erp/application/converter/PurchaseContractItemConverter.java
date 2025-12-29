package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleItem;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchase.PurchaseContractItem;
import com.motiveschina.erp.domain.purchase.PurchaseContractItemFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseContractItemConverter {

    public PurchaseContractItemDto toDto(PurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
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
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .supplierMaterialId(supplierMaterial != null ? supplierMaterial.getId() : null)
            .supplierMaterial(supplierMaterialConverter.toVo(supplierMaterial))
            .quantity(item.getQuantity())
            .price(item.getPrice())
            .totalAmountWithTax(item.getAmount() != null ? item.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(item.getAmount() != null ? item.getAmount().getTotalAmount() : null)
            .taxAmount(item.getAmount() != null ? item.getAmount().getTaxAmount() : null)
            .extraFeeAmount(item.getExtraFeeAmount())
            .fees(item.getFees() != null ? item.getFees().stream().map(this::toDto).collect(Collectors.toList()) : null)
            .build();
    }

    public com.motiveschina.erp.application.model.vo.PurchaseContractItemVo toVo(PurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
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

        return com.motiveschina.erp.application.model.vo.PurchaseContractItemVo.builder()
            .id(item.getId())
            .purchaseContractId(item.getPurchaseContract() != null ? item.getPurchaseContract().getId() : null)
            .scheduleId(item.getScheduleId())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .supplierMaterialId(supplierMaterial != null ? supplierMaterial.getId() : null)
            .supplierMaterial(supplierMaterialConverter.toVo(supplierMaterial))
            .quantity(item.getQuantity())
            .price(item.getPrice())
            .build();
    }

    public PurchaseContractItemFeeDto toDto(PurchaseContractItemFee fee) {
        if (fee == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId())
            .flatMap(bulkOrderConverter::toVo)
            .orElse(null);

        return PurchaseContractItemFeeDto.builder()
            .id(fee.getId())
            .version(fee.getVersion())
            .bulkOrderId(fee.getBulkOrderId())
            .purchaseContractId(fee.getPurchaseContractItem() != null && fee.getPurchaseContractItem().getPurchaseContract() != null ? fee.getPurchaseContractItem().getPurchaseContract().getId() : null)
            .purchaseContractItemId(fee.getPurchaseContractItem() != null ? fee.getPurchaseContractItem().getId() : null)
            .feeType(fee.getFeeType())
            .amount(fee.getAmount())
            .otherFeeDesc(fee.getOtherFeeDesc())
            .bulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .bulkOrder(bulkOrderVo)
            .build();
    }
}

