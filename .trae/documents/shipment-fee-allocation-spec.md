# 出运费用分摊功能规范

## 一、需求背景

将 `LogisticsAcceptance`（物流受理单，已废弃）的费用分摊逻辑迁移到 `ShipmentOrder`（出货单）+ `ExportOrder`（出口单）。

## 二、现有逻辑分析

### 2.1 LogisticsAcceptance 分摊流程

```
LogisticsAcceptance (物流受理单)
    ├── LogisticsFee (费用列表)
    │       ├── companyId (往来账户)
    │       ├── forwarderId (货代)
    │       ├── feeType (费用类型)
    │       ├── currency (币种)
    │       ├── expectedAmount (预计金额)
    │       └── actualAmount (实际金额)
    │
    ├── feeAllocationMethod (分摊方式)
    │       ├── QUANTITY (按数量)
    │       ├── GROSS_WEIGHT (按毛重)
    │       ├── NET_WEIGHT (按净重)
    │       ├── VOLUME (按体积) [默认]
    │       └── VALUE (按价值)
    │
    └── allocateShippingCost() 触发分摊
            │
            ↓
    LogisticsFeeAllocator.allocateForBulkShipments()
            │
            ↓
    LogisticsFeeAllocation (分摊记录)
            ├── logisticsAcceptanceId
            ├── logisticsFeeId
            ├── bulkShipmentId / materialExportId
            ├── currency
            └── allocatedAmount
            │
            ↓
    BulkShipment.shippingCost / shippingCostUsd
    MaterialExport.allocatedShippingCost / allocatedShippingCostUsd
```

### 2.2 关键代码位置

| 组件 | 文件路径 | 职责 |
|------|---------|------|
| 分摊触发 | `LogisticsAcceptanceService.allocateShippingCost()` | 校验状态、调用分摊器 |
| 分摊逻辑 | `LogisticsFeeAllocator.allocateForBulkShipments()` | 计算权重、分摊金额、写入记录 |
| 分摊记录 | `LogisticsFeeAllocation` | 存储分摊明细 |
| 前端入口 | `LogisticsAcceptanceFees.vue` | "计算费用分摊"按钮 |

## 三、新架构设计

### 3.1 数据关系

```
ShipmentOrder (出货单)
    ├── ShipmentFee (费用列表) [已存在]
    │       ├── companyId (往来账户)
    │       ├── forwarderId (货代)
    │       ├── feeType (费用类型)
    │       ├── currency (币种)
    │       ├── expectedAmount (预计金额)
    │       └── actualAmount (实际金额)
    │
    ├── feeAllocationMethod (分摊方式) [新增]
    │
    └── ExportOrder (出口单列表)
            │
            ├── MaterialExport (物料出口明细)
            │       ├── exportQuantity
            │       ├── totalGrossWeight
            │       ├── totalNetWeight
            │       ├── totalVolume
            │       ├── totalAmount
            │       ├── allocatedShippingCost [已存在]
            │       └── allocatedShippingCostUsd [已存在]
            │
            └── BulkShipment (大货出运明细)
                    ├── shipQuantity
                    ├── totalGrossWeight
                    ├── totalNetWeight
                    ├── totalVolume
                    ├── totalAmount
                    ├── shippingCost [已存在]
                    └── shippingCostUsd [已存在]
```

### 3.2 触发入口

**入口位置**: `ExportOrderEdit.vue`（出口单编辑页面）

**触发条件**:
- 出口单状态为 `DRAFT`
- 出口单已关联 `ShipmentOrder`
- `ShipmentOrder` 有 `ShipmentFee` 记录

**操作流程**:
1. 用户点击"费用分摊"按钮
2. 调用 `exportOrderApi.allocateFees(exportOrderId)`
3. 后端获取出口单关联的出货单
4. 执行分摊逻辑
5. 返回更新后的数据

## 四、详细实现规范

### 4.1 数据库迁移

**文件**: `V20260526.1__shipment_fee_allocation.sql`

