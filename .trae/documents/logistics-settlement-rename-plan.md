# LogisticsAcceptanceSettlement → LogisticsSettlement 重命名计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 说明 |
|--------|--------|------|------|
| LogisticsAcceptanceSettlement | LogisticsSettlement | 实体类 | 物流结算单 |
| LogisticsAcceptanceSettlementStatus | LogisticsSettlementStatus | 状态枚举 | 结算状态 |
| LogisticsAcceptanceSettlementFee | LogisticsSettlementFee | 费用实体 | 结算费用 |
| LogisticsAcceptanceSettlementRepository | LogisticsSettlementRepository | Repository | 数据访问 |
| LogisticsAcceptanceSettlementFeeRepository | LogisticsSettlementFeeRepository | Repository | 数据访问 |
| LogisticsAcceptanceSettlementService | LogisticsSettlementService | Service | 业务服务 |
| LogisticsAcceptanceSettlementController | LogisticsSettlementController | Controller | REST入口 |
| LogisticsAcceptanceSettlementConverter | LogisticsSettlementConverter | Converter | DTO转换 |
| LogisticsAcceptanceSettlementFeeConverter | LogisticsSettlementFeeConverter | Converter | DTO转换 |
| LogisticsAcceptanceSettlementDto | LogisticsSettlementDto | DTO | 数据传输 |
| LogisticsAcceptanceSettlementFeeDto | LogisticsSettlementFeeDto | DTO | 数据传输 |
| LogisticsAcceptanceSettlementQuery | LogisticsSettlementQuery | Query | 查询对象 |
| LogisticsAcceptanceSettlementAction | LogisticsSettlementAction | Action | 操作权限 |
| LogisticsAcceptanceSettlementActionChecker | LogisticsSettlementActionChecker | ActionChecker | 权限检查 |
| logisticsAcceptanceSettlementApi | logisticsSettlementApi | API | 前端API |
| LogisticsAcceptanceSettlementMgr.vue | LogisticsSettlementMgr.vue | Vue组件 | 列表页 |
| LogisticsAcceptanceSettlementEdit.vue | LogisticsSettlementEdit.vue | Vue组件 | 编辑页 |
| LogisticsAcceptanceSettlementSelectWindowForPayment.vue | LogisticsSettlementSelectWindowForPayment.vue | Vue组件 | 选择器 |

## 二、文件操作清单

### 后端文件 - 需重命名（14个）

| 操作 | 文件路径 |
|------|----------|
| mv | domain/financial/settlement/LogisticsAcceptanceSettlement.java → LogisticsSettlement.java |
| mv | domain/financial/settlement/LogisticsAcceptanceSettlementStatus.java → LogisticsSettlementStatus.java |
| mv | domain/financial/settlement/LogisticsAcceptanceSettlementFee.java → LogisticsSettlementFee.java |
| mv | domain/financial/settlement/LogisticsAcceptanceSettlementRepository.java → LogisticsSettlementRepository.java |
| mv | domain/financial/settlement/LogisticsAcceptanceSettlementFeeRepository.java → LogisticsSettlementFeeRepository.java |
| mv | application/service/LogisticsAcceptanceSettlementService.java → LogisticsSettlementService.java |
| mv | application/controller/LogisticsAcceptanceSettlementController.java → LogisticsSettlementController.java |
| mv | application/converter/LogisticsAcceptanceSettlementConverter.java → LogisticsSettlementConverter.java |
| mv | application/converter/LogisticsAcceptanceSettlementFeeConverter.java → LogisticsSettlementFeeConverter.java |
| mv | application/model/dto/LogisticsAcceptanceSettlementDto.java → LogisticsSettlementDto.java |
| mv | application/model/dto/LogisticsAcceptanceSettlementFeeDto.java → LogisticsSettlementFeeDto.java |
| mv | application/model/query/LogisticsAcceptanceSettlementQuery.java → LogisticsSettlementQuery.java |
| mv | application/actions/LogisticsAcceptanceSettlementAction.java → LogisticsSettlementAction.java |
| mv | application/actions/LogisticsAcceptanceSettlementActionChecker.java → LogisticsSettlementActionChecker.java |

### 前端文件 - 需重命名（7个）

| 操作 | 文件路径 |
|------|----------|
| mv | model/dto/LogisticsAcceptanceSettlementDto.ts → LogisticsSettlementDto.ts |
| mv | model/dto/LogisticsAcceptanceSettlementFeeDto.ts → LogisticsSettlementFeeDto.ts |
| mv | model/query/LogisticsAcceptanceSettlementQuery.ts → LogisticsSettlementQuery.ts |
| mv | model/enums/LogisticsAcceptanceSettlementStatus.ts → LogisticsSettlementStatus.ts |
| mv | api/logisticsAcceptanceSettlementApi.ts → logisticsSettlementApi.ts |
| mv | view/manager/LogisticsAcceptanceSettlementMgr.vue → LogisticsSettlementMgr.vue |
| mv | view/domain/settlement/LogisticsAcceptanceSettlementEdit.vue → LogisticsSettlementEdit.vue |
| mv | view/support/select/LogisticsAcceptanceSettlementSelectWindowForPayment.vue → LogisticsSettlementSelectWindowForPayment.vue |

### 需更新引用的文件（13个）

