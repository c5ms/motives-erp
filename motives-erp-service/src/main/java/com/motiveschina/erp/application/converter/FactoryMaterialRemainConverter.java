package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainderDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainderItemDto;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemain;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryMaterialRemainConverter {

    private final FactoryMaterialRemainRepository factoryMaterialRemainRepository;

    public Optional<FactoryMaterialRemainDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryMaterialRemainRepository.findById(id).map(this::toDto);
    }

    public FactoryMaterialRemainDto toDto(FactoryMaterialRemain remain) {
        if (remain == null) {
            return null;
        }
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var scheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        var materialConverter = SpringUtil.getBean(MaterialConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var bulkShipmentRepository = SpringUtil.getBean(BulkShipmentRepository.class);
        var remainderDtos = remain.getRemainders() == null ? Collections.<FactoryMaterialRemainderDto>emptyList()
            : remain.getRemainders().stream().map(r -> FactoryMaterialRemainderDto.builder()
                .id(r.getId())
                .version(r.getVersion())
                .productionScheduleId(r.getProductionSchedule() != null ? r.getProductionSchedule().getId() : null)
                .productionSchedule(scheduleConverter.toVo(r.getProductionSchedule() != null ? r.getProductionSchedule().getId() : null).orElse(null))
                .bulkOrderId(r.getBulkOrderId())
                .bulkOrder(bulkOrderConverter.toVo(r.getBulkOrderId()).orElse(null))
                .shipmentQty(r.getShipmentQty())
                .build()
            ).toList();

        List<FactoryMaterialRemainderItemDto> itemDtos = remain.getItems() == null ? Collections.emptyList()
            : remain.getItems().stream().map(item -> FactoryMaterialRemainderItemDto.builder()
                .id(item.getId())
                .version(item.getVersion())
                .inventoryId(item.getInventoryId())
                .materialId(item.getMaterial() != null ? item.getMaterial().getId() : null)
                .material(materialConverter.toVo(item.getMaterial() != null ? item.getMaterial().getId() : null).orElse(null))
                .receiveQty(item.getReceiveQty())
                .consumeQty(item.getConsumeQty())
                .remainQty(item.getRemainQty())
                .actualBaseUnitQty(item.getActualBaseUnitQty())
                .actualPurchaseUnitQty(item.getActualPurchaseUnitQty())
                .businessDescription(item.getBusinessDescription())
                .factoryDescription(item.getFactoryDescription())
                .build()
            ).toList();

        // 获取关联的大货出运单号
        String bulkShipmentNo = null;
        if (remain.getBulkShipmentId() != null) {
            bulkShipmentNo = bulkShipmentRepository.findById(remain.getBulkShipmentId())
                .map(s -> s.getNo() != null ? s.getNo().toString() : null)
                .orElse(null);
        }

        return FactoryMaterialRemainDto.builder()
            .id(remain.getId())
            .version(remain.getVersion())
            .factoryId(remain.getFactory() != null ? remain.getFactory().getId() : null)
            .factory(factoryConverter.toVo(remain.getFactory() != null ? remain.getFactory().getId() : null).orElse(null))
            .customerId(remain.getCustomer() != null ? remain.getCustomer().getId() : null)
            .customer(customerConverter.toVo(remain.getCustomer() != null ? remain.getCustomer().getId() : null).orElse(null))
            .styleNo(remain.getStyleNo())
            .remark(remain.getRemark())
            .status(remain.getStatus())
            .remainders(remainderDtos)
            .items(itemDtos)
            .bulkShipmentId(remain.getBulkShipmentId())
            .bulkShipmentNo(bulkShipmentNo)
            .createAt(remain.getCreateAt())
            .updateAt(remain.getUpdateAt())
            .build();
    }
}

