# Progress 枚举体系重构实施计划

---

## 一、调查结果总结

### 1.1 现有枚举情况

| 枚举名 | 位置 | 状态值 | 处理方式 |
|--------|------|--------|----------|
| **CompleteStatus** | `domain.core.model` | PENDING/ONGOING/COMPLETED/NA | 废弃，迁移到 Progress |
| **InvoiceProgress** | `domain.core.model` | NONE/PARTIAL/FULL | 保留 |
| **SettlementStatus** | `domain.core.model` | PENDING/ONGOING/COMPLETED | 重命名为 SettlementProgress，新增 NA |
| **ShipmentProgress** | `domain.material.receive` | PENDING/ONGOING/COMPLETED/NA | 移动到 `domain.core.model` |

### 1.2 使用 CompleteStatus 的实体

| 实体 | 字段 | 需迁移到 |
|------|------|----------|
| DeliveryRequest | deliveryStatus, customsStatus | DeliveryProgress, CustomsProgress |
| ProductionSchedule | stockStatus, deliveryStatus | MaterialCheckProgress, DeliveryProgress |
| BulkOrder | quotationStatus, budgetStatus, productionStatus, deliveryStatus | QuotationProgress, BudgetProgress, ProductionProgress, DeliveryProgress |
| SampleGarmentBorrowOrder | stockStatus | BorrowClearProgress |

### 1.3 MaterialBatch/MaterialReceipt 现有字段

| 实体 | 现有字段 | 缺失字段 |
|------|----------|----------|
| MaterialBatch | invoiceStatus, shipmentStatus | settlementProgress, customsProgress, costProgress, counterpartProgress |
| MaterialReceipt | shipmentStatus, settlementStatus, invoiceStatus | customsProgress, counterpartProgress |

---

## 二、实施步骤

### 第一阶段：枚举新建与迁移（P0）

#### 步骤 1：移动 ShipmentProgress 到 domain.core.model

**操作**：
- 将 `domain.material.receive.ShipmentProgress` 移动到 `domain.core.model.ShipmentProgress`
- 更新所有引用文件的 import 语句

**影响文件**：
- `domain/material/receive/MaterialBatch.java`
- `domain/material/receive/MaterialReceipt.java`
- `application/model/dto/MaterialBatchDto.java`
- `application/model/dto/MaterialReceiptDto.java`
- `application/converter/MaterialBatchConverter.java`
- `application/converter/MaterialReceiptConverter.java`
- 前端：`ShipmentProgress.ts`

#### 步骤 2：重命名 SettlementStatus 为 SettlementProgress

**操作**：
- 重命名 `domain.core.model.SettlementStatus` 为 `SettlementProgress`
- 新增 `NA` 枚举值
- 更新所有引用文件

**影响文件**：
- `domain/material/receive/MaterialReceipt.java`
- `domain/purchase/order/PurchaseOrder.java`
- `application/service/PurchaseSettlementService.java`
- `application/service/MaterialReceiptService.java`
- `application/actions/MaterialReceiptActionChecker.java`
- `application/manager/ShipmentValidator.java`
- `application/model/dto/MaterialReceiptDto.java`
- `application/converter/MaterialReceiptConverter.java`
- 前端：`SettlementStatus.ts` → `SettlementProgress.ts`

#### 步骤 3：新建 9 个 Progress 枚举

**新建文件**（全部放置于 `domain.core.model`）：

| 枚举名 | 值域 | 文件名 |
|--------|------|--------|
| CustomsProgress | NA/PENDING/ONGOING/COMPLETED | CustomsProgress.java |
| CostProgress | NA/COMPLETED | CostProgress.java |
| CounterpartProgress | NA/PENDING/COMPLETED | CounterpartProgress.java |
| DeliveryProgress | PENDING/ONGOING/COMPLETED | DeliveryProgress.java |
| MaterialCheckProgress | PENDING/ONGOING/COMPLETED | MaterialCheckProgress.java |
| BorrowClearProgress | PENDING/COMPLETED | BorrowClearProgress.java |
| QuotationProgress | PENDING/COMPLETED | QuotationProgress.java |
| BudgetProgress | PENDING/ONGOING/COMPLETED | BudgetProgress.java |
| ProductionProgress | PENDING/COMPLETED | ProductionProgress.java |

---

### 第二阶段：MaterialBatch/MaterialReceipt 迁移（P0）

#### 步骤 4：MaterialBatch 新增字段

**修改文件**：`domain/material/receive/MaterialBatch.java`

**新增字段**：
```java
@Enumerated(EnumType.STRING)
@Column(name = "settlement_progress", length = 20)
private SettlementProgress settlementProgress = SettlementProgress.NA;

@Enumerated(EnumType.STRING)
@Column(name = "customs_progress", length = 20)
private CustomsProgress customsProgress = CustomsProgress.NA;

@Enumerated(EnumType.STRING)
@Column(name = "cost_progress", length = 20)
private CostProgress costProgress = CostProgress.NA;

@Enumerated(EnumType.STRING)
@Column(name = "counterpart_progress", length = 20)
private CounterpartProgress counterpartProgress = CounterpartProgress.NA;
```

