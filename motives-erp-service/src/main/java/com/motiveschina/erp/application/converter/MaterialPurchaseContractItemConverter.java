package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractItemVo;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractItem;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractItemFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractItemConverter {

    public MaterialPurchaseContractItemDto toDto(MaterialPurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var materialScheduleConverter = SpringUtil.getBean(MaterialPurchaseConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPrepOrderConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return MaterialPurchaseContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseContractId(item.getMaterialPurchaseContract() != null ? item.getMaterialPurchaseContract().getId() : null)
            .scheduleId(item.getPurchaseId())
            .materialSchedule(materialScheduleConverter.toVo(item.getPurchaseId()).orElse(null))
            .material(item.getMaterial() != null ? materialConverter.toVo(item.getMaterial()) : null)
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .preparationId(item.getPreparationId())
            .preparation(materialPreparationConverter.toVo(item.getPreparationId()).orElse(null))
            .customerId(item.getCustomer() != null ? item.getCustomer().getId() : null)
            .customer(customerConverter.toVo(item.getCustomer() != null ? item.getCustomer().getId() : null).orElse(null))
            .totalAmountWithTax(item.getAmount() != null ? item.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(item.getAmount() != null ? item.getAmount().getTotalAmount() : null)
            .taxAmount(item.getAmount() != null ? item.getAmount().getTaxAmount() : null)
            .extraAmount(item.getExtraAmount())
            .fees(item.getFees() != null ? item.getFees().stream().map(this::toDto).collect(Collectors.toList()) : null)
            .build();
    }

    public MaterialPurchaseContractItemVo toVo(MaterialPurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return MaterialPurchaseContractItemVo.builder()
            .id(item.getId())
            .purchaseContractId(item.getMaterialPurchaseContract() != null ? item.getMaterialPurchaseContract().getId() : null)
            .purchaseId(item.getPurchaseId())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .build();
    }

    public PurchaseContractItemFeeDto toDto(MaterialPurchaseContractItemFee fee) {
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
            .purchaseContractId(fee.getMaterialPurchaseContractItem() != null && fee.getMaterialPurchaseContractItem().getMaterialPurchaseContract() != null ? fee.getMaterialPurchaseContractItem().getMaterialPurchaseContract().getId() : null)
            .purchaseContractItemId(fee.getMaterialPurchaseContractItem() != null ? fee.getMaterialPurchaseContractItem().getId() : null)
            .feeType(fee.getFeeType())
            .amount(fee.getAmount())
            .remark(fee.getRemark())
            .bulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .bulkOrder(bulkOrderVo)
            .build();
    }
}

