# LogisticsAcceptance 重命名执行计划

## 一、用户已完成的领域层重命名

`domain/delivery/booking/` 目录下已完成：

| 原名称 | 新名称 | 状态 |
|--------|--------|------|
| DeliveryBooking | LogisticsAcceptance | ✅ 已完成 |
| DeliveryBookingStatus | LogisticsAcceptanceStatus | ✅ 已完成 |
| DeliveryBookingFee | LogisticsFee | ✅ 已完成 |
| DeliveryBookingFeeAllocation | LogisticsFeeAllocation | ✅ 已完成 |
| DeliveryBookingRepository | LogisticsAcceptanceRepository | ✅ 已完成 |
| DeliveryBookingFeeRepository | LogisticsFeeRepository | ✅ 已完成 |
| DeliveryBookingFeeAllocationRepository | LogisticsFeeAllocationRepository | ✅ 已完成 |

## 二、待执行的重命名任务

### 阶段一：后端领域层 - financial/settlement/

使用 `mv` 命令重命名文件：

```bash
# 结算相关实体
mv domain/financial/settlement/DeliveryBookingSettlement.java domain/financial/settlement/LogisticsAcceptanceSettlement.java
mv domain/financial/settlement/DeliveryBookingSettlementFee.java domain/financial/settlement/LogisticsAcceptanceSettlementFee.java
mv domain/financial/settlement/DeliveryBookingSettlementStatus.java domain/financial/settlement/LogisticsAcceptanceSettlementStatus.java
mv domain/financial/settlement/DeliveryBookingSettlementRepository.java domain/financial/settlement/LogisticsAcceptanceSettlementRepository.java
mv domain/financial/settlement/DeliveryBookingSettlementFeeRepository.java domain/financial/settlement/LogisticsAcceptanceSettlementFeeRepository.java
```

然后更新文件内容：
- 类名：`DeliveryBookingSettlement` → `LogisticsAcceptanceSettlement`
- 引用：`DeliveryBooking` → `LogisticsAcceptance`

### 阶段二：后端应用层 - service/

```bash
mv application/service/DeliveryBookingService.java application/service/LogisticsAcceptanceService.java
mv application/service/DeliveryBookingSettlementService.java application/service/LogisticsAcceptanceSettlementService.java
mv application/service/support/DeliveryBookingFeeAllocator.java application/service/support/LogisticsFeeAllocator.java
```

### 阶段三：后端应用层 - controller/

```bash
mv application/controller/DeliveryBookingController.java application/controller/LogisticsAcceptanceController.java
mv application/controller/DeliveryBookingSettlementController.java application/controller/LogisticsAcceptanceSettlementController.java
```

### 阶段四：后端应用层 - converter/

```bash
mv application/converter/DeliveryBookingConverter.java application/converter/LogisticsAcceptanceConverter.java
mv application/converter/DeliveryBookingSettlementConverter.java application/converter/LogisticsAcceptanceSettlementConverter.java
mv application/converter/DeliveryBookingSettlementFeeConverter.java application/converter/LogisticsAcceptanceSettlementFeeConverter.java
mv application/converter/DeliveryBookingFeeAllocationConverter.java application/converter/LogisticsFeeAllocationConverter.java
```

### 阶段五：后端应用层 - model/

```bash
# dto
mv application/model/dto/DeliveryBookingDto.java application/model/dto/LogisticsAcceptanceDto.java
mv application/model/dto/DeliveryBookingFeeDto.java application/model/dto/LogisticsFeeDto.java
mv application/model/dto/DeliveryBookingFeeAllocationDto.java application/model/dto/LogisticsFeeAllocationDto.java
mv application/model/dto/DeliveryBookingSettlementDto.java application/model/dto/LogisticsAcceptanceSettlementDto.java
mv application/model/dto/DeliveryBookingSettlementFeeDto.java application/model/dto/LogisticsAcceptanceSettlementFeeDto.java

# query
mv application/model/query/DeliveryBookingQuery.java application/model/query/LogisticsAcceptanceQuery.java
mv application/model/query/DeliveryBookingSettlementQuery.java application/model/query/LogisticsAcceptanceSettlementQuery.java

# command
mv application/model/command/DeliveryBookingCreateCommand.java application/model/command/LogisticsAcceptanceCreateCommand.java

# vo
mv application/model/vo/DeliveryBookingVo.java application/model/vo/LogisticsAcceptanceVo.java
```

### 阶段六：后端应用层 - actions/

```bash
mv application/actions/DeliveryBookingSettlementAction.java application/actions/LogisticsAcceptanceSettlementAction.java
mv application/actions/DeliveryBookingSettlementActionChecker.java application/actions/LogisticsAcceptanceSettlementActionChecker.java
```

### 阶段七：后端引用更新

更新以下文件中的引用：

