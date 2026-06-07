package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.motiveschina.erp.application.actions.TransportOrderAction;
import com.motiveschina.erp.application.model.dto.TransportOrderDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.TransportOrderVo;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrder;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 运输委托单转换器
 * 定位：数据转换层
 */
@Component
@RequiredArgsConstructor
public class TransportOrderConverter {

    private final ActionManager actionManager;
    private final TransportFeeConverter transportFeeConverter;

    public TransportOrderDto toQueryResult(TransportOrder entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, TransportOrderDto.class,
            TransportOrder.Fields.company,
            TransportOrder.Fields.customer,
            TransportOrder.Fields.approvedBy,
            TransportOrder.Fields.fees);

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompanyVo(Optional.ofNullable(entity.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomerVo(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setApprovedById(Optional.ofNullable(entity.getApprovedBy())
            .map(u -> u.getId()).orElse(null));
        dto.setApprovedByName(Optional.ofNullable(entity.getApprovedBy())
            .map(u -> u.getName()).orElse(null));

        dto.setAction(actionManager.getPermission(entity, TransportOrderAction.class));

        return dto;
    }

    public TransportOrderDto toDto(TransportOrder entity) {
        if (entity == null) return null;
        var dto = toQueryResult(entity);

        dto.setFees(CollectionUtil.emptyIfNull(entity.getFees())
            .stream()
            .map(transportFeeConverter::toDto)
            .toList());

        return dto;
    }

    public TransportOrderVo toVo(TransportOrder entity) {
        if (entity == null) return null;
        var vo = new TransportOrderVo();
        vo.setId(entity.getId());
        vo.setNo(Optional.ofNullable(entity.getNo())
            .map(n -> n.toString()).orElse(null));
        vo.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        vo.setCompanyName(Optional.ofNullable(entity.getCompany())
            .map(c -> c.getName()).orElse(null));
        vo.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        vo.setCustomerShortName(Optional.ofNullable(entity.getCustomer())
            .map(c -> c.getShortName()).orElse(null));
        vo.setCustomerName(Optional.ofNullable(entity.getCustomer())
            .map(c -> c.getName()).orElse(null));
        vo.setTransportMode(entity.getTransportMode());
        vo.setPickupAddress(entity.getPickupAddress());
        vo.setDeliveryAddress(entity.getDeliveryAddress());
        vo.setRequiredCompletionDate(entity.getRequiredCompletionDate());
        vo.setStatus(entity.getStatus());
        return vo;
    }

    public List<TransportOrderDto> toDtoList(List<TransportOrder> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(this::toDto).toList();
    }

    public List<TransportOrderVo> toVoList(List<TransportOrder> entities) {
        if (entities == null || entities.isEmpty()) return List.of();
        return entities.stream().map(this::toVo).toList();
    }
}
