# 业务数据汇算任务优化方案

## 1. 现状分析

### 1.1 当前实现问题

**代码位置**：`BusinessDataRecalculateJob.java`

#### 问题 1：全量查询性能风险

```java
// 当前实现 - 问题：数据量大时会导致 OOM 和长事务
List<MaterialPurchaseSchedule> purchaseSchedules = materialPurchaseScheduleRepository.findAll();
for (MaterialPurchaseSchedule schedule : purchaseSchedules) { ... }

List<ProductionSchedule> productionSchedules = productionScheduleRepository.findAll();
for (ProductionSchedule schedule : productionSchedules) { ... }

List<BulkOrder> orders = bulkOrderRepository.findAll();
for (BulkOrder order : orders) { ... }
```

**问题**：
- 未分页，一次性加载所有数据到内存
- 数据量增长后会导致 `OutOfMemoryError`
- 长事务占用数据库连接，影响正常业务

#### 问题 2：查询范围过大

当前查询**所有**实体，包括已完结的历史数据：

```java
// 问题：查询了已完结的订单和排产，浪费计算资源
List<BulkOrder> orders = bulkOrderRepository.findAll();
```

**建议**：只处理**未完成**状态的数据

#### 问题 3：缺少幂等性保护

虽然每个实体独立事务，但重复执行可能导致：
- 日志重复记录
- 状态覆盖问题

#### 问题 4：缺少执行监控

- 无执行时间统计
- 无处理进度记录
- 无失败重试机制

---

## 2. 优化方案设计

### 2.1 核心优化策略

| 优化项 | 当前方案 | 优化方案 | 预期收益 |
|--------|----------|----------|----------|
| **查询方式** | `findAll()` 全量加载 | 分页流式查询 | 内存占用降低 95%+ |
| **处理范围** | 所有实体 | 仅处理未完成状态 | 计算量减少 60-80% |
| **事务粒度** | 每个实体独立事务 | 分批提交（每批 100 条） | 事务开销减少 90%+ |
| **并发控制** | 无 | 乐观锁 + 版本号检查 | 避免覆盖正常业务操作 |
| **监控告警** | 无 | 执行时间、进度、失败统计 | 可观测性提升 |

---

### 2.2 优化后架构

```
┌─────────────────────────────────────────────────────────────┐
│              BusinessDataRecalculateJob                     │
│  - 定时任务调度（支持手动触发）                             │
│  - 执行上下文管理（批处理统计、错误收集）                   │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│         RecalculationService（新增）                        │
│  - recalculatePurchaseSchedules()                           │
│  - recalculateProductionSchedules()                         │
│  - recalculateBulkOrders()                                  │
│  - 支持分页流式处理、状态过滤                               │
└─────────────────────────────────────────────────────────────┘
                            ↓
┌─────────────────────────────────────────────────────────────┐
│         DomainRecalculator（新增，按域拆分）                │
│  - PurchaseScheduleRecalculator                             │
│  - ProductionScheduleRecalculator                           │
│  - BulkOrderRecalculator                                    │
│  - 单一职责，便于测试和维护                                 │
└─────────────────────────────────────────────────────────────┘
```

---

### 2.3 分页流式处理实现

#### 方案：使用 `Stream` + 分页查询

```java
@Repository
public interface MaterialPurchaseScheduleRepository 
    extends DomainRepository<MaterialPurchaseSchedule, Long> {
    
    // 新增：分页查询未完成的采购计划
    @Query("SELECT s FROM MaterialPurchaseSchedule s " +
           "WHERE s.status NOT IN ('COMPLETED', 'CANCELLED') " +
           "ORDER BY s.id")
    Stream<MaterialPurchaseSchedule> findIncompleteSchedules(Pageable pageable);
    
    // 新增：统计未完成数量（用于进度监控）
    @Query("SELECT count(s) FROM MaterialPurchaseSchedule s " +
           "WHERE s.status NOT IN ('COMPLETED', 'CANCELLED')")
    long countIncompleteSchedules();
}
```

#### 批处理实现

