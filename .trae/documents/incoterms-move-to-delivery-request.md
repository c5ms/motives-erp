# 实施计划：将 incoterms 从 MaterialShipment 提升到 DeliveryRequest

## 背景
当前 `incoterms`（价格条款）存储在 `MaterialShipment` 实体中，从采购单获取。这导致：
1. 同一出运委托下的多个物料出运可能有不同的 incoterms，需要一致性校验代码
2. 数据冗余，每个物料出运都存储一份
3. 价格条款（FOB、CIF 等）是按出运批次设置的，而非按物料单品

## 目标
1. 在 `DeliveryRequest` 实体增加 `incoterms` 字段，创建时必填，不可修改
2. 删除 `MaterialShipment` 实体的 `incoterms` 字段
3. 所有使用 `MaterialShipment.incoterms` 的地方改为使用 `DeliveryRequest.incoterms`

## 实施步骤

### 第一阶段：后端实体层修改

#### 1.1 DeliveryRequest.java 实体
- 增加 `incoterms` 字段（`@Column(name = "incoterms", length = 50)`）
- 添加注释：价格条款（FOB、CIF等），创建时必填，提交后不可修改
- 在 `submit()` 方法中不做特殊处理（字段本身不可修改由前端控制）
- 数据库：需要执行 `ALTER TABLE delivery_request ADD COLUMN incoterms VARCHAR(50)`

#### 1.2 MaterialShipment.java 实体
- 删除 `incoterms` 字段（第150-151行）
- 删除相关注释
- 数据库：需要执行 `ALTER TABLE material_shipment DROP COLUMN incoterms`

### 第二阶段：后端 DTO/Converter 层修改

#### 2.1 DeliveryRequestDto.java
- 增加 `incoterms` 字段
- 添加 `@Schema(description = "价格条款（FOB、CIF等），创建时必填，提交后不可修改")`

#### 2.2 MaterialShipmentDto.java
- 删除 `incoterms` 字段（第131-132行）

#### 2.3 MaterialShipmentConverter.java
- 删除 `dto.setIncoterms(shipment.getIncoterms());`（第64行）

#### 2.4 DeliveryRequestConverter.java
- 增加 `incoterms` 字段的映射

### 第三阶段：后端 Service 层修改

#### 3.1 DeliveryRequestService.java
- `save()` 方法：
  - 新建时：增加 `incoterms` 必填校验 `AssertionUtils.must(dto.getIncoterms() != null, "价格条款必填")`
  - 设置 `request.setIncoterms(dto.getIncoterms())`
  - 编辑时：不允许修改 incoterms（草稿状态也不允许修改，因为用户要求"不可修改")

- `addMaterials()` 方法：
  - 删除 `shipment.setIncoterms(contractIncoterms);`（第432行）
  - 删除 incoterms 一致性校验相关代码（第417-419行）

- `getRequiredIncotermsForRequest()` 方法：
  - 删除对 MaterialShipment.incoterms 的查询（第298-299行）
  - 改为直接返回 `request.getIncoterms()`

- `validateIncotermsConsistencyForBatchSelection()` 方法：
  - 删除此方法或简化逻辑（不再需要校验采购单的 incoterms）

- `addBulks()` 方法（大货相关，本次不处理，但需要考虑兼容性）：
  - 暂时保留 BulkShipment.incoterms 的校验逻辑

### 第四阶段：报关导出修改

#### 4.1 CustomsDeclarationService.java
- `buildFromMaterialGroup()` 方法：
  - 修改 `String incoterms = headerSrc.getIncoterms();`（第572行）
  - 改为从 DeliveryRequest 获取：`headerSrc.getDeliveryRequestId()` → 查询 DeliveryRequest → `request.getIncoterms()`
  - 或者在方法参数中传入 DeliveryRequest

### 第五阶段：前端修改

#### 5.1 DeliveryRequestDto.ts
- 增加 `incoterms?: string;` 字段

#### 5.2 MaterialShipmentDto.ts
- 删除 `incoterms?: string;` 字段（第50行）

#### 5.3 DeliveryRequestEdit.vue
- 在表单中增加 incoterms 输入控件
- 使用字典选择器（FOB、CIF、CFR 等选项）
- 创建时必填，提交后禁用（不可修改）
- 位置建议：放在"报关模式"字段附近

#### 5.4 其他前端文件
- 检查是否有其他地方使用 MaterialShipment.incoterms，如有则修改

### 第六阶段：数据库迁移

#### 6.1 数据迁移脚本
```sql
-- 1. 为 delivery_request 添加 incoterms 列
ALTER TABLE delivery_request ADD COLUMN incoterms VARCHAR(50);

-- 2. 数据迁移：从已有物料出运的 incoterms 复制到出运委托
-- 取每个委托下物料出运的首条 incoterms 值
UPDATE delivery_request dr
SET incoterms = (
    SELECT ms.incoterms
    FROM material_shipment ms
    WHERE ms.delivery_request_id = dr.id
    AND ms.incoterms IS NOT NULL
    AND ms.incoterms != ''
    LIMIT 1
)
WHERE dr.good_type = 'MATERIAL';

-- 3. 删除 material_shipment 的 incoterms 列
ALTER TABLE material_shipment DROP COLUMN incoterms;
```

## 影响范围分析

### 需要修改的文件清单

**后端：**
1. `DeliveryRequest.java` - 增加 incoterms 字段
2. `MaterialShipment.java` - 删除 incoterms 字段
3. `DeliveryRequestDto.java` - 增加 incoterms 字段
4. `MaterialShipmentDto.java` - 删除 incoterms 字段
5. `MaterialShipmentConverter.java` - 删除 incoterms 映射
6. `DeliveryRequestConverter.java` - 增加 incoterms 映射
7. `DeliveryRequestService.java` - 修改保存逻辑、删除一致性校验
8. `CustomsDeclarationService.java` - 修改 incoterms 获取方式

**前端：**
1. `DeliveryRequestDto.ts` - 增加 incoterms 字段
2. `MaterialShipmentDto.ts` - 删除 incoterms 字段
3. `DeliveryRequestEdit.vue` - 增加 incoterms 输入控件

### 不处理的文件（大货相关，稍后处理）
- `BulkShipment.java`
- `BulkShipmentDto.java`
- `BulkShipmentConverter.java`
- `DeliveryRequestBulks.vue`
- 其他大货相关文件

## 风险评估

1. **数据迁移风险**：已有数据需要正确迁移，确保每个出运委托都有正确的 incoterms
2. **兼容性风险**：大货出运仍使用 BulkShipment.incoterms，需要确保两种场景不冲突
3. **校验逻辑简化**：删除一致性校验后，需要确保新逻辑正确

## 验证要点

1. 创建物料出运委托时，incoterms 必填
2. 提交后 incoterms 不可修改
3. 报关导出时 incoterms 正确显示
4. 已有数据迁移正确