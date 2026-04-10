# Manager 设计指南

> **核心目的**：让开发人员快速判断：什么逻辑应该在 Manager、什么时候创建新 Manager、写的时候注意什么。

---

## 定位

**Service 是用户操作的入口，Manager 是业务逻辑的核心。**

用户点什么按钮，Service 就编排什么；真正的业务规则和级联更新，放 Manager。

**系统基础，非常简单的功能除外**

| 层级 | 定位 | 职责 |
|------|------|------|
| Service | 用户操作的入口 | 接收请求、权限校验、调用 Manager、控制事务 |
| Manager | 业务逻辑的核心 | 封装业务规则、处理级联更新、可被多处调用 |

---

## 一、什么逻辑应该在 Manager

### 判断标准

| 放入 Manager | 保留在 Service |
|-------------|---------------|
| 跨实体的状态联动 | 简单 CRUD |
| 一个业务动作更新多个聚合根 | 单表查询 |
| 有业务含义的状态流转 | DTO 转换 |
| 需要内部查询关联数据 | 参数校验 |
| 多个 Service 共享的逻辑 | 事务控制 |

### 快速判断口诀

> **"跨实体、有联动、可复用" → Manager**
> **"单实体、纯查询、无状态" → Service**

### 典型场景示例

| 场景 | 是否用 Manager | 理由 |
|------|--------------|------|
| 合同提交 → 更新计划状态 → 更新需求状态 | ✅ 用 | 跨实体状态联动 |
| 根据ID查询订单详情 | ❌ 不用 | 纯查询 |
| 排产调厂 → 原排产失效 → 新排产创建 | ✅ 用 | 跨实体业务动作 |
| 保存订单明细 | ❌ 不用 | 单实体操作 |
| 核料完成 → 更新排产状态 → 生成库存 | ✅ 用 | 跨实体联动 |
| 分页查询列表 | ❌ 不用 | 纯查询 |

---

## 二、什么时候创建新 Manager

### 创建时机

| 情况 | 是否新建 | 示例 |
|------|---------|------|
| 新业务模块有跨实体协调逻辑 | ✅ 新建 | 生产模块 → ProductionManager |
| 现有 Manager 职责已满 | ✅ 新建 | SettlementManager 从 ProductionManager 拆分 |
| 只有一个 Service 需要用 | ❌ 放 Service | 逻辑放 Service 即可 |
| 逻辑简单，不值得封装 | ❌ 放 Service | 避免过度设计 |

### 命名规范

按业务模块命名：`{业务模块}Manager`

### 职责边界

一个 Manager 管一个业务模块的跨实体协调逻辑。

---

## 三、写 Manager 的核心原则

### 1. 方法设计

| 原则 | 说明 |
|------|------|
| 单一职责 | 一个方法完成一个完整业务动作 |
| 入口简洁 | 只传核心实体，内部查询关联数据 |
| 内部查询 | 关联数据在 Manager 内部查询，不让 Service 传入 |

### 2. 方法命名

**原则**：方法命名表达业务动作，一看就知道做什么。

| ❌ 不好的命名 | ✅ 更好的命名 | 问题 |
|--------------|--------------|------|
| `request` | `createScheduleForOrder` | 不知道请求什么 |
| `report` | `submitProductionReport` | 动词不明确 |
| `delivery` | `syncDeliveryStatus` | 不清楚做什么 |
| `applyFullTransfer` | `transferSchedule` | 冗余修饰词 |

### 3. 注释规范

**类注释**：说明职责边界
```java
/**
 * 生产业务协调器
 * 职责：封装排产生命周期、合同关联、核料流程的核心业务逻辑
 */
```

**分组注释**：按业务领域分组
```java
// ==================== 排产申请 ====================
// ==================== 生产报告 ====================
// ==================== 核料流程 ====================
```

**方法注释**：业务效果 + 关键步骤
```java
/**
 * 排产调厂，将原排产转移至新工厂
 * 1. 验证无生产记录和发货记录
 * 2. 原排产状态变为已调厂
 * 3. 创建新排产（继承订单信息，设置新工厂/交期/单价）
 */
```

### 4. 禁止事项