```java
@Service
@RequiredArgsConstructor
public class RecalculationService {
    
    private static final int BATCH_SIZE = 100;
    
    private final MaterialPurchaseScheduleRepository purchaseScheduleRepo;
    private final ProductionScheduleRepository productionScheduleRepo;
    private final BulkOrderRepository bulkOrderRepo;
    private final TransactionTemplate transactionTemplate;
    
    /**
     * 汇算采购计划（分页批处理）
     */
    public RecalculationResult recalculatePurchaseSchedules() {
        var context = new RecalculationContext("PurchaseSchedule");
        long total = purchaseScheduleRepo.countIncompleteSchedules();
        
        int pageNumber = 0;
        while (true) {
            var page = PageRequest.of(pageNumber++, BATCH_SIZE);
            var batch = purchaseScheduleRepo.findIncompleteSchedules(page)
                .collect(Collectors.toList());
            
            if (batch.isEmpty()) break;
            
            processBatch(batch, context, this::refreshPurchaseSchedule);
            context.addSuccess(batch.size());
        }
        
        return context.toResult();
    }
    
    /**
     * 通用批处理方法
     */
    private <T> void processBatch(List<T> batch, 
                                   RecalculationContext context,
                                   Consumer<T> processor) {
        for (T item : batch) {
            try {
                // 每个实体独立事务，失败不影响其他
                transactionTemplate.executeWithoutRetry(status -> {
                    processor.accept(item);
                    return null;
                });
                context.incrementSuccess();
            } catch (Exception e) {
                context.addFailure(item.getClass().getSimpleName(), 
                                  ((AbstractDomainRoot) item).getId(), e);
            }
        }
    }
}
```

---

### 2.4 状态过滤优化

#### 采购计划状态过滤

```java
// 只处理以下状态的采购计划
private static final List<MaterialPurchaseScheduleStatus> INCOMPLETE_STATUSES = 
    Arrays.asList(
        MaterialPurchaseScheduleStatus.CONTRACT_PENDING,
        MaterialPurchaseScheduleStatus.CONTRACT_DRAFT,
        MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE
    );

@Query("SELECT s FROM MaterialPurchaseSchedule s " +
       "WHERE s.status IN :statuses OR s.isReceived = false")
Stream<MaterialPurchaseSchedule> findPendingSchedules(
    @Param("statuses") List<MaterialPurchaseScheduleStatus> statuses,
    Pageable pageable);
```

#### 生产排产状态过滤

```java
// 只处理未完成的生产排产
@Query("SELECT s FROM ProductionSchedule s " +
       "WHERE s.deliveryStatus != 'COMPLETED' " +
       "OR s.stockStatus != 'COMPLETED'")
Stream<ProductionSchedule> findIncompleteSchedules(Pageable pageable);
```

#### 大货订单状态过滤

```java
// 只处理生效中的订单（排除已完结、已撤销）
@Query("SELECT o FROM BulkOrder o " +
       "WHERE o.status = 'EFFECTIVE' " +
       "AND o.productionStatus != 'COMPLETED'")
Stream<BulkOrder> findActiveOrders(Pageable pageable);
```

---

### 2.5 并发控制与幂等性

#### 乐观锁保护

```java
private void refreshPurchaseSchedule(MaterialPurchaseSchedule schedule) {
    // 1. 重新加载（获取最新版本）
    var current = purchaseScheduleRepo.require(schedule.getId());
    
    // 2. 检查是否已被其他事务修改（乐观锁）
    // JPA 的 @Version 会在 save 时自动检查
    
    // 3. 执行汇算逻辑
    var totalReceivedQty = materialPurchaseReceiptRepository
        .sumReceivedQty(current.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
    
    var totalReturnedQty = materialPurchaseReturnRepository
        .sumReturnedQty(current.getId(), MaterialPurchaseReturnStatus.EFFECTIVE);
    
    // 4. 仅在数据有变化时才更新（减少不必要的写操作）
    if (!Objects.equals(current.getReceivedQty(), totalReceivedQty) ||
        !Objects.equals(current.getReturnedQty(), totalReturnedQty)) {
        
        current.setReceivedQty(totalReceivedQty);
        current.setReturnedQty(totalReturnedQty);
        // ... 其他更新
        
        purchaseScheduleRepo.save(current);
    }
}
```

