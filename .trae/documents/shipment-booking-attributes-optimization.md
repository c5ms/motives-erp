# ShipmentBooking 属性优化计划

## 优化目标
1. 增加付费方式（paymentMethod）、价格条款（incoterms）- 从出货单同步
2. 移除计划入仓日期（warehouseDate）、计划交货日期（deliveryDate）
3. 新增最终需要到仓日期（requiredWarehouseDate），保留装箱日期（packingDate）

## 实施步骤

### 1. 后端实体修改 - ShipmentBooking.java
**移除字段：**
- `warehouseDate` - 计划入仓日期
- `deliveryDate` - 计划交货日期

**新增字段：**
- `requiredWarehouseDate` - 最终需要到仓日期（用户输入）
- `paymentMethod` - 付款方式（从出货单同步，String 类型）
- `incoterms` - 贸易术语（从出货单同步，Incoterms 枚举类型）

**保留字段：**
- `packingDate` - 装箱日期（已存在，船务确认）

### 2. 后端 DTO 修改 - ShipmentBookingDto.java
**移除字段：**
- `warehouseDate`
- `deliveryDate`

**新增字段：**
- `requiredWarehouseDate` - LocalDate
- `paymentMethod` - String
- `incoterms` - Incoterms

### 3. 前端 DTO 修改 - ShipmentBookingDto.ts
**移除字段：**
- `warehouseDate`
- `deliveryDate`

**新增字段：**
- `requiredWarehouseDate?: string`
- `paymentMethod?: string`
- `incoterms?: string`

### 4. 前端页面修改 - ShipmentBookingEdit.vue
**移除字段：**
- 计划入仓日期
- 计划交货日期

**新增字段：**
- 最终需要到仓日期（在运输信息分组）
- 付款方式（只读展示，从出货单同步）
- 价格条款（只读展示，从出货单同步）

### 5. 数据库迁移
需要执行数据库字段变更：
- 删除列：`warehouse_date`, `delivery_date`
- 新增列：`required_warehouse_date`, `payment_method`, `incoterms`

## 修改文件清单
| 文件 | 修改内容 |
|------|---------|
| `domain/shipment/logistics/ShipmentBooking.java` | 移除2个字段，新增3个字段 |
| `application/model/dto/ShipmentBookingDto.java` | 移除2个字段，新增3个字段 |
| `application/model/dto/ShipmentBookingDto.ts` | 移除2个字段，新增3个字段 |
| `application/view/domain/delivery/ShipmentBookingEdit.vue` | 移除2个表单项，新增3个表单项 |

## 验证
- 后端：`./mvnw test`
- 前端：`npm run typecheck`