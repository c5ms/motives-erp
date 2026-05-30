package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.LogisticsSettlementAction;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementFeeDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.ShipmentOrderVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlement;
import com.motiveschina.erp.domain.financial.settlement.LogisticsSettlementFee;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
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
            LogisticsSettlement.Fields.shipmentOrder,
            LogisticsSettlement.Fields.payer,
            LogisticsSettlement.Fields.payee,
            LogisticsSettlement.Fields.settlementFees);

        dto.setShipmentOrderId(Optional.ofNullable(settlement.getShipmentOrder())
            .map(DomainRoot::getId).orElse(null));
        dto.setShipmentOrder(Optional.ofNullable(settlement.getShipmentOrder())
            .map(this::toShipmentOrderVo)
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
            LogisticsSettlementFee.Fields.shipmentFee);

        dto.setShipmentFeeId(Optional.ofNullable(fee.getShipmentFee())
            .map(DomainRoot::getId).orElse(null));

        var shipmentFee = fee.getShipmentFee();
        dto.setCurrency(shipmentFee != null ? shipmentFee.getCurrency()
            : Optional.ofNullable(fee.getSettlement()).map(LogisticsSettlement::getCurrency).orElse(null));
        dto.setShipmentFeeSettled(shipmentFee != null
            ? Boolean.TRUE.equals(shipmentFee.getIsSettled())
            : false);
        dto.setSettlementPaid(Boolean.TRUE.equals(Optional.ofNullable(fee.getSettlement())
            .map(LogisticsSettlement::getIsPaid).orElse(false)));

        return dto;
    }

    private ShipmentOrderVo toShipmentOrderVo(ShipmentOrder b) {
        var vo = BeanUtil.copyProperties(b, ShipmentOrderVo.class,
            ShipmentOrder.Fields.buyerCustomer,
            ShipmentOrder.Fields.buyerCompany,
            ShipmentOrder.Fields.buyerFactory,
            ShipmentOrder.Fields.consigneeCustomer,
            ShipmentOrder.Fields.consigneeFactory);

        vo.setBuyerCustomerId(Optional.ofNullable(b.getBuyerCustomer())
            .map(DomainRoot::getId).orElse(null));
        vo.setBuyerCustomerShortName(Optional.ofNullable(b.getBuyerCustomer())
            .map(Customer::getShortName).orElse(null));

        vo.setConsigneeFactoryId(Optional.ofNullable(b.getConsigneeFactory())
            .map(DomainRoot::getId).orElse(null));
        vo.setConsigneeFactoryName(Optional.ofNullable(b.getConsigneeFactory())
            .map(Factory::getName).orElse(null));

        return vo;
    }
}
