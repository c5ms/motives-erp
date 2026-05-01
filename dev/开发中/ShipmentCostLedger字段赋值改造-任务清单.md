# ShipmentCostLedger 字段赋值改造 - 任务清单

> **创建日期**：2026-05-01
> **预计总工时**：约6小时
> **改造目标**：修复交易对手缺失、补充货代实体关联、增强业务数据完整性

---

## 一、总体改造概览

### 改造背景

FinancialCostCalculator 创建 ShipmentCostLedger 时，部分场景遗漏了交易对手和货代信息设置，导致成本账数据不完整。

### 改造阶段

| 阶段 | 改造点 | 预计时间 | 前端改造 | 数据迁移 | 风险级别 | 状态 |
|------|--------|---------|---------|---------|---------|------|
| **阶段1** | P0-1 + P0-2（交易对手缺失） | 3小时10分钟 | ❌ 不需要 | ❌ 不需要 | 低风险 | ✅ 已完成 |
| **阶段2** | P1-1 + P1-2（货代实体关联） | 2小时 | ❌ 不需要 | ⚠️ 需要SQL迁移 | 中风险 | ✅ 已完成 |
| **阶段3** | P2-1（incoterms设置） | 1小时 | ❌ 不需要 | ❌ 不需要 | 低风险 | ✅ 已完成 |

---

## 二、详细任务列表

### 阶段1：交易对手缺失修复（P0级别）

#### 任务 P0-1：内部加价交易对手缺失

**问题**：MaterialIntercompanyLedger 有 seller 字段，成本账未设置 counterpartyCompany

**改造文件**：
- `FinancialCostCalculator.java`

**改造步骤**：

| 步骤 | 改造内容 | 文件位置 | 预计时间 | 状态 |
|------|---------|---------|---------|------|
| 1 | IntercompanyMarkupAggregate 增加 seller 字段 | 第716-758行 | 15分钟 | ⏳ 待开始 |
| 2 | findIntercompanyMarkupAggregate 增加 seller 参数 | 第459-467行 | 10分钟 | ⏳ 待开始 |
| 3 | addIntercompanyTransaction 传递 seller | 第172-191行 | 10分钟 | ⏳ 待开始 |
| 4 | buildIntercompanyMarkupLedgers 设置 counterpartyCompany | 第538-564行 | 10分钟 | ⏳ 待开始 |
| 5 | 单元测试编写 | - | 30分钟 | ⏳ 待开始 |
| 6 | 集成测试验证 | - | 30分钟 | ⏳ 待开始 |

**验证SQL**：
```sql
-- 内部加价交易对手验证
SELECT 
    shipment_id,
    owner_company_id,
    counterparty_company_id,
    counterparty_type,
    cost_type
FROM shipment_cost_ledger
WHERE cost_type IN ('FABRIC_MARKUP', 'ACCESSORY_MARKUP')
AND counterparty_company_id IS NOT NULL;  -- 应有记录
```

---

#### 任务 P0-2：其他费用交易对手缺失

**问题**：OtherFee 有完整收款方信息（payeeType + 5个实体字段），成本账完全未设置

**改造文件**：
- `FinancialCostCalculator.java`

**改造步骤**：

| 步骤 | 改造内容 | 文件位置 | 预计时间 | 状态 |
|------|---------|---------|---------|------|
| 1 | 新增 setCounterpartyFromOtherFee 方法 | - | 20分钟 | ⏳ 待开始 |
| 2 | addOtherFee 调用新方法 | 第363-403行 | 15分钟 | ⏳ 待开始 |
| 3 | 单元测试编写 | - | 30分钟 | ⏳ 待开始 |
| 4 | 集成测试验证 | - | 20分钟 | ⏳ 待开始 |

