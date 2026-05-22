# Checklist

## 后端检查项

- [x] ExportOrder 实体删除物流相关字段（shipper、consignee、consigneeAddress、notifier、loadingContact、transportType、containerType、containerQuantity、packingDescription、packingSequence、containerMode、prePackingNo、actualPackingNo）
- [x] ExportOrder 实体删除 needCustoms 字段
- [x] ExportOrder 实体删除 customsType 字段
- [x] ExportOrder 实体 determineBusinessMode() 方法更新正确（移除 customsType 判断）
- [x] ExportOrder 实体 inferProgressFromMaterials() 和 inferProgressFromBulks() 方法更新正确（移除 needCustoms 判断）
- [x] ExportOrderDto 删除物流相关字段
- [x] ExportOrderDto 删除 needCustoms 字段
- [x] ExportOrderDto 删除 customsType 字段
- [x] ExportOrderVo 删除物流相关字段
- [x] ExportOrderVo 删除 needCustoms 字段
- [x] ExportOrderVo 删除 customsType 字段
- [x] ExportOrderQuery 删除 customsType 查询条件
- [x] ExportOrderConverter 更新正确（移除物流字段拷贝）
- [x] ExportOrderService save() 方法更新正确（移除物流字段处理、needCustoms 处理、customsType 处理）
- [x] ExportOrderService submit() 方法更新正确（移除 needCustoms 相关逻辑）
- [x] ExportOrderService validateRequiredFieldsBeforeSubmit() 方法更新正确（移除 customsType 校验）
- [x] ExportOrderService validateSellerConsistencyBeforeSubmit() 方法更新正确（移除 customsType 判断）
- [x] ExportOrderController API 接口更新正确
- [x] PriceCalculator 更新正确（移除 needCustoms 相关逻辑）
- [x] LogisticsAcceptanceService 更新正确（移除物流字段处理）
- [x] CustomsAcceptanceService 更新正确（移除 customsType 处理）
- [x] 数据库迁移脚本创建正确（删除物流字段、need_customs、customs_type）
- [x] 后端测试通过（`./mvnw test`）

## 前端检查项

- [x] ExportOrderDto.ts 删除物流字段
- [x] ExportOrderDto.ts 删除 needCustoms 字段
- [x] ExportOrderDto.ts 删除 customsType 字段
- [x] ExportOrderQuery.ts 删除 customsType 查询条件
- [x] ExportOrderEdit.vue 删除物流字段表单
- [x] ExportOrderEdit.vue 删除 needCustoms 复选框
- [x] ExportOrderEdit.vue 删除 customsType 选择器
- [x] ExportOrderMgr.vue 删除 customsType 查询条件
- [x] ExportOrderMgr.vue 删除物流字段列
- [x] 前端类型检查通过（`npm run typecheck`）

## 代码规范检查项

- [x] 后端代码遵循分层规范
- [x] 后端代码使用锚点注释（公式、规则）
- [x] 后端代码字段注释正确（来源、用途）
- [x] 前端代码遵循组件层级规范
- [x] 前端代码不使用魔法字符串判断状态

## 功能检查项

- [x] ExportOrder 定位明确（出口报关单据）
- [x] ExportOrder 不再承担物流管理职责
- [x] ExportOrder 必须报关（无需判断 needCustoms）
- [x] ExportOrder 必须是出口类型（无需选择 customsType）
- [x] 报关相关字段保留正确（buyer、seller、businessMode、customMaster、ieCustom、departureCountry、destinationCountry、customsDate、totalGrossWeight、totalNetWeight、totalCarton、totalVolume、totalValue）
