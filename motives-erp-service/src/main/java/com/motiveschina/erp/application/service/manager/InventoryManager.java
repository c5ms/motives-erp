package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.receipt.MaterialReceipt;
import com.motiveschina.erp.domain.material.receipt.MaterialReceiptItem;
import com.motiveschina.erp.domain.material.receipt.MaterialReceiptType;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemain;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryManager {

    private final InventoryRepository inventoryRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final BulkOrderRepository bulkOrderRepository;


    /**
     * 工厂核料
     */
    public void initiateFactoryMaterialRemain(FactoryMaterialRemain factoryMaterialRemain) {
        if (Objects.isNull(factoryMaterialRemain) || CollectionUtils.isEmpty(factoryMaterialRemain.getItems())) {
            return;
        }
        for (var item : factoryMaterialRemain.getItems()) {
            var inventory = inventoryRepository.require(item.getInventoryId());
            inventory.confirmQty(item.getReceiveQty().subtract(item.getActualBaseUnitQty()));
            inventoryRepository.save(inventory);
        }
    }

    /**
     *  工厂核料退回
     */
    public void cancelFactoryMaterialRemain(FactoryMaterialRemain factoryMaterialRemain) {
        if (Objects.isNull(factoryMaterialRemain) || CollectionUtils.isEmpty(factoryMaterialRemain.getItems())) {
            return;
        }
        for (var item : factoryMaterialRemain.getItems()) {
            var inventory = inventoryRepository.require(item.getInventoryId());
            inventory.cancelQty(item.getReceiveQty().subtract(item.getActualBaseUnitQty()));
            inventoryRepository.save(inventory);
        }
    }

    /**
     * 工厂核料结转
     */
    public void forwardFactoryMaterial(FactoryMaterialRemain factoryMaterialRemain) {
        if (factoryMaterialRemain == null || CollectionUtils.isEmpty(factoryMaterialRemain.getItems())) {
            return;
        }
        var remainderItems = factoryMaterialRemain.getItems().stream().filter(item -> item.getActualBaseUnitQty().compareTo(BigDecimal.ZERO) > 0).toList();
        for (var item : remainderItems) {
            var inventory = inventoryRepository.require(item.getInventoryId());

            BigDecimal availableQty = inventory.getQuantity().getAvailableQty();

            inventory.completeInventory();
            inventoryRepository.save(inventory);

            var newInventory = inventory.forwardInventory(availableQty);
            inventoryRepository.save(newInventory);
        }
    }

    /**
     * 确认收料（通用，支持工厂收料和仓库收料）
     */
    public void confirmMaterialReceipt(MaterialReceipt materialReceipt) {
        if (materialReceipt == null || CollectionUtils.isEmpty(materialReceipt.getItems())) {
            return;
        }
        var inventories = new ArrayList<Inventory>();

        for (MaterialReceiptItem item : materialReceipt.getItems()) {
            var schedule = materialPurchaseRepository.findById(item.getPurchaseId())
                .orElseThrow(MaterialPurchase.MATERIAL_SCHEDULE_ERROR::toException);

            var unitPrice = schedule.getUnitPrice() != null ? schedule.getUnitPrice() : BigDecimal.ZERO;
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;

            if (receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var burkOrder = bulkOrderRepository.require(item.getBulkOrderId());
            //上游来源关联单据
            InventoryCtx ctx = InventoryCtx.materialReceiptCtx(item,burkOrder.getStyleNo());
            //确认是什么东西
            var unit = InventoryUnit.material(item.getMaterial(), unitPrice);
            //确认在什么位置
            InventoryLocation location;
            if (materialReceipt.getType() == MaterialReceiptType.FACTORY) {
                location = InventoryLocation.factory(materialReceipt.getFactory());
            } else {
                // 仓库收料，暂时使用工厂位置类型，后续可以扩展
                location = InventoryLocation.factory(null);
            }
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
     * 取消收料（通用）
     */
    //todo 通过log查询 是否料被消耗过，如果消耗过就不能退回
    public void cancelMaterialReceipt(MaterialReceipt materialReceipt) {
        if (materialReceipt == null) {
            return;
        }
        var inventories = inventoryRepository.findByMaterialReceiptInventory(InventorySource.PURCHASE, InventoryType.BULK_MATERIAL, materialReceipt.getId());
        if (CollectionUtils.isEmpty(inventories)) {
            return;
        }
        //检查是否可用
        inventories.forEach(Inventory::validateCanCancel);

        inventoryRepository.deleteAll(inventories);
    }

    /**
     * 采购调拨库存
     */
    public void deductInventoryForTransfer(Long inventoryId, BigDecimal transferQty) {
        AssertionUtils.must(transferQty.compareTo(BigDecimal.ZERO)>0, "调拨数量不能小于0");
        var inventory = inventoryRepository.require(inventoryId);
        inventory.confirmQty(transferQty);
        inventoryRepository.save(inventory);
        //todo 需要记录logo
    }

    /**
     *  采购调拨退回库存
     */
    public void cancelInventoryForTransfer(MaterialTransfer materialTransfer) {
        var inventory = inventoryRepository.require(materialTransfer.getInventoryId());
        inventory.cancelQtyForTransfer(materialTransfer.getTransferQty());
        inventoryRepository.save(inventory);
        //todo 需要记录logo
    }

    /**
     * 完成库存调拨，在目标工厂创建新库存
     */
    public void completeInventoryForTransfer(InventoryTransferOrder transferOrder) {
        if (transferOrder == null || transferOrder.getItem() == null || transferOrder.getItem().isEmpty()) {
            return;
        }
        var newInventories = new ArrayList<Inventory>();

        for (InventoryTransferOrderItem item : transferOrder.getItem()) {
            if (item.getSourceInventoryId() == null || item.getQuantity() == null
                || item.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            var targetLocation = transferOrder.getTargetLocation();
            var unitPrice = item.getUnitPrice();
            var quantity = item.getQuantity();

            //上游来源关联单据
            InventoryCtx ctx = InventoryCtx.materialTransferCtx(item);
            //确认是什么东西
            var unit = InventoryUnit.material(item.getMaterial(), unitPrice);
            //确认在什么位置
            InventoryLocation location;
            if (targetLocation.getType() == InventoryLocationType.FACTORY) {
                location = InventoryLocation.factory(targetLocation.getFactory());
            } else {
                // 仓库，暂时使用工厂位置类型，后续可以扩展
                location = InventoryLocation.factory(null);
            }
            //确认数量多少
            var qty = InventoryQty.qty(quantity);
            var inventory = Inventory.create(ctx, unit, location, qty);

            newInventories.add(inventory);
        }
        // 批量保存新创建的库存
        if (CollectionUtils.isNotEmpty(newInventories)) {
            inventoryRepository.saveAll(newInventories);
        }
        //todo 需要log
    }
}

