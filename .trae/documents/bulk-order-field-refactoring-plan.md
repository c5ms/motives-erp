# 大货订单字段重构计划

## 一、任务概述

本次重构涉及以下核心变更：

1. **删除工艺书模块**（BulkTechnic）- 已完成
2. **删除 deliveryDate 字段**（BulkOrder.deliveryDate）
3. **重命名三个交期字段**：
   - customerRequestedFactoryDate → requiredFactoryDate
   - customerRequestedDepartureDate → requiredDepartureDate
   - customerRequestedArrivalDate → requiredArrivalDate
4. **requiredFactoryDate 改为必填**
5. **修改延迟判断逻辑**：工厂交期 vs requiredFactoryDate

## 二、当前状态分析

### 已完成的工作

| 类别 | 文件 | 状态 |
|------|------|------|
| **后端实体** | BulkOrder.java | ✅ 已修改字段名，已删除 deliveryDate、technicId |
| **后端 DTO** | BulkOrderDto.java | ✅ 已修改字段名，已删除 technic 字段 |
| **后端 VO** | BulkOrderVo.java | ✅ 已修改字段名，已删除 technicId |
| **后端 Command** | BulkOrderSaveCommand.java | ✅ 已修改字段名，已删除 deliveryDate |
| **前端 DTO** | BulkOrderDto.ts | ✅ 已修改字段名，已删除 technic、deliveryDate |
| **前端 Command** | BulkOrderSaveCommand.ts | ✅ 已修改字段名，已删除 deliveryDate |
| **前端页面** | BulkOrderMgr.vue | ✅ 已删除工艺书列、删除下单交期列、修改延迟判断、requiredFactoryDate 必填 |
| **前端页面** | BulkOrderEdit.vue | ✅ 已删除大货交期表单、requiredFactoryDate 必填 |
| **前端页面** | BulkOrderLink.vue | ✅ 已删除工艺书链接、删除大货交期展示 |
| **前端页面** | ProductionScheduleMgr.vue | ✅ 已修改延迟判断逻辑 |
| **前端页面** | ProductionScheduleEdit.vue | ✅ 已修改订单交期字段 |
| **前端页面** | BulkShipmentEdit.vue | ✅ 已删除大货交期展示和计算逻辑 |
| **前端路由** | SystemPages.ts | ✅ 已删除 BulkTechnicMgr |
| **前端字典** | SysDictionary.ts | ✅ 已删除 BulkTechnicStatus 引用 |

### 待修复的编译错误

| 文件 | 位置 | 问题 | 修复方案 |
|------|------|------|----------|
| BulkOrderService.java | 第72行 | 使用已删除的 deliveryDate 字段 | 删除该行 |
| BulkOrderService.java | 第73行 | 使用旧字段名 customerRequestedFactoryDate | 改为 requiredFactoryDate |
| BulkOrderService.java | 第74行 | 使用旧字段名 customerRequestedDepartureDate | 改为 requiredDepartureDate |
| BulkOrderService.java | 第75行 | 使用旧字段名 customerRequestedArrivalDate | 改为 requiredArrivalDate |
| BulkOrderRepository.java | 第66-67行 | findByBulkTechnicId 方法引用已删除的 technicId | 删除该方法 |

### 需要保留的字段

| 字段 | 所属实体 | 说明 |
|------|----------|------|
| BulkOrderItem.deliveryDate | BulkOrderItem | 订单明细的交货日期，应保留 |
| ProductionSchedule.deliveryDate | ProductionSchedule | 排产单的交货日期，应保留 |
| 其他实体的 deliveryDate | 各实体 | 其他模块的交货日期字段，应保留 |

## 三、执行步骤

### 步骤 1：修复后端编译错误

#### 1.1 修改 BulkOrderService.java

**文件路径**：`motives-erp-service/src/main/java/com/motiveschina/erp/application/service/BulkOrderService.java`

**修改内容**：
- 删除第72行：`bulkOrder.setDeliveryDate(command.getDeliveryDate());`
- 修改第73行：`bulkOrder.setCustomerRequestedFactoryDate(command.getCustomerRequestedFactoryDate());`
  → `bulkOrder.setRequiredFactoryDate(command.getRequiredFactoryDate());`
