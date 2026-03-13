package com.motiveschina.erp.application.job;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnStatus;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

/**
 * 业务数据全量汇算任务
 * <p>
 * 背景：
 * 虽然系统在业务操作（如收货、日报录入）时会实时更新关联单据的状态和累计数据，
 * 但在高并发、事务回滚或异常情况下，可能导致汇总数据（如已收数量、已生产数量）与明细数据不一致。
 * <p>
 * 目的：
 * 本任务作为兜底机制，定期（如每日凌晨）全量重新计算核心业务实体的累计数据和状态，
 * 确保数据的最终一致性。
 * <p>
 * 策略：
 * 采用“从下至上”的顺序进行汇算：
 * 1. 采购计划 (基于收/退货单)
 * 2. 生产排产 (基于生产日报/走货单)
 * 3. 大货订单 (基于生产排产状态)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BusinessDataRecalculateJob {

    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;
    private final ProductionReportRepository productionReportRepository;
    private final BulkShipmentRepository bulkShipmentRepository;

    private final TransactionTemplate transactionTemplate;

    /**
     * 定时任务入口
     * 执行频率：每天凌晨2点 (cron = "0 0 2 * * ?")
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void recalculate() {
        log.info("开始执行业务数据汇算任务...");

        try {
            // 1. 汇算采购计划 (Purchase Schedules)
            // 依赖：收货单、退货单
            recalculatePurchaseSchedules();

            // 2. 汇算生产排产 (Production Schedules)
            // 依赖：生产日报、走货记录
            recalculateProductionSchedules();

            // 3. 汇算大货订单 (Bulk Orders)
            // 依赖：生产排产状态
            recalculateBulkOrders();

            log.info("业务数据汇算任务执行完成");
        } catch (Exception e) {
            log.error("业务数据汇算任务执行异常", e);
        }
    }

    /**
     * 汇算采购计划
     * <p>
     * 业务场景：
     * 根据实际的收货和退货记录，修正采购计划中的“已收数量”和“已退数量”，
     * 并重新判断是否完成收货。
     */
    private void recalculatePurchaseSchedules() {
        // 获取所有采购计划（这里使用 findAll，实际场景可根据数据量优化为分页或只查询未完成的）
        List<MaterialPurchaseSchedule> purchaseSchedules = materialPurchaseScheduleRepository.findAll();
        for (MaterialPurchaseSchedule schedule : purchaseSchedules) {
            try {
                // 使用独立事务处理每一条记录，避免单条失败影响整体
                transactionTemplate.executeWithoutResult(status -> {
                    refreshPurchaseSchedule(schedule);
                });
            } catch (Exception e) {
                log.error("汇算采购计划失败, id={}", schedule.getId(), e);
            }
        }
    }

    /**
     * 刷新单条采购计划数据
     */
    private void refreshPurchaseSchedule(MaterialPurchaseSchedule schedule) {
        // 重新加载以确保是在当前事务中操作最新数据
        var purchaseSchedule = materialPurchaseScheduleRepository.require(schedule.getId());
        
        // Case 1: 重新汇总已收数量 (基于所有有效的收货单)
        var totalReceivedQty = materialPurchaseReceiptRepository.sumReceivedQty(purchaseSchedule.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
        
        // Case 2: 重新汇总已退数量 (基于所有有效的退货单)
        var totalReturnedQty = materialPurchaseReturnRepository.sumReturnedQty(purchaseSchedule.getId(), MaterialPurchaseReturnStatus.EFFECTIVE);
        
        purchaseSchedule.setReturnedQty(totalReturnedQty);
        purchaseSchedule.setReceivedQty(totalReceivedQty);
        
        // Case 3: 判断是否完成收货
        // 逻辑：只要存在标记为“最后一次收货(isFinal)”的有效收货单，即视为收货完成
        var hasFinalReceipt = materialPurchaseReceiptRepository.existsByPurchaseIdAndStatusAndIsFinal(purchaseSchedule.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
        purchaseSchedule.setIsReceived(hasFinalReceipt);
        
        materialPurchaseScheduleRepository.save(purchaseSchedule);
    }

    /**
     * 汇算生产排产
     * <p>
     * 业务场景：
     * 1. 根据生产日报汇总“已生产数量”。
     * 2. 根据走货记录汇总“已出运数量”。
     * 3. 根据走货情况更新“走货状态”。
     */
    private void recalculateProductionSchedules() {
        List<ProductionSchedule> productionSchedules = productionScheduleRepository.findAll();
        for (ProductionSchedule schedule : productionSchedules) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    refreshProductionSchedule(schedule);
                });
            } catch (Exception e) {
                log.error("汇算生产排产失败, id={}", schedule.getId(), e);
            }
        }
    }

    /**
     * 刷新单条生产排产数据
     */
    private void refreshProductionSchedule(ProductionSchedule schedule) {
        var productionSchedule = productionScheduleRepository.require(schedule.getId());
        
        // Case 1: 刷新已生产数量
        // 逻辑：累加关联的所有生产日报中的包装数量
        var allReports = productionReportRepository.findByScheduleId(productionSchedule.getId());
        productionSchedule.updateProducedQuantity(allReports);

        // Case 2: 刷新已出运数量
        // 逻辑：累加所有状态为“已出运(SHIPPED)”的走货单数量
        var totalDelivered = bulkShipmentRepository.sumQuantityByProductionScheduleIdAndStatus(productionSchedule.getId(), BulkShipmentStatus.SHIPPED);
        productionSchedule.setDeliveredQty(totalDelivered);

        // Case 3: 更新走货状态 (Delivery Status)
        // 状态流转逻辑：
        // - PENDING (未开始): 无任何出运记录
        // - ONGOING (进行中): 有出运数量，但未标记结束
        // - COMPLETED (已完成): 存在标记为“最后一票(isFinal)”的出运单
        
        var hasAnyShipment = totalDelivered != null && totalDelivered > 0;
        var hasFinalShipment = bulkShipmentRepository.existsByProductionScheduleIdAndStatus(productionSchedule.getId(), BulkShipmentStatus.SHIPPED);

        productionSchedule.setDeliveryStatus(CompleteStatus.PENDING);
        if (hasAnyShipment) {
            productionSchedule.setDeliveryStatus(CompleteStatus.ONGOING);
        }
        if (hasFinalShipment) {
            productionSchedule.setDeliveryStatus(CompleteStatus.COMPLETED);
        }

        productionScheduleRepository.save(productionSchedule);
    }

    /**
     * 汇算大货订单
     * <p>
     * 业务场景：
     * 刷新订单自身的汇总数据（如金额、件数），并同步关联的生产进度状态。
     */
    private void recalculateBulkOrders() {
        List<BulkOrder> orders = bulkOrderRepository.findAll();
        for (BulkOrder order : orders) {
            // 仅处理已生效的订单
            if (order.getStatus() == BulkOrderStatus.EFFECTIVE) {
                try {
                    transactionTemplate.executeWithoutResult(status -> {
                        refreshBulkOrder(order);
                    });
                } catch (Exception e) {
                    log.error("汇算大货订单失败, id={}", order.getId(), e);
                }
            }
        }
    }

    /**
     * 刷新单条大货订单数据
     */
    private void refreshBulkOrder(BulkOrder order) {
        var bulkOrder = bulkOrderRepository.require(order.getId());
        
        // Case 1: 触发实体内部的 tidy 方法
        // 逻辑：重新计算订单总金额 = 单价 * 总数量，以及更新尺码列表等
        bulkOrder.tidy();

        // Case 2: 同步生产状态
        // 逻辑：基于关联的生产排产单(ProductionSchedule)的执行情况更新订单视图
        if (bulkOrder.getProductionScheduleId() != null) {
            productionScheduleRepository.findById(bulkOrder.getProductionScheduleId())
                .ifPresent(schedule -> {
                    var produced = schedule.getProducedQty() != null ? schedule.getProducedQty() : 0;
                    var total = schedule.getQuantity() != null ? schedule.getQuantity() : 0;

                    // 状态判定：
                    // - COMPLETED: 已生产数量 >= 订单总数量
                    // - ONGOING: 已生产数量 > 0 但小于总数量
                    // - PENDING: 尚未开始生产
                    if (total > 0 && produced >= total) {
                        bulkOrder.setProductionStatus(CompleteStatus.COMPLETED);
                    } else if (produced > 0) {
                        bulkOrder.setProductionStatus(CompleteStatus.ONGOING);
                    } else {
                        bulkOrder.setProductionStatus(CompleteStatus.PENDING);
                    }
                });
        }
        bulkOrderRepository.save(bulkOrder);
    }
}
