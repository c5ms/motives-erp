package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.DeliveryBookingSettlementAction;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.DeliveryBookingVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.settlement.DeliveryBookingSettlement;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeliveryBookingSettlementConverter {

    private final DeliveryBookingSettlementFeeConverter feeConverter;
    private final ActionManager actionManager;

    public DeliveryBookingSettlementDto toDto(DeliveryBookingSettlement settlement) {
        if (settlement == null) return null;
        
        var dto = BeanUtil.copyProperties(settlement, DeliveryBookingSettlementDto.class,
            DeliveryBookingSettlement.Fields.deliveryBooking,
            DeliveryBookingSettlement.Fields.payer,
            DeliveryBookingSettlement.Fields.payee,
            DeliveryBookingSettlement.Fields.settlementFees);

        dto.setDeliveryBookingId(Optional.ofNullable(settlement.getDeliveryBooking())
            .map(DomainRoot::getId).orElse(null));
        dto.setDeliveryBooking(Optional.ofNullable(settlement.getDeliveryBooking())
            .map(this::toDeliveryBookingVo)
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
            ? settlement.getSettlementFees().stream().map(feeConverter::toDto).toList()
            : Collections.emptyList());

        dto.setAction(actionManager.getPermission(settlement, DeliveryBookingSettlementAction.class));

        return dto;
    }

    private DeliveryBookingVo toDeliveryBookingVo(DeliveryBooking b) {
        var vo = BeanUtil.copyProperties(b, DeliveryBookingVo.class,
            DeliveryBooking.Fields.buyer,
            DeliveryBooking.Fields.sellers);

        vo.setBuyerId(Optional.ofNullable(b.getBuyer())
            .map(DomainRoot::getId).orElse(null));
        vo.setBuyer(Optional.ofNullable(b.getBuyer())
            .map(buyer -> BeanUtil.copyProperties(buyer, CompanyVo.class))
            .orElse(null));

        vo.setSellerId(Optional.ofNullable(b.getSellers())
            .map(DomainRoot::getId).orElse(null));
        vo.setSeller(Optional.ofNullable(b.getSellers())
            .map(seller -> BeanUtil.copyProperties(seller, CompanyVo.class))
            .orElse(null));

        return vo;
    }
}