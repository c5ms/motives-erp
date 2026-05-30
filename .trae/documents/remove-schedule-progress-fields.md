# 删除排产进度字段计划 ✅ 已完成

## 背景

在全额排产的背景下，`scheduledQty` 和 `unscheduledQty` 字段已无意义：
- `BulkOrderItem.scheduledQty` 总是 = `totalQuantity`
- `BulkOrderItem.unscheduledQty` 总是 = `0`
- `BulkOrder.scheduledQty` 总是 = `totalOrderQuantity`
- `BulkOrder.unscheduledQty` 总是 = `0`

## 删除内容

### 后端字段（4 个）✅

| 实体 | 字段 | 说明 |
|------|------|------|
| `BulkOrderItem` | `scheduledQty` | 总是 = totalQuantity |
| `BulkOrderItem` | `unscheduledQty` | 总是 = 0 |
| `BulkOrder` | `scheduledQty` | 总是 = totalOrderQuantity |
| `BulkOrder` | `unscheduledQty` | 总是 = 0 |

### 后端方法（3 个）✅

| 类 | 方法 | 说明 |
|----|------|------|
| `BulkOrderItem` | `updateScheduleProgress()` | 无意义 |
| `BulkOrder` | `updateScheduleProgress()` | 无意义 |
| `ProductionManager` | `syncOrderScheduleProgress()` | 无意义 |

### DTO 字段（4 个）✅

| DTO | 字段 |
|-----|------|
| `BulkOrderDto` | `scheduledQty` |
| `BulkOrderDto` | `unscheduledQty` |
| `BulkOrderItemDto` | `scheduledQty` |
| `BulkOrderItemDto` | `unscheduledQty` |

---

## 实施步骤 ✅

### 第一阶段：后端实体修改 ✅

1. **修改 BulkOrderItem.java** ✅
   - 删除 `scheduledQty` 字段
   - 删除 `unscheduledQty` 字段
   - 删除 `updateScheduleProgress()` 方法

2. **修改 BulkOrder.java** ✅
   - 删除 `scheduledQty` 字段
   - 删除 `unscheduledQty` 字段
   - 删除 `updateScheduleProgress()` 方法

### 第二阶段：后端业务逻辑修改 ✅

3. **修改 ProductionManager.java** ✅
   - 删除 `syncOrderScheduleProgress()` 方法
   - 删除 `submitSchedule()` 中的调用

4. **修改 ProductionScheduleService.java** ✅
   - 删除 `saveSchedule()` 中的 `syncOrderScheduleProgress()` 调用

### 第三阶段：DTO 修改 ✅

5. **修改 BulkOrderDto.java** ✅
   - 删除 `scheduledQty` 字段
   - 删除 `unscheduledQty` 字段

6. **修改 BulkOrderItemDto.java** ✅
   - 删除 `scheduledQty` 字段
   - 删除 `unscheduledQty` 字段

### 第四阶段：前端修改 ✅

7. **修改 BulkOrderDto.ts** ✅
   - 删除 `scheduledQty` 字段
   - 删除 `unscheduledQty` 字段

8. **修改 BulkOrderItemDto.ts** ✅
   - 删除 `scheduledQty` 字段
   - 删除 `unscheduledQty` 字段

9. **修改 BulkOrderService.ts** ✅
   - 修改 `canDelete()` 判断逻辑：改用订单状态判断

10. **修改 BulkOrderMgr.vue** ✅
    - 修改排产数量显示：改用 `totalOrderQuantity`

11. **修改 BulkOrderItems.vue** ✅
    - 修改 SKU 排产进度显示：改用 `totalQuantity`

### 第五阶段：数据库迁移 ✅

12. **创建迁移脚本** ✅
    - 删除 `bulk_order_item.scheduled_qty` 字段
    - 删除 `bulk_order_item.unscheduled_qty` 字段
    - 删除 `bulk_order.scheduled_qty` 字段
    - 删除 `bulk_order.unscheduled_qty` 字段

### 第六阶段：验证 ✅

13. **运行后端测试** ✅
    - 执行 `./mvnw test` - 通过

14. **运行前端类型检查** ✅
    - 执行 `npm run typecheck` - 与本次修改相关的错误已修复

---

## 影响文件清单

### 后端（7 个文件）✅

| 文件 | 修改类型 |
|------|---------|
| `BulkOrderItem.java` | 删除字段和方法 |
| `BulkOrder.java` | 删除字段和方法 |
| `ProductionManager.java` | 删除方法 |
| `ProductionScheduleService.java` | 删除调用 |
| `BulkOrderDto.java` | 删除字段 |
| `BulkOrderItemDto.java` | 删除字段 |
| `MaterialCalculator.java` | 修改 getScheduledQty 为 getTotalQuantity |

### 前端（5 个文件）✅

| 文件 | 修改类型 |
|------|---------|
| `BulkOrderDto.ts` | 删除字段 |
| `BulkOrderItemDto.ts` | 删除字段 |
| `BulkOrderService.ts` | 修改判断逻辑 |
| `BulkOrderMgr.vue` | 修改显示逻辑 |
| `BulkOrderItems.vue` | 修改显示逻辑 |

### 数据库（1 个迁移脚本）✅

`V2026.05.26.02__remove_schedule_progress_fields.sql`
