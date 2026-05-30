# BulkOrder 生产工厂同步修改计划

## 一、问题背景

| 问题 | 现状 | 影响 |
|------|------|------|
| 双向关联未同步 | `createScheduleForOrder` 只设置 `schedule.setBulkOrder(order)`，未设置 `order.setProductionSchedule(schedule)` | 订单不知道自己的排产计划 |
| 生产工厂缺失 | BulkOrder 只有 `takingFactory`（接单工厂），没有 `productionFactory`（生产工厂） | 订单不知道在哪里生产 |
| 物料需求计算需额外查询 | 计算物料需求时需要额外查询排产计划获取工厂信息 | 性能开销、数据不一致风险 |

## 二、修改目标

1. BulkOrder 增加 `productionFactory` 属性，记录生产工厂
2. 排产创建/提交/撤销时同步订单的排产关联和工厂信息
3. 计算物料需求时直接从订单读取排产信息，减少查询开销

## 三、修改步骤

### 步骤1：BulkOrder 实体增加 productionFactory 属性

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/order/BulkOrder.java`

**修改内容**：
```java
// 生产工厂（排产确认后从 ProductionSchedule.factory 同步）
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "production_factory_id")
private Factory productionFactory;
```

**数据库**：需增加字段 `production_factory_id`

---

### 步骤2：ProductionManager.createScheduleForOrder 设置双向关联

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/application/manager/ProductionManager.java`

**修改内容**：
```java
public void createScheduleForOrder(BulkOrder order) {
    if (!order.isEffective()) return;
    if (productionScheduleRepository.existsByBulkOrderId(order.getId())) return;
    
    var schedule = ProductionSchedule.create(order);
    schedule.tidy();
    productionScheduleRepository.save(schedule);
    
    // 新增：设置双向关联
    order.setProductionSchedule(schedule);
    bulkOrderRepository.save(order);
}
```

---

### 步骤3：ProductionManager.submitSchedule 同步生产工厂

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/application/manager/ProductionManager.java`

**修改内容**：
```java
public void submitSchedule(Long scheduleId) {
    var schedule = productionScheduleRepository.require(scheduleId);
    
    // ... 校验逻辑不变 ...
    
    schedule.setStatus(ProductionScheduleStatus.EFFECTIVE);
    schedule.tidy();
    productionScheduleRepository.save(schedule);
    
    // 新增：同步订单的生产工厂
    var order = schedule.getBulkOrder();
    if (order != null) {
        order.setProductionFactory(schedule.getFactory());
        bulkOrderRepository.save(order);
    }
}
```

---

### 步骤4：增加排产撤销时清除生产工厂

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/application/manager/ProductionManager.java`

**新增方法**：
```java
/**
 * 撤销排产，清除订单的排产关联和工厂信息
 */
public void revokeSchedule(Long scheduleId) {
    var schedule = productionScheduleRepository.require(scheduleId);
    AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.EFFECTIVE, "只有生效状态的排产可以撤销");
    
    schedule.setStatus(ProductionScheduleStatus.DRAFT);
    schedule.tidy();
    productionScheduleRepository.save(schedule);
    
    // 清除订单的生产工厂
    var order = schedule.getBulkOrder();
    if (order != null) {
        order.setProductionFactory(null);
        bulkOrderRepository.save(order);
    }
}
```

---

### 步骤5：BulkBomService.calculateMaterialRequest 从订单读取排产信息

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/application/service/BulkBomService.java`

**修改内容**：
```java
@Transactional(rollbackFor = Exception.class)
public List<MaterialRequestDto> calculateMaterialRequest(Long planId) {
    var bom = bulkBomRepository.require(planId);

    // 1. 更新 BOM 订单聚合信息
    var orders = bulkOrderRepository.findByBulkBomId(bom.getId());
    bom.update(orders);
    bulkBomRepository.save(bom);

    // 2. 计算物料需求
    materialCalculator.calculatePurchaseDemand(bom, orders);

    // 3. 同步排产信息（直接从订单读取）
    var materials = bom.getGroups().stream()
        .flatMap(g -> g.getMaterials().stream())
        .toList();
    for (var order : orders) {
        var schedule = order.getProductionSchedule();
        if (schedule != null && schedule.getFactory() != null) {
            materialCalculator.updateProductionDemand(schedule, materials);
        }
    }

    // 4. 标记已计算
    bom.markMrpCalculated();
    bulkBomRepository.save(bom);

    return listMaterialRequest(planId);
}
```

---

### 步骤6：前端 DTO 同步（可选）

**文件**：`motives-erp-ui/src/application/model/dto/BulkOrderDto.ts`

**修改内容**：
```typescript
productionFactory?: Partial<FactoryDto>;
```

---

## 四、同步场景汇总

| 场景 | 触发方法 | 同步操作 |
|------|---------|---------|
| 排产创建 | `createScheduleForOrder` | `order.setProductionSchedule(schedule)` |
| 排产提交 | `submitSchedule` | `order.setProductionFactory(schedule.getFactory())` |
| 排产撤销 | `revokeSchedule`（新增） | `order.setProductionFactory(null)` |
| 排产删除 | 需补充 | `order.setProductionSchedule(null)` + `order.setProductionFactory(null)` |
| 工厂变更 | 需补充 | `order.setProductionFactory(newFactory)` |

---

## 五、验证清单

1. 排产创建后，订单的 `productionSchedule` 是否正确设置
2. 排产提交后，订单的 `productionFactory` 是否正确同步
3. 排产撤销后，订单的 `productionFactory` 是否正确清除
4. 计算物料需求时，MaterialRequest 的 `factory` 是否正确填充
5. 前端物料需求列表的"工厂"列是否正确显示