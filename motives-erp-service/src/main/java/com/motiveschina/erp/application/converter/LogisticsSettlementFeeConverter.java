package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementFeeDto;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFee;
import com.motiveschina.erp.framework.core.DomainRoot;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LogisticsSettlementFeeConverter {

    public LogisticsSettlementFeeDto toDto(LogisticsSettlementFee fee) {
        if (fee == null) return null;

        var dto = BeanUtil.copyProperties(fee, LogisticsSettlementFeeDto.class,
            LogisticsSettlementFee.Fields.logisticsFee);

        dto.setLogisticsFeeId(Optional.ofNullable(fee.getLogisticsFee())
            .map(DomainRoot::getId).orElse(null));

        var bookingFee = fee.getLogisticsFee();
        dto.setCurrency(bookingFee != null ? bookingFee.getCurrency()
            : Optional.ofNullable(fee.getSettlement()).map(LogisticsSettlement::getCurrency).orElse(null));
        dto.setBookingFeeSettled(bookingFee != null
            ? Boolean.TRUE.equals(bookingFee.getIsSettled())
            : false);
        dto.setSettlementPaid(Boolean.TRUE.equals(Optional.ofNullable(fee.getSettlement())
            .map(LogisticsSettlement::getIsPaid).orElse(false)));

        return dto;
    }
}
