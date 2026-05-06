# 修复 BulkShipmentCostEdit 页面字段显示问题

## 问题分析

页面中四个明细表格存在字段名与后端 DTO 不匹配的问题：

### 1. 物料成本明细表格 (第301-428行)

| 页面使用字段 | 正确字段 | 说明 |
|------------|---------|------|
| `row.shipment?.invoiceNo` | `row.bulkShipment?.invoiceNo` | 属性名错误 |
| `row.shipment?.shipDate` | `row.bulkShipment?.shipDate` | 属性名错误 |
| `row.order?.no` | `row.bulkOrder?.no` | 属性名错误 |
| `row.receipt?.no` | `row.materialReceipt?.no` | 属性名错误 |
| `row.shipment.isFinal` | `row.bulkShipment?.isFinal` | 属性名错误 |

### 2. 物料成本明细的出运费用分摊明细 (展开行)

| 页面使用字段 | 问题 |
|------------|------|
| `row.feeTypeCate` | 后端 `BulkMaterialCostFreightDto` 中不存在此字段，需移除 |

### 3. 出运费用明细的订舱分摊明细 (展开行)

| 页面使用字段 | 问题 |
|------------|------|
| `row.feeTypeCate` | 后端 `BulkShipmentCostDetailDto` 中不存在此字段，需移除 |

### 4. 出货单明细表格

| 页面使用字段 | 问题 |
|------------|------|
| `row.bulkOrder?.currency` | `BulkShipmentDto` 已有 `currency` 字段，应使用 `row.currency` |

## 修复步骤

### 步骤 1: 修复物料成本明细表格字段名

修改 `BulkShipmentCostEdit.vue` 中物料成本明细表格的字段引用：

- 第363行: `row.shipment?.invoiceNo` → `row.bulkShipment?.invoiceNo`
- 第366行: `row.shipment?.shipDate` → `row.bulkShipment?.shipDate`
- 第381行: `row.order?.no` → `row.bulkOrder?.no`
- 第384行: `row.receipt?.no` → `row.materialReceipt?.no`
- 第389行: `row.shipment.isFinal` → `row.bulkShipment?.isFinal`

### 步骤 2: 移除不存在的 feeTypeCate 字段

- 物料成本明细展开行 (第316-321行): 移除 `feeTypeCate` 列
- 出运费用明细展开行 (第501-503行): 移除 `feeTypeCate` 列

### 步骤 3: 修复出货单明细表格币种字段

- 第227行: `row.bulkOrder?.currency` → `row.currency`
- 第232行: `row.bulkOrder?.currency` → `row.currency`

### 步骤 4: 运行类型检查

执行 `npm run typecheck` 确保修改正确