**映射关系**：
- PayeeType.SUPPLIER → CounterpartyType.SUPPLIER + counterpartySupplier
- PayeeType.FACTORY → CounterpartyType.FACTORY + counterpartyFactory
- PayeeType.FORWARDER → CounterpartyType.LOGISTICS + counterpartyForwarder
- PayeeType.THIRD_COMPANY → CounterpartyType.OTHER + counterpartyThirdCompany
- PayeeType.CUSTOMER → ❌ 暂不处理（业务确认不使用）

**验证SQL**：
```sql
-- 其他费用交易对手验证
SELECT 
    cost_type,
    counterparty_type,
    counterparty_supplier_id,
    counterparty_factory_id,
    counterparty_forwarder_id,
    counterparty_third_company_id
FROM shipment_cost_ledger
WHERE cost_type IN ('INSPECTION', 'OTHER')
AND counterparty_type IS NOT NULL;  -- 应有记录
```

---

### 阶段2：货代实体关联（P1级别）

#### 任务 P1-1：船务费货代实体关联

**问题**：BulkShipmentCostDetail 只有 forwarderName 字符串，没有 Forwarder 实体关联

**改造文件**：
- `BulkShipmentCostDetail.java`（实体）
- `BulkShipmentCostService.java`（创建逻辑）
- `FinancialCostCalculator.java`（成本账生成）

**改造步骤**：

| 步骤 | 改造内容 | 文件位置 | 预计时间 | 状态 |
|------|---------|---------|---------|------|
| 1 | BulkShipmentCostDetail 增加 forwarder 实体字段 | - | 10分钟 | ⏳ 待开始 |
| 2 | 数据库迁移脚本编写 | SQL文件 | 30分钟 | ⏳ 待开始 |
| 3 | BulkShipmentCostService 创建时设置 forwarder | 第721-725行 | 10分钟 | ⏳ 待开始 |
| 4 | ShippingCostAggregate 增加 forwarder 字段 | 第658-708行 | 20分钟 | ⏳ 待开始 |
| 5 | buildShippingLedger 设置 counterpartyForwarder | 第516-536行 | 10分钟 | ⏳ 待开始 |
| 6 | 集成测试验证 | - | 30分钟 | ⏳ 待开始 |

**数据库迁移脚本**：
```sql
-- 文件：V2026.05.01__add_forwarder_entity_to_cost_details.sql

-- BulkShipmentCostDetail 增加 forwarder_id
ALTER TABLE bulk_shipment_cost_detail 
ADD COLUMN forwarder_id BIGINT NULL,
ADD CONSTRAINT fk_bulk_shipment_cost_detail_forwarder 
FOREIGN KEY (forwarder_id) REFERENCES sys_forwarder(id);

-- 数据迁移：从 DeliveryBookingFee 获取 forwarder_id
UPDATE bulk_shipment_cost_detail bscd
SET forwarder_id = (
    SELECT dbf.forwarder_id 
    FROM delivery_booking_fee dbf 
    WHERE dbf.id = bscd.delivery_booking_fee_id
)
WHERE bscd.delivery_booking_fee_id IS NOT NULL;
```

**验证SQL**：
```sql
-- 船务费货代验证
SELECT 
    shipment_id,
    counterparty_type,
    counterparty_forwarder_id,
    cost_type
FROM shipment_cost_ledger
WHERE cost_type = 'SHIPPING'
AND good_type = 'BULK'
AND counterparty_forwarder_id IS NOT NULL;  -- 应有记录
```

---

#### 任务 P1-2：物料运费货代实体关联

**问题**：BulkMaterialCostFreight 缺少 forwarder 相关字段

**改造文件**：
- `BulkMaterialCostFreight.java`（实体）
- `BulkShipmentCostService.java`（创建逻辑）

**改造步骤**：

| 步骤 | 改造内容 | 文件位置 | 预计时间 | 状态 |
|------|---------|---------|---------|------|
| 1 | BulkMaterialCostFreight 增加 forwarderName + forwarder 字段 | - | 10分钟 | ⏳ 待开始 |
| 2 | 数据库迁移脚本编写 | SQL文件 | 已在P1-1完成 | ✅ 已完成 |
| 3 | BulkShipmentCostService 创建时设置 forwarder | 第1115-1120行附近 | 10分钟 | ⏳ 待开始 |
| 4 | buildShippingLedger 设置 counterpartyForwarder | 已在P1-1完成 | ✅ 已完成 | ✅ 已完成 |
| 5 | 集成测试验证 | - | 20分钟 | ⏳ 待开始 |

