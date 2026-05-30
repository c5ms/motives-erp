# 出运费用分摊功能计划

## 一、需求概述

在出货单(ShipmentOrder)上增加费用分摊方式字段，用户点击出口单上的"费用分摊"按钮后，将 ShipmentFee 分摊到关联的 MaterialExport 或 BulkShipment。

## 二、数据关系

```
ShipmentOrder (出货单)
    ├── ShipmentFee (费用列表) - 待分摊的费用
    └── ExportOrder (出口单列表)
            ├── MaterialExport (物料出口明细) - 分摊目标
            └── BulkShipment (大货出运明细) - 分摊目标
```

## 三、实现步骤

### 步骤1：数据库迁移

**文件**: `V20260526.1__add_shipment_order_fee_allocation.sql`

```sql
-- 1. ShipmentOrder 添加费用分摊方式字段
ALTER TABLE shipment_order ADD COLUMN fee_allocation_method VARCHAR(30) DEFAULT 'VOLUME';

-- 2. LogisticsFeeAllocation 添加出货单关联字段
ALTER TABLE logistics_fee_allocation ADD COLUMN shipment_order_id BIGINT;
ALTER TABLE logistics_fee_allocation ADD COLUMN shipment_fee_id BIGINT;
```

### 步骤2：后端实体修改

#### 2.1 ShipmentOrder.java

添加字段：
```java
@Enumerated(EnumType.STRING)
@Column(name = "fee_allocation_method", length = 30)
private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;
```

#### 2.2 LogisticsFeeAllocation.java

添加关联字段：
```java
@Column(name = "shipment_order_id")
private Long shipmentOrderId;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "shipment_order_id", insertable = false, updatable = false)
private ShipmentOrder shipmentOrder;

@Column(name = "shipment_fee_id")
private Long shipmentFeeId;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "shipment_fee_id", insertable = false, updatable = false)
private ShipmentFee shipmentFee;
```

### 步骤3：后端分摊逻辑

#### 3.1 创建 ShipmentFeeAllocator.java

**位置**: `application/service/support/ShipmentFeeAllocator.java`

**职责**: 
- 获取 ShipmentOrder 的 ShipmentFee 列表
- 获取关联的所有 ExportOrder
- 获取每个 ExportOrder 的 MaterialExport 或 BulkShipment
- 按 feeAllocationMethod 计算权重并分摊
- 写入 LogisticsFeeAllocation 记录
- 更新 MaterialExport/BulkShipment 的运输成本字段

**核心方法**:
```java
@Transactional(rollbackFor = Exception.class)
public void allocateForShipmentOrder(ShipmentOrder shipmentOrder) {
    // 1. 获取费用列表
    var fees = shipmentFeeRepository.findByShipmentOrderId(shipmentOrder.getId());
    
    // 2. 获取所有出口单
    var exportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
    
    // 3. 收集所有出运明细
    List<BulkShipment> bulkShipments = ...;
    List<MaterialExport> materialExports = ...;
    
    // 4. 按分摊方式计算权重
    // 5. 分摊费用并创建 LogisticsFeeAllocation 记录
    // 6. 更新出运明细的运输成本字段
}
```

#### 3.2 ExportOrderController.java

添加接口：
```java
@PostMapping("exportOrder.allocateFees")
public void allocateFees(@PathVariable Long id) {
    service.allocateFees(id);
}
```

#### 3.3 ExportOrderService.java

添加方法：
```java
public void allocateFees(Long exportOrderId) {
    var exportOrder = shipmentOrderRepository.require(exportOrderId);
    var shipmentOrder = exportOrder.getShipmentOrder();
    AssertionUtils.must(shipmentOrder != null, "未关联出货单");
    shipmentFeeAllocator.allocateForShipmentOrder(shipmentOrder);
}
```

### 步骤4：前端实现

#### 4.1 exportOrderApi.ts

添加 API 方法：
```typescript
allocateFees(id: number) {
    return client.post(`exportOrder.allocateFees?id=${id}`);
}
```

#### 4.2 ExportOrderEdit.vue

在按钮区域添加"费用分摊"按钮：
```vue
<el-button 
    v-if="canAllocateFees" 
    :icon="Coin" 
    :loading="isAllocating" 
    type="info" 
    @click="handleAllocateFees">
    费用分摊
</el-button>
```

添加逻辑：
```typescript
const canAllocateFees = computed(() => {
    return detail.data?.shipmentOrderVo?.id && detail.data?.status === ExportOrderStatus.DRAFT.name;
});

async function handleAllocateFees() {
    await notifier.messageConfirm('确认分摊出货单费用？');
    await exportOrderApi.allocateFees(props.id);
    notifier.messageSuccess('费用分摊完成');
    load();
}
```

## 四、分摊规则

| 分摊方式 | 权重计算 |
|---------|---------|
| QUANTITY | exportQuantity (物料) / shipQuantity (大货) |
| GROSS_WEIGHT | totalGrossWeight |
| NET_WEIGHT | totalNetWeight |
| VOLUME | totalVolume |
| VALUE | totalAmount |

**公式**:
- 分摊金额 = 费用金额 × (明细权重 / 总权重)
- 最后一条明细 = 费用金额 - 已分摊金额（避免精度误差）

## 五、文件清单

| 类型 | 文件路径 | 操作 |
|------|---------|------|
| SQL | `db/migration/V20260526.1__add_shipment_order_fee_allocation.sql` | 新建 |
| Entity | `domain/shipment/shipment/ShipmentOrder.java` | 修改 |
| Entity | `domain/shipment/logistics/LogisticsFeeAllocation.java` | 修改 |
| Service | `application/service/support/ShipmentFeeAllocator.java` | 新建 |
| Service | `application/service/ExportOrderService.java` | 修改 |
| Controller | `application/controller/ExportOrderController.java` | 修改 |
| API | `application/api/exportOrderApi.ts` | 修改 |
| Vue | `view/domain/delivery/ExportOrderEdit.vue` | 修改 |

## 六、检查清单

- [ ] 数据库迁移脚本执行成功
- [ ] 后端测试通过 (`./mvnw test`)
- [ ] 前端类型检查通过 (`npm run typecheck`)
- [ ] 分摊计算逻辑正确
- [ ] 前端按钮权限控制正确
