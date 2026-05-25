# Checklist

## 后端检查

- [x] ShipmentOrderAction 新增 editStockInfo 权限字段
- [x] ShipmentOrderActionChecker editStockInfo 权限判断正确（BOOKING、BOOKED 允许）
- [x] ShipmentOrderService.save DRAFT 状态可编辑全部基本信息
- [x] ShipmentOrderService.save BOOKING/BOOKED 状态可编辑进仓相关信息
- [x] ShipmentOrderService.saveGoods 新增货物明细只能在 DRAFT 状态
- [x] ShipmentOrderService.saveGoods 删除货物明细只能在 DRAFT 状态
- [x] ShipmentOrderService.saveGoods BOOKING/BOOKED 状态可编辑实际信息
- [x] ShipmentOrderService.saveGoods BOOKING/BOOKED 状态可编辑已到仓标记
- [x] 后端编译通过

## 前端检查

- [x] ShipmentOrderDto.ts 新增 editStockInfo 字段
- [x] ShipmentOrderEdit.vue 编辑按钮显示条件改为 edit || editStockInfo
- [x] ShipmentOrderEdit.vue 进仓相关字段使用 canEditStockInfo 权限控制
- [x] ShipmentOrderEdit.vue 新增 canEditEstimatedGoods computed 属性
- [x] ShipmentOrderGoods.vue 新增 canEditStockInfo prop
- [x] ShipmentOrderGoods.vue 实际信息使用 canEditStockInfo 控制编辑
- [x] ShipmentOrderGoods.vue 已到仓标记使用 canEditStockInfo 控制编辑
- [x] ShipmentOrderGoods.vue 删除按钮仅在 canEditEstimated 状态显示
- [x] 前端类型检查通过（本次修改无错误）

## 功能检查

- [ ] DRAFT 状态：全部基本信息可编辑
- [ ] DRAFT 状态：可新增货物明细
- [ ] DRAFT 状态：可删除货物明细
- [ ] BOOKING 状态：基本信息不可编辑（除进仓相关信息）
- [ ] BOOKING 状态：进舱编号可编辑
- [ ] BOOKING 状态：启运港可编辑
- [ ] BOOKING 状态：费用分摊方式可编辑
- [ ] BOOKING 状态：到仓日期可编辑
- [ ] BOOKING 状态：装箱时间可编辑
- [ ] BOOKING 状态：货物实际信息可编辑
- [ ] BOOKING 状态：已到仓标记可编辑
- [ ] BOOKING 状态：不能新增货物明细
- [ ] BOOKING 状态：不能删除货物明细
- [ ] BOOKING 状态：订舱费用可编辑

## 权限矩阵检查

| 功能 | DRAFT | BOOKING | BOOKED | 检查 |
|------|-------|---------|--------|------|
| 基本信息（客户等） | 可编辑 | 禁用 | 禁用 | [ ] |
| 进舱编号 | 可编辑 | 可编辑 | 可编辑 | [ ] |
| 启运港 | 可编辑 | 可编辑 | 可编辑 | [ ] |
| 费用分摊方式 | 可编辑 | 可编辑 | 可编辑 | [ ] |
| 到仓日期 | 可编辑 | 可编辑 | 可编辑 | [ ] |
| 装箱时间 | 可编辑 | 可编辑 | 可编辑 | [ ] |
| 货物预计信息 | 可编辑 | 可编辑 | 禁用 | [ ] |
| 货物实际信息 | 禁用 | 可编辑 | 可编辑 | [ ] |
| 已到仓标记 | 禁用 | 可编辑 | 可编辑 | [ ] |
| 订舱费用 | 禁用 | 可编辑 | 可编辑 | [ ] |
| 新增货物明细 | 可操作 | 禁用 | 禁用 | [ ] |
| 删除货物明细 | 可操作 | 禁用 | 禁用 | [ ] |