- 修改第74行：`bulkOrder.setCustomerRequestedDepartureDate(command.getCustomerRequestedDepartureDate());`
  → `bulkOrder.setRequiredDepartureDate(command.getRequiredDepartureDate());`
- 修改第75行：`bulkOrder.setCustomerRequestedArrivalDate(command.getCustomerRequestedArrivalDate());`
  → `bulkOrder.setRequiredArrivalDate(command.getRequiredArrivalDate());`

**修改后的代码段**：
```java
bulkOrder.setPoItem(command.getPoItem());
bulkOrder.setUnitPrice(command.getUnitPrice());
bulkOrder.setRequiredFactoryDate(command.getRequiredFactoryDate());
bulkOrder.setRequiredDepartureDate(command.getRequiredDepartureDate());
bulkOrder.setRequiredArrivalDate(command.getRequiredArrivalDate());
bulkOrder.setDeliveryAddress(command.getDeliveryAddress());
```

#### 1.2 修改 BulkOrderRepository.java

**文件路径**：`motives-erp-service/src/main/java/com/motiveschina/erp/domain/bulk/order/BulkOrderRepository.java`

**修改内容**：删除第66-67行的 findByBulkTechnicId 方法

**删除的代码段**：
```java
@Query("SELECT s FROM BulkOrder s WHERE s.technicId = :technicId")
List<BulkOrder> findByBulkTechnicId(@Param("technicId") Long technicId);
```

### 步骤 2：创建数据库迁移脚本

**文件路径**：`motives-erp-service/src/main/resources/db/migration/V2026.06.06.020000__refactor_bulk_order_dates.sql`

**迁移脚本内容**：
```sql
-- 大货订单交期字段重构
-- 业务背景：简化交期字段命名，删除冗余字段

-- 1. 重命名交期字段（简化命名）
ALTER TABLE bulk_order
    CHANGE COLUMN customer_requested_factory_date required_factory_date DATE COMMENT '要求出厂日';

ALTER TABLE bulk_order
    CHANGE COLUMN customer_requested_departure_date required_departure_date DATE COMMENT '要求离港日';

ALTER TABLE bulk_order
    CHANGE COLUMN customer_requested_arrival_date required_arrival_date DATE COMMENT '要求到港日';

-- 2. 删除冗余字段
ALTER TABLE bulk_order DROP COLUMN delivery_date;
ALTER TABLE bulk_order DROP COLUMN technic_id;

-- 3. 添加必填约束（required_factory_date）
-- 注意：先检查是否有空值，如果有需要先填充历史数据
-- ALTER TABLE bulk_order MODIFY COLUMN required_factory_date DATE NOT NULL COMMENT '要求出厂日（必填）';
```

**注意事项**：
- 如果数据库中已有数据，需要先检查 required_factory_date 是否有空值
- 如果有空值，需要先填充历史数据（可以从其他交期字段复制，或设置为默认值）
- 必填约束建议在确认数据完整性后再添加

### 步骤 3：验证编译

#### 3.1 后端编译验证

**命令**：`./mvnw clean compile`

**执行目录**：`motives-erp-service`

**预期结果**：编译成功，无错误

#### 3.2 后端测试验证

**命令**：`./mvnw test`

**执行目录**：`motives-erp-service`

**预期结果**：所有测试通过

#### 3.3 前端类型检查

**命令**：`npm run typecheck`

**执行目录**：`motives-erp-ui`

**预期结果**：类型检查通过，无错误

### 步骤 4：数据库迁移执行

#### 4.1 执行迁移脚本

**前提条件**：
- 后端编译成功
- 前端类型检查通过
- 数据库连接正常

**执行方式**：
- Flyway 会自动执行迁移脚本（在应用启动时）
- 或手动执行：`./mvnw flyway:migrate`

#### 4.2 数据完整性检查

**检查 SQL**：
```sql
-- 检查是否有 required_factory_date 为空的订单
SELECT COUNT(*) FROM bulk_order WHERE required_factory_date IS NULL;

-- 检查字段重命名是否成功
SHOW COLUMNS FROM bulk_order LIKE 'required_%';

-- 检查字段是否已删除
SHOW COLUMNS FROM bulk_order LIKE 'delivery_date';
SHOW COLUMNS FROM bulk_order LIKE 'technic_id';
```

