# Tasks

## 后端 Domain 层任务

- [x] Task 1: 合并 CustomsRequest 属性到 DeliveryRequest
  - [x] Task 1.1: 在 `DeliveryRequest.java` 添加 `buyer`、`seller`、`businessMode` 属性
  - [x] Task 1.2: 在 `DeliveryRequest.java` 添加报关地理信息属性（`customMaster`、`ieCustom`、`tradeCountry`、`distinatePort`、`entyPortCode`）
  - [x] Task 1.3: 在 `DeliveryRequest.java` 添加 `determineBusinessMode()` 方法
  - [x] Task 1.4: 编译验证

- [x] Task 2: 删除 BulkShipment 和 MaterialShipment 的 customsRequestId 字段
  - [x] Task 2.1: 删除 `BulkShipment.java` 的 `customsRequestId` 字段
  - [x] Task 2.2: 删除 `MaterialShipment.java` 的 `customsRequestId` 字段
  - [x] Task 2.3: 更新 `BulkShipmentRepository.java` 删除 `findByCustomsRequestId` 方法
  - [x] Task 2.4: 更新 `MaterialShipmentRepository.java` 删除相关方法
  - [x] Task 2.5: 编译验证

- [x] Task 3: 删除 CustomsRequest 相关 Domain 文件
  - [x] Task 3.1: 删除 `CustomsRequest.java`
  - [x] Task 3.2: 删除 `CustomsRequestStatus.java`
  - [x] Task 3.3: 删除 `CustomsRequestRepository.java`
  - [x] Task 3.4: 编译验证

## 后端 Application 层任务

- [x] Task 4: 合并 CustomsRequestDto 属性到 DeliveryRequestDto
  - [x] Task 4.1: 在 `DeliveryRequestDto.java` 添加买方、卖方、业务模式属性
  - [x] Task 4.2: 在 `DeliveryRequestDto.java` 添加报关地理信息属性
  - [x] Task 4.3: 编译验证

- [x] Task 5: 合并 CustomsRequestQuery 条件到 DeliveryRequestQuery
  - [x] Task 5.1: 在 `DeliveryRequestQuery.java` 添加 `customsProgress` 查询条件
  - [x] Task 5.2: 编译验证

- [x] Task 6: 合并 CustomsRequestService 方法到 DeliveryRequestService
  - [x] Task 6.1: 合并 `determineBusinessMode()` 方法
  - [x] Task 6.2: 合并 `validateSellerConsistencyBeforeSubmit()` 方法
  - [x] Task 6.3: 合并税金计算相关方法（`calculateBulkShipmentTax`、`calculateMaterialShipmentTax`、`recalculateTaxRates`）
  - [x] Task 6.4: 更新 `save()` 方法支持新属性
  - [x] Task 6.5: 更新 `query()` 方法支持 `customsProgress` 查询
  - [x] Task 6.6: 编译验证

- [x] Task 7: 更新 DeliveryRequestConverter
  - [x] Task 7.1: 更新 `toDto()` 方法支持新属性映射
  - [x] Task 7.2: 编译验证

- [x] Task 8: 删除 CustomsRequest 相关 Application 文件
  - [x] Task 8.1: 删除 `CustomsRequestService.java`
  - [x] Task 8.2: 删除 `CustomsRequestController.java`
  - [x] Task 8.3: 删除 `CustomsRequestConverter.java`
  - [x] Task 8.4: 删除 `CustomsRequestDto.java`
  - [x] Task 8.5: 删除 `CustomsRequestVo.java`
  - [x] Task 8.6: 删除 `CustomsRequestQuery.java`
  - [x] Task 8.7: 编译验证

## 后端其他任务

- [x] Task 9: 更新引用 CustomsRequest 的其他文件
  - [x] Task 9.1: 更新 `ProfitManager.java` 使用 DeliveryRequest
  - [x] Task 9.2: 更新 `LedgerManager.java` 使用 DeliveryRequest
  - [x] Task 9.3: 更新 `MonthlyTaxRateService.java` 使用 DeliveryRequest
  - [x] Task 9.4: 编译验证

- [x] Task 10: 后端测试验证
  - [x] Task 10.1: 运行 `./mvnw test` 确保测试通过

## 前端任务

- [x] Task 11: 合并前端 DTO 和 Query
  - [x] Task 11.1: 在 `DeliveryRequestDto.ts` 添加合并的属性
  - [x] Task 11.2: 在 `DeliveryRequestQuery.ts` 添加 `customsProgress` 查询条件

- [x] Task 12: 合并前端 API 方法
  - [x] Task 12.1: 在 `deliveryRequestApi.ts` 添加合并的 API 方法（无需合并，已包含所有方法）

- [x] Task 13: 删除前端 CustomsRequest 相关文件
  - [x] Task 13.1: 删除 `customsRequestApi.ts`
  - [x] Task 13.2: 删除 `CustomsRequestDto.ts`
  - [x] Task 13.3: 删除 `CustomsRequestQuery.ts`
  - [x] Task 13.4: 删除 `CustomsRequestService.ts`
  - [x] Task 13.5: 删除 `CustomsRequestMgr.vue`
  - [x] Task 13.6: 删除 `CustomsRequestEdit.vue`
  - [x] Task 13.7: 删除 `CustomsRequestBulks.vue`
  - [x] Task 13.8: 删除 `CustomsRequestMaterials.vue`

- [x] Task 14: 更新前端配置文件
  - [x] Task 14.1: 更新 `SysDictionary.ts` 删除 customsRequest 相关配置
  - [x] Task 14.2: 更新 `AppDescriptor.ts` 删除 customsRequest 相关路由

- [x] Task 15: 前端测试验证
  - [x] Task 15.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies

- Task 2 依赖 Task 1（需要先合并属性）
- Task 3 依赖 Task 2（需要先删除字段引用）
- Task 4 依赖 Task 1（需要 Domain 层先完成）
- Task 5 依赖 Task 4
- Task 6 依赖 Task 4, Task 5
- Task 7 依赖 Task 6
- Task 8 依赖 Task 7（需要先迁移方法）
- Task 9 依赖 Task 8
- Task 10 依赖 Task 9
- Task 11 依赖 Task 4（需要后端 DTO 先完成）
- Task 12 依赖 Task 11
- Task 13 依赖 Task 12
- Task 14 依赖 Task 13
- Task 15 依赖 Task 14