**删除字段**：
- `invoicedAmount`（移至台账管理）

#### 步骤 5：MaterialReceipt 新增字段

**修改文件**：`domain/material/receive/MaterialReceipt.java`

**新增字段**：
```java
@Enumerated(EnumType.STRING)
@Column(name = "customs_progress", length = 20)
private CustomsProgress customsProgress = CustomsProgress.NA;

@Enumerated(EnumType.STRING)
@Column(name = "counterpart_progress", length = 20)
private CounterpartProgress counterpartProgress = CounterpartProgress.NA;
```

**字段迁移**：
- `settlementStatus` → `settlementProgress`（类型从 SettlementStatus 改为 SettlementProgress）

#### 步骤 6：MaterialBatch 状态计算方法

**修改文件**：`domain/material/receive/MaterialBatch.java`

**新增方法**：
```java
public void calculateSettlementProgress() {
    // 规则：无结算单关联 → NA
    // 规则：有结算单关联且结算单生效 → COMPLETED
    // 规则：有结算单关联且结算单草稿 → PENDING
}

public void calculateCustomsProgress(MaterialShipment shipment) {
    // 规则：无出运 → NA
    // 规则：有出运无报关 → PENDING
    // 规则：有报关草稿 → ONGOING
    // 规则：报关生效 → COMPLETED
}

public void calculateCostProgress(BulkMaterialCost cost) {
    // 规则：无成本 → NA
    // 规则：有成本 → COMPLETED
}

public void calculateCounterpartProgress(GarmentInvoiceCounterpart counterpart) {
    // 规则：无对开记录 → NA
    // 规则：对开草稿 → PENDING
    // 规则：对开生效 → COMPLETED
}
```

#### 步骤 7：MaterialReceipt 汇总计算方法

**修改文件**：`domain/material/receive/MaterialReceipt.java`

**新增方法**：
```java
public void calculateSettlementProgress() {
    // 规则：全部 NA → NA
    // 规则：存在 PENDING → PENDING
    // 规则：存在 PENDING+COMPLETED → ONGOING
    // 规则：全部 COMPLETED → COMPLETED
}

public void calculateCustomsProgress() {
    // 同 settlementProgress 汇总逻辑
}

public void calculateCounterpartProgress() {
    // 同 settlementProgress 汇总逻辑
}
```

#### 步骤 8：PurchaseSettlementService 更新批次结算状态

**修改文件**：`application/service/PurchaseSettlementService.java`

**修改点**：
- 添加收料单到结算单：设置批次 `settlementProgress = PENDING`
- 提交结算单：设置批次 `settlementProgress = COMPLETED`
- 撤销结算单：设置批次 `settlementProgress = PENDING`
- 移除收料单：设置批次 `settlementProgress = NA`

#### 步骤 9：CustomsDeclarationService 更新批次报关状态

**修改文件**：`application/service/CustomsDeclarationService.java`

**修改点**：
- 报关提交：更新批次 `customsProgress = COMPLETED`
- 报关撤销：更新批次 `customsProgress = PENDING`

#### 步骤 10：BulkCostService 更新批次成本状态

**修改文件**：`application/service/BulkCostService.java`

**修改点**：
- 成本提交：更新批次 `costProgress = COMPLETED`
- 成本撤销：更新批次 `costProgress = NA`

#### 步骤 11：GarmentInvoiceCounterpartService 更新批次对开状态

**修改文件**：`application/service/GarmentInvoiceCounterpartService.java`

**修改点**：
- 对开提交：更新批次 `counterpartProgress = COMPLETED`
- 对开撤销：更新批次 `counterpartProgress = PENDING`

#### 步骤 12：DTO/Converter 更新

**修改文件**：
- `application/model/dto/MaterialBatchDto.java` - 新增字段
- `application/model/dto/MaterialReceiptDto.java` - 新增字段，迁移 settlementStatus
- `application/converter/MaterialBatchConverter.java` - 转换新字段
- `application/converter/MaterialReceiptConverter.java` - 转换新字段

#### 步骤 13：数据库迁移脚本

**新建文件**：`db/migration/V*_material_batch_progress.sql`

```sql
ALTER TABLE material_batch 
  ADD COLUMN settlement_progress VARCHAR(20) DEFAULT 'NA',
  ADD COLUMN customs_progress VARCHAR(20) DEFAULT 'NA',
  ADD COLUMN cost_progress VARCHAR(20) DEFAULT 'NA',
  ADD COLUMN counterpart_progress VARCHAR(20) DEFAULT 'NA';

ALTER TABLE material_receipt 
  ADD COLUMN customs_progress VARCHAR(20) DEFAULT 'NA',
  ADD COLUMN counterpart_progress VARCHAR(20) DEFAULT 'NA',
  CHANGE COLUMN settlement_status settlement_progress VARCHAR(20);

UPDATE material_batch SET settlement_progress = 
  CASE 
    WHEN purchase_settlement_id IS NOT NULL THEN 'PENDING'
    ELSE 'NA'
  END;
```

---

### 第三阶段：其他实体迁移（P1）

#### 步骤 14：DeliveryRequest 迁移

