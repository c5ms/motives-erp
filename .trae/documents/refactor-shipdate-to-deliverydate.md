# 重构 shipDate 为 deliveryDate 并新增 customsDate

## 需求说明

1. 将 `ShipmentOrder.shipDate` 重构为 `deliveryDate`（交付日期），作为公共输入字段
2. 新增 `ShipmentOrder.customsDate`（报关日期），作为报关补充信息字段

## 影响范围分析

### ShipmentOrder 相关文件（需要修改）

| 文件 | 修改内容 |
|------|---------|
| ShipmentOrder.java | shipDate → deliveryDate，新增 customsDate |
| ShipmentOrderDto.java | 同上 |
| ShipmentOrderService.java | 字段引用修改、校验逻辑修改 |
| ShipmentOrderDto.ts | 同上 |
| ShipmentOrderEdit.vue | 表单字段修改 |
| ShipmentOrderMgr.vue | 列表、查询、创建表单修改 |
| ShipmentOrderQuery.ts | shipDateFrom/To → deliveryDateFrom/To |
| ShipmentOrderPrintContent.vue | 打印模板修改 |

### 其他实体（不修改）

以下实体的 `shipDate` 保持不变，它们有独立的业务含义：
- `BulkShipment.shipDate` - 出货日期
- `BulkShipmentCostDetail.shipDate` - 成本明细的出货日期
- 其他 DTO/Query 中的 shipDate

---

## 实施步骤

### 1. 后端实体修改

**ShipmentOrder.java**

```java
// 交付日期（公共输入字段）
@Column(name = "delivery_date")
private LocalDate deliveryDate;

// 报关日期（报关补充信息）
@Column(name = "customs_date")
private LocalDate customsDate;
```

### 2. 后端 DTO 修改

**ShipmentOrderDto.java**

```java
@Schema(description = "交付日期")
private LocalDate deliveryDate;

@Schema(description = "报关日期")
private LocalDate customsDate;
```

### 3. 后端 Service 修改

**ShipmentOrderService.java**

- 查询条件：`shipDateFrom/To` → `deliveryDateFrom/To`
- 字段赋值：`setShipDate/getShipDate` → `setDeliveryDate/getDeliveryDate`
- 校验逻辑：`需要出运时船期必填` → `需要出运时交付日期必填`

### 4. 后端 Query 修改

**ShipmentOrderQuery.java**

- `shipDateFrom` → `deliveryDateFrom`
- `shipDateTo` → `deliveryDateTo`

### 5. 前端 DTO 修改

**ShipmentOrderDto.ts**

```typescript
deliveryDate?: string;
customsDate?: string;
```

### 6. 前端 Query 修改

**ShipmentOrderQuery.ts**

```typescript
deliveryDateFrom?: string;
deliveryDateTo?: string;
```

### 7. 前端表单修改

**ShipmentOrderEdit.vue**

- 公共信息区域：`船期` → `交付日期`，绑定 `deliveryDate`
- 报关补充信息区域：新增 `报关日期`，绑定 `customsDate`

**ShipmentOrderMgr.vue**

- 查询条件：`船期` → `交付日期`
- 列表列：`船期` → `交付日期`
- 创建表单：`船期` → `交付日期`

### 8. 前端打印模板修改

**ShipmentOrderPrintContent.vue**

- `船期` → `交付日期`

---

## 注意事项

1. 数据库迁移：需要执行 SQL 更新列名
   ```sql
   ALTER TABLE shipment_order CHANGE COLUMN ship_date delivery_date DATE;
   ALTER TABLE shipment_order ADD COLUMN customs_date DATE;
   ```

2. 其他引用 shipDate 的地方（如 BulkShipment、BulkCost 等）保持不变

3. 前端 label 从"船期"改为"交付日期"