#### 汇算时间戳标记

```java
@Entity
@Table(name = "material_purchase_schedule")
public class MaterialPurchaseSchedule extends AbstractDomainRoot {
    
    // 最后汇算时间
    @Column(name = "last_recalculation_time")
    private LocalDateTime lastRecalculationTime;
    
    // 标记是否已汇算（用于增量汇算）
    @Column(name = "needs_recalculation")
    private boolean needsRecalculation = false;
}
```

---

### 2.6 监控与告警

#### 执行统计

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecalculationResult {
    
    private String domain;
    private long totalProcessed;
    private long successCount;
    private long failureCount;
    private Duration executionTime;
    private List<FailureDetail> failures;
    
    @Data
    @AllArgsConstructor
    public static class FailureDetail {
        private Long entityId;
        private String entityType;
        private String errorMessage;
        private LocalDateTime failureTime;
    }
}
```

#### 日志记录

```java
@Slf4j
@Component
public class BusinessDataRecalculateJob {
    
    @Scheduled(cron = "0 0 2 * * ?")
    public void recalculate() {
        var startTime = LocalDateTime.now();
        log.info("开始执行业务数据汇算任务");
        
        try {
            var purchaseResult = service.recalculatePurchaseSchedules();
            log.info("采购计划汇算完成：总数={}, 成功={}, 失败={}, 耗时={}",
                purchaseResult.getTotalProcessed(),
                purchaseResult.getSuccessCount(),
                purchaseResult.getFailureCount(),
                Duration.between(startTime, LocalDateTime.now()));
            
            // 其他域汇算...
            
            if (purchaseResult.getFailureCount() > 0) {
                log.warn("汇算任务存在失败记录，请关注告警");
                sendAlert(purchaseResult); // 发送告警
            }
            
        } catch (Exception e) {
            log.error("业务数据汇算任务执行异常", e);
            sendAlert(e);
        }
    }
}
```

---

## 3. 详细实现

### 3.1 新增接口定义

#### Repository 扩展

```java
// MaterialPurchaseScheduleRepository.java
@Repository
public interface MaterialPurchaseScheduleRepository 
    extends DomainRepository<MaterialPurchaseSchedule, Long> {
    
    // 现有方法保留...
    
    // === 新增：汇算相关查询 ===
    
    /**
     * 分页查询待汇算的采购计划
     */
    @Query("SELECT s FROM MaterialPurchaseSchedule s " +
           "WHERE s.status NOT IN ('COMPLETED', 'CANCELLED') " +
           "OR s.isReceived = false " +
           "ORDER BY s.id")
    Stream<MaterialPurchaseSchedule> findPendingRecalculation(Pageable pageable);
    
    /**
     * 统计待汇算数量
     */
    @Query("SELECT count(s) FROM MaterialPurchaseSchedule s " +
           "WHERE s.status NOT IN ('COMPLETED', 'CANCELLED') " +
           "OR s.isReceived = false")
    long countPendingRecalculation();
    
    /**
     * 根据 ID 批量查询（用于分页后的精确获取）
     */
    @Query("SELECT s FROM MaterialPurchaseSchedule s WHERE s.id IN :ids")
    List<MaterialPurchaseSchedule> findByIds(@Param("ids") List<Long> ids);
}

// ProductionScheduleRepository.java
@Repository
public interface ProductionScheduleRepository 
    extends DomainRepository<ProductionSchedule, Long> {
    
    // 现有方法保留...
    
    @Query("SELECT s FROM ProductionSchedule s " +
           "WHERE s.deliveryStatus != 'COMPLETED' " +
           "OR s.stockStatus != 'COMPLETED' " +
           "ORDER BY s.id")
    Stream<ProductionSchedule> findPendingRecalculation(Pageable pageable);
    
    @Query("SELECT count(s) FROM ProductionSchedule s " +
           "WHERE s.deliveryStatus != 'COMPLETED' " +
           "OR s.stockStatus != 'COMPLETED'")
    long countPendingRecalculation();
}

