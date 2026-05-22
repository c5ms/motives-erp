package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.actions.ShipmentOrderAction;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderGood;
import com.motiveschina.erp.domain.shipment.order.ShipmentOrderGoodRepository;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ShipmentOrderConverter {

    private final ActionManager actionManager;
    private final ModelMapper modelMapper;
    private final ShipmentOrderGoodRepository shipmentOrderGoodRepository;

    public ShipmentOrderDto toDto(ShipmentOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ShipmentOrderDto.class);
        dto.setAction(actionManager.getPermission(entity, ShipmentOrderAction.class));
        this.enrichId(entity, dto);
        this.enrichGoods(entity, dto);
        return dto;
    }

    public ShipmentOrderDto toQueryResult(ShipmentOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ShipmentOrderDto.class, "goods");
        dto.setAction(actionManager.getPermission(entity, ShipmentOrderAction.class));
        this.enrichId(entity, dto);
        return dto;
    }

    public ShipmentOrderGoodDto toGoodDto(ShipmentOrderGood good) {
        if (good == null) return null;
        var dto = BeanUtil.copyProperties(good, ShipmentOrderGoodDto.class);
        dto.setShipmentOrderId(good.getShipmentOrder() != null ? good.getShipmentOrder().getId() : null);
        return dto;
    }

    private void enrichId(ShipmentOrder entity, ShipmentOrderDto dto) {
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setCustomerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null);
        dto.setCustomerVo(Optional.ofNullable(entity.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
        dto.setReceiveFactoryId(entity.getReceiveFactory() != null ? entity.getReceiveFactory().getId() : null);
        dto.setReceiveFactoryVo(Optional.ofNullable(entity.getReceiveFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    }

    private void enrichGoods(ShipmentOrder entity, ShipmentOrderDto dto) {
        var goods = shipmentOrderGoodRepository.findByShipmentOrderId(entity.getId());
        dto.setGoods(CollectionUtil.emptyIfNull(goods).stream().map(this::toGoodDto).toList());
    }
}
