# 收料单状态流简化方案实施计划

## 一、方案概述

### 当前方案

* 状态：DRAFT → EFFECTIVE → COMPLETED → CANCELED

* shipmentStatus：PENDING → COMPLETED / NA

* 提交：确认收料计划，不生成库存

* 完成：确认入库，生成库存

### 简化方案

* 状态：DRAFT → EFFECTIVE → CANCELED

* 去掉 shipmentStatus 字段

* 提交：确认入库，生成库存（必须有入库数量）

* 出运状态从 MaterialShipment 关联推断

***

## 二、后端改动

### 2.1 MaterialReceiptStatus 枚举

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/receive/MaterialReceiptStatus.java`

**改动**: 去掉 COMPLETED 枚举值

```java
public enum MaterialReceiptStatus implements DomainEnum {
    DRAFT,
    EFFECTIVE,
    CANCELED
}
```

### 2.2 MaterialBatch 实体

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/receive/MaterialBatch.java`

**改动**:

1. **去掉 shipmentStatus 字段及相关代码**

   * 删除字段：`private CompleteStatus shipmentStatus;`

   * 删除注解：`@Enumerated(EnumType.STRING)` 和 `@Column(name = "shipment_status", length = 20)`

2. **新增 company 冗余字段（查询优化）**

   * 添加字段：`private Company company;`

   * 添加注解：
   ```java
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "company_id")
   private Company company;
   ```

   * **设计原则**：下游继承上游的不可变一对一属性
     - MaterialBatch.company 继承自 PurchaseOrder.company
     - 减少查询 JOIN 层数（从4层减少到2层）
     - MaterialBatchConverter 已在处理 company 信息，说明前端需要此字段

   * **数据一致性保证**：
     - 创建时从 `purchaseOrderEntry.purchaseOrder.company` 复制
     - PurchaseOrder.company 创建后不可修改（业务规则）

### 2.3 MaterialReceiptService

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/MaterialReceiptService.java`

**改动**:

1. **submit() 方法**:

   * 添加入库数量校验：每个批次的 receiveQty 必须大于 0

   * 去掉 shipmentStatus 设置逻辑

   * 添加库存生成：调用 `stockManager.confirmMaterialReceipt(receipt)`

   * **保留我司运输校验**：检查 `MaterialBatch.materialShipment` 是否存在

   ```java
   if (Boolean.TRUE.equals(receipt.getIsOwnTransport())) {
       AssertionUtils.must(
           receipt.getItems().stream().allMatch(item -> item.getMaterialShipment() != null),
           "我司运输必须所有批次已安排出运委托"
       );
   }
   ```

2. **complete() 方法**: 删除整个方法

3. **revoke() 方法**:

   * 状态检查改为：`EFFECTIVE`（去掉 COMPLETED）

   * 保留库存回滚逻辑（EFFECTIVE 撤销时回滚库存）

   * 去掉 shipmentStatus 重置逻辑

4. **创建 MaterialBatch 时设置 company 字段**（新增）

   * 在两个创建 MaterialBatch 的地方添加：
   ```java
   batch.setCompany(purchaseOrderEntry.getPurchaseOrder().getCompany());
   ```

   * 位置1：`createMaterialReceiptFromProductionMaterialRequest()` 方法（第246行附近）
   * 位置2：`createMaterialReceiptFromPurchaseOrderEntry()` 方法（第290行附近）

### 2.4 MaterialReceiptActionChecker

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/actions/MaterialReceiptActionChecker.java`

**改动**:

* 去掉 `isCompleted` 变量

* revoke 权限改为：`Allow.allowWhen(isEffective, "只有已生效可撤销")`

### 2.5 MaterialReceiptAction

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/actions/MaterialReceiptAction.java`

**改动**: 无需改动（没有 complete 相关权限）

### 2.6 PurchaseSettlementService

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/PurchaseSettlementService.java`

**改动**: 结算条件从 COMPLETED 改为 EFFECTIVE

* `findAvailableForSettlement` 查询改为 EFFECTIVE 状态

