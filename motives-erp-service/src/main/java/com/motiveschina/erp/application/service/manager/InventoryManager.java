package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.receipt.MaterialReceipt;
import com.motiveschina.erp.domain.material.receipt.MaterialReceiptItem;
import com.motiveschina.erp.domain.material.receipt.MaterialReceiptType;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.production.material.ProductionStockOrder;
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
    private final InventoryLogRepository inventoryLogRepository;

    /**
     * 记录库存日志
     * @param inventory 库存实体
     * @param way 出库入库方式
     * @param operation 操作类型
     * @param changeQty 变化数量（增加为正数，扣除为负数）
     */
    private void recordInventoryLog(Inventory inventory,InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty) {
        var log = InventoryLog.create(inventory,way, operation, changeQty);
        inventoryLogRepository.save(log);
    }

    /**
     * 工厂核料
     */
    public void initiateProductionStockOrder(ProductionStockOrder order) {
        if (Objects.isNull(order) || CollectionUtils.isEmpty(order.getItems())) {
            return;
        }
        for (var item : order.getItems()) {
            var inventory = inventoryRepository.require(item.getInventoryId());
            var changeQty = item.getReceiveQty().subtract(item.getActualBaseUnitQty());
            inventory.confirmQty(changeQty);
            inventoryRepository.save(inventory);
            // 记录出库日志（扣除库存，数量为负数）
            recordInventoryLog(inventory,InventoryLogWay.OUT, InventoryLogOperation.FACTORY_MATERIAL_REMAIN, changeQty.negate());
        }
    }

    /**
     * 工厂核料退回
     */
    public void cancelProductionStockOrder(ProductionStockOrder order) {
        if (Objects.isNull(order) || CollectionUtils.isEmpty(order.getItems())) {
            return;
        }
        for (var item : order.getItems()) {
            var inventory = inventoryRepository.require(item.getInventoryId());
            var changeQty = item.getReceiveQty().subtract(item.getActualBaseUnitQty());
            inventory.cancelQty(changeQty);
            inventoryRepository.save(inventory);
            // 记录入库日志（退回库存，数量为正数）
            recordInventoryLog(inventory,InventoryLogWay.IN, InventoryLogOperation.FACTORY_MATERIAL_REMAIN_CANCEL, changeQty);
        }
    }

    /**
     * 工厂核料结转
     */
    public void forwardProductionStockOrder(ProductionStockOrder order) {
        if (order == null || CollectionUtils.isEmpty(order.getItems())) {
            return;
        }
        var remainderItems = order.getItems().stream().filter(item -> item.getActualBaseUnitQty().compareTo(BigDecimal.ZERO) > 0).toList();
        for (var item : remainderItems) {
            var inventory = inventoryRepository.require(item.getInventoryId());

            BigDecimal availableQty = inventory.getQuantity().getAvailableQty();

            inventory.completeInventory();
            inventoryRepository.save(inventory);
            // 记录出库日志（原库存完成，数量为负数）
            recordInventoryLog(inventory,InventoryLogWay.OUT, InventoryLogOperation.OUT_FACTORY_MATERIAL_FORWARD, availableQty.negate());

            var newInventory = inventory.forwardInventory(availableQty);
            inventoryRepository.save(newInventory);
            // 记录入库日志（新库存创建，数量为正数）
            recordInventoryLog(newInventory, InventoryLogWay.IN, InventoryLogOperation.IN_FACTORY_MATERIAL_FORWARD, availableQty);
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
            // 记录入库日志
            for (Inventory inventory : inventories) {
                recordInventoryLog(inventory,InventoryLogWay.IN, InventoryLogOperation.FACTORY_MATERIAL_RECEIPT, inventory.getQuantity().getTotalQty());
            }
        }
    }

    /**
     * 取消收料（通用）
     */
    public void cancelMaterialReceipt(MaterialReceipt materialReceipt) {
        if (materialReceipt == null) {
            return;
        }
        var inventories = inventoryRepository.findByMaterialReceiptInventory(InventorySource.PURCHASE, InventoryType.BULK_MATERIAL, materialReceipt.getId());
        if (CollectionUtils.isEmpty(inventories)) {
            return;
        }
        //检查是否可用
        inventories.forEach(inventory -> {
            inventory.validateCanCancel();
            //查询日志如果有出库,不可退回
            var inventoryLogs = inventoryLogRepository.findByInventoryIdAndWay(inventory.getId(),InventoryLogWay.OUT);
            AssertionUtils.must(CollectionUtils.isEmpty(inventoryLogs) , "库存已出库，不能取消收料");
        });

        // 记录出库日志（删除库存，数量为负数）
        for (Inventory inventory : inventories) {
            recordInventoryLog(inventory, InventoryLogWay.OUT,InventoryLogOperation.FACTORY_MATERIAL_RECEIPT_CANCEL, inventory.getQuantity().getTotalQty().negate());
        }

        inventoryRepository.deleteAll(inventories);
    }

    /**
     * 采购调拨库存
     */
    public void deductInventoryForTransfer(Long inventoryId, BigDecimal transferQty) {
        AssertionUtils.must(transferQty.compareTo(BigDecimal.ZERO) > 0, "调拨数量不能小于0");
        var inventory = inventoryRepository.require(inventoryId);
        inventory.confirmQty(transferQty);
        inventoryRepository.save(inventory);
        // 记录出库日志（扣除库存，数量为负数）
        recordInventoryLog(inventory,InventoryLogWay.OUT, InventoryLogOperation.OUT_PURCHASE_TRANSFER, transferQty.negate());
    }

    /**
     *  采购调拨退回库存
     */
    public void cancelInventoryForTransfer(MaterialTransfer materialTransfer) {
        var inventory = inventoryRepository.require(materialTransfer.getInventoryId());
        inventory.cancelQtyForTransfer(materialTransfer.getTransferQty());
        inventoryRepository.save(inventory);
        // 记录入库日志（退回库存，数量为正数）
        recordInventoryLog(inventory,InventoryLogWay.IN, InventoryLogOperation.OUT_PURCHASE_TRANSFER_CANCEL, materialTransfer.getTransferQty());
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
            // 记录入库日志（创建新库存，数量为正数）
            for (Inventory inventory : newInventories) {
                recordInventoryLog(inventory,InventoryLogWay.IN, InventoryLogOperation.IN_PURCHASE_TRANSFER, inventory.getQuantity().getTotalQty());
            }
        }
    }
}

