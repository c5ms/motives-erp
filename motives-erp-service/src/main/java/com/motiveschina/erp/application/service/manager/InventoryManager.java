package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.production.FactoryMaterialReceipt;
import com.motiveschina.erp.domain.production.FactoryMaterialReceiptItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryManager {

    private final InventoryRepository inventoryRepository;
    private final MaterialScheduleRepository materialScheduleRepository;

    public void createForMaterialReceipt (FactoryMaterialReceipt factoryMaterialReceipt) {
        if (factoryMaterialReceipt == null || CollectionUtils.isEmpty(factoryMaterialReceipt.getItems())) {
            return;
        }
        var inventories = new ArrayList<Inventory>();

        for (FactoryMaterialReceiptItem item : factoryMaterialReceipt.getItems()) {
            var schedule = materialScheduleRepository.findById(item.getScheduleId())
                .orElseThrow(MaterialSchedule.MATERIAL_SCHEDULE_ERROR::toException);

            var unitPrice = schedule.getUnitPrice() != null ? schedule.getUnitPrice() : BigDecimal.ZERO;
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;

            if (receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            //上游来源关联单据
            InventoryCtx ctx = InventoryCtx.bulkMaterialReceiptCtx(item);
            //确认是什么东西
            var unit = InventoryUnit.material(item.getMaterial(), unitPrice);
            //确认在什么位置
            var location = InventoryLocation.factory(factoryMaterialReceipt.getFactory());
            //确认数量多少
            var qty = InventoryQty.qty(receiveQty);
            var inventory = Inventory.create(ctx, unit, location, qty);

            inventories.add(inventory);
        }
        if (CollectionUtils.isNotEmpty(inventories)) {
            inventoryRepository.saveAll(inventories);
        }
    }

    /**
     * 核料
     */
    public void calculateMaterial(Long inventoryId, BigDecimal consumeQty) {
        var inventory = inventoryRepository.findById(inventoryId)
            .orElseThrow(() -> new RuntimeException("库存记录不存在"));

        inventory.consumeAvailableQty(consumeQty);
        inventoryRepository.save(inventory);
    }

    /**
     * 生产结转
     */
    public void forward(Long inventoryId) {
        var inventory = inventoryRepository.findById(inventoryId)
            .orElseThrow(() -> new RuntimeException("库存记录不存在"));

        BigDecimal availableQty = inventory.getQuantity().getAvailableQty();

        inventory.completeInventory();
        inventoryRepository.save(inventory);

        var newInventory = inventory.forwardInventory(availableQty);
        inventoryRepository.save(newInventory);

    }

    /**
     *  退回作废库存
     */
    public void invalidate(Long inventoryId) {
        var inventory = inventoryRepository.findById(inventoryId)
            .orElseThrow(() -> new RuntimeException("库存记录不存在"));
        inventory.validateCanCancel();
        inventoryRepository.delete(inventory);
    }



}