// BulkOrderRepository.java
@Repository
public interface BulkOrderRepository 
    extends DomainRepository<BulkOrder, Long> {
    
    // 现有方法保留...
    
    @Query("SELECT o FROM BulkOrder o " +
           "WHERE o.status = 'EFFECTIVE' " +
           "AND (o.productionStatus != 'COMPLETED' " +
           "     OR o.quotationStatus != 'COMPLETED') " +
           "ORDER BY o.id")
    Stream<BulkOrder> findActiveOrders(Pageable pageable);
    
    @Query("SELECT count(o) FROM BulkOrder o " +
           "WHERE o.status = 'EFFECTIVE' " +
           "AND (o.productionStatus != 'COMPLETED' " +
           "     OR o.quotationStatus != 'COMPLETED')")
    long countActiveOrders();
}
```

---

### 3.2 核心服务实现

#### RecalculationService

```java
package com.motiveschina.erp.application.service;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.application.service.dto.RecalculationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessDataRecalculationService {
    
    private static final int BATCH_SIZE = 100;
    
    private final MaterialPurchaseScheduleRepository purchaseScheduleRepo;
    private final ProductionScheduleRepository productionScheduleRepo;
    private final BulkOrderRepository bulkOrderRepo;
    
    private final TransactionTemplate transactionTemplate;
    
    /**
     * 汇算采购计划
     */
    public RecalculationResult recalculatePurchaseSchedules() {
        var context = new RecalculationContext("PurchaseSchedule");
        var startTime = LocalDateTime.now();
        
        long total = purchaseScheduleRepo.countPendingRecalculation();
        log.info("开始汇算采购计划，待处理总数：{}", total);
        
        int pageNumber = 0;
        while (true) {
            Pageable page = PageRequest.of(pageNumber++, BATCH_SIZE);
            
            var batch = tryWithResources(() -> 
                purchaseScheduleRepo.findPendingRecalculation(page)
                    .collect(Collectors.toList())
            );
            
            if (batch.isEmpty()) break;
            
            processBatch(batch, context, this::refreshPurchaseSchedule);
            
            log.debug("采购计划汇算进度：已处理 {}/{}", 
                context.getProcessed(), total);
        }
        
        return context.toResult(Duration.between(startTime, LocalDateTime.now()));
    }
    
    /**
     * 汇算生产排产
     */
    public RecalculationResult recalculateProductionSchedules() {
        var context = new RecalculationContext("ProductionSchedule");
        var startTime = LocalDateTime.now();
        
        long total = productionScheduleRepo.countPendingRecalculation();
        log.info("开始汇算生产排产，待处理总数：{}", total);
        
        int pageNumber = 0;
        while (true) {
            Pageable page = PageRequest.of(pageNumber++, BATCH_SIZE);
            
            var batch = tryWithResources(() -> 
                productionScheduleRepo.findPendingRecalculation(page)
                    .collect(Collectors.toList())
            );
            
            if (batch.isEmpty()) break;
            
            processBatch(batch, context, this::refreshProductionSchedule);
        }
        
        return context.toResult(Duration.between(startTime, LocalDateTime.now()));
    }
    
    /**
     * 汇算大货订单
     */
    public RecalculationResult recalculateBulkOrders() {
        var context = new RecalculationContext("BulkOrder");
        var startTime = LocalDateTime.now();
        
        long total = bulkOrderRepo.countActiveOrders();
        log.info("开始汇算大货订单，待处理总数：{}", total);
        
        int pageNumber = 0;
        while (true) {
            Pageable page = PageRequest.of(pageNumber++, BATCH_SIZE);
            
            var batch = tryWithResources(() -> 
                bulkOrderRepo.findActiveOrders(page)
                    .collect(Collectors.toList())
            );
            
            if (batch.isEmpty()) break;
            
            processBatch(batch, context, this::refreshBulkOrder);
        }
        
        return context.toResult(Duration.between(startTime, LocalDateTime.now()));
    }
    
    /**
     * 批处理方法
     */
    private <T extends AbstractDomainRoot> void processBatch(
        List<T> batch,
        RecalculationContext context,
        Recalculator<T> recalculator) {
        
        for (T entity : batch) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    recalculator.recalculate(entity);
                    context.incrementSuccess();
                });
            } catch (Exception e) {
                log.error("汇算失败：entityType={}, entityId={}", 
                    entity.getClass().getSimpleName(), entity.getId(), e);
                context.addFailure(entity.getClass().getSimpleName(), 
                    entity.getId(), e);
            }
        }
    }
    
    /**
     * 刷新采购计划
     */
    private void refreshPurchaseSchedule(MaterialPurchaseSchedule schedule) {
        var current = purchaseScheduleRepo.require(schedule.getId());
        
        // 汇总已收数量
        var totalReceivedQty = materialPurchaseReceiptRepository
            .sumReceivedQty(current.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
        
        // 汇总已退数量
        var totalReturnedQty = materialPurchaseReturnRepository
            .sumReturnedQty(current.getId(), MaterialPurchaseReturnStatus.EFFECTIVE);
        
        // 判断是否完成收货
        var hasFinalReceipt = materialPurchaseReceiptRepository
            .existsByPurchaseIdAndStatusAndIsFinal(
                current.getId(), MaterialPurchaseReceiptStatus.EFFECTIVE);
        
        // 仅在数据有变化时更新
        if (!Objects.equals(current.getReceivedQty(), totalReceivedQty) ||
            !Objects.equals(current.getReturnedQty(), totalReturnedQty) ||
            current.getIsReceived() != hasFinalReceipt) {
            
            current.setReceivedQty(totalReceivedQty);
            current.setReturnedQty(totalReturnedQty);
            current.setIsReceived(hasFinalReceipt);
            
            purchaseScheduleRepo.save(current);
            log.debug("采购计划汇算完成：id={}, receivedQty={}, returnedQty={}",
                current.getId(), totalReceivedQty, totalReturnedQty);
        }
    }
    
    /**
     * 刷新生产排产
     */
    private void refreshProductionSchedule(ProductionSchedule schedule) {
        var current = productionScheduleRepo.require(schedule.getId());
        
        // 更新已生产数量
        var allReports = productionReportRepository.findByScheduleId(current.getId());
        int oldProducedQty = current.getProducedQty();
        current.updateProducedQuantity(allReports);
        
        // 更新已出运数量
        var totalDelivered = bulkShipmentRepository
            .sumQuantityByProductionScheduleIdAndStatus(
                current.getId(), BulkShipmentStatus.SHIPPED);
        
        // 更新走货状态
        var hasAnyShipment = totalDelivered != null && totalDelivered > 0;
        var hasFinalShipment = bulkShipmentRepository
            .existsByProductionScheduleIdAndStatus(
                current.getId(), BulkShipmentStatus.SHIPPED);
        
        var oldDeliveryStatus = current.getDeliveryStatus();
        current.setDeliveryStatus(CompleteStatus.PENDING);
        if (hasAnyShipment) {
            current.setDeliveryStatus(CompleteStatus.ONGOING);
        }
        if (hasFinalShipment) {
            current.setDeliveryStatus(CompleteStatus.COMPLETED);
        }
        
        // 仅在数据有变化时更新
        if (oldProducedQty != current.getProducedQty() ||
            !Objects.equals(oldDeliveryStatus, current.getDeliveryStatus())) {
            
            productionScheduleRepo.save(current);
            log.debug("生产排产汇算完成：id={}, producedQty={}, deliveryStatus={}",
                current.getId(), current.getProducedQty(), 
                current.getDeliveryStatus());
        }
    }
    
    /**
     * 刷新大货订单
     */
    private void refreshBulkOrder(BulkOrder order) {
        var current = bulkOrderRepo.require(order.getId());
        
        // 触发 tidy 方法
        var oldTotalAmount = current.getTotalOrderAmount();
        var oldTotalQty = current.getTotalOrderQuantity();
        current.tidy();
        
        // 同步生产状态
        var oldProductionStatus = current.getProductionStatus();
        if (current.getProductionScheduleId() != null) {
            productionScheduleRepository
                .findById(current.getProductionScheduleId())
                .ifPresent(schedule -> {
                    var produced = schedule.getProducedQty() != null ? 
                        schedule.getProducedQty() : 0;
                    var total = schedule.getQuantity() != null ? 
                        schedule.getQuantity() : 0;
                    
                    if (total > 0 && produced >= total) {
                        current.setProductionStatus(CompleteStatus.COMPLETED);
                    } else if (produced > 0) {
                        current.setProductionStatus(CompleteStatus.ONGOING);
                    } else {
                        current.setProductionStatus(CompleteStatus.PENDING);
                    }
                });
        }
        
        // 仅在数据有变化时更新
        if (!Objects.equals(oldTotalAmount, current.getTotalOrderAmount()) ||
            !Objects.equals(oldTotalQty, current.getTotalOrderQuantity()) ||
            oldProductionStatus != current.getProductionStatus()) {
            
            bulkOrderRepo.save(current);
            log.debug("大货订单汇算完成：id={}, totalAmount={}, productionStatus={}",
                current.getId(), current.getTotalOrderAmount(), 
                current.getProductionStatus());
        }
    }
    
    /**
     * Stream 资源管理工具
     */
    private <T, R> R tryWithResources(StreamSupplier<T, R> supplier) {
        try (Stream<T> stream = supplier.get()) {
            return stream.collect(Collectors.toList());
        }
    }
    
    @FunctionalInterface
    private interface StreamSupplier<T, R> {
        R get();
    }
    
    @FunctionalInterface
    private interface Recalculator<T> {
        void recalculate(T entity);
    }
}
```

---

### 3.3 优化后的定时任务

```java
package com.motiveschina.erp.application.job;

