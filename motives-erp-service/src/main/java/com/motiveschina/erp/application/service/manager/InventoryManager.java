package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturn;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnItem;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
     *
     * @param inventory 库存实体
     * @param way       出库入库方式
     * @param operation 操作类型
     * @param changeQty 变化数量（增加为正数，扣除为负数）
     */
    private void recordInventoryLog(Inventory inventory, InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty, InventoryLog ctxLog) {
        var log = InventoryLog.create(inventory, way, operation, changeQty, ctxLog);
        inventoryLogRepository.save(log);
        BigDecimal totalQty = inventoryLogRepository.sumChangeQtyByInventoryId(inventory.getId());
        inventory.calculateQuantity(totalQty);
        inventoryRepository.save(inventory);
    }

    /**
     * 工厂核料
     */
    public void confirmProductionMaterialReturn(ProductionMaterialReturn materialReturn) {
        if (Objects.isNull(materialReturn) || CollectionUtils.isEmpty(materialReturn.getItems())) {
            return;
        }
        for (var item : materialReturn.getItems()) {
            var inventory = inventoryRepository.require(item.getInventoryId());

            AssertionUtils.must(!inventory.isLocked(), Inventory.INVENTORY_LOCKED);
            AssertionUtils.must(inventory.getQuantity().getAvailableQty().compareTo(item.getActualConsumeQty()) >= 0, Inventory.INSUFFICIENT_AVAILABLE_QTY);


            InventoryLog ctxLog = new InventoryLog();
            ctxLog.setProductionMaterialReturnId(materialReturn.getId());
            ctxLog.setProductionMaterialReturnItemId(item.getId());
            ctxLog.setProductionScheduleId(materialReturn.getProductionScheduleId());

            recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.FACTORY_MATERIAL_REMAIN, item.getActualConsumeQty(), ctxLog);
        }
    }

    /**
     * 工厂核料退回
     */
    public void cancelProductionMaterialReturn(ProductionMaterialReturn materialReturn) {
        if (Objects.isNull(materialReturn) || CollectionUtils.isEmpty(materialReturn.getItems())) {
            return;
        }
        for (var item : materialReturn.getItems()) {
            var logs = inventoryLogRepository.findByWayAndOperationAndProductionMaterialReturnId(
                InventoryLogWay.OUT, InventoryLogOperation.FACTORY_MATERIAL_REMAIN, materialReturn.getId());
            inventoryLogRepository.deleteAll(logs);
            BigDecimal totalQty = inventoryLogRepository.sumChangeQtyByInventoryId(item.getInventoryId());
            var inventory = inventoryRepository.require(item.getInventoryId());
            inventory.calculateQuantity(totalQty);
            inventoryRepository.save(inventory);
        }
    }

    /**
     * 工厂核料结转
     */
    public void forwardProductionStockReturn(ProductionMaterialReturn materialReturn) {
        if (materialReturn == null || CollectionUtils.isEmpty(materialReturn.getItems())) {
            return;
        }
        var remainderItems = materialReturn.getItems().stream().filter(item -> item.getActualRemainQty().compareTo(BigDecimal.ZERO) > 0).toList();
        for (var item : remainderItems) {
            var inventory = inventoryRepository.require(item.getInventoryId());
            BigDecimal availableQty = inventory.getQuantity().getAvailableQty();
            AssertionUtils.must(availableQty.compareTo(BigDecimal.ZERO) > 0, Inventory.CANNOT_FORWARD_NO_AVAILABLE_QTY);
            //结转
            recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.OUT_FACTORY_MATERIAL_FORWARD, availableQty, null);
            //产生新库存
            var newInventory = inventory.forwardInventory();
            recordInventoryLog(newInventory, InventoryLogWay.IN, InventoryLogOperation.IN_FACTORY_MATERIAL_FORWARD, availableQty, null);
        }
    }

    /**
     * 确认采购收料
     * @param receipt 收料单
     */
    public void confirmMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null || CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }

        for (MaterialPurchaseReceiptItem item : receipt.getItems()) {
            var purchase = materialPurchaseRepository.require(item.getPurchaseId());

            var unitPrice = purchase.getUnitPrice() != null ? purchase.getUnitPrice() : BigDecimal.ZERO;
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;

            if (receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            Long materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
            Long supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
            Long factoryId = item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null;

            List<Inventory> byPurchaseId = inventoryRepository.findByPurchaseIdAndSourceAndType(
                item.getPurchaseId(), InventorySource.PURCHASE, InventoryType.BULK_MATERIAL);
            Optional<Inventory> sameUnique = byPurchaseId.stream()
                .filter(inv -> Objects.equals(inv.getUnit().getMaterial() != null ? inv.getUnit().getMaterial().getId() : null, materialId)
                    && Objects.equals(inv.getUnit().getSupplier() != null ? inv.getUnit().getSupplier().getId() : null, supplierId)
                    && Objects.equals(inv.getLocation() != null && inv.getLocation().getFactory() != null ? inv.getLocation().getFactory().getId() : null, factoryId))
                .findFirst();

            InventoryLog ctxLog = new InventoryLog();
            ctxLog.setMaterialPurchaseReceiptId(receipt.getId());
            ctxLog.setMaterialPurchaseReceiptItemId(item.getId());
            ctxLog.setMaterialPurchaseId(item.getPurchaseId());


            if (sameUnique.isPresent()) {
                recordInventoryLog(sameUnique.get(), InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT, receiveQty, ctxLog);
            } else {
                var burkOrder = bulkOrderRepository.require(item.getBulkOrderId());
                InventoryCtx ctx = InventoryCtx.materialPurchaseReceiptCtx(item, burkOrder.getStyleNo());
                var unit = InventoryUnit.material(item.getMaterial(), unitPrice);
                var location = InventoryLocation.factory(item.getReceiveFactory());
                var inventory = Inventory.create(ctx, unit, location);
                inventoryRepository.save(inventory);
                recordInventoryLog(inventory, InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT, receiveQty, ctxLog);
            }
        }

    }

    /**
     * 取消采购收料
     */
    public void cancelMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null) {
            return;
        }
        var logs = inventoryLogRepository.findByWayAndOperationAndMaterialPurchaseReceiptId(
            InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT, receipt.getId());

        AssertionUtils.mustNot(CollectionUtils.isEmpty(logs), "未查询到对应的收料记录，不能取消收料");

        for (InventoryLog log : logs) {
            var inventory = inventoryRepository.require(log.getInventory().getId());
            inventory.validateCanCancel();
            var outLogs = inventoryLogRepository.findByInventoryIdAndWay(inventory.getId(), InventoryLogWay.OUT);
            AssertionUtils.must(CollectionUtils.isEmpty(outLogs), "库存已出库，不能取消收料");
        }
        for (InventoryLog log : logs) {
            Long inventoryId = log.getInventory().getId();
            inventoryLogRepository.delete(log);
            long remainCount = inventoryLogRepository.countByInventoryIdAndWayAndOperation(inventoryId, InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT);
            if (remainCount == 0) {
                inventoryRepository.deleteById(inventoryId);
            } else {
                BigDecimal totalQty = inventoryLogRepository.sumChangeQtyByInventoryId(inventoryId);
                var inventory = inventoryRepository.require(inventoryId);
                inventory.calculateQuantity(totalQty);
                inventoryRepository.save(inventory);
            }
        }
    }

    public void confirmMaterialPurchaseReturn(MaterialPurchaseReturn materialPurchaseReturn) {
        if (materialPurchaseReturn == null || CollectionUtils.isEmpty(materialPurchaseReturn.getItems())) {
            return;
        }
        for (MaterialPurchaseReturnItem item : materialPurchaseReturn.getItems()) {
            var returnQty = item.getReturnQty() != null ? item.getReturnQty() : BigDecimal.ZERO;
            if (returnQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var inLogs = inventoryLogRepository.findByWayAndOperationAndMaterialPurchaseReceiptItemId(
                InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT, item.getReceiptItemId());
            AssertionUtils.mustNot(CollectionUtils.isEmpty(inLogs), "未找到收料单条目对应的库存记录");
            var inLog = inLogs.get(0);
            var inventory = inventoryRepository.require(inLog.getInventory().getId());
            AssertionUtils.must(!inventory.isLocked(), Inventory.INVENTORY_LOCKED);
            AssertionUtils.must(inventory.getQuantity().getAvailableQty().compareTo(returnQty) >= 0, Inventory.INSUFFICIENT_AVAILABLE_QTY);
            var log = InventoryLog.createReturnLog(inventory, InventoryLogOperation.MATERIAL_PURCHASE_RETURN, returnQty,
                materialPurchaseReturn.getId(), item.getId(), item.getPurchaseId(), item.getReceiptItemId());
            inventoryLogRepository.save(log);
            BigDecimal totalQty = inventoryLogRepository.sumChangeQtyByInventoryId(inventory.getId());
            inventory.calculateQuantity(totalQty);
            inventoryRepository.save(inventory);
        }
    }

    public void cancelMaterialPurchaseReturn(MaterialPurchaseReturn materialPurchaseReturn) {
        if (materialPurchaseReturn == null) {
            return;
        }
        var logs = inventoryLogRepository.findByWayAndOperationAndMaterialPurchaseReturnId(
            InventoryLogWay.OUT, InventoryLogOperation.MATERIAL_PURCHASE_RETURN, materialPurchaseReturn.getId());
        AssertionUtils.mustNot(CollectionUtils.isEmpty(logs), "未查询到对应的退料记录");
        for (InventoryLog log : logs) {
            Long inventoryId = log.getInventory().getId();
            inventoryLogRepository.delete(log);
            var inventory = inventoryRepository.require(inventoryId);
            BigDecimal totalQty = inventoryLogRepository.sumChangeQtyByInventoryId(inventoryId);
            inventory.calculateQuantity(totalQty);
            inventoryRepository.save(inventory);
        }
    }

    /**
     * 采购调拨库存
     */
    public void deductInventoryForTransfer(MaterialTransfer materialTransfer, Long inventoryId, BigDecimal transferQty) {
        AssertionUtils.must(transferQty.compareTo(BigDecimal.ZERO) > 0, "调拨数量不能小于0");
        var inventory = inventoryRepository.require(inventoryId);
        AssertionUtils.must(!inventory.isLocked(), Inventory.INVENTORY_LOCKED);
        AssertionUtils.must(inventory.getQuantity().getAvailableQty().compareTo(transferQty) >= 0, Inventory.INSUFFICIENT_AVAILABLE_QTY);

        InventoryLog ctxLog = new InventoryLog();
        ctxLog.setMaterialTransferId(materialTransfer.getId());
        recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.OUT_PURCHASE_TRANSFER, transferQty, ctxLog);
    }

    /**
     * 采购调拨退回库存
     */
    public void cancelInventoryForTransfer(MaterialTransfer materialTransfer) {
        var inventory = inventoryRepository.require(materialTransfer.getInventoryId());
        AssertionUtils.must(!inventory.isLocked(), Inventory.INVENTORY_LOCKED);
        AssertionUtils.must(materialTransfer.getTransferQty() != null && materialTransfer.getTransferQty().compareTo(BigDecimal.ZERO) > 0, Inventory.INVALID_CONSUME_QTY);

        var logs = inventoryLogRepository.findByWayAndOperationAndMaterialTransferId(
            InventoryLogWay.OUT, InventoryLogOperation.OUT_PURCHASE_TRANSFER, materialTransfer.getId());
        inventoryLogRepository.deleteAll(logs);
        BigDecimal totalQty = inventoryLogRepository.sumChangeQtyByInventoryId(inventory.getId());
        inventory.calculateQuantity(totalQty);
        inventoryRepository.save(inventory);
    }

    /**
     * 完成库存调拨，在目标工厂创建新库存
     */
    public void completeInventoryForTransfer(InventoryTransferOrder transferOrder) {
        if (transferOrder == null || transferOrder.getItem() == null || transferOrder.getItem().isEmpty()) {
            return;
        }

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
            var inventory = Inventory.create(ctx, unit, location);

            InventoryLog ctxLog = new InventoryLog();
            ctxLog.setInventoryTransferOrderId(transferOrder.getId());
            ctxLog.setInventoryTransferOrderItemId(item.getId());
            recordInventoryLog(inventory, InventoryLogWay.IN, InventoryLogOperation.IN_PURCHASE_TRANSFER, quantity, ctxLog);
        }
    }

}