| 文件 | 更新内容 |
|------|----------|
| application/manager/ProductionManager.java | DeliveryBooking → LogisticsAcceptance |
| application/manager/PaymentManager.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| application/manager/PriceCalculator.java | DeliveryBooking → LogisticsAcceptance |
| application/service/ShipmentOrderService.java | DeliveryBooking → LogisticsAcceptance |
| application/service/PaymentRequestService.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| application/service/CustomsDeclarationService.java | DeliveryBooking → LogisticsAcceptance |
| application/service/BulkCostService.java | DeliveryBooking → LogisticsAcceptance |
| application/converter/ShipmentOrderConverter.java | DeliveryBooking → LogisticsAcceptance |
| application/converter/BulkMaterialCostFreightConverter.java | DeliveryBooking → LogisticsAcceptance |
| application/converter/BulkCostConverter.java | DeliveryBooking → LogisticsAcceptance |
| application/converter/BulkShipmentConverter.java | DeliveryBooking → LogisticsAcceptance |
| application/converter/PaymentRequestConverter.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| application/converter/ProductionSettlementConverter.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| application/controller/PaymentRequestController.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| application/model/dto/BulkShipmentDto.java | deliveryBookingId → logisticsAcceptanceId |
| application/model/dto/ShipmentOrderDto.java | deliveryBookingId → logisticsAcceptanceId |
| application/model/dto/PaymentRequestDto.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| domain/bulk/shipment/BulkShipmentRepository.java | DeliveryBooking → LogisticsAcceptance |
| domain/delivery/request/ShipmentOrderRepository.java | DeliveryBooking → LogisticsAcceptance |
| domain/financial/payment/PaymentRequest.java | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |

### 阶段八：前端 Model 层

```bash
# dto
mv motives-erp-ui/src/application/model/dto/DeliveryBookingDto.ts motives-erp-ui/src/application/model/dto/LogisticsAcceptanceDto.ts
mv motives-erp-ui/src/application/model/dto/DeliveryBookingFeeDto.ts motives-erp-ui/src/application/model/dto/LogisticsFeeDto.ts
mv motives-erp-ui/src/application/model/dto/DeliveryBookingFeeAllocationDto.ts motives-erp-ui/src/application/model/dto/LogisticsFeeAllocationDto.ts
mv motives-erp-ui/src/application/model/dto/DeliveryBookingSettlementDto.ts motives-erp-ui/src/application/model/dto/LogisticsAcceptanceSettlementDto.ts
mv motives-erp-ui/src/application/model/dto/DeliveryBookingSettlementFeeDto.ts motives-erp-ui/src/application/model/dto/LogisticsAcceptanceSettlementFeeDto.ts
mv motives-erp-ui/src/application/model/dto/DeliveryBookingFileDto.ts motives-erp-ui/src/application/model/dto/LogisticsAcceptanceFileDto.ts

# query
mv motives-erp-ui/src/application/model/query/DeliveryBookingQuery.ts motives-erp-ui/src/application/model/query/LogisticsAcceptanceQuery.ts
mv motives-erp-ui/src/application/model/query/DeliveryBookingSettlementQuery.ts motives-erp-ui/src/application/model/query/LogisticsAcceptanceSettlementQuery.ts

# command
mv motives-erp-ui/src/application/model/command/DeliveryBookingCreateCommand.ts motives-erp-ui/src/application/model/command/LogisticsAcceptanceCreateCommand.ts

# enums
mv motives-erp-ui/src/application/model/enums/DeliveryBookingStatus.ts motives-erp-ui/src/application/model/enums/LogisticsAcceptanceStatus.ts
mv motives-erp-ui/src/application/model/enums/DeliveryBookingSettlementStatus.ts motives-erp-ui/src/application/model/enums/LogisticsAcceptanceSettlementStatus.ts
```

### 阶段九：前端 API 层

```bash
mv motives-erp-ui/src/application/api/deliveryBookingApi.ts motives-erp-ui/src/application/api/logisticsAcceptanceApi.ts
mv motives-erp-ui/src/application/api/deliveryBookingSettlementApi.ts motives-erp-ui/src/application/api/logisticsAcceptanceSettlementApi.ts
```

### 阶段十：前端 Service 层

```bash
mv motives-erp-ui/src/application/service/DeliveryBookingService.ts motives-erp-ui/src/application/service/LogisticsAcceptanceService.ts
```

### 阶段十一：前端 View 层