**修改文件**：`domain/delivery/request/DeliveryRequest.java`

**字段迁移**：
- `deliveryStatus: CompleteStatus` → `deliveryProgress: DeliveryProgress`
- `customsStatus: CompleteStatus` → `customsProgress: CustomsProgress`

#### 步骤 15：ProductionSchedule 迁移

**修改文件**：`domain/production/schedule/ProductionSchedule.java`

**字段迁移**：
- `stockStatus: CompleteStatus` → `materialCheckProgress: MaterialCheckProgress`
- `deliveryStatus: CompleteStatus` → `deliveryProgress: DeliveryProgress`

#### 步骤 16：BulkOrder 迁移

**修改文件**：`domain/bulk/order/BulkOrder.java`

**字段迁移**：
- `quotationStatus: CompleteStatus` → `quotationProgress: QuotationProgress`
- `budgetStatus: CompleteStatus` → `budgetProgress: BudgetProgress`
- `productionStatus: CompleteStatus` → `productionProgress: ProductionProgress`
- `deliveryStatus: CompleteStatus` → `deliveryProgress: DeliveryProgress`

#### 步骤 17：SampleGarmentBorrowOrder 迁移

**修改文件**：`domain/sample/borrow/SampleGarmentBorrowOrder.java`

**字段迁移**：
- `stockStatus: CompleteStatus` → `borrowClearProgress: BorrowClearProgress`

#### 步骤 18：各 Service 更新状态逻辑

**修改文件**：
- `application/service/DeliveryRequestService.java`
- `application/service/ProductionScheduleService.java`
- `application/service/BulkOrderService.java`
- `application/service/SampleGarmentBorrowService.java`

#### 步骤 19：DTO/Converter 更新

**修改文件**：
- `application/model/dto/DeliveryRequestDto.java`
- `application/model/dto/ProductionScheduleDto.java`
- `application/model/dto/BulkOrderDto.java`
- `application/model/dto/SampleGarmentBorrowOrderDto.java`
- 对应 Converter 文件

#### 步骤 20：数据库迁移脚本

**新建文件**：
- `db/migration/V*_delivery_request_progress.sql`
- `db/migration/V*_production_schedule_progress.sql`
- `db/migration/V*_bulk_order_progress.sql`
- `db/migration/V*_sample_borrow_progress.sql`

---

### 第四阶段：清理与废弃（P2）

#### 步骤 21：CompleteStatus 标记废弃

**修改文件**：`domain/core/model/CompleteStatus.java`

```java
@Deprecated(since = "2025-05", forRemoval = true)
public enum CompleteStatus implements DomainEnum {
    PENDING, ONGOING, COMPLETED, NA;
}
```

#### 步骤 22：前端适配

**修改文件**（前端项目 `motives-erp-ui`）：
- 新建枚举定义文件
- 更新 DTO 类型定义
- 更新列表筛选组件
- 更新状态显示组件

#### 步骤 23：单元测试补充

**新建文件**：
- `MaterialBatchProgressTest.java`
- `MaterialReceiptProgressTest.java`
- 各 Progress 枚举测试

---

## 三、风险与注意事项

| 风险项 | 说明 | 缓解措施 |
|--------|------|----------|
| **数据迁移** | CompleteStatus → Progress 需数据迁移 | 提供值映射脚本 |
| **NA 值处理** | 部分 Progress 新增 NA 值 | 默认值设置，迁移脚本补充 |
| **向后兼容** | 迁移期间可能影响前端 | 分阶段迁移，DTO 保持兼容 |
| **ShipmentProgress 移动** | 需更新大量 import | 使用 IDE 重构工具 |
| **SettlementStatus 重命名** | 影响多个 Service | 使用 IDE 重构工具 |

---

## 四、验收标准

| 标准 | 验收方法 |
|------|----------|
| 批次可查询结算进度 | 列表筛选 settlementProgress=COMPLETED |
| 批次可查询出运进度 | 列表筛选 shipmentProgress=ONGOING |
| 批次可查询报关进度 | 列表筛选 customsProgress=PENDING |
| 批次可查询开票进度 | 列表筛选 invoiceProgress=PARTIAL |
| 收料单汇总正确 | 查看收料单详情，汇总状态匹配批次状态 |
| 状态流转正确 | 操作后状态正确更新 |
| CompleteStatus 无新引用 | 全部迁移到 Progress 枚举 |

---

## 五、预估工作量

| 阶段 | 步骤数 | 预估工作量 |
|------|--------|-----------|
| 第一阶段：枚举新建 | 3 步 | 中等 |
| 第二阶段：物料模块迁移 | 10 步 | 较大 |
| 第三阶段：其他模块迁移 | 7 步 | 中等 |
| 第四阶段：清理废弃 | 3 步 | 较小 |

---

## 六、建议执行顺序

1. **先完成枚举新建**（步骤 1-3）- 基础工作
2. **再完成物料模块迁移**（步骤 4-13）- 核心业务
3. **然后完成其他模块迁移**（步骤 14-20）- 扩展业务
4. **最后清理废弃**（步骤 21-23）- 收尾工作