### 2.7 MaterialReceiptRepository

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/receive/MaterialReceiptRepository.java`

**改动**: `findAvailableForSettlement` 查询条件改为 EFFECTIVE

### 2.8 MaterialBatchRepository

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/domain/material/receive/MaterialBatchRepository.java`

**改动**: `findItemsForShipment` 查询条件修改

* 去掉 `shipmentStatus` 参数

* 去掉 `i.shipmentStatus = :shipmentStatus` 条件

* 去掉 `r.isOwnTransport = true` 条件（允许草稿状态添加到出运单）

* 状态参数改为：支持 DRAFT 和 EFFECTIVE

* **查询优化**：利用 company 冗余字段，减少 JOIN 层数

**优化后的查询**（从4层JOIN减少到2层）：

```java
@Query("SELECT i FROM MaterialBatch i " +
       "JOIN FETCH i.materialReceipt r " +
       "LEFT JOIN FETCH i.material " +
       "LEFT JOIN FETCH i.supplier " +
       "WHERE r.status IN :statuses " +
       "AND i.materialShipment IS NULL " +
       "AND i.company.id = :sellerId")
List<MaterialBatch> findItemsForShipment(
    @Param("statuses") List<MaterialReceiptStatus> statuses, 
    @Param("sellerId") Long sellerId
);
```

**性能提升**：
- ✅ 去掉 `JOIN FETCH i.purchaseOrderEntry ce`
- ✅ 去掉 `JOIN FETCH ce.purchaseOrder c`
- ✅ 直接使用 `i.company.id` 替代 `c.company.id`
- ✅ 查询路径：MaterialBatch → MaterialReceipt（2层）

### 2.9 DeliveryRequestService

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/DeliveryRequestService.java`

**改动**: `listAvailableReceiptItems` 方法

* 调用 `findItemsForShipment` 时传入 `[DRAFT, EFFECTIVE]` 状态列表

* 去掉 `CompleteStatus.PENDING` 参数

### 2.10 DeliveryBookingService

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/DeliveryBookingService.java`

**改动**:

1. **markMaterialBatchesShipped()**: 删除整个方法（不再需要设置 shipmentStatus）
2. **unmarkMaterialBatchesShipped()**: 删除整个方法
3. **submit()**: 去掉调用 `markMaterialBatchesShipped(booking)`
4. **revoke()**: 去掉调用 `unmarkMaterialBatchesShipped(booking)`

### 2.11 MaterialBatchDto

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/MaterialBatchDto.java`

**改动**:

1. 去掉 `shipmentStatus` 字段（第184行）

2. **新增 companyId 字段**（配合 company 冗余字段）

   ```java
   @JsonProperty(access = JsonProperty.Access.READ_ONLY)
   @Schema(description = "往来账户ID（公司ID）", accessMode = Schema.AccessMode.READ_ONLY)
   private Long companyId;
   ```

   * 位置：在 company 字段之前（第210行附近）

### 2.12 MaterialBatchConverter

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/converter/MaterialBatchConverter.java`

**改动**:

1. 去掉 shipmentStatus 的转换（BeanUtil.copyProperties 会自动处理）

2. **简化 company 获取逻辑**（优化）

   * 原逻辑（第77-82行）：需要通过多层关联获取
   ```java
   if (item.getPurchaseOrderEntry() != null && item.getPurchaseOrderEntry().getPurchaseOrder() != null) {
       var contract = item.getPurchaseOrderEntry().getPurchaseOrder();
       if (contract.getCompany() != null) {
           dto.setCompany(BeanUtil.copyProperties(contract.getCompany(), CompanyVo.class));
       }
   }
   ```

   * 新逻辑：直接从 MaterialBatch.company 获取
   ```java
   if (item.getCompany() != null) {
       dto.setCompanyId(item.getCompany().getId());
       dto.setCompany(BeanUtil.copyProperties(item.getCompany(), CompanyVo.class));
   }
   ```

   * **性能提升**：不再需要 JOIN PurchaseOrderEntry 和 PurchaseOrder

***

## 三、前端改动

### 3.1 MaterialReceiptStatus 枚举

**文件**: `motives-erp-ui/src/application/model/enums/MaterialReceiptStatus.ts`

