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
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.utils.AssertionUtils;

import cn.hutool.core.util.NumberUtil;

import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StockManager {

    private final StockRepository stockRepository;
    private final StockTransactionRepository stockTransactionRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;

    private void tidyStock(Stock stock) {
        var stockId = stock.getId();
        var totalQty = stockTransactionRepository.sumChangeQtyByStockId(stockId);
        stock.updateQuantity(totalQty);

        if (stock.isEmpty() && stockTransactionRepository.countByStockId(stockId) <= 0) {
            stockRepository.delete(stock);
            return;
        }
        var lastOut = stockTransactionRepository.findTopByStock_IdAndDirectionOrderByIdDesc(stockId, StockTransactionType.OUT);
        stock.setStockOutTime(lastOut.map(StockTransaction::getTransactionTime).orElse(null));
        stockRepository.save(stock);
    }

    public void confirmMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null || CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }

        LocalDate batchDate = receipt.getBatchDate() != null ? receipt.getBatchDate() : LocalDate.now();

        for (MaterialPurchaseReceiptItem item : receipt.getItems()) {
            BigDecimal receiveQty = item.getReceiveQty();
            if (receiveQty == null || receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal unitPrice = item.getContractUnitPrice();

            AssertionUtils.must(receiveQty.compareTo(BigDecimal.ZERO) > 0, "收料数量必须大于 0");

            if (item.getContractEntry() == null || !item.getContractEntry().isPrepareMaterial()) {
                continue;
            }
            var schedules = materialPurchaseScheduleRepository.findByContractEntryId(item.getContractEntry().getId());
            var schedule = schedules.stream()
                .filter(s -> s.getMaterial() != null && item.getMaterial() != null && s.getMaterial().hasTheSameId(item.getMaterial()))
                .findFirst()
                .orElse(null);

            AssertionUtils.must(schedule != null, "找不到对应的采购计划");
            AssertionUtils.must(schedule.getPurpose() != null, "采购计划缺少备料用途");

            Stock stock = Stock.createForPurchase(schedule, item.getReceiveFactory(), unitPrice, batchDate.atStartOfDay());
            stockRepository.save(stock);

            StockTransaction transaction = StockTransaction.in(stock, StockTransactionBiz.MATERIAL_PURCHASE_RECEIPT, receiveQty, batchDate);
            transaction.setPurchaseReceipt(receipt);
            transaction.setPurchaseReceiptItem(item);
            if (item.getProductionSchedule() != null) {
                transaction.setProductionSchedule(item.getProductionSchedule());
            }
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    public void cancelMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        if (receipt == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndPurchaseReceipt_Id(StockTransactionType.IN, StockTransactionBiz.MATERIAL_PURCHASE_RECEIPT, receipt.getId());

        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stock.validateCanCancel();

            boolean hasNewOut = stockTransactionRepository.hasOutTransactionAfter(stock.getId(), tx.getId());
            AssertionUtils.mustNot(hasNewOut, "物料在入库之后存在出库记录，无法撤销");

            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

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
        var stockInTime = LocalDateTime.now();

        var outTx = StockTransaction.out(sourceStock, StockTransactionBiz.MATERIAL_TRANSFER, transferQty);
        outTx.setStockTransferOrder(transferOrder);
        outTx.setMaterialTransfer(materialTransfer);
        stockTransactionRepository.save(outTx);
        tidyStock(sourceStock);

        Long materialId = sourceStock.getMaterial() != null ? sourceStock.getMaterial().getId() : null;
        Long supplierId = sourceStock.getSupplier() != null ? sourceStock.getSupplier().getId() : null;
        AssertionUtils.must(materialId != null && supplierId != null, "源库存缺少物料或供应商信息");

        var destStock = Stock.createForTransferReceive(sourceStock, materialTransfer, receiveFactory, stockInTime);
        stockRepository.save(destStock);

        var inTx = StockTransaction.in(destStock, StockTransactionBiz.MATERIAL_TRANSFER, transferQty);
        inTx.setStockTransferOrder(transferOrder);
        inTx.setMaterialTransfer(materialTransfer);
        stockTransactionRepository.save(inTx);
        tidyStock(destStock);

    }

    public void cancelTransfer(MaterialTransferSchedule materialTransfer) {
        if (materialTransfer == null || materialTransfer.getId() == null) {
            return;
        }
        var outLogs = stockTransactionRepository.findByDirectionAndBizAndMaterialTransfer_Id(StockTransactionType.OUT, StockTransactionBiz.MATERIAL_TRANSFER, materialTransfer.getId());
        for (StockTransaction tx : outLogs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
        var inLogs = stockTransactionRepository.findByDirectionAndBizAndMaterialTransfer_Id(StockTransactionType.IN, StockTransactionBiz.MATERIAL_TRANSFER, materialTransfer.getId());
        for (StockTransaction tx : inLogs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    public void collateInventory(StockCollateOrder order) {
        if (order == null || CollectionUtils.isEmpty(order.getItems())) {
            return;
        }
        LocalDate businessDate = order.getActualEndDate() != null ? order.getActualEndDate() : order.getPlanEndDate();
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
            StockTransaction transaction = changeQty.compareTo(BigDecimal.ZERO) >= 0
                ? StockTransaction.in(stock, StockTransactionBiz.COLLATE, changeQty, businessDate)
                : StockTransaction.out(stock, StockTransactionBiz.COLLATE, changeQty.abs(), businessDate);
            transaction.setCollateOrder(order);
            transaction.setCollateOrderItem(item);
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    public void processProductionReturn(ProductionMaterialReturn returnDoc, List<ProductionMaterialRequest> requests) {
        if (returnDoc == null || CollectionUtils.isEmpty(requests)) {
            return;
        }
        LocalDate businessDate = LocalDate.now();

        for (ProductionMaterialRequest request : requests) {
            BigDecimal actualRemainQty = request.getActualRemainQty() != null ? request.getActualRemainQty() : BigDecimal.ZERO;
            // 生成余料库存
            if (NumberUtil.isGreater(actualRemainQty, BigDecimal.ZERO)) {
                Stock leftoverStock = Stock.createForLeftover(request, LocalDateTime.now());
                stockRepository.save(leftoverStock);
                var inTx = StockTransaction.in(leftoverStock, StockTransactionBiz.PRODUCTION_MATERIAL_RETURN, actualRemainQty, businessDate);
                inTx.setProductionReturn(returnDoc);
                stockTransactionRepository.save(inTx);
                tidyStock(leftoverStock);
            }
        }
    }

    public void revokeProductionReturn(ProductionMaterialReturn returnDoc) {
        if (returnDoc == null || returnDoc.getId() == null) {
            return;
        }
        
        // 撤销 IN 交易（扣除生成的余料库存）
        List<StockTransaction> inTransactions = stockTransactionRepository.findByDirectionAndBizAndProductionReturn_Id(
                StockTransactionType.IN, StockTransactionBiz.PRODUCTION_MATERIAL_RETURN, returnDoc.getId());
        for (StockTransaction inTx : inTransactions) {
            var stock = inTx.getStock();
            var rollbackOutTx = StockTransaction.out(stock, StockTransactionBiz.PRODUCTION_MATERIAL_RETURN, inTx.getChangeQty().abs(), inTx.getBusinessDate());
            rollbackOutTx.setProductionReturn(returnDoc);
            stockTransactionRepository.save(rollbackOutTx);
            tidyStock(stock);
        }
    }

    public void confirmSampleReceipt(SampleOrderReceipt receipt) {
        if (receipt == null || receipt.getQuantity() == null || receipt.getQuantity() <= 0) {
            return;
        }
        var order = receipt.getSampleOrder();
        Style style = order != null ? order.getStyle() : null;
        Customer customer = order != null ? order.getCustomer() : null;
        AssertionUtils.must(style != null, "样衣签收需关联款式");
        var qty = BigDecimal.valueOf(receipt.getQuantity());
        LocalDate businessDate = receipt.getReceiptDate();
        var stockInTime = businessDate != null ? businessDate.atStartOfDay() : null;
        Long customerId = customer != null ? customer.getId() : null;
        Optional<Stock> existingOpt = stockRepository.findSampleGarmentByStyleIdAndCustomerId(style.getId(), customerId);
        Stock stock;
        if (existingOpt.isPresent()) {
            stock = existingOpt.get();
        } else {
            stock = Stock.createForSampleReceipt(order, receipt, style, customer, stockInTime);
            stockRepository.save(stock);
        }
        var transaction = StockTransaction.in(stock, StockTransactionBiz.SAMPLE_GARMENT_RECEIPT, qty, businessDate);
        transaction.setSampleOrder(receipt.getSampleOrder());
        transaction.setSampleOrderReceipt(receipt);
        stockTransactionRepository.save(transaction);
        tidyStock(stock);
    }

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

    public void confirmSampleUsage(SampleUsage usage) {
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
                var transaction = StockTransaction.out(stock, StockTransactionBiz.SAMPLE_GARMENT_USAGE, deduct);
                transaction.setSampleUsage(usage);
                stockTransactionRepository.save(transaction);
                tidyStock(stock);
                remaining = remaining.subtract(deduct);
            }
        }
    }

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

    public void confirmSampleDelivery(SampleOrderDelivery delivery) {
        if (delivery == null || delivery.getQuantity() == null || delivery.getQuantity() <= 0) {
            return;
        }
        var order = delivery.getSampleOrder();
        AssertionUtils.must(order != null, "样衣交付需关联打样单");
        var style = order.getStyle();
        AssertionUtils.must(style != null, "样衣交付需关联款式");
        var qty = BigDecimal.valueOf(delivery.getQuantity());
        LocalDate businessDate = delivery.getDeliveryDate();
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
                var transaction = StockTransaction.out(stock, StockTransactionBiz.SAMPLE_GARMENT_DELIVERY, deduct, businessDate);
                transaction.setSampleOrder(delivery.getSampleOrder());
                transaction.setSampleOrderDelivery(delivery);
                stockTransactionRepository.save(transaction);
                tidyStock(stock);
                remaining = remaining.subtract(deduct);
            }
        }
    }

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
}