# TODO-08: 创建 Service

## 设计参考
- 设计文档 §3.2 核心业务规则
- 开发计划 §3.3 Service

## 参考代码
- `application/service/MaterialPurchaseSettlementService.java`

## 任务目标
创建 ProductionSettlementService，包含所有业务方法：
- query() - 分页查询
- getById() - 获取详情
- create() - 创建结算单
- listAvailableShipments() - 查询可添加的出货单
- addShipment() - 添加出货单
- removeShipment() - 移除出货单
- updateSettlementInfo() - 更新结算信息
- updateShipmentFees() - 更新出货单扣补款
- submit() - 生效结算
- revoke() - 撤销结算
- delete() - 删除结算单
- listBoundShipments() - 查询已关联出货单

## 输出文件
- `application/service/ProductionSettlementService.java`

## 验收检查
- [ ] 添加出货单时查询 settlement_id IS NULL
- [ ] 生效时更新出货单 settlement_id
- [ ] 撤销时清除出货单 settlement_id 及结算属性
- [ ] submit() 支持 DRAFT/CANCELED → EFFECTIVE
- [ ] revoke() 支持 EFFECTIVE → CANCELED
- [ ] updateShipmentFees() 正确计算 totalFeeAmount 和 invoiceUnitPrice
- [ ] 状态比较用枚举，无魔法字符串