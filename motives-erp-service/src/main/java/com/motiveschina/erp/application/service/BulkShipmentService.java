package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkShipmentService {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final FactoryRepository factoryRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment save(BulkShipmentDto dto) {
        var shipment = Optional.ofNullable(dto.getId())
            .map(bulkShipmentRepository::require)
            .orElseGet(BulkShipment::new);

        if (shipment.isNew()) {
            shipment.setNo(ServiceUtils.nextNo(NoType.BULK_SHIPMENT));
        }

        shipment.setShipmentDate(dto.getShipmentDate());

        if (dto.getBulkOrderId() != null) {
            var bulkOrder = bulkOrderRepository.require(dto.getBulkOrderId());
            shipment.setBulkOrder(bulkOrder);
        }

        if (dto.getFactoryId() != null) {
            var factory = factoryRepository.require(dto.getFactoryId());
            shipment.setFactory(factory);
        }

        shipment.setUnitPrice(dto.getUnitPrice());
        shipment.setCurrency(dto.getCurrency());
        shipment.setRemark(dto.getRemark());

        updateItems(shipment, dto.getItems());
        shipment.tidy();
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var shipment = bulkShipmentRepository.require(id);
        bulkShipmentRepository.delete(shipment);
    }

    private void updateItems(BulkShipment shipment, java.util.List<BulkShipmentItemDto> itemDtos) {
        if (CollectionUtils.isEmpty(itemDtos)) {
            shipment.getItems().clear();
            return;
        }

        shipment.getItems().clear();
        for (var itemDto : itemDtos) {
            var item = new BulkShipmentItem();
            item.setBulkShipment(shipment);
            item.setSize(itemDto.getSize());
            item.setQuantity(itemDto.getQuantity());
            item.setRemark(itemDto.getRemark());
            shipment.getItems().add(item);
        }
    }
}