| 文件路径 | 更新内容 |
|----------|----------|
| domain/delivery/booking/LogisticsFee.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| domain/financial/payment/PaymentRequest.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| application/service/PaymentRequestService.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| application/manager/PaymentManager.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| application/controller/PaymentRequestController.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| application/converter/PaymentRequestConverter.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| application/model/dto/PaymentRequestDto.java | LogisticsAcceptanceSettlement → LogisticsSettlement |
| ui/model/dto/PaymentRequestDto.ts | LogisticsAcceptanceSettlement → LogisticsSettlement |
| ui/view/domain/payment/PaymentRequestEdit.vue | LogisticsAcceptanceSettlement → LogisticsSettlement |
| ui/view/domain/settlement/DeliveryShipmentItems.vue | LogisticsAcceptanceSettlement → LogisticsSettlement |
| ui/dictionary/SysDictionary.ts | LogisticsAcceptanceSettlementStatus → LogisticsSettlementStatus |
| ui/AppDescriptor.ts | LogisticsAcceptanceSettlement → LogisticsSettlement |
| ui/api/paymentRequestApi.ts | LogisticsAcceptanceSettlement → LogisticsSettlement |

## 三、API 路径变更

| 原 API | 新 API |
|--------|--------|
| logisticsAcceptanceSettlement.create | logisticsSettlement.create |
| logisticsAcceptanceSettlement.save | logisticsSettlement.save |
| logisticsAcceptanceSettlement.getById | logisticsSettlement.getById |
| logisticsAcceptanceSettlement.query | logisticsSettlement.query |
| logisticsAcceptanceSettlement.submit | logisticsSettlement.submit |
| logisticsAcceptanceSettlement.revoke | logisticsSettlement.revoke |
| logisticsAcceptanceSettlement.delete | logisticsSettlement.delete |
| logisticsAcceptanceSettlement.effect | logisticsSettlement.effect |
| logisticsAcceptanceSettlement.cancel | logisticsSettlement.cancel |
| logisticsAcceptanceSettlement.* | logisticsSettlement.* |

## 四、执行步骤

### 步骤1：后端领域层文件重命名
```bash
cd domain/financial/settlement
mv LogisticsAcceptanceSettlement.java LogisticsSettlement.java
mv LogisticsAcceptanceSettlementStatus.java LogisticsSettlementStatus.java
mv LogisticsAcceptanceSettlementFee.java LogisticsSettlementFee.java
mv LogisticsAcceptanceSettlementRepository.java LogisticsSettlementRepository.java
mv LogisticsAcceptanceSettlementFeeRepository.java LogisticsSettlementFeeRepository.java
```

### 步骤2：后端应用层文件重命名
```bash
cd application/service && mv LogisticsAcceptanceSettlementService.java LogisticsSettlementService.java
cd application/controller && mv LogisticsAcceptanceSettlementController.java LogisticsSettlementController.java
cd application/converter && mv LogisticsAcceptanceSettlementConverter.java LogisticsSettlementConverter.java
cd application/converter && mv LogisticsAcceptanceSettlementFeeConverter.java LogisticsSettlementFeeConverter.java
cd application/model/dto && mv LogisticsAcceptanceSettlementDto.java LogisticsSettlementDto.java
cd application/model/dto && mv LogisticsAcceptanceSettlementFeeDto.java LogisticsSettlementFeeDto.java
cd application/model/query && mv LogisticsAcceptanceSettlementQuery.java LogisticsSettlementQuery.java
cd application/actions && mv LogisticsAcceptanceSettlementAction.java LogisticsSettlementAction.java
cd application/actions && mv LogisticsAcceptanceSettlementActionChecker.java LogisticsSettlementActionChecker.java
```

### 步骤3：后端引用更新
批量替换所有 Java 文件中的引用：
- `LogisticsAcceptanceSettlement` → `LogisticsSettlement`（注意不要替换 `LogisticsSettlementFee`）

### 步骤4：前端文件重命名
```bash
cd motives-erp-ui/src/application
mv model/dto/LogisticsAcceptanceSettlementDto.ts model/dto/LogisticsSettlementDto.ts
mv model/dto/LogisticsAcceptanceSettlementFeeDto.ts model/dto/LogisticsSettlementFeeDto.ts
mv model/query/LogisticsAcceptanceSettlementQuery.ts model/query/LogisticsSettlementQuery.ts
mv model/enums/LogisticsAcceptanceSettlementStatus.ts model/enums/LogisticsSettlementStatus.ts
mv api/logisticsAcceptanceSettlementApi.ts api/logisticsSettlementApi.ts
mv view/manager/LogisticsAcceptanceSettlementMgr.vue view/manager/LogisticsSettlementMgr.vue
mv view/domain/settlement/LogisticsAcceptanceSettlementEdit.vue view/domain/settlement/LogisticsSettlementEdit.vue
mv view/support/select/LogisticsAcceptanceSettlementSelectWindowForPayment.vue view/support/select/LogisticsSettlementSelectWindowForPayment.vue
```

### 步骤5：前端引用更新
批量替换所有 TypeScript/Vue 文件中的引用：
- `LogisticsAcceptanceSettlement` → `LogisticsSettlement`
- `logisticsAcceptanceSettlementApi` → `logisticsSettlementApi`
- API 路径 `logisticsAcceptanceSettlement.xxx` → `logisticsSettlement.xxx`

### 步骤6：验证
```bash
cd motives-erp-service && ./mvnw compile
cd motives-erp-ui && npm run typecheck
```

## 五、验证清单

- [ ] 后端编译通过
- [ ] 前端类型检查通过
- [ ] 无残留 `LogisticsAcceptanceSettlement` 引用

## 六、影响范围

| 层级 | 文件数 |
|------|--------|
| 后端文件重命名 | 14 |
| 前端文件重命名 | 7 |
| 引用更新文件 | 13 |
| **总计** | **34** |
