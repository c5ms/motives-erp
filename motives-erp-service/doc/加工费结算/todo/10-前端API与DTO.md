# TODO-10: 创建前端 API 与 DTO

## 设计参考
- 开发计划 §4.1 API/DTO/Query/Command
- 开发计划 §3 API 设计

## 参考代码
- `motives-erp-ui/src/application/api/materialPurchaseSettlementApi.ts`
- `motives-erp-ui/src/application/model/dto/MaterialPurchaseSettlementDto.ts`
- `motives-erp-ui/src/application/model/dto/MaterialPurchaseSettlementFeeDto.ts`

## 任务目标
创建前端 API 和 DTO：
- productionSettlementApi.ts（API 封装）
- ProductionSettlementDto.ts
- ProductionSettlementFeeDto.ts
- ProductionSettlementQuery.ts
- ProductionSettlementCreateCommand.ts
- ProductionSettlementSaveCommand.ts
- ProductionSettlementAddShipmentCommand.ts

## 输出文件
- `motives-erp-ui/src/application/api/productionSettlementApi.ts`
- `motives-erp-ui/src/application/model/dto/ProductionSettlementDto.ts`
- `motives-erp-ui/src/application/model/dto/ProductionSettlementFeeDto.ts`
- `motives-erp-ui/src/application/model/query/ProductionSettlementQuery.ts`
- `motives-erp-ui/src/application/model/command/ProductionSettlementCreateCommand.ts`
- `motives-erp-ui/src/application/model/command/ProductionSettlementSaveCommand.ts`
- `motives-erp-ui/src/application/model/command/ProductionSettlementAddShipmentCommand.ts`

## 验收检查
- [ ] API 包含所有方法：query, getById, create, addShipment, removeShipment, updateSettlementInfo, updateShipmentFees, submit, revoke, delete, listAvailableShipments, listBoundShipments
- [ ] DTO 字段与后端一致
- [ ] 使用 TypeScript 类型定义