package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.LogisticsSettlementAction;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.LogisticsAcceptanceVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptance;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFee;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class LogisticsSettlementConverter {

    private final ActionManager actionManager;

    public LogisticsSettlementDto toDto(LogisticsSettlement settlement) {
        if (settlement == null) return null;

        var dto = BeanUtil.copyProperties(settlement, LogisticsSettlementDto.class,
            LogisticsSettlement.Fields.logisticsAcceptance,
            LogisticsSettlement.Fields.payer,
            LogisticsSettlement.Fields.payee,
            LogisticsSettlement.Fields.settlementFees);

        dto.setLogisticsAcceptanceId(Optional.ofNullable(settlement.getLogisticsAcceptance())
            .map(DomainRoot::getId).orElse(null));
        dto.setLogisticsAcceptance(Optional.ofNullable(settlement.getLogisticsAcceptance())
            .map(this::toLogisticsAcceptanceVo)
            .orElse(null));

        dto.setPayerId(Optional.ofNullable(settlement.getPayer())
            .map(DomainRoot::getId).orElse(null));
        dto.setPayer(Optional.ofNullable(settlement.getPayer())
            .map(p -> BeanUtil.copyProperties(p, CompanyVo.class))
            .orElse(null));

        dto.setPayeeId(Optional.ofNullable(settlement.getPayee())
            .map(DomainRoot::getId).orElse(null));
        dto.setPayee(Optional.ofNullable(settlement.getPayee())
            .map(p -> BeanUtil.copyProperties(p, ForwarderVo.class))
            .orElse(null));

        dto.setSettlementFees(CollUtil.isNotEmpty(settlement.getSettlementFees())
            ? settlement.getSettlementFees().stream().map(this::toFeeDto).toList()
            : Collections.emptyList());

        dto.setAction(actionManager.getPermission(settlement, LogisticsSettlementAction.class));

        return dto;
    }

    private LogisticsSettlementFeeDto toFeeDto(LogisticsSettlementFee fee) {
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

    private LogisticsAcceptanceVo toLogisticsAcceptanceVo(LogisticsAcceptance b) {
        var vo = BeanUtil.copyProperties(b, LogisticsAcceptanceVo.class,
            LogisticsAcceptance.Fields.buyer,
            LogisticsAcceptance.Fields.sellers);

        vo.setBuyerId(Optional.ofNullable(b.getBuyer())
            .map(DomainRoot::getId).orElse(null));
        vo.setBuyerName(Optional.ofNullable(b.getBuyer())
            .map(Company::getName).orElse(null));

        vo.setSellerId(Optional.ofNullable(b.getSellers())
            .map(DomainRoot::getId).orElse(null));
        vo.setSellerName(Optional.ofNullable(b.getSellers())
            .map(Company::getName).orElse(null));

        return vo;
    }
}