```sql
-- 1. ShipmentOrder 添加费用分摊方式字段
ALTER TABLE shipment_order 
ADD COLUMN fee_allocation_method VARCHAR(30) DEFAULT 'VOLUME' 
COMMENT '费用分摊方式：QUANTITY/GROSS_WEIGHT/NET_WEIGHT/VOLUME/VALUE';

-- 2. LogisticsFeeAllocation 添加出货单关联字段（支持新的分摊来源）
ALTER TABLE logistics_fee_allocation 
ADD COLUMN shipment_order_id BIGINT COMMENT '出货单ID（新分摊来源）';

ALTER TABLE logistics_fee_allocation 
ADD COLUMN shipment_fee_id BIGINT COMMENT '出货单费用ID（新分摊来源）';

-- 3. 添加索引
CREATE INDEX idx_logistics_fee_allocation_shipment_order_id 
ON logistics_fee_allocation(shipment_order_id);

CREATE INDEX idx_logistics_fee_allocation_shipment_fee_id 
ON logistics_fee_allocation(shipment_fee_id);
```

### 4.2 后端实体修改

#### 4.2.1 ShipmentOrder.java

```java
// 位置: domain/shipment/shipment/ShipmentOrder.java

// 新增字段
@Enumerated(EnumType.STRING)
@Column(name = "fee_allocation_method", length = 30)
private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;
```

#### 4.2.2 LogisticsFeeAllocation.java

```java
// 位置: domain/shipment/logistics/LogisticsFeeAllocation.java

// 新增字段 - 出货单关联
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

### 4.3 后端分摊逻辑

#### 4.3.1 ShipmentFeeAllocator.java（新建）

**位置**: `application/service/support/ShipmentFeeAllocator.java`

**职责**: 将 ShipmentOrder 的 ShipmentFee 分摊到关联的 MaterialExport/BulkShipment

```java
package com.motiveschina.erp.application.service.support;

/**
 * 出货单费用分摊器
 * 
 * 触发场景：出口单点击"费用分摊"按钮
 * 
 * 分摊规则：
 * - 按 feeAllocationMethod 计算权重
 * - 分摊金额 = 费用金额 × (明细权重 / 总权重)
 * - 最后一条明细 = 费用金额 - 已分摊金额（避免精度误差）
 */
@Component
@RequiredArgsConstructor
public class ShipmentFeeAllocator {

    private final ShipmentFeeRepository shipmentFeeRepository;
    private final LogisticsFeeAllocationRepository feeAllocationRepository;
    private final ExportOrderRepository exportOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialExportRepository materialExportRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    /**
     * 为出货单执行费用分摊
     * 
     * @param shipmentOrder 出货单
     */
    @Transactional(rollbackFor = Exception.class)
    public void allocate(ShipmentOrder shipmentOrder) {
        // 1. 获取费用列表
        var fees = shipmentFeeRepository.findByShipmentOrderId(shipmentOrder.getId());
        
        // 2. 规则：费用为空时，清除出运明细的运输成本字段
        if (fees == null || fees.isEmpty()) {
            clearShippingCosts(shipmentOrder.getId());
            return;
        }
        
        // 3. 删除旧分摊记录
        feeAllocationRepository.deleteByShipmentOrderId(shipmentOrder.getId());
        
        // 4. 获取所有出口单及其出运明细
        var exportOrders = exportOrderRepository.findByShipmentOrderId(shipmentOrder.getId());
        if (exportOrders.isEmpty()) return;
        
        // 5. 收集所有出运明细
        List<BulkShipment> bulkShipments = collectBulkShipments(exportOrders);
        List<MaterialExport> materialExports = collectMaterialExports(exportOrders);
        
        // 6. 按货物类型分摊
        var method = shipmentOrder.getFeeAllocationMethod();
        if (shipmentOrder.getGoodType() == GoodType.BULK) {
            allocateForBulkShipments(shipmentOrder, fees, bulkShipments, method);
        } else {
            allocateForMaterialExports(shipmentOrder, fees, materialExports, method);
        }
    }
    
    private void allocateForBulkShipments(
            ShipmentOrder shipmentOrder,
            List<ShipmentFee> fees,
            List<BulkShipment> shipments,
            FeeAllocationMethod method) {
        // 计算权重
        var weights = shipments.stream()
            .map(s -> getBulkAllocationWeight(s, method))
            .toList();
        BigDecimal totalWeight = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) return;
        
        // 获取汇率
        var usdRate = getUsdRate();
        
