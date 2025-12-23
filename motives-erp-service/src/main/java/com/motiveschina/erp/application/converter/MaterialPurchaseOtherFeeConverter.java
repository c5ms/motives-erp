package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOtherFeeDto;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFee;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseOtherFeeConverter {

    private final MaterialPurchaseOtherFeeRepository materialPurchaseOtherFeeRepository;

    public Optional<MaterialPurchaseOtherFeeDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseOtherFeeRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseOtherFeeDto toDto(MaterialPurchaseOtherFee fee) {
        if (fee == null) {
            return null;
        }

        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var salesOrderVo = Optional.ofNullable(fee.getSalesOrderId())
            .flatMap(salesOrderConverter::toVo)
            .orElse(null);

        String salesOrderNo = salesOrderVo != null && salesOrderVo.getNo() != null ? salesOrderVo.getNo().toString() : null;

        return MaterialPurchaseOtherFeeDto.builder()
            .id(fee.getId())
            .version(fee.getVersion())
            .salesOrderId(fee.getSalesOrderId())
            .materialPurchaseOrderId(fee.getMaterialPurchaseOrder() != null ? fee.getMaterialPurchaseOrder().getId() : null)
            .materialPurchaseContractId(fee.getMaterialPurchaseContract() != null ? fee.getMaterialPurchaseContract().getId() : null)
            .feeType(fee.getFeeType())
            .otherFee(fee.getOtherFee())
            .otherFeeDesc(fee.getOtherFeeDesc())
            .status(fee.getStatus() != null ? fee.getStatus().name() : null)
            .salesOrderNo(salesOrderNo)
            .build();
    }
}