**改动**: 去掉 COMPLETED 枚举值

```typescript
export default {
  DRAFT: { name: 'DRAFT', label: '草稿', type: 'info' },
  EFFECTIVE: { name: 'EFFECTIVE', label: '生效', type: 'success' },
  CANCELED: { name: 'CANCELED', label: '已撤销', type: 'warning' },
};
```

### 3.2 MaterialBatchDto

**文件**: `motives-erp-ui/src/application/model/dto/MaterialBatchDto.ts`

**改动**:

1. 去掉 `shipmentStatus` 字段（第60行）

2. **新增 companyId 字段**（配合后端新增字段）

   ```typescript
   companyId?: number;
   ```

   * 位置：在 company 字段之前（第67行附近）

### 3.3 MaterialReceiptEdit.vue

**文件**: `motives-erp-ui/src/application/view/domain/material/MaterialReceiptEdit.vue`

**改动**:

1. 去掉 `canComplete` 计算属性
2. 去掉"完成"按钮
3. 去掉 `handleComplete` 方法
4. 去掉 `materialReceiptApi.complete` 调用
5. 提交校验改为：必须有入库数量（从后端校验）

### 3.4 MaterialReceiptItems.vue

**文件**: `motives-erp-ui/src/application/view/domain/material/MaterialReceiptItems.vue`

**改动**:

1. 去掉出运状态列（shipmentStatus）
2. 或者改为显示 MaterialShipment 关联状态（需要后端提供）

### 3.5 materialReceiptApi.ts

**文件**: `motives-erp-ui/src/application/api/materialReceiptApi.ts`

**改动**: 去掉 `complete()` API 方法

### 3.6 MaterialReceiptService.ts

**文件**: `motives-erp-ui/src/application/service/MaterialReceiptService.ts`

**改动**: 去掉 `canEditReceiveQty` 中对 EFFECTIVE 状态的特殊处理（如果不再需要）

***

## 四、数据库改动

### 4.1 新增 company_id 列

**必须执行**：为 MaterialBatch 表添加 company_id 列

```sql
ALTER TABLE material_batch ADD COLUMN company_id BIGINT;
ALTER TABLE material_batch ADD CONSTRAINT fk_material_batch_company FOREIGN KEY (company_id) REFERENCES company(id);
```

**数据迁移**：填充已有数据的 company_id

```sql
UPDATE material_batch mb
SET company_id = (
    SELECT po.company_id 
    FROM purchase_order_entry poe
    JOIN purchase_order po ON po.id = poe.purchase_order_id
    WHERE poe.id = mb.purchase_order_entry_id
)
WHERE mb.company_id IS NULL;
```

### 4.2 可选：删除 shipment_status 列

如果需要清理数据库，可以执行：

```sql
ALTER TABLE material_batch DROP COLUMN shipment_status;
```

**注意**: 这一步可以在后续版本中执行，不影响功能。

***

## 五、实施顺序

### Phase 0: 数据库准备（必须先执行）

1. 执行数据库迁移脚本：添加 company_id 列
2. 执行数据迁移：填充已有数据的 company_id

### Phase 1: 后端核心改动

1. MaterialReceiptStatus - 去掉 COMPLETED
2. MaterialBatch - 去掉 shipmentStatus 字段 + 新增 company 字段
3. MaterialReceiptService.submit() - 添加入库校验 + 库存生成
4. MaterialReceiptService.complete() - 删除方法
5. MaterialReceiptService.revoke() - 简化逻辑
6. MaterialReceiptService - 创建 MaterialBatch 时设置 company
7. MaterialReceiptActionChecker - 简化权限

### Phase 2: 后端关联改动

1. PurchaseSettlementService - 结算条件改为 EFFECTIVE
2. MaterialBatchRepository - 查询条件修改（利用 company 冗余字段）
3. DeliveryRequestService - 查询条件修改
4. DeliveryBookingService - 去掉 shipmentStatus 设置
5. MaterialBatchDto - 去掉字段
6. MaterialBatchConverter - 简化 company 获取逻辑

### Phase 3: 前端改动

