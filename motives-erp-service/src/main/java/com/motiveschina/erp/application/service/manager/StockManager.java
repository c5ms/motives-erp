package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrder;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderItem;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.inventory.transaction.StockTransaction;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionBiz;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionRepository;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionType;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturn;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnItem;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnItem;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 库存 V2 管理：基于 Stock / StockTransaction。库存数量由 sum(StockTransaction.changeQty) 得出，与 inventory 一致。
 */
@Component
@RequiredArgsConstructor
public class StockManager {

    private final StockRepository stockRepository;
    private final StockTransactionRepository stockTransactionRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;

    /**
     * 整理库存：按 sum(changeQty) 更新 Stock 数量与状态，空且无交易则删除
     */
    private void tidyStock(Stock stock) {
        var stockId = stock.getId();
        var totalQty = stockTransactionRepository.sumChangeQtyByStockId(stockId);
        stock.updateQuantity(totalQty);

        if (stock.isEmpty() && stockTransactionRepository.countByStockId(stockId) <= 0) {
            stockRepository.delete(stock);
            return;
        }
        var lastOut = stockTransactionRepository.findTopByStock_IdAndDirectionOrderByIdDesc(stockId, StockTransactionType.OUT);
        stock.updateStockOutTime(lastOut.map(StockTransaction::getTransactionTime).orElse(null));
        stockRepository.save(stock);
    }

