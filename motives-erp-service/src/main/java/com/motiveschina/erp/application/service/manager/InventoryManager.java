package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryManager {

    private final InventoryRepository inventoryRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;


    /**
     * 记录库存日志
     *
     * @param inventory    库存实体
     * @param way          出库入库方式
     * @param operation    操作类型
     * @param changeQty    变化数量（增加为正数，扣除为负数）
     * @param ctxLog       关联业务上下文
     * @param businessTime 业务登记时间，为空则用当前时间
     */
    private void recordInventoryLog(Inventory inventory, InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty, InventoryLog ctxLog, LocalDateTime businessTime) {
        var log = InventoryLog.create(inventory, way, operation, changeQty, ctxLog, businessTime);
        inventoryLogRepository.save(log);
        tidyInventory(inventory);
    }

    private void recordInventoryLog(Inventory inventory, InventoryLogWay way, InventoryLogOperation operation, BigDecimal changeQty, InventoryLog ctxLog) {
        recordInventoryLog(inventory, way, operation, changeQty, ctxLog, null);
    }

    /**
     * 整理库存， 将会重新计算库存目前剩余的最终库存数量，如果数量为0，且没有任何相关日志，意味着库存不在存在意义，会将其删除
     * 出库时间取自最后一条出库日志的 logTime（业务登记时间，由 recordInventoryLog 的 businessTime 传入）
     *
     * @param inventory 库存
     */
    private void tidyInventory(Inventory inventory) {
        var inventoryId = inventory.getId();

        // 统计库存最新数量状态
        var totalQty = inventoryLogRepository.sumChangeQtyByInventory(inventoryId);
        inventory.updateQuantity(totalQty);

        // 当 库存为空 且 没有日志 则 可以删除
        boolean willDelete = inventory.isEmpty() && inventoryLogRepository.countByInventoryId(inventoryId) <= 0;
        if (willDelete) {
            inventoryRepository.delete(inventory);
            return;
        }

        // 否则 更新库存最后出库时间
        var lastOutLog = inventoryLogRepository.findTopByInventory_IdAndWayOrderByIdDesc(inventoryId, InventoryLogWay.OUT);
        inventory.updateStockOutTime(lastOutLog.map(InventoryLog::getLogTime).orElse(null));
        inventoryRepository.save(inventory);
        inventoryRepository.saveAndFlush(inventory);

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

            AssertionUtils.must(!inventory.isLocked(), "库存已被锁定，无法操作");
            AssertionUtils.must(inventory.getQuantity().getAvailableQty().compareTo(item.getActualConsumeQty()) >= 0, "可用数量不足");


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
            var inventory = inventoryRepository.require(item.getInventoryId());
            tidyInventory(inventory);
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
            AssertionUtils.must(availableQty.compareTo(BigDecimal.ZERO) > 0, "可用数量必须大于0才能结转");
            //结转
            recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.OUT_FACTORY_MATERIAL_FORWARD, availableQty, null);
            //产生新库存
            var newInventory = inventory.forwardInventory();
            recordInventoryLog(newInventory, InventoryLogWay.IN, InventoryLogOperation.IN_FACTORY_MATERIAL_FORWARD, availableQty, null);
        }
    }

    /**
     * 确认采购收料
     *
     * @param receipt 收料单
     */
    public void confirmMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null || CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }

        for (MaterialPurchaseReceiptItem item : receipt.getItems()) {
            var purchaseSchedule = materialPurchaseScheduleRepository.require(item.getPurchaseId());
            var unitPrice = purchaseSchedule.getUnitPrice() != null ? purchaseSchedule.getUnitPrice() : BigDecimal.ZERO;
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;

            if (receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            Long materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
            Long supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
            Long factoryId = item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null;

            var inventoryCtx = InventoryCtx.fromPurchase(purchaseSchedule);
            List<Inventory> byPurchaseId = inventoryRepository.findByPurchaseIdAndSourceAndType(item.getPurchaseId(), InventorySource.PURCHASE, inventoryCtx.getType());
            Optional<Inventory> sameUnique = byPurchaseId.stream()
                .filter(inv -> Objects.equals(inv.getUnit().getMaterial() != null ? inv.getUnit().getMaterial().getId() : null, materialId)
                               && Objects.equals(inv.getUnit().getSupplier() != null ? inv.getUnit().getSupplier().getId() : null, supplierId)
                               && Objects.equals(inv.getLocation() != null && inv.getLocation().getFactory() != null ? inv.getLocation().getFactory().getId() : null, factoryId))
                .findFirst();

            InventoryLog ctxLog = new InventoryLog();
            ctxLog.setMaterialPurchaseReceiptId(receipt.getId());
            ctxLog.setMaterialPurchaseReceiptItemId(item.getId());
            ctxLog.setMaterialPurchaseId(item.getPurchaseId());

            var businessTime = receipt.getReceiveDate() != null ? receipt.getReceiveDate().atStartOfDay() : null;

            if (sameUnique.isPresent()) {
                recordInventoryLog(sameUnique.get(), InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT, receiveQty, ctxLog, businessTime);
            } else {

                var unit = InventoryUnit.material(item.getMaterial(), unitPrice);
                var location = InventoryLocation.factory(item.getReceiveFactory());
                var inventory = Inventory.create(inventoryCtx, unit, location, businessTime);
                inventoryRepository.save(inventory);
                recordInventoryLog(inventory, InventoryLogWay.IN, InventoryLogOperation.MATERIAL_PURCHASE_RECEIPT, receiveQty, ctxLog, businessTime);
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

        AssertionUtils.must(CollectionUtils.isNotEmpty(logs), "未查询到对应的收料记录，不能取消收料");

        for (InventoryLog log : logs) {
            var inventory = inventoryRepository.require(log.getInventory().getId());
            inventory.validateCanCancel();

            var hasNewOutLog = inventoryLogRepository.hashNewLogAfter(log.getInventory().getId(), log.getId(), InventoryLogWay.OUT);
            AssertionUtils.mustNot(hasNewOutLog, "物料在入库之后存在出库记录，无法撤销");
            inventoryLogRepository.delete(log);

            tidyInventory(log.getInventory());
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
            AssertionUtils.must(!inventory.isLocked(), "库存已被锁定，无法操作");
            AssertionUtils.must(inventory.getQuantity().getAvailableQty().compareTo(returnQty) >= 0, "可用数量不足");
            var log = InventoryLog.createReturnLog(inventory, InventoryLogOperation.MATERIAL_PURCHASE_RETURN, returnQty,
                materialPurchaseReturn.getId(), item.getId(), item.getPurchaseId(), item.getReceiptItemId());
            inventoryLogRepository.save(log);

            tidyInventory(inventory);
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
            inventoryLogRepository.delete(log);
            tidyInventory(log.getInventory());
        }
    }

    /**
     * 采购调拨库存
     */
    public void deductInventoryForTransfer(MaterialTransfer materialTransfer, Long inventoryId, BigDecimal transferQty) {
        AssertionUtils.must(transferQty.compareTo(BigDecimal.ZERO) > 0, "调拨数量不能小于0");
        var inventory = inventoryRepository.require(inventoryId);
        AssertionUtils.must(!inventory.isLocked(), "库存已被锁定，无法操作");
        AssertionUtils.must(inventory.getQuantity().getAvailableQty().compareTo(transferQty) >= 0, "可用数量不足");

        InventoryLog ctxLog = new InventoryLog();
        ctxLog.setMaterialTransferId(materialTransfer.getId());
        recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.OUT_PURCHASE_TRANSFER, transferQty, ctxLog);
    }

    /**
     * 采购调拨退回库存
     */
    public void cancelInventoryForTransfer(MaterialTransfer materialTransfer) {
        var inventory = inventoryRepository.require(materialTransfer.getInventoryId());
        AssertionUtils.must(!inventory.isLocked(), "库存已被锁定，无法操作");
        AssertionUtils.must(materialTransfer.getTransferQty() != null && materialTransfer.getTransferQty().compareTo(BigDecimal.ZERO) > 0, "操作数量必须大于0");

        var logs = inventoryLogRepository.findByWayAndOperationAndMaterialTransferId(
            InventoryLogWay.OUT, InventoryLogOperation.OUT_PURCHASE_TRANSFER, materialTransfer.getId());
        inventoryLogRepository.deleteAll(logs);
        tidyInventory(inventory);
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

    /**
     *  库存盘点
     */
    public void collateInventory(InventoryCollateOrder order) {
        if (order == null || order.getItems() == null) {
            return;
        }
        for (InventoryCollateOrderItem item : order.getItems()) {
            if (item.getInventoryId() == null) continue;
            var inventory = inventoryRepository.require(item.getInventoryId());
            BigDecimal newQuantity = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            //盘点数量为0，则不处理
            if (newQuantity.compareTo(BigDecimal.ZERO) <= 0) continue;
            var quantity = inventory.getQuantity().getAvailableQty();
            //盘点数量和库存数量相同，则不处理
            if (quantity.compareTo(newQuantity) == 0) continue;

            InventoryLog ctxLog = new InventoryLog();
            ctxLog.setInventoryCollateOrderId(order.getId());
            ctxLog.setInventoryCollateOrderItemId(item.getId());
            //todo 测试一下并发操作 quantity.subtract(newQuantity)
            recordInventoryLog(inventory,
                quantity.compareTo(newQuantity) < 0 ? InventoryLogWay.IN : InventoryLogWay.OUT,
                InventoryLogOperation.COLLATE, quantity.subtract(newQuantity), ctxLog);
        }
    }

    /**
     * 样衣签收生效：按数量入库，库存类型 SAMPLE_GARMENT，按款记录
     */
    public void confirmSampleReceipt(SampleOrderReceipt receipt) {
        if (receipt == null || receipt.getQuantity() == null || receipt.getQuantity() <= 0) return;
        var order = receipt.getSampleOrder();
        var styleNo = order.getStyle().getCustomerStyleNo();
        var customer = order.getCustomer();
        var businessTime = receipt.getReceiptDate() != null ? receipt.getReceiptDate().atStartOfDay() : null;
        var qty = BigDecimal.valueOf(receipt.getQuantity());
        var ctx = InventoryCtx.forSampleOrderReceipt(order.getId(), receipt.getId(), styleNo, customer);
        var unit = InventoryUnit.sampleGarment(styleNo);
        var location = InventoryLocation.factory(null);
        var existing = inventoryRepository.findSampleGarmentByStyleNoAndCustomer(styleNo, customer.getId());
        InventoryLog ctxLog = new InventoryLog();
        ctxLog.setSampleOrderId(order.getId());
        ctxLog.setSampleOrderReceiptId(receipt.getId());
        if (existing.isPresent()) {
            recordInventoryLog(existing.get(), InventoryLogWay.IN, InventoryLogOperation.SAMPLE_GARMENT_RECEIPT, qty, ctxLog, businessTime);
        } else {
            var inventory = Inventory.create(ctx, unit, location, businessTime);
            inventoryRepository.save(inventory);
            recordInventoryLog(inventory, InventoryLogWay.IN, InventoryLogOperation.SAMPLE_GARMENT_RECEIPT, qty, ctxLog, businessTime);
        }
    }

    /**
     * 样衣签收撤销：删除该签收单产生的入库日志并整理库存
     */
    public void cancelSampleReceipt(SampleOrderReceipt receipt) {
        if (receipt == null || receipt.getId() == null) return;
        var logs = inventoryLogRepository.findByWayAndOperationAndSampleOrderReceiptId(InventoryLogWay.IN, InventoryLogOperation.SAMPLE_GARMENT_RECEIPT, receipt.getId());
        for (InventoryLog log : logs) {
            var inventory = inventoryRepository.require(log.getInventory().getId());
            inventory.validateCanCancel();
            var hasNewOutLog = inventoryLogRepository.hashNewLogAfter(log.getInventory().getId(), log.getId(), InventoryLogWay.OUT);
            AssertionUtils.mustNot(hasNewOutLog, "样衣入库后存在出库记录，无法撤销");
            inventoryLogRepository.delete(log);
            tidyInventory(log.getInventory());
        }
    }

    /**
     * 样衣领用出库：按款扣减库存
     */
    public void deductForSampleUsage(SampleUsage usage) {
        if (usage == null || usage.getQuantity() == null || usage.getQuantity() <= 0) return;
        var styleNo = usage.getStyle() != null ? usage.getStyle().getCustomerStyleNo() : null;
        AssertionUtils.must(styleNo != null, "款式不能为空");
        var qty = BigDecimal.valueOf(usage.getQuantity());
        var inventories = inventoryRepository.findSampleGarmentByStyleNo(styleNo);
        AssertionUtils.mustNot(CollectionUtils.isEmpty(inventories), "未找到对应的样衣库存");
        var totalAvailable = inventories.stream()
            .map(i -> i.getQuantity().getAvailableQty())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        AssertionUtils.must(totalAvailable.compareTo(qty) >= 0, "样衣库存可用数量不足");
        var ctxLog = new InventoryLog();
        ctxLog.setSampleUsageId(usage.getId());
        var remaining = qty;
        for (var inventory : inventories) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            AssertionUtils.must(!inventory.isLocked(), "库存已被锁定，无法操作");
            var available = inventory.getQuantity().getAvailableQty();
            var deduct = remaining.min(available);
            if (deduct.compareTo(BigDecimal.ZERO) > 0) {
                recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.SAMPLE_GARMENT_USAGE, deduct, ctxLog);
                remaining = remaining.subtract(deduct);
            }
        }
    }
    /**
     * 样衣领用撤销：删除该领用单产生的出库日志并整理库存
     */
    public void cancelSampleUsage(SampleUsage usage) {
        if (usage == null) return;
        var logs = inventoryLogRepository.findByWayAndOperationAndSampleUsageId(
            InventoryLogWay.OUT, InventoryLogOperation.SAMPLE_GARMENT_USAGE, usage.getId());
        for (InventoryLog log : logs) {
            inventoryLogRepository.delete(log);
            tidyInventory(log.getInventory());
        }
    }

    /**
     * 样衣交付生效：按数量出库，库存类型 SAMPLE_GARMENT，按款扣减
     */
    public void confirmSampleDelivery(SampleOrderDelivery delivery) {
        if (delivery == null || delivery.getQuantity() == null || delivery.getQuantity() <= 0) return;
        var order = delivery.getSampleOrder();
        var styleNo = order.getStyle().getCustomerStyleNo();
        var qty = BigDecimal.valueOf(delivery.getQuantity());
        var businessTime = delivery.getDeliveryDate() != null ? delivery.getDeliveryDate().atStartOfDay() : null;
        var inventories = inventoryRepository.findSampleGarmentByStyleNo(styleNo);
        AssertionUtils.mustNot(CollectionUtils.isEmpty(inventories), "未找到对应的样衣库存");
        var totalAvailable = inventories.stream()
            .map(i -> i.getQuantity().getAvailableQty())
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        AssertionUtils.must(totalAvailable.compareTo(qty) >= 0, "样衣库存可用数量不足");
        var ctxLog = new InventoryLog();
        ctxLog.setSampleOrderId(order.getId());
        ctxLog.setSampleOrderDeliveryId(delivery.getId());
        var remaining = qty;
        for (var inventory : inventories) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            AssertionUtils.must(!inventory.isLocked(), "库存已被锁定，无法操作");
            var available = inventory.getQuantity().getAvailableQty();
            var deduct = remaining.min(available);
            if (deduct.compareTo(BigDecimal.ZERO) > 0) {
                recordInventoryLog(inventory, InventoryLogWay.OUT, InventoryLogOperation.SAMPLE_GARMENT_DELIVERY, deduct, ctxLog, businessTime);
                remaining = remaining.subtract(deduct);
            }
        }
    }

    /**
     * 样衣交付撤销：删除该交付单产生的出库日志并整理库存
     */
    public void cancelSampleDelivery(SampleOrderDelivery delivery) {
        if (delivery == null || delivery.getId() == null) return;
        var logs = inventoryLogRepository.findByWayAndOperationAndSampleOrderDeliveryId(InventoryLogWay.OUT, InventoryLogOperation.SAMPLE_GARMENT_DELIVERY, delivery.getId());
        for (InventoryLog log : logs) {
            var inventory = inventoryRepository.require(log.getInventory().getId());
            inventory.validateCanCancel();
            var hasNewOutLog = inventoryLogRepository.hashNewLogAfter(log.getInventory().getId(), log.getId(), InventoryLogWay.OUT);
            AssertionUtils.mustNot(hasNewOutLog, "样衣出库后存在新的出库记录，无法撤销");
            inventoryLogRepository.delete(log);
            tidyInventory(log.getInventory());
        }
    }
}

