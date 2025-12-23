package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseOtherFeeDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseOtherFee;
import com.motiveschina.erp.domain.purchasev2.PurchaseOtherFeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseOtherFeeConverter {

    private final PurchaseOtherFeeRepository purchaseOtherFeeRepository;

    public Optional<PurchaseOtherFeeDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return purchaseOtherFeeRepository.findById(id).map(this::toDto);
    }

    public PurchaseOtherFeeDto toDto(PurchaseOtherFee fee) {
        if (fee == null) {
            return null;
        }

        var salesOrderConverter = SpringUtil.getBean(SalesOrderConverter.class);
        var salesOrderVo = Optional.ofNullable(fee.getSalesOrderId())
            .flatMap(salesOrderConverter::toVo)
            .orElse(null);

        String salesOrderNo = salesOrderVo != null && salesOrderVo.getNo() != null ? salesOrderVo.getNo().toString() : null;

        return PurchaseOtherFeeDto.builder()
            .id(fee.getId())
            .version(fee.getVersion())
            .salesOrderId(fee.getSalesOrderId())
            .purchaseContractId(fee.getPurchaseContract() != null ? fee.getPurchaseContract().getId() : null)
            .feeType(fee.getFeeType())
            .otherFee(fee.getOtherFee())
            .otherFeeDesc(fee.getOtherFeeDesc())
            .status(fee.getStatus() != null ? fee.getStatus().name() : null)
            .salesOrderNo(salesOrderNo)
            .build();
    }
}

