# DeliveryRequest → ShipmentOrder 全面命名检查

## 背景

`DeliveryRequest` 已重命名为 `ShipmentOrder`（出运委托），但代码中仍存在大量 `requestId` 参数名需要更新为 `orderId`。

## 命名规范

* `requestId` → `orderId` (出运委托ID)

* `requestIds` → `orderIds` (出运委托ID列表)

## 需要修改的文件

### 后端 Java 文件

#### 1. ShipmentOrderController.java (22处)

所有 API 方法的 `requestId` 参数名需要改为 `orderId`

| 方法                         | 当前参数             | 应改为            |
| -------------------------- | ---------------- | -------------- |
| addBulks                   | `Long requestId` | `Long orderId` |
| removeBulk                 | `Long requestId` | `Long orderId` |
| submit                     | `Long requestId` | `Long orderId` |
| delete                     | `Long requestId` | `Long orderId` |
| revoke                     | `Long requestId` | `Long orderId` |
| listBulks                  | `Long requestId` | `Long orderId` |
| listAvailableBulkShipments | `Long requestId` | `Long orderId` |
| updateActualPackingNo      | `Long requestId` | `Long orderId` |
| addMaterials               | `Long requestId` | `Long orderId` |
| removeMaterial             | `Long requestId` | `Long orderId` |
| listMaterials              | `Long requestId` | `Long orderId` |
| listAvailableReceiptItems  | `Long requestId` | `Long orderId` |
| updateMaterialShipment     | `Long requestId` | `Long orderId` |
| updateBulkShipments        | `Long requestId` | `Long orderId` |
| recalculatePrices          | `Long requestId` | `Long orderId` |
| getMissingElements         | `Long requestId` | `Long orderId` |
| getDeclarationElements     | `Long requestId` | `Long orderId` |
| updateElements             | `Long requestId` | `Long orderId` |

#### 2. ShipmentOrderService.java (大量)

* 方法参数 `Long requestId` → `Long orderId`

* 方法内部局部变量 `requestId` → `orderId`

* 私有方法 `getRequiredIncotermsForRequest` → `getRequiredIncotermsForOrder`

* 私有方法 `getRequiredCompanyIdForRequest` → `getRequiredCompanyIdForOrder`

#### 3. CustomsAcceptanceController.java (2处)

* `removeShipmentOrder` 方法的 `Long requestId` → `Long orderId`

#### 4. CustomsAcceptanceService.java (2处)

* `removeShipmentOrder` 方法的 `Long requestId` → `Long orderId`

* 循环变量 `requestId` → `orderId`

#### 5. LogisticsAcceptanceController.java (2处)

* `removeShipmentOrders` 方法的 `List<Long> requestIds` → `List<Long> orderIds`

#### 6. LogisticsAcceptanceService.java (多处)

* 方法参数和局部变量中的 `requestId` → `orderId`

* `updateMaterialShipmentAdjustedAmount` 方法的 `Long requestId` → `Long orderId`

#### 7. MonthlyTaxRateService.java (2处)

* `recalculateBulkShipments` 方法的 `Long requestId` → `Long orderId`

* `recalculateMaterialShipments` 方法的 `Long requestId` → `Long orderId`

### 前端 TypeScript/Vue 文件

#### 1. shipmentOrderApi.ts (大量)

所有方法的 `requestId` 参数名需要改为 `orderId`

#### 2. customsAcceptanceApi.ts (1处)

* `removeShipmentOrder` 方法的 `requestId` → `orderId`

#### 3. logisticsAcceptanceApi.ts (1处)

* `removeShipmentOrders` 方法的 `requestIds` → `orderIds`

#### 4. ShipmentOrderMaterials.vue

* props `requestId` → `orderId`

* 所有引用更新

#### 5. ShipmentOrderBulks.vue

* props `requestId` → `orderId`

* 所有引用更新

## 不需要修改的文件

以下文件中的 `requestId` 指的是其他业务实体，不需要修改：

* `PurchaseRequestService.java` - 采购申请ID

* `PurchaseRequestController.java` - 采购申请ID

* `MaterialRequestService.java` - 物料申请ID

* `MaterialScheduler.vue` - 物料申请ID

* `PurchaseScheduleMgr.vue` - 采购申请ID

## 实施步骤

1. 修改后端 Controller 层

   * ShipmentOrderController.java

   * CustomsAcceptanceController.java

   * LogisticsAcceptanceController.java

2. 修改后端 Service 层

   * ShipmentOrderService.java

   * CustomsAcceptanceService.java

   * LogisticsAcceptanceService.java

   * MonthlyTaxRateService.java

3. 修改前端 API 层

   * shipmentOrderApi.ts

   * customsAcceptanceApi.ts

   * logisticsAcceptanceApi.ts

4. 修改前端 Vue 组件

   * ShipmentOrderMaterials.vue

   * ShipmentOrderBulks.vue

5. 验证

   * 前端类型检查

   * 后端编译

## 文件路径

### 后端

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/controller/ShipmentOrderController.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/controller/CustomsAcceptanceController.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/controller/LogisticsAcceptanceController.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentOrderService.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/CustomsAcceptanceService.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/LogisticsAcceptanceService.java`

* `motives-erp-service/src/main/java/com/motiveschina/erp/application/service/MonthlyTaxRateService.java`

### 前端

* `motives-erp-ui/src/application/api/shipmentOrderApi.ts`

* `motives-erp-ui/src/application/api/customsAcceptanceApi.ts`

* `motives-erp-ui/src/application/api/logisticsAcceptanceApi.ts`

* `motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderMaterials.vue`

* `motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderBulks.vue`

