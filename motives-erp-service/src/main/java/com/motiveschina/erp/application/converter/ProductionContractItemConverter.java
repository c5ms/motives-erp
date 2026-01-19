package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionContractItemFeeDto;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionContractItemConverter {

    public ProductionContractItemFeeDto toDto(ProductionContractItemFee fee) {
        if (fee == null) {
            return null;
        }

        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId())
            .flatMap(bulkOrderConverter::toVo)
            .orElse(null);

        return ProductionContractItemFeeDto.builder()
            .id(fee.getId())
            .version(fee.getVersion())
            .bulkOrderId(fee.getBulkOrderId())
            .productionContractId(fee.getProductionContractItem() != null && fee.getProductionContractItem().getContract() != null ? fee.getProductionContractItem().getContract().getId() : null)
            .productionContractItemId(fee.getProductionContractItem() != null ? fee.getProductionContractItem().getId() : null)
            .feeType(fee.getFeeType())
            .amount(fee.getAmount())
            .remark(fee.getRemark())
            .bulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .bulkOrder(bulkOrderVo)
            .build();
    }
}
