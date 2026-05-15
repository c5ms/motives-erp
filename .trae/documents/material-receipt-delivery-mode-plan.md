# 收料单运输责任改造方案

## 一、业务背景

### 当前问题
1. 创建出运委托时，无法区分哪些收料批次需要出运
2. `isShipped` 字段语义不够清晰，无法表达"不需要出运"状态
3. 提交收料单后直接生成库存，但实际货权转移应在"完成"时

### 目标
1. 创建收料单时明确运输责任（供应商负责/我司负责）
2. 出运委托筛选更精准（只筛选需要出运的批次）
3. 提交不生成库存，完成才生成库存（货权转移）

## 二、核心概念

### 运输责任 vs 执行方

| 概念 | 语义 | 收料单是否关心 |
|------|------|---------------|
| **运输责任方** | 谁负责安排运输、承担风险 | ✅ 关心 |
| **执行方** | 谁实际运输（供应商、我司、第三方物流） | ❌ 不关心 |

### 场景分析

| 场景 | 运输责任方 | 执行方 | isOwnTransport |
|------|-----------|--------|----------------|
| 供应商送货 | 供应商 | 供应商自己或第三方物流 | `false` |
| 我司运输 | 我司 | 我司自己或第三方物流 | `true` |

**结论**：收料单关心的是"谁负责运输"，不是"谁实际送货"。第三方物流只是执行者，责任方还是供应商或我司。

## 三、状态设计

### MaterialReceiptStatus 状态流转

```
DRAFT → EFFECTIVE → COMPLETED → CANCELED
```

| 状态 | 语义 | 库存影响 | 允许操作 |
|------|------|----------|----------|
| `DRAFT` | 草稿 | 无 | 编辑、删除、提交 |
| `EFFECTIVE` | 已提交（用户确认数据） | 无 | 编辑实际数量、完成、创建出运委托 |
| `COMPLETED` | 已完成 | **生成实际库存** | 终态，不可编辑 |
| `CANCELED` | 已取消 | 无 | 终态 |

### CompleteStatus 新增 NA

```java
public enum CompleteStatus implements DomainEnum {
    PENDING,      // 待处理
    ONGOING,      // 执行中
    COMPLETED,    // 已完成
    NA            // 不需要
}
```

### MaterialBatch.shipmentStatus 状态流转

| isOwnTransport | 提交时 shipmentStatus | 订舱提交时 |
|-----------------|----------------------|-----------|
| `false`（供应商负责） | 自动 `NA` | 无需订舱 |
| `true`（我司负责） | `PENDING` | 订舱提交后 → `COMPLETED` |

## 四、新增字段

### MaterialReceipt 新增字段

| 字段 | 类型 | 语义 |
|------|------|------|
| `isOwnTransport` | Boolean | 是否我司负责运输 |

```java
@Column(name = "is_own_transport")
private Boolean isOwnTransport = false;
```

| isOwnTransport | 语义 | 出运委托 |
|----------------|------|----------|
| `true` | 我司负责运输 | 需要走出运流程 |
| `false` | 供应商负责运输 | 不需要出运 |

### MaterialBatch 字段变更

| 原字段 | 新字段 | 说明 |
|------|------|------|
| `isShipped` (Boolean) | `shipmentStatus` (CompleteStatus) | 改为枚举类型，新增 NA 状态 |

## 五、流程设计

### 供应商负责运输流程

```
创建（isOwnTransport=false，expectedQty）
    ↓
提交 EFFECTIVE（shipmentStatus=NA）
    ↓
填写 receiveQty
    ↓
完成 COMPLETED（生成库存）
```

### 我司负责运输流程

```
创建（isOwnTransport=true，expectedQty）
    ↓
提交 EFFECTIVE（shipmentStatus=PENDING）
    ↓
出运委托（出运数量=expectedQty）
    ↓
订舱提交（shipmentStatus=COMPLETED）
    ↓
填写 receiveQty
    ↓
完成 COMPLETED（生成库存）
```

## 六、技术实现清单

### 后端修改

#### 1. 枚举定义

| 文件 | 修改内容 |
|------|----------|
| `CompleteStatus.java` | 新增 `NA` 枚举值 |
| `MaterialReceiptStatus.java` | 新增 `COMPLETED` 枚举值 |

#### 2. 实体修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceipt.java` | 新增 `isOwnTransport` 字段（Boolean） |
| `MaterialBatch.java` | `isShipped` 改为 `shipmentStatus`（CompleteStatus） |

