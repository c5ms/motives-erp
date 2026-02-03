package com.motiveschina.erp.application.service.manager;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentMaterialRemainStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainStatus;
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
    private final BulkShipmentRepository bulkShipmentRepository;
    private final FactoryMaterialRemainRepository factoryMaterialRemainRepository;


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


    /**
     * 更新大货出运单核料单状态：检查出运单下所有核料单是否都已提交，如果是则更新出运单核料状态为完成
     *
     * @param bulkShipmentId 大货出运单ID
     */
    public void updateBulkShipmentMaterialRemainStatus(Long bulkShipmentId) {
        if (bulkShipmentId == null) {
            return;
        }
        var shipmentOpt = bulkShipmentRepository.findById(bulkShipmentId);
        if (shipmentOpt.isEmpty()) {
            return;
        }
        var shipment = shipmentOpt.get();
        if (shipment.getMaterialRemainStatus() != BulkShipmentMaterialRemainStatus.PROCESSING) {
            return;
        }
        // 查询该出运单下所有核料单
        var allRemains = factoryMaterialRemainRepository.findAllByBulkShipmentId(bulkShipmentId);
        if (allRemains.isEmpty()) {
            return;
        }
        // 检查是否所有核料单都已提交（状态为COMPLETED）
        boolean allCompleted = allRemains.stream()
            .allMatch(r -> r.getStatus() == FactoryMaterialRemainStatus.COMPLETED);
        if (allCompleted) {
            shipment.setMaterialRemainStatus(BulkShipmentMaterialRemainStatus.COMPLETED);
            bulkShipmentRepository.save(shipment);
        }
    }

    /**
     * 生产核料单撤销时：若大货出运单核料状态为「核料完成」，则降为「核料中」。
     *
     * @param bulkShipmentId 大货出运单ID（可为 null，如核料单未关联出运单）
     */
    public void onMaterialRemainRevoked(Long bulkShipmentId) {
        if (bulkShipmentId == null) {
            return;
        }
        var shipmentOpt = bulkShipmentRepository.findById(bulkShipmentId);
        if (shipmentOpt.isEmpty()) {
            return;
        }
        var shipment = shipmentOpt.get();
        if (shipment.getMaterialRemainStatus() == BulkShipmentMaterialRemainStatus.COMPLETED) {
            shipment.setMaterialRemainStatus(BulkShipmentMaterialRemainStatus.PROCESSING);
            bulkShipmentRepository.save(shipment);
        }
    }

    /**
     * 生产核料单删除后：若该大货出运单下已无任何核料单，则将出运单核料状态置为「待核料」。
     *
     * @param bulkShipmentId 大货出运单ID（可为 null）
     */
    public void onMaterialRemainDeleted(Long bulkShipmentId) {
        if (bulkShipmentId == null) {
            return;
        }
        var remains = factoryMaterialRemainRepository.findAllByBulkShipmentId(bulkShipmentId);
        if (!remains.isEmpty()) {
            return;
        }
        var shipmentOpt = bulkShipmentRepository.findById(bulkShipmentId);
        if (shipmentOpt.isEmpty()) {
            return;
        }
        var shipment = shipmentOpt.get();
        if (shipment.getMaterialRemainStatus() == BulkShipmentMaterialRemainStatus.PROCESSING
            || shipment.getMaterialRemainStatus() == BulkShipmentMaterialRemainStatus.COMPLETED) {
            shipment.setMaterialRemainStatus(BulkShipmentMaterialRemainStatus.PENDING);
            bulkShipmentRepository.save(shipment);
        }
    }
}