**数据库迁移脚本**：
```sql
-- 已包含在 P1-1 的迁移脚本中

-- BulkMaterialCostFreight 增加 forwarder_name 和 forwarder_id
ALTER TABLE bulk_material_cost_freight 
ADD COLUMN forwarder_name VARCHAR(100) NULL,
ADD COLUMN forwarder_id BIGINT NULL,
ADD CONSTRAINT fk_bulk_material_cost_freight_forwarder 
FOREIGN KEY (forwarder_id) REFERENCES sys_forwarder(id);

-- 数据迁移：从 DeliveryBookingFeeAllocation 获取 forwarder_id
UPDATE bulk_material_cost_freight bmcf
SET forwarder_id = (
    SELECT dbf.forwarder_id 
    FROM delivery_booking_fee_allocation dbfa
    JOIN delivery_booking_fee dbf ON dbfa.delivery_booking_fee_id = dbf.id
    WHERE dbfa.id = bmcf.delivery_booking_fee_id
),
forwarder_name = (
    SELECT f.short_name 
    FROM delivery_booking_fee_allocation dbfa
    JOIN delivery_booking_fee dbf ON dbfa.delivery_booking_fee_id = dbf.id
    JOIN sys_forwarder f ON dbf.forwarder_id = f.id
    WHERE dbfa.id = bmcf.delivery_booking_fee_id
)
WHERE bmcf.delivery_booking_fee_id IS NOT NULL;
```

**验证SQL**：
```sql
-- 物料运费货代验证
SELECT 
    shipment_id,
    counterparty_type,
    counterparty_forwarder_id,
    good_type
FROM shipment_cost_ledger
WHERE cost_type = 'SHIPPING'
AND good_type = 'MATERIAL'
AND counterparty_forwarder_id IS NOT NULL;  -- 应有记录
```

---

### 阶段3：可选优化（P2级别）

#### 任务 P2-1：船务费 incoterms 设置

**问题**：贸易条款决定费用分摊规则（收支模型第80-87条），船务费账应设置 incoterms

**改造文件**：
- `FinancialCostCalculator.java`

**改造步骤**：

| 步骤 | 改造内容 | 文件位置 | 预计时间 | 状态 |
|------|---------|---------|---------|------|
| 1 | 新增 parseIncoterms 方法 | - | 10分钟 | ⏳ 待开始 |
| 2 | buildShippingLedger 设置 incoterms | 第516-536行 | 10分钟 | ⏳ 待开始 |
| 3 | 单元测试编写 | - | 20分钟 | ⏳ 待开始 |
| 4 | 集成测试验证 | - | 20分钟 | ⏳ 待开始 |

**验证SQL**：
```sql
-- 船务费incoterms验证
SELECT 
    shipment_id,
    incoterms,
    cost_type
FROM shipment_cost_ledger
WHERE cost_type = 'SHIPPING'
AND incoterms IS NOT NULL;  -- 应有记录
```

---

## 三、执行计划

### Week 1 时间安排

| 日期 | 任务 | 预计时间 | 状态 |
|------|------|---------|------|
| **Day 1上午** | P0-1（内部加价交易对手） | 1小时45分钟 | ⏳ 待开始 |
| **Day 1下午** | P0-2（其他费用交易对手） | 1小时25分钟 | ⏳ 待开始 |
| **Day 2上午** | P1-1 + P1-2（实体改造 + SQL迁移） | 1小时 | ⏳ 待开始 |
| **Day 2下午** | P1-1 + P1-2（创建逻辑 + 成本账生成） | 1小时 | ⏳ 待开始 |
| **Day 3上午** | P2-1（incoterms设置） | 1小时 | ⏳ 待开始 |
| **Day 3下午** | 整体回归测试 + 文档更新 | 2小时 | ⏳ 待开始 |