### 步骤 5：功能验证

#### 5.1 后端功能验证

**测试点**：
- 创建大货订单（requiredFactoryDate 必填）
- 更新大货订单（交期字段正确保存）
- 查询大货订单（交期字段正确返回）
- 删除工艺书相关功能（已无引用）

#### 5.2 前端功能验证

**测试点**：
- BulkOrderMgr 页面显示正确（无工艺书列、无下单交期列）
- BulkOrderEdit 页面表单正确（requiredFactoryDate 必填）
- ProductionScheduleMgr 页面延迟判断正确（工厂交期 vs requiredFactoryDate）
- BulkOrderLink 页面显示正确（无工艺书链接）

## 四、风险评估

### 高风险点

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| 数据库迁移失败 | 数据丢失、应用无法启动 | 先在测试环境验证，备份生产数据 |
| requiredFactoryDate 空值 | 必填约束无法添加 | 先检查历史数据，填充空值后再添加约束 |
| 其他模块引用旧字段 | 编译错误、运行时错误 | 全面搜索旧字段名，确保无遗漏 |

### 中风险点

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| 前端缓存 | 旧字段名残留 | 清除浏览器缓存，重新构建前端 |
| API 文档过时 | 前端调用错误 | 更新 Swagger 文档，通知前端开发 |

### 低风险点

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| BulkOrderItem.deliveryDate 混淆 | 误删除订单明细交期 | 明确区分 BulkOrder 和 BulkOrderItem 的 deliveryDate |

## 五、回滚方案

### 代码回滚

如果编译失败或测试失败：
1. Git 回滚到重构前的版本
2. 检查错误原因
3. 修复后重新提交

### 数据库回滚

如果迁移失败：
1. 执行反向迁移脚本：
```sql
-- 回滚：重命名字段
ALTER TABLE bulk_order
    CHANGE COLUMN required_factory_date customer_requested_factory_date DATE;

ALTER TABLE bulk_order
    CHANGE COLUMN required_departure_date customer_requested_departure_date DATE;

ALTER TABLE bulk_order
    CHANGE COLUMN required_arrival_date customer_requested_arrival_date DATE;

-- 回滚：恢复删除的字段
ALTER TABLE bulk_order ADD COLUMN delivery_date DATE;
ALTER TABLE bulk_order ADD COLUMN technic_id BIGINT;
```

2. 恢复数据（如果有备份）

## 六、验收标准

### 编译验收

- ✅ 后端编译成功（`./mvnw clean compile`）
- ✅ 后端测试通过（`./mvnw test`）
- ✅ 前端类型检查通过（`npm run typecheck`）

### 功能验收

- ✅ 大货订单创建功能正常（requiredFactoryDate 必填）
- ✅ 大货订单查询功能正常（交期字段正确返回）
- ✅ 排产单延迟判断正确（工厂交期 vs requiredFactoryDate）
- ✅ 工艺书模块已完全删除（无引用、无功能）

### 数据验收

- ✅ 数据库字段重命名成功
- ✅ 数据库字段删除成功
- ✅ 历史数据完整性保持

## 七、执行时间估算

| 步骤 | 预估时间 |
|------|----------|
| 修复后端编译错误 | 5 分钟 |
| 创建数据库迁移脚本 | 10 分钟 |
| 后端编译验证 | 3 分钟 |
| 后端测试验证 | 10 分钟 |
| 前端类型检查 | 2 分钟 |
| 数据库迁移执行 | 5 分钟 |
| 功能验证 | 15 分钟 |
| **总计** | **50 分钟** |

## 八、执行顺序

**严格按以下顺序执行**：

1. ✅ 修复后端编译错误（步骤 1）
2. ✅ 后端编译验证（步骤 3.1）
3. ✅ 创建数据库迁移脚本（步骤 2）
4. ✅ 后端测试验证（步骤 3.2）
5. ✅ 前端类型检查（步骤 3.3）
6. ✅ 数据库迁移执行（步骤 4）
7. ✅ 功能验证（步骤 5）

**注意**：数据库迁移必须在编译验证通过后执行，避免应用无法启动。