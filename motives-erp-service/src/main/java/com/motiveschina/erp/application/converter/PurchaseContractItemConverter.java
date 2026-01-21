package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContractItem;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContractItemFee;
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
        var materialScheduleConverter = SpringUtil.getBean(MaterialScheduleConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var materialPreparationConverter = SpringUtil.getBean(MaterialPreparationConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        return PurchaseContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .purchaseContractId(item.getPurchaseContract() != null ? item.getPurchaseContract().getId() : null)
            .scheduleId(item.getScheduleId())
            .materialSchedule(materialScheduleConverter.toVo(item.getScheduleId()).orElse(null))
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

    public com.motiveschina.erp.application.model.vo.PurchaseContractItemVo toVo(PurchaseContractItem item) {
        if (item == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return com.motiveschina.erp.application.model.vo.PurchaseContractItemVo.builder()
            .id(item.getId())
            .purchaseContractId(item.getPurchaseContract() != null ? item.getPurchaseContract().getId() : null)
            .scheduleId(item.getScheduleId())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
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
            .remark(fee.getRemark())
            .bulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .bulkOrder(bulkOrderVo)
            .build();
    }
}