```bash
# manager
mv motives-erp-ui/src/application/view/manager/DeliveryBookingMgr.vue motives-erp-ui/src/application/view/manager/LogisticsAcceptanceMgr.vue
mv motives-erp-ui/src/application/view/manager/DeliveryBookingSettlementMgr.vue motives-erp-ui/src/application/view/manager/LogisticsAcceptanceSettlementMgr.vue

# domain/delivery
mv motives-erp-ui/src/application/view/domain/delivery/DeliveryBookingEdit.vue motives-erp-ui/src/application/view/domain/delivery/LogisticsAcceptanceEdit.vue
mv motives-erp-ui/src/application/view/domain/delivery/DeliveryBookingRequests.vue motives-erp-ui/src/application/view/domain/delivery/LogisticsAcceptanceRequests.vue
mv motives-erp-ui/src/application/view/domain/delivery/DeliveryBookingShipments.vue motives-erp-ui/src/application/view/domain/delivery/LogisticsAcceptanceShipments.vue
mv motives-erp-ui/src/application/view/domain/delivery/DeliveryBookingFees.vue motives-erp-ui/src/application/view/domain/delivery/LogisticsAcceptanceFees.vue
mv motives-erp-ui/src/application/view/domain/delivery/DeliveryBookingPrintContent.vue motives-erp-ui/src/application/view/domain/delivery/LogisticsAcceptancePrintContent.vue

# domain/settlement
mv motives-erp-ui/src/application/view/domain/settlement/DeliveryBookingSettlementEdit.vue motives-erp-ui/src/application/view/domain/settlement/LogisticsAcceptanceSettlementEdit.vue

# support/select
mv motives-erp-ui/src/application/view/support/select/DeliveryBookingSelectWindow.vue motives-erp-ui/src/application/view/support/select/LogisticsAcceptanceSelectWindow.vue
mv motives-erp-ui/src/application/view/support/select/DeliveryBookingSettlementSelectWindowForPayment.vue motives-erp-ui/src/application/view/support/select/LogisticsAcceptanceSettlementSelectWindowForPayment.vue
mv motives-erp-ui/src/application/view/support/select/DeliveryBookingFeeSelectWindow.vue motives-erp-ui/src/application/view/support/select/LogisticsFeeSelectWindow.vue
```

### 阶段十二：前端引用更新

更新以下文件中的引用：

| 文件 | 更新内容 |
|------|----------|
| view/domain/settlement/DeliveryShipmentItems.vue | DeliveryBooking → LogisticsAcceptance |
| view/domain/payment/PaymentRequestEdit.vue | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |
| dictionary/SysDictionary.ts | DeliveryBookingStatus → LogisticsAcceptanceStatus |
| AppDescriptor.ts | DeliveryBooking → LogisticsAcceptance |
| model/dto/ShipmentOrderDto.ts | deliveryBookingId → logisticsAcceptanceId |
| model/dto/BulkShipmentDto.ts | deliveryBookingId → logisticsAcceptanceId |
| model/dto/PaymentRequestDto.ts | DeliveryBookingSettlement → LogisticsAcceptanceSettlement |

### 阶段十三：资源文件

```bash
mv motives-erp-service/src/main/resources/templates/customs/DeliveryBookingBulkExport.xlsx motives-erp-service/src/main/resources/templates/customs/LogisticsAcceptanceBulkExport.xlsx
mv motives-erp-service/src/main/resources/templates/customs/DeliveryBookingMaterialExport.xlsx motives-erp-service/src/main/resources/templates/customs/LogisticsAcceptanceMaterialExport.xlsx
mv motives-erp-service/src/main/resources/templates/customs/DeliveryBookingMaterialImport.xlsx motives-erp-service/src/main/resources/templates/customs/LogisticsAcceptanceMaterialImport.xlsx
```

## 三、API 路径变更

Controller 中的 API 路径需要更新：

| 原 API | 新 API |
|--------|--------|
| deliveryBooking.create | logisticsAcceptance.create |
| deliveryBooking.save | logisticsAcceptance.save |
| deliveryBooking.getById | logisticsAcceptance.getById |
| deliveryBooking.query | logisticsAcceptance.query |
| deliveryBooking.submit | logisticsAcceptance.submit |
| deliveryBooking.revoke | logisticsAcceptance.revoke |
| deliveryBooking.delete | logisticsAcceptance.delete |
| deliveryBooking.* | logisticsAcceptance.* |

## 四、验证步骤

1. 后端编译：`./mvnw compile`
2. 后端测试：`./mvnw test`
3. 前端类型检查：`npm run typecheck`

## 五、命名规范总结

根据用户已完成的命名：

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| 主实体 | LogisticsAcceptance | LogisticsAcceptance |
| 状态枚举 | LogisticsAcceptanceStatus | LogisticsAcceptanceStatus |
| 费用实体 | LogisticsFee（简化） | LogisticsFee |
| 费用分摊 | LogisticsFeeAllocation | LogisticsFeeAllocation |
| 结算实体 | LogisticsAcceptanceSettlement | LogisticsAcceptanceSettlement |
| 结算费用 | LogisticsAcceptanceSettlementFee | LogisticsAcceptanceSettlementFee |
| Service | LogisticsAcceptanceService | LogisticsAcceptanceService |
| Controller | LogisticsAcceptanceController | LogisticsAcceptanceController |
| Converter | LogisticsAcceptanceConverter | LogisticsAcceptanceConverter |
| DTO | LogisticsAcceptanceDto | LogisticsAcceptanceDto |
| 前端 API | logisticsAcceptanceApi | logisticsAcceptanceApi |