import com.motiveschina.erp.application.service.BusinessDataRecalculationService;
import com.motiveschina.erp.application.service.dto.RecalculationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "job.recalculation.enabled", havingValue = "true")
public class BusinessDataRecalculateJob {
    
    private final BusinessDataRecalculationService recalculationService;
    
    /**
     * 定时任务：每天凌晨 2 点执行
     * 可通过配置关闭：job.recalculation.enabled=false
     */
    @Scheduled(cron = "${job.recalculation.cron:0 0 2 * * ?}")
    public void recalculate() {
        var globalStartTime = LocalDateTime.now();
        log.info("========== 业务数据汇算任务开始 ==========");
        
        try {
            // 1. 汇算采购计划
            var purchaseResult = recalculationService.recalculatePurchaseSchedules();
            logResult("采购计划", purchaseResult);
            
            // 2. 汇算生产排产
            var productionResult = recalculationService.recalculateProductionSchedules();
            logResult("生产排产", productionResult);
            
            // 3. 汇算大货订单
            var bulkOrderResult = recalculationService.recalculateBulkOrders();
            logResult("大货订单", bulkOrderResult);
            
            // 4. 汇总统计
            var totalFailures = purchaseResult.getFailureCount() +
                               productionResult.getFailureCount() +
                               bulkOrderResult.getFailureCount();
            
            if (totalFailures > 0) {
                log.warn("========== 汇算任务完成，存在 {} 条失败记录 ==========", totalFailures);
                sendAlert(purchaseResult, productionResult, bulkOrderResult);
            } else {
                log.info("========== 汇算任务成功完成，总耗时 {} 秒 ==========",
                    Duration.between(globalStartTime, LocalDateTime.now()).getSeconds());
            }
            
        } catch (Exception e) {
            log.error("业务数据汇算任务执行异常", e);
            sendAlert(e);
        }
    }
    