#### 3. DTO/VO/Query 修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceiptDto.java` | 新增 `isOwnTransport` 字段 |
| `MaterialReceiptVo.java` | 新增 `isOwnTransport` 字段 |
| `MaterialReceiptQuery.java` | 新增 `isOwnTransport` 查询条件 |
| `MaterialBatchDto.java` | `isShipped` 改为 `shipmentStatus` |
| `MaterialBatchVo.java` | `isShipped` 改为 `shipmentStatus` |

#### 4. Converter 修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceiptConverter.java` | 映射 `isOwnTransport` 字段 |
| `MaterialBatchConverter.java` | 映射 `shipmentStatus` 字段 |

#### 5. Service 修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceiptService.java` | 1. `submit()` 状态改为 EFFECTIVE，根据 isOwnTransport 设置 shipmentStatus<br>2. 新增 `complete()` 方法，状态改为 COMPLETED，生成库存<br>3. `revoke()` 校验 shipmentStatus |
| `DeliveryRequestService.java` | 1. 筛选条件改为 `isOwnTransport=true` 且 `shipmentStatus=PENDING`<br>2. 出运数量自动填充改为 `expectedQty` |
| `DeliveryBookingService.java` | 1. `submit()` 标记 `shipmentStatus=COMPLETED`<br>2. `revoke()` 回退 `shipmentStatus=PENDING` |

#### 6. Manager 修改

| 文件 | 修改内容 |
|------|----------|
| `StockManager.java` | `confirmMaterialReceipt()` 移到 `complete()` 中调用 |

#### 7. Repository 修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialBatchRepository.java` | 新增查询方法 `findByShipmentStatusAndIsOwnTransport` |

#### 8. 数据库迁移

| 内容 | 说明 |
|------|------|
| `material_receipt` 表 | 新增 `is_own_transport` 列（BOOLEAN，默认 false） |
| `material_batch` 表 | `is_shipped` 改为 `shipment_status`，数据迁移：false→PENDING，true→COMPLETED |

### 前端修改

#### 1. Model 修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceiptDto.ts` | 新增 `isOwnTransport` 字段 |
| `MaterialBatchDto.ts` | `isShipped` 改为 `shipmentStatus` |

#### 2. Dictionary 修改

| 文件 | 修改内容 |
|------|----------|
| `SysDictionary.ts` | 无需修改（使用 CompleteStatus） |

#### 3. 页面修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceiptEdit.vue` | 1. 新增"我司负责运输"开关<br>2. 新增完成按钮<br>3. 提交后允许编辑 receiveQty |
| `MaterialReceiptMgr.vue` | 1. 新增"运输责任"列（我司/供应商）<br>2. 新增出运状态列<br>3. 新增完成操作 |
| `DeliveryRequestEdit.vue` | 筛选条件改为 `isOwnTransport=true` |

#### 4. API 修改

| 文件 | 修改内容 |
|------|----------|
| `MaterialReceiptApi.ts` | 新增 `complete()` 方法 |

## 七、出运委托筛选逻辑

### 筛选条件

```sql
SELECT * FROM material_batch mb
JOIN material_receipt mr ON mb.material_receipt_id = mr.id
WHERE mr.is_own_transport = true
AND mb.shipment_status = 'PENDING'
AND mr.status = 'EFFECTIVE'
```

### 出运数量自动填充

| 原逻辑 | 新逻辑 |
|----------|--------|
| 出运数量 = `receiveQty`（收料数量） | 出运数量 = `expectedQty`（发料数量） |

## 八、实施顺序

### Phase 1: 后端基础改造
1. 修改 `CompleteStatus`、`MaterialReceiptStatus` 枚举
2. 修改实体 `MaterialReceipt`、`MaterialBatch`
3. 修改 DTO/VO/Query/Converter
4. 数据库迁移脚本

### Phase 2: 后端流程改造
1. 修改 `MaterialReceiptService.submit()`、新增 `complete()`
2. 修改 `StockManager.confirmMaterialReceipt()` 调用时机
3. 修改 `DeliveryRequestService` 筛选逻辑和出运数量填充
4. 修改 `DeliveryBookingService` 标记/回退 shipmentStatus

### Phase 3: 前端改造
1. 修改 Model
2. 修改页面组件
3. 新增 API 方法

### Phase 4: 测试验证
1. 后端单元测试
2. 前端类型检查
3. 业务流程测试

## 九、待确认事项

| 事项 | 状态 |
|------|------|
| receiveQty 与 shipQty 不一致时的处理 | 待物流部门确认 |
| 审批流程是否需要独立状态 | 后续增加，当前先实现基础流程 |