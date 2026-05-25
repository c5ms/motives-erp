# Checklist

## 后端检查

- [ ] ShipmentOrderAction 新增 editBookingInfo 权限字段
- [ ] ShipmentOrderAction 新增 editFees 权限字段
- [ ] ShipmentOrderActionChecker editBookingInfo 权限判断正确（BOOKING 允许）
- [ ] ShipmentOrderActionChecker editFees 权限判断正确（BOOKING、BOOKED 允许）
- [ ] ShipmentOrderActionChecker editActualGoods 权限判断正确（BOOKING、BOOKED 允许）
- [ ] ShipmentOrderDto 新增 editBookingInfo 字段
- [ ] ShipmentOrderDto 新增 editFees 字段
- [ ] ShipmentOrderService.save DRAFT 状态全部基本信息可编辑
- [ ] ShipmentOrderService.save BOOKING 状态仅进舱编号、启运港、费用分摊方式可编辑
- [ ] ShipmentOrderService.saveFees DRAFT 状态禁止编辑
- [ ] ShipmentOrderService.saveFees BOOKING、BOOKED 状态允许编辑
- [ ] ShipmentOrderService.saveGoods BOOKING 状态实际信息可编辑
- [ ] ShipmentOrderService.saveGoods BOOKING 状态已到仓标记可编辑
- [ ] 后端编译通过

## 前端检查

- [ ] ShipmentOrderDto.ts 新增 editBookingInfo 字段
- [ ] ShipmentOrderDto.ts 新增 editFees 字段
- [ ] ShipmentOrderEdit.vue DRAFT 状态全部基本信息可编辑
- [ ] ShipmentOrderEdit.vue BOOKING 状态仅进舱编号、启运港、费用分摊方式可编辑
- [ ] ShipmentOrderFees.vue DRAFT 状态费用禁用
- [ ] ShipmentOrderFees.vue BOOKING 状态费用可编辑
- [ ] ShipmentOrderGoods.vue BOOKING 状态实际信息可编辑
- [ ] ShipmentOrderGoods.vue BOOKING 状态已到仓标记可编辑
- [ ] 前端类型检查通过

## 功能检查

- [ ] DRAFT 状态：客户、货物类型、走货发票号、走货船期、收料工厂可编辑
- [ ] DRAFT 状态：进舱编号禁用
- [ ] DRAFT 状态：订舱费用禁用
- [ ] BOOKING 状态：客户、货物类型、走货发票号、走货船期、收料工厂禁用
- [ ] BOOKING 状态：进舱编号可编辑
- [ ] BOOKING 状态：启运港可编辑
- [ ] BOOKING 状态：费用分摊方式可编辑
- [ ] BOOKING 状态：订舱费用可编辑
- [ ] BOOKING 状态：货物实际件数可编辑
- [ ] BOOKING 状态：货物实际重量可编辑
- [ ] BOOKING 状态：货物实际体积可编辑
- [ ] BOOKING 状态：已到仓标记可编辑

## 权限矩阵检查

| 字段 | DRAFT | BOOKING | 检查 |
|------|-------|---------|------|
| 客户 | 可编辑 | 禁用 | [ ] |
| 货物类型 | 可编辑 | 禁用 | [ ] |
| 走货发票号 | 可编辑 | 禁用 | [ ] |
| 走货船期 | 可编辑 | 禁用 | [ ] |
| 收料工厂 | 可编辑 | 禁用 | [ ] |
| 进舱编号 | 禁用 | 可编辑 | [ ] |
| 启运港 | 可编辑 | 可编辑 | [ ] |
| 费用分摊方式 | 可编辑 | 可编辑 | [ ] |
| 订舱费用 | 禁用 | 可编辑 | [ ] |
| 货物实际信息 | 禁用 | 可编辑 | [ ] |
| 已到仓标记 | 禁用 | 可编辑 | [ ] |