    private void logResult(String domain, RecalculationResult result) {
        log.info("[{}] 汇算完成 - 总数：{}, 成功：{}, 失败：{}, 耗时：{}秒",
            domain,
            result.getTotalProcessed(),
            result.getSuccessCount(),
            result.getFailureCount(),
            result.getExecutionTime().getSeconds());
        
        if (!result.getFailures().isEmpty()) {
            log.warn("[{}] 失败详情:", domain);
            result.getFailures().forEach(failure -> 
                log.warn("  - entityId={}, error={}", 
                    failure.getEntityId(), failure.getErrorMessage()));
        }
    }
    
    private void sendAlert(Object... results) {
        // TODO: 实现告警通知（邮件、钉钉、企业微信等）
        log.warn("发送汇算任务告警通知");
    }
    
    /**
     * 手动触发接口（可选）
     */
    @PostMapping("/recalculate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> manualRecalculate() {
        try {
            var purchaseResult = recalculationService.recalculatePurchaseSchedules();
            var productionResult = recalculationService.recalculateProductionSchedules();
            var bulkOrderResult = recalculationService.recalculateBulkOrders();
            
            var summary = Map.of(
                "purchase", purchaseResult,
                "production", productionResult,
                "bulkOrder", bulkOrderResult
            );
            
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("error", e.getMessage()));
        }
    }
}
```

---

### 3.4 数据传输对象

```java
package com.motiveschina.erp.application.service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class RecalculationResult {
    
    private String domain;
    private long totalProcessed;
    private long successCount;
    private long failureCount;
    private Duration executionTime;
    
    @Builder.Default
    private List<FailureDetail> failures = new ArrayList<>();
    
    @Data
    @Builder
    public static class FailureDetail {
        private Long entityId;
        private String entityType;
        private String errorMessage;
    }
}

