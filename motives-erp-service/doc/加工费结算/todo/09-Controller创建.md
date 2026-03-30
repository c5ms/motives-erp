# TODO-09: 创建 Controller

## 设计参考
- 开发计划 §3.4 Controller
- 开发计划 §3 API 设计

## 参考代码
- `adapter/web/MaterialPurchaseSettlementController.java`

## 任务目标
创建 ProductionSettlementController，包含所有 REST API：
- GET productionSettlement.query
- GET productionSettlement.getById
- POST productionSettlement.create
- GET productionSettlement.listAvailableShipments
- POST productionSettlement.addShipment
- POST productionSettlement.removeShipment
- POST productionSettlement.updateSettlementInfo
- POST productionSettlement.updateShipmentFees
- POST productionSettlement.submit
- POST productionSettlement.revoke
- DELETE productionSettlement.delete
- GET productionSettlement.listBoundShipments

## 输出文件
- `adapter/web/ProductionSettlementController.java`

## 验收检查
- [ ] 所有 API 与开发计划一致
- [ ] 使用 @RestController 和项目规范注解
- [ ] 参数校验正确
- [ ] 返回值包装统一