1. MaterialReceiptStatus 枚举
2. MaterialBatchDto
3. MaterialReceiptEdit.vue - 去掉完成按钮
4. MaterialReceiptItems.vue - 去掉出运状态列
5. materialReceiptApi.ts - 去掉 complete API

### Phase 4: 测试验证

1. 后端编译测试
2. 前端类型检查
3. 功能测试：

   * 供应商运输：创建 → 填写入库数量 → 提交（生成库存）

   * 我司运输：创建 → 添加到出运单 → 填写入库数量 → 提交（生成库存）

   * 撤销：EFFECTIVE 撤销（回滚库存）

   * 结算：EFFECTIVE 状态可结算

   * 查询性能验证：findItemsForShipment 查询速度提升

***

## 六、风险点

### 6.1 已有数据兼容

* 已存在的 COMPLETED 状态收料单：需要数据迁移或保留兼容

* 已存在的 shipmentStatus 值：可以忽略，不影响功能

* **新增 company_id 数据迁移风险**：
  - 数据迁移脚本需要确保所有 MaterialBatch 都能正确获取 company_id
  - 如果 PurchaseOrder.company 为空，MaterialBatch.company_id 也会为空
  - 需要验证数据迁移后的数据完整性

### 6.2 出运状态显示

* 简化后出运状态需要从 MaterialShipment 关联推断

* 如果前端需要显示，需要后端提供计算字段或查询接口

### 6.3 入库数量修改

* 提交后修改入库数量需要撤销 → 修改 → 重新提交

* 这是合理的正式流程，但用户可能需要适应

### 6.4 company 冗余字段一致性风险（新增）

* **数据一致性保证**：
  - PurchaseOrder.company 创建后不可修改（业务规则）
  - MaterialBatch.company 在创建时从 PurchaseOrder.company 复制
  - 如果 PurchaseOrder.company 确实需要修改，需要同步更新所有关联的 MaterialBatch.company

* **查询性能 vs 数据一致性权衡**：
  - 冗余字段提升查询性能，但增加数据一致性维护成本
  - 当前方案假设 PurchaseOrder.company 不可修改，风险可控

* **其他查询场景验证**：
  - 需要验证其他查询是否也受益于 company 冗余字段
  - 如果有其他查询也通过多层 JOIN 获取 company，可以一并优化

***

## 七、后续优化（可选）

### 7.1 出运状态查询视图

创建视图或 DTO 方法，从 MaterialShipment 关联推断出运状态：

* 有 MaterialShipment 关联 = 已安排出运

* MaterialShipment 所属出运单已提交 = 已出运完成

### 7.2 入库数量调整功能

如果需要更灵活的调整，可以增加"调整入库"功能：

* EFFECTIVE 状态可调整入库数量

* 调整时记录调整日志

* 调整后重新计算库存

### 7.3 company 冗余字段的其他应用（新增）

**扩展优化范围**：

1. **其他实体也可以冗余存储 company**：
   - ProductionMaterialRequest（生产物料需求）
   - ProductionSchedule（排产）
   - 其他需要按 company 查询的下游实体

2. **统一查询优化模式**：
   - 建立"下游继承上游不可变属性"的设计规范
   - 在建模设计时主动考虑冗余字段
   - 减少多层 JOIN 查询

3. **查询性能监控**：
   - 建立查询性能监控机制
   - 识别多层 JOIN 查询瓶颈
   - 主动优化高频查询

### 7.4 PurchaseOrder.company 不可修改规则（新增）

**业务规则强化**：

* 在 PurchaseOrder 实体中添加 company 修改限制：
  ```java
  // 规则：采购单创建后公司不可修改
  public void setCompany(Company company) {
      AssertionUtils.must(this.company == null || this.company.equals(company), 
          "采购单创建后公司不可修改");
      this.company = company;
  }
  ```

* 或者在 PurchaseOrderService.update() 方法中校验：
  ```java
  // 规则：采购单创建后公司不可修改
  AssertionUtils.must(
      existing.getCompany().equals(command.getCompanyId()),
      "采购单创建后公司不可修改"
  );
  ```

* 这样可以确保 MaterialBatch.company 的数据一致性