| 禁止 | 理由 |
|------|------|
| ❌ 调用 Service | Manager 是被 Service 调用的 |
| ❌ 加 `@Transactional` | 事务由 Service 控制 |
| ❌ 接收 DTO 作为参数 | 使用领域对象 |
| ❌ 返回 DTO | 返回领域对象或 void |

### 5. 判断逻辑归属

**原则**：业务规则判断放 Manager，参数格式校验放 Service。

| 判断类型 | 责任层 | 示例 |
|----------|--------|------|
| 业务规则判断 | Manager | `schedule.getStockStatus() == PENDING` |
| 数据存在性判断 | Manager | `requests.isEmpty()` |
| 参数格式校验 | Service | `dto.getId() != null` |
| 权限校验 | Service | `allow(action)` |

**理由**：Manager 方法应可独立调用，业务规则判断是业务逻辑的一部分。

---

## 四、完整示例

```java
/**
 * 生产业务协调器
 * 职责：封装排产生命周期、合同关联、核料流程的核心业务逻辑
 */
@Component
@RequiredArgsConstructor
public class ProductionManager {

    private final ProductionScheduleRepository scheduleRepository;
    private final ProductionReportRepository reportRepository;
    private final ProductionMaterialRequestRepository requestRepository;
    private final MaterialCalculator materialCalculator;

    // ==================== 排产申请 ====================

    /**
     * 为生效订单创建排产记录
     * 1. 检查订单是否生效
     * 2. 创建排产并初始化明细
     * 3. 更新订单生产状态
     */
    public void createScheduleForOrder(BulkOrder order) {
        if (!order.isEffective()) return;
        if (scheduleRepository.existsByBulkOrderId(order.getId())) return;
        
        var schedule = ProductionSchedule.create(order);
        schedule.tidy();
        scheduleRepository.save(schedule);
        
        order.setProductionStatus(CompleteStatus.PENDING);
        bulkOrderRepository.save(order);
    }

    // ==================== 核料流程 ====================

    /**
     * 发起核料流程，计算理论消耗和余料
     * 1. 验证排产核料状态
     * 2. 查询物料需求并计算理论消耗/余料
     * 3. 更新排产核料状态
     */
    public void startMaterialReturn(ProductionSchedule schedule, ProductionMaterialReturn returnDoc) {
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已核料");
        
        var requests = requestRepository.findByScheduleId(schedule.getId());
        AssertionUtils.mustNot(requests.isEmpty(), "该排产无物料需求");
        
        for (var request : requests) {
            if (request.getReceivedQty() == null) continue;
            request.setReturnDoc(returnDoc);
            request.setExpectedConsumeQty(materialCalculator.calculateExpectedConsumeQty(request));
            request.setExpectedRemainQty(request.getReceivedQty().subtract(request.getExpectedConsumeQty()));
        }
        requestRepository.saveAll(requests);
        
        schedule.setStockStatus(CompleteStatus.ONGOING);
        scheduleRepository.save(schedule);
    }
}
```

---

## 五、快速决策流程

```
开始
  ↓
是否涉及多个实体？
  ├─ 否 → 放 Service
  └─ 是 ↓
       是否有状态联动？
         ├─ 否 → 放 Service
         └─ 是 ↓
              是否多个 Service 需要用？
                ├─ 否 → 可放 Service
                └─ 是 → 放 Manager
```

---

## 六、N+1 优化

一次查询所有数据，内存中用 `hasTheSameId()` 关联：

```java
// ✅ 正确：一次查询 + 内存关联
public void refreshContractReceiptTotals(MaterialPurchaseContract contract) {
    var entries = entryRepository.findByContractId(contract.getId());
    var items = itemRepository.findByContractIdAndReceiptStatusIn(contract.getId(), statuses);

    for (var entry : entries) {
        var entryItems = items.stream()
            .filter(item -> item.getContractEntry().hasTheSameId(entry))
            .toList();
        entry.update(entryItems);
    }
    entryRepository.saveAll(entries);
}

// ❌ 错误：N+1 查询
public void refreshContractReceiptTotals(MaterialPurchaseContract contract) {
    var entries = entryRepository.findByContractId(contract.getId());
    for (var entry : entries) {
        var items = itemRepository.findByEntryId(entry.getId());  // N 次查询
        entry.update(items);
        entryRepository.save(entry);
    }
}
```