package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.develop.delivery.SampleOrderDelivery;
import com.motiveschina.erp.domain.develop.receive.SampleOrderReceipt;
import com.motiveschina.erp.domain.develop.usage.SampleUsage;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrder;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderItem;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrow;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentBorrowItem;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInbound;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutbound;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundItem;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.inventory.transaction.StockTransaction;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionBiz;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionRepository;
import com.motiveschina.erp.domain.inventory.transaction.StockTransactionType;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleStatus;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 库存管理器
 * 职责：库存交易管理（入库/出库/调拨）、库存盘点、样衣库存
 */
@Component
@RequiredArgsConstructor
public class StockManager {

    private final StockRepository stockRepository;
    private final StockTransactionRepository stockTransactionRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;

    // ==================== 库存整理 ====================

    /**
     * 整理库存余额
     * <p>
     * 场景：每次库存交易后重算余额、更新出库时间
     * <br>
     * 流程：汇总交易变更 → 更新余额 → 清理空库存（无交易记录）
     * </p>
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
        stock.setStockOutTime(lastOut.map(StockTransaction::getTransactionTime).orElse(null));
        stockRepository.save(stock);
    }

    // ==================== 采购收料 ====================

    /**
     * 确认采购收料入库
     * <p>
     * 场景：采购收料确认时，为备料物料创建库存和入库交易
     * <br>
     * 流程：遍历收料明细 → 匹配采购计划 → 创建库存 → 创建入库交易 → 整理余额
     * </p>
     */
    public void confirmMaterialReceipt(MaterialReceipt receipt) {
        if (receipt == null || CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }

        LocalDate batchDate = receipt.getBatchDate() != null ? receipt.getBatchDate() : LocalDate.now();

        for (MaterialBatch item : receipt.getItems()) {
            BigDecimal receiveQty = item.getReceiveQty();
            // 规则：收料数量 > 0 才创建库存
            if (receiveQty == null || receiveQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal unitPrice = item.getContractUnitPrice();

            AssertionUtils.must(receiveQty.compareTo(BigDecimal.ZERO) > 0, "收料数量必须大于 0");

            // 规则：仅处理备料类型的合同明细
            if (item.getPurchaseOrderEntry() == null || !item.getPurchaseOrderEntry().isPrepareMaterial()) {
                continue;
            }
            var schedules = materialPurchaseScheduleRepository.findByPurchaseOrderEntryId(item.getPurchaseOrderEntry().getId());
            var schedule = schedules.stream()
                .filter(s -> s.getMaterial() != null && item.getMaterial() != null && s.getMaterial().hasTheSameId(item.getMaterial()))
                .findFirst()
                .orElse(null);

            AssertionUtils.mustNotNull(schedule, "找不到对应的采购计划");
            AssertionUtils.mustNotNull(schedule.getPurpose(), "采购计划缺少备料用途");

            Stock stock = Stock.createForPurchase(schedule, item.getReceiveFactory(), unitPrice, batchDate.atStartOfDay());
            stockRepository.save(stock);

            StockTransaction transaction = StockTransaction.in(stock, StockTransactionBiz.MATERIAL_PURCHASE_RECEIPT, receiveQty, batchDate);
            transaction.setMaterialReceipt(receipt);
            transaction.setMaterialBatch(item);
            if (item.getProductionSchedule() != null) {
                transaction.setProductionSchedule(item.getProductionSchedule());
            }
            stockTransactionRepository.save(transaction);
            tidyStock(stock);
        }
    }

    /**
     * 撤销采购收料入库
     * <p>
     * 场景：采购收料撤销时，删除入库交易
     * <br>
     * 前置条件：入库后无出库记录
     * </p>
     */
    public void cancelMaterialReceipt(MaterialReceipt receipt) {
        if (receipt == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndMaterialReceipt_Id(StockTransactionType.IN, StockTransactionBiz.MATERIAL_PURCHASE_RECEIPT, receipt.getId());

        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stock.validateCanCancel();

            boolean hasNewOut = stockTransactionRepository.hasOutTransactionAfter(stock.getId(), tx.getId());
            AssertionUtils.mustNot(hasNewOut, "物料在入库之后存在出库记录，无法撤销");

            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    // ==================== 库存调拨 ====================

    /**
     * 为调拨计划锁定源库存
     * <p>
     * 场景：调拨计划创建时锁定源库存，防止重复调拨
     * <br>
     * 流程：校验库存可锁定 → 锁定数量 → 保存库存
     * </p>
     */
    public void lockForTransfer(MaterialTransferSchedule schedule) {
        if (schedule == null || schedule.getStockId() == null || schedule.getTransferQty() == null) {
            return;
        }
        var stock = stockRepository.require(schedule.getStockId());
        var lockQty = schedule.getTransferQty();
        // 规则：locked=false 且 availableQty >= transferQty
        stock.validateCanLock(lockQty);
        stock.getQuantity().lock(lockQty);
        stockRepository.save(stock);
    }

    /**
     * 解锁调拨计划锁定的源库存
     * 场景：调拨计划删除或撤销时解锁源库存
     * 流程：解锁数量 → 保存库存
     */
    public void unlockTransfer(MaterialTransferSchedule schedule) {
        if (schedule == null || schedule.getStockId() == null || schedule.getTransferQty() == null) {
            return;
        }
        var stock = stockRepository.findById(schedule.getStockId()).orElse(null);
        if (stock == null || stock.getQuantity() == null) {
            return;
        }
        var unlockQty = schedule.getTransferQty();
        stock.getQuantity().unlock(unlockQty);
        stockRepository.save(stock);
    }

    /**
     * 确认调拨单
     * <p>
     * 场景：调拨单确认时，执行所有调拨计划（库存出入库）
     * </p>
     */
    public void confirmStockTransferOrder(StockTransferOrder stockTransferOrder) {
        if (stockTransferOrder == null || stockTransferOrder.getId() == null) {
            return;
        }
        var schedules = materialTransferScheduleRepository.findByStockTransferOrder_Id(stockTransferOrder.getId());
        if (CollectionUtils.isEmpty(schedules)) {
            return;
        }

        for (MaterialTransferSchedule schedule : schedules) {
            if (schedule.getStockId() == null || schedule.getTransferQty() == null
                || schedule.getTransferQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            confirmTransfer(schedule);
        }
    }

    /**
     * 撤销调拨单
     * <p>
     * 场景：调拨单撤销时，删除所有出库和入库交易，状态变为 ORDER_DRAFT
     * </p>
     */
    public void cancelStockTransferOrder(StockTransferOrder stockTransferOrder) {
        if (stockTransferOrder == null || stockTransferOrder.getId() == null) {
            return;
        }

        var schedules = materialTransferScheduleRepository.findByStockTransferOrder_Id(stockTransferOrder.getId());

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

        for (var schedule : schedules) {
            schedule.setTransferStatus(MaterialTransferScheduleStatus.ORDER_DRAFT);
            lockForTransfer(schedule);
        }

        materialTransferScheduleRepository.saveAll(schedules);
    }

    /**
     * 执行单笔调拨
     * <p>
     * 场景：调拨单确认时，执行单个调拨计划
     * <br>
     * 流程：锁定检查 → 源库存出库 → 目标库存入库
     * </p>
     */
    public void confirmTransfer(MaterialTransferSchedule materialTransfer) {
        if (materialTransfer == null || materialTransfer.getStockId() == null || materialTransfer.getTransferQty() == null
            || materialTransfer.getTransferQty().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        var sourceStock = stockRepository.require(materialTransfer.getStockId());
        var transferQty = materialTransfer.getTransferQty();
        // 规则：源库存不可锁定
        AssertionUtils.must(!Boolean.TRUE.equals(sourceStock.getLocked()), "库存已被锁定，无法调拨");
        // 规则：源库存可用数量 ≥ 调拨数量
        AssertionUtils.must(sourceStock.getQuantity() != null && sourceStock.getQuantity().getAvailableQty() != null
                && sourceStock.getQuantity().getAvailableQty().compareTo(transferQty) >= 0,
            "调拨扣减失败：源库存可用数量不足，stockId=%s 需数量=%s".formatted(sourceStock.getId(), transferQty));

        Factory receiveFactory = materialTransfer.getReceiveFactory();
        AssertionUtils.mustNotNull(receiveFactory, "调拨计划缺少收料工厂");

        var transferOrder = materialTransfer.getStockTransferOrder();
        var stockInTime = LocalDateTime.now();

        var outTx = StockTransaction.out(sourceStock, StockTransactionBiz.MATERIAL_TRANSFER, transferQty);
        outTx.setStockTransferOrder(transferOrder);
        outTx.setMaterialTransfer(materialTransfer);
        stockTransactionRepository.save(outTx);
        tidyStock(sourceStock);

        Long materialId = sourceStock.getMaterial() != null ? sourceStock.getMaterial().getId() : null;
        Long supplierId = sourceStock.getSupplier() != null ? sourceStock.getSupplier().getId() : null;
        AssertionUtils.mustNotNull(materialId, "源库存缺少物料信息");
        AssertionUtils.mustNotNull(supplierId, "源库存缺少供应商信息");

        var destStock = Stock.createForTransferReceive(sourceStock, materialTransfer, receiveFactory, stockInTime);
        stockRepository.save(destStock);

        var inTx = StockTransaction.in(destStock, StockTransactionBiz.MATERIAL_TRANSFER, transferQty);
        inTx.setStockTransferOrder(transferOrder);
        inTx.setMaterialTransfer(materialTransfer);
        stockTransactionRepository.save(inTx);
        tidyStock(destStock);

    }

    /**
     * 撤销单笔调拨
     * <p>
     * 场景：调拨计划撤销时，删除出库和入库交易
     * </p>
     */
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

    // ==================== 库存盘点 ====================

    /**
     * 执行盘点
     * <p>
     * 场景：盘点单确认时，调整库存到盘点数量
     * <br>
     * 流程：遍历盘点明细 → 计算差额 → 创建调整交易
     * </p>
     */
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

    // ==================== 生产退料 ====================

    /**
     * 处理生产退料
     * <p>
     * 场景：生产退料确认时，为余料创建库存
     * <br>
     * 流程：遍历退料请求 → 创建余料库存 → 创建入库交易
     * </p>
     */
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

    /**
     * 撤销生产退料
     * <p>
     * 场景：生产退料撤销时，扣除余料库存
     * <br>
     * 流程：查询入库交易 → 创建反向出库交易 → 整理余额
     * </p>
     */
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

    // ==================== 样衣签收 ====================

    /**
     * 确认样衣签收入库
     * <p>
     * 场景：样衣签收确认时，创建样衣库存
     * <br>
     * 流程：查找现有库存（同款式同客户） → 无则创建 → 创建入库交易
     * </p>
     */
    public void confirmSampleReceipt(SampleOrderReceipt receipt) {
        if (receipt == null || receipt.getQuantity() == null || receipt.getQuantity() <= 0) {
            return;
        }
        var order = receipt.getSampleOrder();
        Style style = order != null ? order.getStyle() : null;
        Customer customer = order != null ? order.getCustomer() : null;
        AssertionUtils.mustNotNull(style, "样衣签收需关联款式");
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

    /**
     * 撤销样衣签收入库
     * <p>
     * 场景：样衣签收撤销时，删除入库交易
     * <br>
     * 前置条件：入库后无出库记录
     * </p>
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
     * 撤销样衣入库
     * <p>
     * 场景：样衣入库撤销时，删除入库交易
     * <br>
     * 前置条件：入库后无出库记录
     * </p>
     */
    public void cancelSampleGarmentInbound(SampleGarmentInbound inbound) {
        if (inbound == null || inbound.getId() == null) {
            return;
        }
        var logs = stockTransactionRepository.findByDirectionAndBizAndSampleGarmentInbound_Id(
            StockTransactionType.IN, StockTransactionBiz.SAMPLE_GARMENT_STOCK_IN, inbound.getId());
        for (StockTransaction tx : logs) {
            var stock = stockRepository.require(tx.getStock().getId());
            stock.validateCanCancel();
            boolean hasOutAfter = stockTransactionRepository.hasOutTransactionAfter(stock.getId(), tx.getId());
            AssertionUtils.mustNot(hasOutAfter, "样衣入库后存在出库记录，无法撤销");
            stockTransactionRepository.delete(tx);
            tidyStock(stock);
        }
    }

    // ==================== 样衣使用 ====================

    /**
     * 确认样衣使用出库
     * <p>
     * 场景：样衣使用确认时，FIFO扣减样衣库存
     * <br>
     * 流程：查找款式库存 → 检查总可用量 → FIFO扣减
     * </p>
     */
    public void confirmSampleUsage(SampleUsage usage) {
        if (usage == null || usage.getQuantity() == null || usage.getQuantity() <= 0) {
            return;
        }
        var style = usage.getStyle();
        AssertionUtils.mustNotNull(style, "款式不能为空");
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

    /**
     * 撤销样衣使用出库
     * <p>
     * 场景：样衣使用撤销时，删除出库交易
     * </p>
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

    // ==================== 样衣交付 ====================

    /**
     * 确认样衣交付出库
     * <p>
     * 场景：样衣交付确认时，FIFO扣减样衣库存
     * <br>
     * 流程：查找款式库存 → 检查总可用量 → FIFO扣减
     * </p>
     */
    public void confirmSampleDelivery(SampleOrderDelivery delivery) {
        if (delivery == null || delivery.getQuantity() == null || delivery.getQuantity() <= 0) {
            return;
        }
        var order = delivery.getSampleOrder();
        AssertionUtils.mustNotNull(order, "样衣交付需关联打样单");
        var style = order.getStyle();
        AssertionUtils.mustNotNull(style, "样衣交付需关联款式");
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

    /**
     * 撤销样衣交付出库
     * <p>
     * 场景：样衣交付撤销时，删除出库交易
     * <br>
     * 前置条件：出库后无新的出库记录
     * </p>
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

    // ==================== 样衣出库 ====================

    /**
     * 记录样衣出库交易
     * 注意：必须在事务中调用，依赖调用方的事务边界
     * 公式：新库存 = 原库存 - 出库数量
     * 并发保护：Stock实体有version字段，JPA乐观锁会在save时自动检查，
     *          如果version变化会抛出ObjectOptimisticLockingFailureException，
     *          Service层应捕获此异常并提示用户"库存已被其他操作修改，请重试"
     */
    public void recordSampleGarmentOutbound(SampleGarmentOutbound outbound) {
        if (outbound == null || CollectionUtils.isEmpty(outbound.getItems())) {
            return;
        }
        for (SampleGarmentOutboundItem item : outbound.getItems()) {
            if (item.getStock() == null || item.getQty() == null || item.getQty() <= 0) {
                continue;
            }
            Stock stock = stockRepository.require(item.getStock().getId());
            BigDecimal qty = BigDecimal.valueOf(item.getQty());
            
            // 规则：校验库存充足（基于当前读取的值）
            // 注意：校验与扣减有微小时间窗口，乐观锁会在save时保护并发冲突
            BigDecimal availableQty = stock.getQuantity() != null ? stock.getQuantity().getAvailableQty() : BigDecimal.ZERO;
            AssertionUtils.must(availableQty.compareTo(qty) >= 0, "库存不足，可用数量：" + availableQty + "，出库数量：" + qty);
            
            // 公式：新库存 = 原库存 - 出库数量
            stock.getQuantity().setTotalQty(stock.getQuantity().getTotalQty().subtract(qty));
            stock.getQuantity().setAvailableQty(stock.getQuantity().getAvailableQty().subtract(qty));
            stock.setStockOutTime(LocalDateTime.now());
            
            var transaction = StockTransaction.out(stock, StockTransactionBiz.SAMPLE_GARMENT_STOCK_OUT, qty);
            transaction.setSampleGarmentOutbound(outbound);
            transaction.setSampleGarmentOutboundItemId(item.getId());
            stockTransactionRepository.save(transaction);
            
            tidyStock(stock);
        }
    }

    // ==================== 样衣借样 ====================

    /**
     * 记录样衣借出交易
     * 注意：必须在事务中调用，依赖调用方的事务边界
     * 公式：新库存 = 原库存 - 借出数量
     * 并发保护：Stock实体有version字段，JPA乐观锁会在save时自动检查，
     *          如果version变化会抛出ObjectOptimisticLockingFailureException，
     *          Service层应捕获此异常并提示用户"库存已被其他操作修改，请重试"
     */
public void recordSampleGarmentBorrowOut(SampleGarmentBorrow borrow) {
        if (borrow == null || CollectionUtils.isEmpty(borrow.getItems())) {
            return;
        }
        for (SampleGarmentBorrowItem item : borrow.getItems()) {
            if (item.getStock() == null || item.getBorrowQty() == null || item.getBorrowQty() <= 0) {
                continue;
            }
            Stock stock = stockRepository.require(item.getStock().getId());
            BigDecimal qty = BigDecimal.valueOf(item.getBorrowQty());
            
            BigDecimal availableQty = stock.getQuantity() != null ? stock.getQuantity().getAvailableQty() : BigDecimal.ZERO;
            AssertionUtils.must(availableQty.compareTo(qty) >= 0, "库存不足，可用数量：" + availableQty + "，借出数量：" + qty);
            
            stock.getQuantity().setTotalQty(stock.getQuantity().getTotalQty().subtract(qty));
            stock.getQuantity().setAvailableQty(stock.getQuantity().getAvailableQty().subtract(qty));
            
            var transaction = StockTransaction.out(stock, StockTransactionBiz.SAMPLE_GARMENT_BORROW_OUT, qty);
            transaction.setSampleGarmentBorrow(borrow);
            transaction.setSampleGarmentBorrowItemId(item.getId());
            stockTransactionRepository.save(transaction);
            
tidyStock(stock);
        }
    }

/**
     * 明细归还信息
     */
    public static class ItemReturnInfo {
        private Long borrowItemId;
        private Integer returnQty;

        public ItemReturnInfo(Long borrowItemId, Integer returnQty) {
            this.borrowItemId = borrowItemId;
            this.returnQty = returnQty;
        }

        public Long getBorrowItemId() { return borrowItemId; }
        public Integer getReturnQty() { return returnQty; }
    }

    /**
     * 记录样衣归还交易
     * 注意：必须在事务中调用，依赖调用方的事务边界
     * 公式：新库存 = 原库存 + 归还数量
     * 规则：每个明细的归还数量记录到对应的库存上
     */
    public void recordSampleGarmentBorrowReturn(SampleGarmentBorrow borrow, List<ItemReturnInfo> returnInfos) {
        if (borrow == null || CollectionUtils.isEmpty(returnInfos)) {
            return;
        }
        
        var itemMap = borrow.getItems().stream()
            .collect(java.util.stream.Collectors.toMap(
                SampleGarmentBorrowItem::getId,
                java.util.function.Function.identity()
            ));
        
        for (ItemReturnInfo info : returnInfos) {
            if (info.getReturnQty() == null || info.getReturnQty() <= 0) continue;
            
            SampleGarmentBorrowItem item = itemMap.get(info.getBorrowItemId());
            if (item == null || item.getStock() == null) continue;
            
            Stock stock = stockRepository.require(item.getStock().getId());
            BigDecimal qty = BigDecimal.valueOf(info.getReturnQty());
            
            stock.getQuantity().setTotalQty(stock.getQuantity().getTotalQty().add(qty));
            stock.getQuantity().setAvailableQty(stock.getQuantity().getAvailableQty().add(qty));
            
            var transaction = StockTransaction.in(stock, StockTransactionBiz.SAMPLE_GARMENT_BORROW_RETURN, qty);
            transaction.setSampleGarmentBorrow(borrow);
            transaction.setSampleGarmentBorrowItemId(item.getId());
            stockTransactionRepository.save(transaction);
            
            tidyStock(stock);
        }
    }

    /**
     * 记录样衣丢失交易
     * 注意：必须在事务中调用，依赖调用方的事务边界
     * 规则：丢失不扣减库存，因为借出时已经扣减，不生成交易记录
     */
    public void recordSampleGarmentBorrowLost(SampleGarmentBorrow borrow, Integer lostQty) {
        // 丢失不扣减库存，因为借出时已经扣减
        // 不生成交易记录，仅通过明细的lostQty记录丢失数量
    }
}
