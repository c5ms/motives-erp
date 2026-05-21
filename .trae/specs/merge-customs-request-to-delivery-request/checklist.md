# Checklist

## 后端 Domain 层验证

- [x] `DeliveryRequest.java` 包含 `buyer`、`seller`、`businessMode` 属性
- [x] `DeliveryRequest.java` 包含报关地理信息属性（`customMaster`、`ieCustom`、`tradeCountry`、`distinatePort`、`entyPortCode`）
- [x] `DeliveryRequest.java` 包含 `determineBusinessMode()` 方法
- [x] `BulkShipment.java` 不包含 `customsRequestId` 字段
- [x] `MaterialShipment.java` 不包含 `customsRequestId` 字段
- [x] `CustomsRequest.java` 已删除
- [x] `CustomsRequestStatus.java` 已删除
- [x] `CustomsRequestRepository.java` 已删除
- [x] 后端 Domain 层编译通过

## 后端 Application 层验证

- [x] `DeliveryRequestDto.java` 包含买方、卖方、业务模式属性
- [x] `DeliveryRequestDto.java` 包含报关地理信息属性
- [x] `DeliveryRequestQuery.java` 包含 `customsProgress` 查询条件
- [x] `DeliveryRequestService.java` 包含 `determineBusinessMode()` 方法
- [x] `DeliveryRequestService.java` 包含 `validateSellerConsistencyBeforeSubmit()` 方法
- [x] `DeliveryRequestService.java` 包含税金计算方法
- [x] `DeliveryRequestConverter.java` 正确映射新属性
- [x] `CustomsRequestService.java` 已删除
- [x] `CustomsRequestController.java` 已删除
- [x] `CustomsRequestConverter.java` 已删除
- [x] `CustomsRequestDto.java` 已删除
- [x] `CustomsRequestVo.java` 已删除
- [x] `CustomsRequestQuery.java` 已删除
- [x] 后端 Application 层编译通过

## 后端其他验证

- [x] `ProfitManager.java` 使用 DeliveryRequest
- [x] `LedgerManager.java` 使用 DeliveryRequest
- [x] `MonthlyTaxRateService.java` 使用 DeliveryRequest
- [x] 后端测试通过（`./mvnw test`）

## 前端验证

- [x] `DeliveryRequestDto.ts` 包含合并的属性
- [x] `DeliveryRequestQuery.ts` 包含 `customsProgress` 查询条件
- [x] `deliveryRequestApi.ts` 包含合并的 API 方法（无需合并，已包含所有方法）
- [x] `customsRequestApi.ts` 已删除
- [x] `CustomsRequestDto.ts` 已删除
- [x] `CustomsRequestQuery.ts` 已删除
- [x] `CustomsRequestService.ts` 已删除
- [x] `CustomsRequestMgr.vue` 已删除
- [x] `CustomsRequestEdit.vue` 已删除
- [x] `CustomsRequestBulks.vue` 已删除
- [x] `CustomsRequestMaterials.vue` 已删除
- [x] `SysDictionary.ts` 不包含 customsRequest 相关配置
- [x] `AppDescriptor.ts` 不包含 customsRequest 相关路由
- [x] 前端类型检查通过（`npm run typecheck`）

## 功能验证

- [ ] 出运委托列表页正常显示
- [ ] 出运委托详情页正常显示
- [ ] 出运委托可正常保存（包含新属性）
- [ ] 出运委托可正常提交
- [ ] 出运委托可正常撤销
- [ ] 报关受理页面可正常关联出运委托
- [ ] 订舱页面可正常关联出运委托