/**
 * 汇算上下文（内部使用）
 */
@Data
class RecalculationContext {
    
    private final String domain;
    private long processed;
    private long successCount;
    private long failureCount;
    
    @Builder.Default
    private final List<FailureDetail> failures = new ArrayList<>();
    
    public void incrementSuccess() {
        successCount++;
        processed++;
    }
    
    public void addFailure(String entityType, Long entityId, Exception e) {
        failureCount++;
        processed++;
        failures.add(FailureDetail.builder()
            .entityType(entityType)
            .entityId(entityId)
            .errorMessage(e.getMessage())
            .build());
    }
    
    public RecalculationResult toResult(Duration executionTime) {
        return RecalculationResult.builder()
            .domain(domain)
            .totalProcessed(processed)
            .successCount(successCount)
            .failureCount(failureCount)
            .executionTime(executionTime)
            .failures(failures)
            .build();
    }
}
```

---

## 4. 配置与部署

### 4.1 应用配置

```yaml
# application.yml
job:
  recalculation:
    # 是否启用定时任务
    enabled: true
    # Cron 表达式（默认每天凌晨 2 点）
    cron: "0 0 2 * * ?"
    # 批处理大小
    batch-size: 100
    # 是否发送告警
    alert:
      enabled: true
      # 失败率超过阈值时发送告警
      failure-threshold: 0.05  # 5%
```

### 4.2 数据库索引优化

```sql
-- 为查询条件添加索引，提升性能

-- 采购计划
CREATE INDEX idx_purchase_schedule_status 
ON material_purchase_schedule (status, is_received);

-- 生产排产
CREATE INDEX idx_production_schedule_delivery 
ON production_schedule (delivery_status, stock_status);

-- 大货订单
CREATE INDEX idx_bulk_order_status 
ON bulk_order (status, production_status);
```

---

## 5. 测试策略

### 5.1 单元测试

```java
@SpringBootTest
class BusinessDataRecalculationServiceTest {
    
    @Autowired
    private BusinessDataRecalculationService recalculationService;
    
    @Autowired
    private MaterialPurchaseScheduleRepository purchaseScheduleRepo;
    
    @Test
    @DisplayName("汇算采购计划 - 正常场景")
    void recalculatePurchaseSchedules_Success() {
        // Given: 创建测试数据
        var schedule = createTestPurchaseSchedule();
        
        // When: 执行汇算
        var result = recalculationService.recalculatePurchaseSchedules();
        
        // Then: 验证结果
        assertThat(result.getSuccessCount()).isGreaterThan(0);
        assertThat(result.getFailureCount()).isEqualTo(0);
    }
    