        // 分摊并创建记录
        Map<Long, BigDecimal> costMap = new HashMap<>();
        Map<Long, BigDecimal> costUsdMap = new HashMap<>();
        List<LogisticsFeeAllocation> allocations = new ArrayList<>();
        
        for (var fee : fees) {
            if (fee.getExpectedAmount() == null || fee.getExpectedAmount().compareTo(BigDecimal.ZERO) == 0) continue;
            
            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < shipments.size(); i++) {
                var shipment = shipments.get(i);
                var weight = weights.get(i);
                
                // 公式：分摊金额 = 费用金额 × 权重 / 总权重
                BigDecimal share;
                if (i == shipments.size() - 1) {
                    share = fee.getExpectedAmount().subtract(allocated);
                } else {
                    share = fee.getExpectedAmount().multiply(weight)
                        .divide(totalWeight, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    allocated = allocated.add(share);
                }
                
                // 创建分摊记录
                var allocation = new LogisticsFeeAllocation();
                allocation.setShipmentOrder(shipmentOrder);
                allocation.setShipmentFee(fee);
                allocation.setBulkShipment(shipment);
                allocation.setCurrency(fee.getCurrency());
                allocation.setAllocatedAmount(share);
                allocations.add(allocation);
                
                // 汇总原币金额
                costMap.merge(shipment.getId(), share, BigDecimal::add);
                
                // 转换美元
                if (Money.isUsd(fee.getCurrency())) {
                    costUsdMap.merge(shipment.getId(), share, BigDecimal::add);
                } else if (usdRate != null) {
                    var shareUsd = share.divide(usdRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                    costUsdMap.merge(shipment.getId(), shareUsd, BigDecimal::add);
                }
            }
        }
        
        // 保存分摊记录
        feeAllocationRepository.saveAll(allocations);
        
        // 更新出运明细运输成本
        for (var shipment : shipments) {
            shipment.setShippingCost(costMap.getOrDefault(shipment.getId(), BigDecimal.ZERO));
            shipment.setShippingCostUsd(costUsdMap.getOrDefault(shipment.getId(), BigDecimal.ZERO));
        }
        bulkShipmentRepository.saveAll(shipments);
    }
    
    private void allocateForMaterialExports(...) {
        // 类似逻辑，写入 MaterialExport.allocatedShippingCost / allocatedShippingCostUsd
    }
    
    private BigDecimal getBulkAllocationWeight(BulkShipment shipment, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> shipment.getShipQuantity() != null 
                ? BigDecimal.valueOf(shipment.getShipQuantity()) : BigDecimal.ZERO;
            case GROSS_WEIGHT -> shipment.getTotalGrossWeight() != null 
                ? shipment.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> shipment.getTotalNetWeight() != null 
                ? shipment.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> shipment.getTotalVolume() != null 
                ? shipment.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> shipment.getTotalAmount() != null 
                ? shipment.getTotalAmount() : BigDecimal.ZERO;
        };
    }
    
    private BigDecimal getMaterialAllocationWeight(MaterialExport export, FeeAllocationMethod method) {
        return switch (method) {
            case QUANTITY -> export.getExportQuantity() != null 
                ? export.getExportQuantity() : BigDecimal.ZERO;
            case GROSS_WEIGHT -> export.getTotalGrossWeight() != null 
                ? export.getTotalGrossWeight() : BigDecimal.ZERO;
            case NET_WEIGHT -> export.getTotalNetWeight() != null 
                ? export.getTotalNetWeight() : BigDecimal.ZERO;
            case VOLUME -> export.getTotalVolume() != null 
                ? export.getTotalVolume() : BigDecimal.ZERO;
            case VALUE -> export.getTotalAmount() != null 
                ? export.getTotalAmount() : BigDecimal.ZERO;
        };
    }
}
```

#### 4.3.2 LogisticsFeeAllocationRepository.java（修改）

```java
// 新增方法
void deleteByShipmentOrderId(Long shipmentOrderId);

List<LogisticsFeeAllocation> findByShipmentOrderId(Long shipmentOrderId);

List<LogisticsFeeAllocation> findByShipmentFeeId(Long shipmentFeeId);
```

#### 4.3.3 ExportOrderService.java（修改）

```java
// 新增依赖
private final ShipmentFeeAllocator shipmentFeeAllocator;

