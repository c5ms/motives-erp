package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BulkShipmentCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BulkShipmentService {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment create(BulkShipmentCreateCommand command) {
        var schedule = productionScheduleRepository.require(command.getProductionScheduleId());
        var bulkOrder = bulkOrderRepository.require(schedule.getBulkOrderId());

        var shipment = new BulkShipment();
        shipment.setNo(ServiceUtils.nextNo(NoType.BULK_SHIPMENT));
        shipment.setProductionScheduleId(schedule.getId());
        shipment.setBulkOrder(bulkOrder);
        shipment.setCustomer(schedule.getCustomer());
        shipment.setFactory(schedule.getFactory());
        shipment.setUnitPrice(schedule.getUnitPrice());
        shipment.setCurrency(schedule.getCurrency());
        shipment.setShipmentDate(LocalDate.now());

        if (CollectionUtils.isNotEmpty(command.getItems())) {
            for (var itemCommand : command.getItems()) {
                var item = new BulkShipmentItem();
                item.setBulkShipment(shipment);
                item.setSize(itemCommand.getSize());
                item.setQuantity(itemCommand.getQuantity());
                item.setRemark(itemCommand.getRemark());
                shipment.getItems().add(item);
            }
        }

        shipment.tidy();
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment save(BulkShipmentDto dto) {
        var shipment = bulkShipmentRepository.require(dto.getId());
        shipment.setRemark(dto.getRemark());
        shipment.setCurrency(dto.getCurrency());
        shipment.setUnitPrice(dto.getUnitPrice());

        if (CollectionUtils.isNotEmpty(dto.getItems())) {
            for (var itemDto : dto.getItems()) {
                shipment.findItem(itemDto.getId())
                    .ifPresent(item -> {
                        if (itemDto.getSize() != null) {
                            item.setSize(itemDto.getSize());
                        }
                        if (itemDto.getQuantity() != null) {
                            item.setQuantity(itemDto.getQuantity());
                        }
                        if (itemDto.getRemark() != null) {
                            item.setRemark(itemDto.getRemark());
                        }
                    });
            }
        }

        shipment.tidy();
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        bulkShipmentRepository.deleteById(id);
    }


}
