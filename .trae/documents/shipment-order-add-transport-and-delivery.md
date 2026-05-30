# 出货单增加运输方式和走货船期同步计划

## 一、需求分析

### 1.1 现状检查

| 字段 | 出货单 | 订舱委托 | 说明 |
|------|----------------------|------------------------|------|
| **运输方式** | ❌ 后端实体无 | ✅ 已有 `transportType` | 前端从 bookingVo 显示 |
| **走货船期** | ❌ 后端实体无 | ✅ 已有 `deliveryDate` | 前端 DTO 有但未映射 |

### 1.2 需求目标

1. **出货单增加运输方式**：用户可在出货单编辑页选择运输方式
2. **出货单增加走货船期**：用户可在出货单编辑页输入走货船期（前端已有输入框，后端需补充）
3. **创建订舱委托时同步**：`createFromShipmentOrder` 自动同步这两个字段到订舱委托

---

## 二、实现步骤

### 2.1 后端：ShipmentOrder 实体增加字段

**文件**：`ShipmentOrder.java`

```java
// 用户输入 运输方式
@Column(name = "transport_type", length = 50)
private String transportType;

// 用户输入 走货船期
@Column(name = "delivery_date")
private LocalDate deliveryDate;
```

### 2.2 后端：ShipmentOrderDto 增加字段

**文件**：`ShipmentOrderDto.java`

```java
@Schema(description = "运输方式")
private String transportType;

@Schema(description = "走货船期")
private LocalDate deliveryDate;
```

### 2.3 后端：ShipmentOrderConverter 映射字段

**文件**：`ShipmentOrderConverter.java`

在 `toDto` 方法中增加：
```java
dto.setTransportType(order.getTransportType());
dto.setDeliveryDate(order.getDeliveryDate());
```

### 2.4 后端：ShipmentOrderService 保存字段

**文件**：`ShipmentOrderService.java`

在 `save` 方法中增加：
```java
booking.setTransportType(dto.getTransportType());
booking.setDeliveryDate(dto.getDeliveryDate());
```

### 2.5 后端：createFromShipmentOrder 同步字段

**文件**：`ShipmentBookingService.java` 的 `createFromShipmentOrder` 方法

在创建订舱单时增加：
```java
booking.setTransportType(order.getTransportType());
booking.setDeliveryDate(order.getDeliveryDate());
```

### 2.6 前端：ShipmentOrderEdit.vue 修改运输方式显示

**文件**：`ShipmentOrderEdit.vue`

将运输方式从 `bookingVo.transportType` 改为直接编辑 `detail.data.transportType`：
```vue
<el-form-item label="运输方式" prop="transportType">
  <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable :disabled="!detail.isEditing || !canEdit" />
</el-form-item>
```

### 2.7 前端：CreateBookingDialog.vue 无需修改

对话框不需要补充运输方式和走货船期，因为这两个字段从出货单自动同步。

---

## 三、验证清单

| 检查项 | 命令 |
|-------|------|
| 后端编译 | `./mvnw test` |
| 前端类型检查 | `npm run typecheck` |

---

## 四、影响范围

| 模块 | 文件 | 变更类型 |
|------|------|---------|
| Domain | `ShipmentOrder.java` | 新增字段 |
| Model | `ShipmentOrderDto.java` | 新增字段 |
| Converter | `ShipmentOrderConverter.java` | 映射字段 |
| Service | `ShipmentOrderService.java` | 保存字段 |
| Service | `ShipmentBookingService.java` | 同步字段 |
| View | `ShipmentOrderEdit.vue` | 修改运输方式编辑方式 |