// 新增方法
@Transactional(rollbackFor = Exception.class)
public void allocateFees(Long exportOrderId) {
    var exportOrder = shipmentOrderRepository.require(exportOrderId);
    var shipmentOrder = exportOrder.getShipmentOrder();
    AssertionUtils.must(shipmentOrder != null, "未关联出货单，无法分摊费用");
    AssertionUtils.must(exportOrder.getStatus() == ExportOrderStatus.DRAFT, "只有草稿状态可执行费用分摊");
    
    shipmentFeeAllocator.allocate(shipmentOrder);
}
```

#### 4.3.4 ExportOrderController.java（修改）

```java
@PostMapping("exportOrder.allocateFees")
@Operation(summary = "费用分摊")
public void allocateFees(@RequestParam Long id) {
    service.allocateFees(id);
}
```

### 4.4 前端实现

#### 4.4.1 exportOrderApi.ts（修改）

```typescript
// 新增方法
allocateFees(id: number) {
    return client.post(`exportOrder.allocateFees?id=${id}`);
}
```

#### 4.4.2 ExportOrderEdit.vue（修改）

```vue
<template>
  <!-- 在按钮区域添加 -->
  <el-button 
      v-if="canAllocateFees" 
      :icon="Coin" 
      :loading="isAllocating" 
      type="warning" 
      @click="handleAllocateFees">
      费用分摊
  </el-button>
</template>

<script setup>
import { Coin } from '@element-plus/icons-vue';

const isAllocating = ref(false);

const canAllocateFees = computed(() => {
    return detail.data?.shipmentOrderVo?.id 
        && detail.data?.status === ExportOrderStatus.DRAFT.name;
});

async function handleAllocateFees() {
    if (!props.id || !canAllocateFees.value) return;
    try {
        await notifier.messageConfirm('确认分摊出货单费用？将根据分摊方式计算各出运明细的运输成本。');
        isAllocating.value = true;
        await exportOrderApi.allocateFees(props.id);
        notifier.messageSuccess('费用分摊完成');
        load();
    } catch (e) {
        notifier.messageError((e as Error)?.message || '费用分摊失败');
    } finally {
        isAllocating.value = false;
    }
}
</script>
```

## 五、分摊规则对照表

| 分摊方式 | BulkShipment 权重 | MaterialExport 权重 |
|---------|------------------|-------------------|
| QUANTITY | shipQuantity | exportQuantity |
| GROSS_WEIGHT | totalGrossWeight | totalGrossWeight |
| NET_WEIGHT | totalNetWeight | totalNetWeight |
| VOLUME | totalVolume | totalVolume |
| VALUE | totalAmount | totalAmount |

## 六、写入字段对照表

| 目标实体 | 原币字段 | 美元字段 |
|---------|---------|---------|
| BulkShipment | shippingCost | shippingCostUsd |
| MaterialExport | allocatedShippingCost | allocatedShippingCostUsd |

## 七、文件清单

| 类型 | 文件路径 | 操作 |
|------|---------|------|
| SQL | `db/migration/V20260526.1__shipment_fee_allocation.sql` | 新建 |
| Entity | `domain/shipment/shipment/ShipmentOrder.java` | 修改 |
| Entity | `domain/shipment/logistics/LogisticsFeeAllocation.java` | 修改 |
| Repository | `domain/shipment/logistics/LogisticsFeeAllocationRepository.java` | 修改 |
| Service | `application/service/support/ShipmentFeeAllocator.java` | 新建 |
| Service | `application/service/ExportOrderService.java` | 修改 |
| Controller | `application/controller/ExportOrderController.java` | 修改 |
| API | `application/api/exportOrderApi.ts` | 修改 |
| Vue | `view/domain/delivery/ExportOrderEdit.vue` | 修改 |

## 八、测试用例

1. **正常分摊**：出货单有费用，出口单有大货出运明细，点击分摊按钮，验证分摊记录和运输成本字段
2. **物料分摊**：出货单有费用，出口单有物料出口明细，点击分摊按钮，验证分摊记录和运输成本字段
3. **无费用**：出货单无费用，点击分摊按钮，验证运输成本字段被清零
4. **无出运明细**：出口单无出运明细，点击分摊按钮，验证无分摊记录
5. **未关联出货单**：出口单未关联出货单，验证按钮不可见
6. **非草稿状态**：出口单已提交，验证按钮不可见
