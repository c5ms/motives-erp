package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ShipmentBookingVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderGood;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentOrderConverter {

    private final ActionManager actionManager;

    public ShipmentOrderDto toQueryResult(ShipmentOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ShipmentOrderDto.class,
            ShipmentOrder.Fields.customer,
            ShipmentOrder.Fields.receiveFactory,
            ShipmentOrder.Fields.booking);

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomerVo(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setReceiveFactoryId(Optional.ofNullable(entity.getReceiveFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setReceiveFactoryVo(Optional.ofNullable(entity.getReceiveFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setBookingId(Optional.ofNullable(entity.getBooking())
            .map(DomainRoot::getId).orElse(null));
        dto.setBookingVo(Optional.ofNullable(entity.getBooking())
            .map(b -> BeanUtil.copyProperties(b, ShipmentBookingVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(entity, ShipmentOrderAction.class));

        return dto;
    }

    public ShipmentOrderDto toDto(ShipmentOrder order) {
        if (order == null) return null;
        var dto = new ShipmentOrderDto();
        dto.setId(order.getId());
        dto.setVersion(order.getVersion());
        dto.setCreateAt(order.getCreateAt());
        dto.setUpdateAt(order.getUpdateAt());
        dto.setNo(order.getNo());
        dto.setInvoiceNo(order.getInvoiceNo());
        dto.setLoadingNo(order.getLoadingNo());
        dto.setGoodType(order.getGoodType());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setIncoterms(order.getIncoterms());
        dto.setRemark(order.getRemark());
        dto.setStatus(order.getStatus());

        dto.setCustomerId(Optional.ofNullable(order.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomerVo(Optional.ofNullable(order.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setReceiveFactoryId(Optional.ofNullable(order.getReceiveFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setReceiveFactoryVo(Optional.ofNullable(order.getReceiveFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setBookingId(Optional.ofNullable(order.getBooking())
            .map(DomainRoot::getId).orElse(null));
        dto.setBookingVo(Optional.ofNullable(order.getBooking())
            .map(b -> BeanUtil.copyProperties(b, ShipmentBookingVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(order, ShipmentOrderAction.class));
        return dto;
    }

    public ShipmentOrderGoodDto toGoodDto(ShipmentOrderGood good) {
        if (good == null) return null;
        var dto = new ShipmentOrderGoodDto();
        dto.setId(good.getId());
        dto.setVersion(good.getVersion());
        dto.setShipmentOrderId(good.getShipmentOrder() != null ? good.getShipmentOrder().getId() : null);
        dto.setGoodType(good.getGoodType());
        dto.setPackingUnit(good.getPackingUnit());
        dto.setEstimatedQty(good.getEstimatedQty());
        dto.setEstimatedWeight(good.getEstimatedWeight());
        dto.setEstimatedVolume(good.getEstimatedVolume());
        dto.setActualQty(good.getActualQty());
        dto.setActualWeight(good.getActualWeight());
        dto.setActualVolume(good.getActualVolume());
        dto.setIsStocked(good.getIsStocked());
        dto.setResponsiblePerson(good.getResponsiblePerson());
        dto.setSupplierId(good.getSupplierId());
        dto.setSupplierVo(Optional.ofNullable(good.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        dto.setEstimatedArrivalDate(good.getEstimatedArrivalDate());
        dto.setIsWarehouseFeeOnSite(good.getIsWarehouseFeeOnSite());
        dto.setLatestDeliveryDate(good.getLatestDeliveryDate());
        return dto;
    }
}
