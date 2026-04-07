package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.actions.ProductionScheduleAction;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.model.vo.SasNptsEmlHeadVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionScheduleConverter {

    private final ActionManager actionManager;
    private final ProductionContractConverter productionContractConverter;

    public ProductionScheduleDto toDto(ProductionSchedule schedule) {
        if (schedule == null) return null;
        var dto = BeanUtil.copyProperties(schedule, ProductionScheduleDto.class,
            ProductionSchedule.Fields.bulkOrder,
            ProductionSchedule.Fields.factory,
            ProductionSchedule.Fields.customer,
            ProductionSchedule.Fields.style,
            ProductionSchedule.Fields.contract,
            ProductionSchedule.Fields.fees,
            ProductionSchedule.Fields.items,
            ProductionSchedule.Fields.emlHead);
        dto.setAction(actionManager.getPermission(schedule, ProductionScheduleAction.class));

        dto.setBulkOrderId(schedule.getBulkOrder() != null ? schedule.getBulkOrder().getId() : null);
        dto.setFactoryId(schedule.getFactory() != null ? schedule.getFactory().getId() : null);
        dto.setCustomerId(schedule.getCustomer() != null ? schedule.getCustomer().getId() : null);
        dto.setStyleId(schedule.getStyle() != null ? schedule.getStyle().getId() : null);

        dto.setFactory(Optional.ofNullable(schedule.getFactory()).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setCustomer(Optional.ofNullable(schedule.getCustomer()).map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(schedule.getBulkOrder()).map(b -> BeanUtil.copyProperties(b, BulkOrderVo.class)).orElse(null));
        dto.setStyle(Optional.ofNullable(schedule.getStyle()).map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setContract(toContractVo(schedule.getContract()));
        if (schedule.getFees() != null) {
            dto.setFees(schedule.getFees().stream().map(productionContractConverter::toDto).toList());
        }

        if (schedule.getEmlHead() != null) {
            dto.setEmlHeadId(schedule.getEmlHead().getId());
            var emlVo = new SasNptsEmlHeadVo();
            emlVo.setId(schedule.getEmlHead().getId());
            emlVo.setEmlNo(schedule.getEmlHead().getEmlNo());
            emlVo.setEmlType(schedule.getEmlHead().getEmlType());
            emlVo.setBizopEtpsNm(schedule.getEmlHead().getBizopEtpsNm());
            dto.setEmlHead(emlVo);
        }

        if (schedule.getItems() != null) {
            dto.setItems(schedule.getItems().stream().map(this::toItemDto).toList());
        }

        return dto;
    }

    private ProductionContractVo toContractVo(ProductionContract contract) {
        if (contract == null) return null;
        var vo = BeanUtil.copyProperties(contract, ProductionContractVo.class);
        vo.setCurrency(contract.getPaymentCurrency());
        if (contract.getAmount() != null) {
            vo.setTotalAmountWithTax(contract.getAmount().getTotalAmountWithTax());
        }
        return vo;
    }

    private ProductionScheduleItemDto toItemDto(ProductionScheduleItem item) {
        var dto = new ProductionScheduleItemDto();
        dto.setId(item.getId());
        dto.setBulkOrderItemId(item.getBulkOrderItem() != null ? item.getBulkOrderItem().getId() : null);
        dto.setScheduleQty(item.getScheduleQty());
        dto.setDeliveredQty(item.getDeliveredQty());
        if (item.getBulkOrderItem() != null) {
            dto.setColor(item.getBulkOrderItem().getColor());
            dto.setSize(item.getBulkOrderItem().getSize());
            dto.setOrderQuantity(item.getBulkOrderItem().getTotalQuantity());
        }
        return dto;
    }

}