---

## 四、验证清单

### 验证步骤

| 步骤 | 验证内容 | 验证方法 | 状态 |
|------|---------|---------|------|
| 1 | 单元测试通过 | `./mvnw test` | ⏳ 待开始 |
| 2 | 集成测试通过 | 手动触发成本单生效 | ⏳ 待开始 |
| 3 | 数据迁移验证 | 执行验证SQL，确认记录数 | ⏳ 待开始 |
| 4 | 财务报表验证 | 按交易对手分组统计，确认准确性 | ⏳ 待开始 |
| 5 | 回归测试验证 | 历史成本账数据不受影响 | ⏳ 待开始 |

---

## 五、回滚方案

### 阶段1回滚

```bash
# Git 回滚
git revert <commit-hash>

# 数据库无需回滚（未改动表结构）
```

### 阶段2回滚

```sql
-- 数据库回滚脚本
ALTER TABLE bulk_shipment_cost_detail DROP COLUMN forwarder_id;
ALTER TABLE bulk_material_cost_freight DROP COLUMN forwarder_name;
ALTER TABLE bulk_material_cost_freight DROP COLUMN forwarder_id;

-- 删除外键约束
ALTER TABLE bulk_shipment_cost_detail DROP CONSTRAINT fk_bulk_shipment_cost_detail_forwarder;
ALTER TABLE bulk_material_cost_freight DROP CONSTRAINT fk_bulk_material_cost_freight_forwarder;
```

```bash
# Git 回滚
git revert <commit-hash>
```

---

## 六、关键发现总结

### 已确认的业务信息

| 问题 | 确认结果 | 影响 |
|------|---------|------|
| **Q1**：OtherFee 是否使用 PayeeType.CUSTOMER？ | ❌ 不使用（业务确认） | 不需要增加 counterpartyCustomer 字段 |
| **Q2**：税金支付对象？ | ⚠️ 暂不需要交易对手（业务确认） | 不改造税金场景 |
| **Q3**：佣金支付对象？ | ⚠️ 暂不需要交易对手（业务确认） | 不改造佣金场景 |
| **Q4**：订舱单是否有货代实体？ | ✅ DeliveryBookingFee 已有 forwarder 字段 | 不需要改造前端 |

### 核心优势

- ✅ **不需要前端改造**（货代信息已在订舱单录入）
- ✅ **数据来源明确**（DeliveryBookingFee.forwarder）
- ✅ **数据迁移简单**（SQL脚本直接关联）
- ✅ **工作量大幅减少**（原计划10小时 → 最终6小时）

---

## 七、进度追踪

### 总体进度

- **阶段1**：⏳ 待开始（0%）
- **阶段2**：⏳ 待开始（0%）
- **阶段3**：⏳ 待开始（0%）

### 详细进度

- **P0-1**：⏳ 待开始（0/6步骤）
- **P0-2**：⏳ 待开始（0/4步骤）
- **P1-1**：⏳ 待开始（0/6步骤）
- **P1-2**：⏳ 待开始（0/5步骤）
- **P2-1**：⏳ 待开始（0/4步骤）

---

## 八、备注

### 改造原则

- ✅ 参数决定结果，以不变应万变
- ✅ 已有数据优先使用
- ✅ 不破坏历史数据兼容性
- ✅ 保留字符串字段（forwarderName），兼容历史数据

### 相关文档

- `/Users/wangzc/codes_motives/motives-erp/dev/buffer/收支模型.md`（业务背景）
- `/Users/wangzc/codes_motives/motives-erp/dev/待办/Money值对象方案.md`（值对象设计）
- `FinancialCostCalculator.java`（核心改造文件）

---

**更新日志**：

- 2026-05-01：创建任务清单，简化改造方案（前端不需要改造）