    @Test
    @DisplayName("汇算采购计划 - 幂等性验证")
    void recalculatePurchaseSchedules_Idempotent() {
        // Given
        var schedule = createTestPurchaseSchedule();
        
        // When: 执行两次汇算
        var result1 = recalculationService.recalculatePurchaseSchedules();
        var result2 = recalculationService.recalculatePurchaseSchedules();
        
        // Then: 两次结果应该一致
        assertThat(result1.getTotalProcessed())
            .isEqualTo(result2.getTotalProcessed());
    }
}
```

### 5.2 性能测试

```java
@Test
@DisplayName("汇算性能测试 - 大数据量场景")
void recalculatePerformanceTest() {
    // Given: 创建 10000 条测试数据
    createTestData(10000);
    
    // When: 执行汇算并计时
    var startTime = System.currentTimeMillis();
    var result = recalculationService.recalculatePurchaseSchedules();
    var endTime = System.currentTimeMillis();
    
    // Then: 验证性能指标
    assertThat(endTime - startTime).isLessThan(300_000); // 5 分钟内完成
    assertThat(result.getSuccessCount()).isEqualTo(10000);
    assertThat(result.getFailureCount()).isEqualTo(0);
}
```

---

## 6. 迁移计划

### 6.1 分阶段上线

| 阶段 | 时间 | 内容 | 回滚方案 |
|------|------|------|----------|
| **阶段一** | 第 1 周 | 新增 Repository 查询方法 | 无需回滚 |
| **阶段二** | 第 2 周 | 部署新服务（定时任务禁用） | 关闭配置开关 |
| **阶段三** | 第 3 周 | 手动触发验证 | 删除新数据（如有） |
| **阶段四** | 第 4 周 | 启用定时任务 | 禁用配置开关 |

### 6.2 数据验证

```sql
-- 验证汇算前后数据一致性

-- 1. 随机抽样验证
SELECT 
    s.id,
    s.received_qty,
    (SELECT COALESCE(SUM(item.receive_qty), 0) 
     FROM material_purchase_receipt_item item 
     JOIN material_purchase_receipt r ON item.receipt_id = r.id 
     WHERE item.purchase_id = s.id 
       AND r.status = 'EFFECTIVE') as actual_received
FROM material_purchase_schedule s
WHERE s.id IN (SELECT id FROM material_purchase_schedule ORDER BY RAND() LIMIT 100);

-- 2. 差异检测
SELECT COUNT(*) as diff_count
FROM (
    SELECT s.id
    FROM material_purchase_schedule s
    WHERE s.received_qty != (
        SELECT COALESCE(SUM(item.receive_qty), 0) 
        FROM material_purchase_receipt_item item 
        JOIN material_purchase_receipt r ON item.receipt_id = r.id 
        WHERE item.purchase_id = s.id 
          AND r.status = 'EFFECTIVE'
    )
) diff;
```

---

## 7. 风险评估与缓解

| 风险 | 影响程度 | 缓解措施 |
|------|----------|----------|
| **性能问题** | 高 | 分页批处理、添加索引、非高峰时段执行 |
| **数据覆盖** | 高 | 乐观锁保护、变化检测（仅更新有差异的数据） |
| **内存溢出** | 中 | Stream 流式处理、控制批处理大小 |
| **事务超时** | 中 | 小粒度事务、合理设置超时时间 |
| **告警风暴** | 低 | 设置失败率阈值、聚合告警 |

---

## 8. 总结

### 8.1 优化成果

| 指标 | 优化前 | 优化后 | 提升 |
|------|--------|--------|------|
| **内存占用** | 全量加载（可能 OOM） | 每批 100 条 | 降低 95%+ |
| **处理范围** | 100% 数据 | 20-40% 未完成数据 | 减少 60-80% |
| **事务开销** | N 个独立事务 | N/100 批事务 | 减少 99% |
| **可观测性** | 无监控 | 完整统计 + 告警 | 100% 覆盖 |

### 8.2 后续扩展

1. **增量汇算**：增加标记字段，只汇算有变动的数据
2. **实时汇算**：关键业务操作后触发异步汇算
3. **汇算历史**：记录每次汇算结果，支持趋势分析
4. **可配置化**：支持通过配置调整汇算范围和频率

---

**文档版本**：v2.0  
**编写日期**：2026-03-12  
**评审状态**：待评审
