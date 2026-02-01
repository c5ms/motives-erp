package com.motiveschina.erp.application.service.manager;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

/**
 * 大货管理器
 * <p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BulkManager {

    private final ProductionScheduleRepository productionScheduleRepository;


    /**
     * 提交大货出运单
     *
     * @param bulkShipment 大货出运单
     */
    public void submitBulkShipment(BulkShipment bulkShipment) {
        Map<Long, BulkShipmentItem> productionScheduleIdMap = bulkShipment.getItems().stream().collect(toMap(BulkShipmentItem::getProductionScheduleId, Function.identity()));
        List<ProductionSchedule> schedules = productionScheduleRepository.findAllById(productionScheduleIdMap.keySet());
        List<ProductionSchedule> updateList = Lists.newArrayList();
        for(ProductionSchedule schedule : schedules){
            if (productionScheduleIdMap.containsKey(schedule.getId())){
                BulkShipmentItem bulkShipmentItem = productionScheduleIdMap.get(schedule.getId());
                schedule.withDeliveredQty(Objects.nonNull(schedule.getDeliveredQty()) ? schedule.getDeliveredQty() + bulkShipmentItem.getQuantity() : bulkShipmentItem.getQuantity()) ;
                updateList.add(schedule);
            }
        }
        productionScheduleRepository.saveAll(updateList);
    }

    /**
     * 撤销大货出运单
     *
     * @param bulkShipment 大货出运单
     */
    public void revokeBulkShipment(BulkShipment bulkShipment) {
        Map<Long, BulkShipmentItem> productionScheduleIdMap = bulkShipment.getItems().stream().collect(toMap(BulkShipmentItem::getProductionScheduleId, Function.identity()));
        List<ProductionSchedule> schedules = productionScheduleRepository.findAllById(productionScheduleIdMap.keySet());
        List<ProductionSchedule> updateList = Lists.newArrayList();
        for(ProductionSchedule schedule : schedules){
            if (productionScheduleIdMap.containsKey(schedule.getId())){
                BulkShipmentItem bulkShipmentItem = productionScheduleIdMap.get(schedule.getId());
                schedule.withDeliveredQty(Objects.nonNull(schedule.getDeliveredQty()) ? schedule.getDeliveredQty() - bulkShipmentItem.getQuantity() : 0) ;
                updateList.add(schedule);
            }
        }
        productionScheduleRepository.saveAll(updateList);
    }


}