    /**
     * 确认采购收料：按收料单条目创建/合并 Stock，记录入库交易，再 tidyStock 汇总数量
     */
    public void confirmMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null || CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }
        var businessTime = receipt.getReceiveDate() != null ? receipt.getReceiveDate().atStartOfDay() : null;

        for (MaterialPurchaseReceiptItem item : receipt.getItems()) {
            var purchaseSchedule = materialPurchaseScheduleRepository.require(item.getPurchaseId());
            var unitPrice = purchaseSchedule.getUnitPrice() != null ? purchaseSchedule.getUnitPrice() : BigDecimal.ZERO;
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;

            AssertionUtils.must(receiveQty.compareTo(BigDecimal.ZERO) > 0, "收料数量必须大于0");

            Long materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
            Long supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
            Long factoryId = item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null;

            var stockType = Stock.toStockType(purchaseSchedule.getPurpose());
            Optional<Stock> existingOpt = stockRepository.findForPurchaseReceipt(item.getPurchaseId(), stockType, materialId, supplierId, factoryId);

            Stock stock;
            if (existingOpt.isPresent()) {
                stock = existingOpt.get();
            } else {
                stock = Stock.createForPurchase(purchaseSchedule, item.getReceiveFactory(), unitPrice, businessTime);
                stockRepository.save(stock);
            }

            var transaction = StockTransaction.createPurchaseIn(stock, receipt, item, receiveQty);
            if (businessTime != null) {
                transaction.setTransactionTime(businessTime);
            }
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    /**
     * 确认采购退料：按退料单明细扣减对应 Stock，记录出库交易，再 tidyStock 汇总数量
     */
    public void confirmMaterialPurchaseReturn(MaterialPurchaseReturn purchaseReturn) {
        if (purchaseReturn == null || CollectionUtils.isEmpty(purchaseReturn.getItems())) {
            return;
        }
        var businessTime = purchaseReturn.getReturnDate() != null ? purchaseReturn.getReturnDate().atStartOfDay() : null;

        for (MaterialPurchaseReturnItem item : purchaseReturn.getItems()) {
            var returnQty = item.getReturnQty() != null ? item.getReturnQty() : BigDecimal.ZERO;
            if (returnQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var purchaseSchedule = materialPurchaseScheduleRepository.require(item.getPurchaseId());
            var stockType = Stock.toStockType(purchaseSchedule.getPurpose());
            Long materialId = item.getMaterial() != null ? item.getMaterial().getId() : null;
            Long supplierId = item.getSupplier() != null ? item.getSupplier().getId() : null;
            Long factoryId = item.getReceiveFactory() != null ? item.getReceiveFactory().getId() : null;

            Optional<Stock> existingOpt = stockRepository.findForPurchaseReceipt(
                item.getPurchaseId(), stockType, materialId, supplierId, factoryId);
            if (existingOpt.isEmpty()) {
                continue;
            }
            Stock stock = existingOpt.get();
            AssertionUtils.must(!Boolean.TRUE.equals(stock.getLocked()), "库存已被锁定，无法退料");
            AssertionUtils.must(stock.getQuantity() != null && stock.getQuantity().getAvailableQty() != null
                && stock.getQuantity().getAvailableQty().compareTo(returnQty) >= 0, "可用数量不足，无法退料");

            var transaction = StockTransaction.createPurchaseReturnOut(stock, purchaseReturn, item, returnQty);
            if (businessTime != null) {
                transaction.setTransactionTime(businessTime);
            }
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    /**
     * 取消采购退料：删除该退料单产生的出库交易，再 tidyStock 按 sum 重算数量
     */
    public void cancelMaterialPurchaseReturn(MaterialPurchaseReturn purchaseReturn) {
        if (purchaseReturn == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndPurchaseReturn_Id(
            StockTransactionType.OUT, StockTransactionBiz.MATERIAL_PURCHASE_RETURN, purchaseReturn.getId());
        if (CollectionUtils.isEmpty(logs)) {
            return;
        }
        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    /**
     * 取消采购收料：删除该收料单产生的入库交易，再 tidyStock 按 sum 重算数量
     */
    public void cancelMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndPurchaseReceipt_Id(
            StockTransactionType.IN, StockTransactionBiz.MATERIAL_PURCHASE_RECEIPT, receipt.getId());

        AssertionUtils.must(CollectionUtils.isNotEmpty(logs), "未查询到对应的收料记录，不能取消收料");

        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stock.validateCanCancel();

            boolean hasNewOut = stockTransactionRepository.hasOutTransactionAfter(stock.getId(), tx.getId());
            AssertionUtils.mustNot(hasNewOut, "物料在入库之后存在出库记录，无法撤销");

            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    /**
     * 确认库存 v2 调拨单：按调拨计划从源 Stock 出库
     */
    public void confirmStockTransferOrder(StockTransferOrder stockTransferOrder) {
        if (stockTransferOrder == null || stockTransferOrder.getId() == null) {
            return;
        }
        var schedules = materialTransferScheduleRepository.findByStockTransferOrder_Id(stockTransferOrder.getId());
        if (CollectionUtils.isEmpty(schedules)) {
            return;
        }
        for (MaterialTransferSchedule materialTransfer : schedules) {
            if (materialTransfer.getStockId() == null || materialTransfer.getTransferQty() == null
                || materialTransfer.getTransferQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            confirmTransfer(materialTransfer);
        }
    }

    /**
     * 调拨确认：源 Stock 出库，目标工厂查/建库存并入库
     */
    public void confirmTransfer(MaterialTransferSchedule materialTransfer) {
        if (materialTransfer == null || materialTransfer.getStockId() == null || materialTransfer.getTransferQty() == null
            || materialTransfer.getTransferQty().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        var sourceStock = stockRepository.require(materialTransfer.getStockId());
        var transferQty = materialTransfer.getTransferQty();
        AssertionUtils.must(!Boolean.TRUE.equals(sourceStock.getLocked()), "库存已被锁定，无法调拨");
        AssertionUtils.must(sourceStock.getQuantity() != null && sourceStock.getQuantity().getAvailableQty() != null
            && sourceStock.getQuantity().getAvailableQty().compareTo(transferQty) >= 0,
            "调拨扣减失败：源库存可用数量不足，stockId=%s 需数量=%s".formatted(sourceStock.getId(), transferQty));

        Factory receiveFactory = materialTransfer.getReceiveFactory();
        AssertionUtils.must(receiveFactory != null, "调拨计划缺少收料工厂");

        var transferOrder = materialTransfer.getStockTransferOrder();
        var businessTime = LocalDateTime.now();

        var outTx = StockTransaction.createTransferOut(sourceStock, transferOrder, materialTransfer, transferQty);
        outTx.setTransactionTime(businessTime);
        stockTransactionRepository.save(outTx);
        tidyStock(sourceStock);

        Long materialId = sourceStock.getMaterial() != null ? sourceStock.getMaterial().getId() : null;
        Long supplierId = sourceStock.getSupplier() != null ? sourceStock.getSupplier().getId() : null;
        Long bulkOrderId = sourceStock.getBulkOrder() != null ? sourceStock.getBulkOrder().getId() : null;
        Long customerId = sourceStock.getCustomer() != null ? sourceStock.getCustomer().getId() : null;
        AssertionUtils.must(materialId != null && supplierId != null, "源库存缺少物料或供应商信息");

        Stock destStock = stockRepository.findForTransferReceive(
            receiveFactory.getId(), materialId, supplierId, sourceStock.getStockType(), bulkOrderId, customerId)
            .orElseGet(() -> {
                var newStock = Stock.createForTransferReceive(sourceStock, materialTransfer, receiveFactory, businessTime);
                return stockRepository.save(newStock);
            });

        var inTx = StockTransaction.createTransferIn(destStock, transferOrder, materialTransfer, transferQty, businessTime);
        stockTransactionRepository.save(inTx);
        tidyStock(destStock);
    }

    /**
     * 撤销单条调拨计划：删除该计划产生的出库与入库交易
     */
    public void cancelTransfer(MaterialTransferSchedule materialTransfer) {
        if (materialTransfer == null || materialTransfer.getId() == null) {
            return;
        }
        var outLogs = stockTransactionRepository.findByDirectionAndBizAndMaterialTransfer_Id(
            StockTransactionType.OUT, StockTransactionBiz.MATERIAL_TRANSFER, materialTransfer.getId());
        for (StockTransaction tx : outLogs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
        var inLogs = stockTransactionRepository.findByDirectionAndBizAndMaterialTransfer_Id(
            StockTransactionType.IN, StockTransactionBiz.MATERIAL_TRANSFER, materialTransfer.getId());
        for (StockTransaction tx : inLogs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    /**
     * 撤销库存 v2 调拨单：删除该调拨单产生的出库与入库交易，按 sum 重算源/目标库存数量
     */
    public void cancelStockTransferOrder(StockTransferOrder stockTransferOrder) {
        if (stockTransferOrder == null || stockTransferOrder.getId() == null) {
            return;
        }
        var outLogs = stockTransactionRepository.findByDirectionAndBizAndStockTransferOrder_Id(
            StockTransactionType.OUT, StockTransactionBiz.MATERIAL_TRANSFER, stockTransferOrder.getId());
        for (StockTransaction tx : outLogs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
        var inLogs = stockTransactionRepository.findByDirectionAndBizAndStockTransferOrder_Id(
            StockTransactionType.IN, StockTransactionBiz.MATERIAL_TRANSFER, stockTransferOrder.getId());
        for (StockTransaction tx : inLogs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    // ==================== 盘点 ====================

    /**
     * 盘点：仅处理 stockId 非空的明细，按当前数量与盘点数量差值记 IN/OUT
     */
    public void collateInventory(StockCollateOrder order) {
        if (order == null || CollectionUtils.isEmpty(order.getItems())) {
            return;
        }
        var businessTime = LocalDateTime.now();
        for (StockCollateOrderItem item : order.getItems()) {
            if (item.getStockId() == null) {
                continue;
            }
            var stock = stockRepository.findById(item.getStockId()).orElse(null);
            if (stock == null) {
                continue;
            }
            BigDecimal newQty = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            if (newQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal currentQty = stock.getQuantity() != null && stock.getQuantity().getAvailableQty() != null
                ? stock.getQuantity().getAvailableQty() : BigDecimal.ZERO;
            if (currentQty.compareTo(newQty) == 0) {
                continue;
            }
            BigDecimal changeQty = newQty.subtract(currentQty);
            var transaction = StockTransaction.createCollate(stock, order, item, changeQty, businessTime);
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    // ==================== 样衣 ====================

    /**
     * 样衣签收生效：按款+客户查/建 Stock(SAMPLE_GARMENT)，记 IN
     */
    public void confirmSampleReceipt(SampleOrderReceipt receipt) {
        if (receipt == null || receipt.getQuantity() == null || receipt.getQuantity() <= 0) {
            return;
        }
        var order = receipt.getSampleOrder();
        Style style = order != null ? order.getStyle() : null;
        Customer customer = order != null ? order.getCustomer() : null;
        AssertionUtils.must(style != null, "样衣签收需关联款式");
        var qty = BigDecimal.valueOf(receipt.getQuantity());
        var businessTime = receipt.getReceiptDate() != null ? receipt.getReceiptDate().atStartOfDay() : null;
        Long customerId = customer != null ? customer.getId() : null;
        Optional<Stock> existingOpt = stockRepository.findSampleGarmentByStyleIdAndCustomerId(style.getId(), customerId);
        Stock stock;
        if (existingOpt.isPresent()) {
            stock = existingOpt.get();
        } else {
            stock = Stock.createForSampleReceipt(order, receipt, style, customer, businessTime);
            stockRepository.save(stock);
        }
        var transaction = StockTransaction.createSampleReceiptIn(stock, receipt, qty, businessTime);
        stockTransactionRepository.save(transaction);
        tidyStock(stock);
    }

    /**
     * 样衣签收撤销：删除该签收单的 IN 交易，校验该 stock 之后无 OUT
     */
    public void cancelSampleReceipt(SampleOrderReceipt receipt) {
        if (receipt == null || receipt.getId() == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndSampleOrderReceipt_Id(
            StockTransactionType.IN, StockTransactionBiz.SAMPLE_GARMENT_RECEIPT, receipt.getId());
        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stock.validateCanCancel();
            boolean hasOutAfter = stockTransactionRepository.hasOutTransactionAfter(stock.getId(), tx.getId());
            AssertionUtils.mustNot(hasOutAfter, "样衣入库后存在出库记录，无法撤销");
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    /**
     * 样衣领用出库：按款查样衣 Stock，按可用量扣减，记 OUT
     */
    public void deductForSampleUsage(SampleUsage usage) {
        if (usage == null || usage.getQuantity() == null || usage.getQuantity() <= 0) {
            return;
        }
        var style = usage.getStyle();
        AssertionUtils.must(style != null, "款式不能为空");
        var qty = BigDecimal.valueOf(usage.getQuantity());
        List<Stock> stocks = stockRepository.findSampleGarmentByStyleId(style.getId());
        AssertionUtils.mustNot(CollectionUtils.isEmpty(stocks), "未找到对应的样衣库存");
        BigDecimal totalAvailable = stocks.stream()
            .map(s -> s.getQuantity() != null && s.getQuantity().getAvailableQty() != null ? s.getQuantity().getAvailableQty() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        AssertionUtils.must(totalAvailable.compareTo(qty) >= 0, "样衣库存可用数量不足");
        BigDecimal remaining = qty;
        for (Stock stock : stocks) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            AssertionUtils.must(!Boolean.TRUE.equals(stock.getLocked()), "库存已被锁定，无法操作");
            BigDecimal available = stock.getQuantity() != null ? stock.getQuantity().getAvailableQty() : BigDecimal.ZERO;
            if (available == null) available = BigDecimal.ZERO;
            BigDecimal deduct = remaining.min(available);
            if (deduct.compareTo(BigDecimal.ZERO) > 0) {
                var transaction = StockTransaction.createSampleUsageOut(stock, usage, deduct);
                stockTransactionRepository.save(transaction);
                tidyStock(stock);
                remaining = remaining.subtract(deduct);
            }
        }
    }

    /**
     * 样衣领用撤销：删除该领用单的 OUT 交易，tidyStock
     */
    public void cancelSampleUsage(SampleUsage usage) {
        if (usage == null || usage.getId() == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndSampleUsage_Id(
            StockTransactionType.OUT, StockTransactionBiz.SAMPLE_GARMENT_USAGE, usage.getId());
        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    /**
     * 样衣交付生效：按款查样衣 Stock，扣减记 OUT
     */
    public void confirmSampleDelivery(SampleOrderDelivery delivery) {
        if (delivery == null || delivery.getQuantity() == null || delivery.getQuantity() <= 0) {
            return;
        }
        var order = delivery.getSampleOrder();
        AssertionUtils.must(order != null, "样衣交付需关联打样单");
        var style = order.getStyle();
        AssertionUtils.must(style != null, "样衣交付需关联款式");
        var qty = BigDecimal.valueOf(delivery.getQuantity());
        var businessTime = delivery.getDeliveryDate() != null ? delivery.getDeliveryDate().atStartOfDay() : null;
        List<Stock> stocks = stockRepository.findSampleGarmentByStyleId(style.getId());
        AssertionUtils.mustNot(CollectionUtils.isEmpty(stocks), "未找到对应的样衣库存");
        BigDecimal totalAvailable = stocks.stream()
            .map(s -> s.getQuantity() != null && s.getQuantity().getAvailableQty() != null ? s.getQuantity().getAvailableQty() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        AssertionUtils.must(totalAvailable.compareTo(qty) >= 0, "样衣库存可用数量不足");
        BigDecimal remaining = qty;
        for (Stock stock : stocks) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            AssertionUtils.must(!Boolean.TRUE.equals(stock.getLocked()), "库存已被锁定，无法操作");
            BigDecimal available = stock.getQuantity() != null ? stock.getQuantity().getAvailableQty() : BigDecimal.ZERO;
            if (available == null) available = BigDecimal.ZERO;
            BigDecimal deduct = remaining.min(available);
            if (deduct.compareTo(BigDecimal.ZERO) > 0) {
                var transaction = StockTransaction.createSampleDeliveryOut(stock, delivery, deduct, businessTime);
                stockTransactionRepository.save(transaction);
                tidyStock(stock);
                remaining = remaining.subtract(deduct);
            }
        }
    }

    /**
     * 样衣交付撤销：删除该交付单的 OUT 交易，校验后 tidyStock
     */
    public void cancelSampleDelivery(SampleOrderDelivery delivery) {
        if (delivery == null || delivery.getId() == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndSampleOrderDelivery_Id(
            StockTransactionType.OUT, StockTransactionBiz.SAMPLE_GARMENT_DELIVERY, delivery.getId());
        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stock.validateCanCancel();
            boolean hasOutAfter = stockTransactionRepository.hasOutTransactionAfter(stock.getId(), tx.getId());
            AssertionUtils.mustNot(hasOutAfter, "样衣出库后存在新的出库记录，无法撤销");
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    // ==================== 工厂核料 ====================

    /**
     * 工厂核料：按 item.stockId 查 Stock，校验可用量，记 OUT
     */
    public void confirmProductionMaterialReturn(ProductionMaterialReturn doc) {
        if (doc == null || CollectionUtils.isEmpty(doc.getItems())) {
            return;
        }
        for (ProductionMaterialReturnItem item : doc.getItems()) {
            if (item.getStockId() == null) {
                continue;
            }
            var stock = stockRepository.findById(item.getStockId()).orElse(null);
            if (stock == null) {
                continue;
            }
            BigDecimal qty = item.getActualConsumeQty() != null ? item.getActualConsumeQty() : BigDecimal.ZERO;
            if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            AssertionUtils.must(!Boolean.TRUE.equals(stock.getLocked()), "库存已被锁定，无法操作");
            AssertionUtils.must(stock.getQuantity() != null && stock.getQuantity().getAvailableQty() != null
                && stock.getQuantity().getAvailableQty().compareTo(qty) >= 0, "可用数量不足");
            var transaction = StockTransaction.createProductionMaterialReturnOut(stock, doc, item, qty);
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    /**
     * 工厂核料撤销：删除该退料单的 OUT 交易，tidyStock
     */
    public void cancelProductionMaterialReturn(ProductionMaterialReturn doc) {
        if (doc == null || doc.getId() == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndProductionReturn_Id(
            StockTransactionType.OUT, StockTransactionBiz.PRODUCTION_MATERIAL_RETURN, doc.getId());
        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

}
