# Tasks

## 后端任务

- [x] Task 1: 修改 ShipmentOrderAction 权限字段
  - [x] 1.1: 新增 `editStockInfo` 权限字段
  - **参考**: `ShipmentOrderAction.java`

- [x] Task 2: 修改 ShipmentOrderActionChecker 权限判断
  - [x] 2.1: `editStockInfo` 权限判断（BOOKING、BOOKED 允许）
  - **参考**: `ShipmentOrderActionChecker.java`

- [x] Task 3: 修改 ShipmentOrderService.save 方法
  - [x] 3.1: DRAFT 状态允许编辑全部基本信息
  - [x] 3.2: BOOKING/BOOKED 状态允许编辑进仓相关信息（进舱编号、启运港、费用分摊方式、到仓日期、装箱时间）
  - **参考**: `ShipmentOrderService.java`

- [x] Task 4: 修改 ShipmentOrderService.saveGoods 方法
  - [x] 4.1: 新增货物明细只能在 DRAFT 状态
  - [x] 4.2: 删除货物明细只能在 DRAFT 状态（已有）
  - [x] 4.3: BOOKING/BOOKED 状态允许编辑实际信息和已到仓标记
  - **参考**: `ShipmentOrderService.java`

## 前端任务

- [x] Task 5: 修改 ShipmentOrderDto.ts 权限字段
  - [x] 5.1: 新增 `editStockInfo` 字段
  - **参考**: `ShipmentOrderDto.ts`

- [x] Task 6: 修改 ShipmentOrderEdit.vue
  - [x] 6.1: 编辑按钮显示条件改为 `edit || editStockInfo`
  - [x] 6.2: 进仓相关字段使用 `canEditStockInfo` 权限控制
  - [x] 6.3: 新增 `canEditEstimatedGoods` computed 属性
  - **参考**: `ShipmentOrderEdit.vue`

- [x] Task 7: 修改 ShipmentOrderGoods.vue
  - [x] 7.1: 新增 `canEditStockInfo` prop
  - [x] 7.2: 实际信息使用 `canEditStockInfo` 控制编辑
  - [x] 7.3: 已到仓标记使用 `canEditStockInfo` 控制编辑
  - [x] 7.4: 删除按钮仅在 `canEditEstimated` 状态显示
  - **参考**: `ShipmentOrderGoods.vue`

## 验证任务

- [x] Task 8: 后端编译验证
  - **命令**: `./mvnw compile`
  - **结果**: 编译成功

- [x] Task 9: 前端类型验证
  - **命令**: `npm run typecheck`
  - **结果**: 本次修改无类型错误

- [ ] Task 10: 功能验证
  - [ ] 10.1: DRAFT 状态全部基本信息可编辑
  - [ ] 10.2: BOOKING 状态进仓相关信息可编辑
  - [ ] 10.3: BOOKING 状态货物实际信息可编辑
  - [ ] 10.4: BOOKING 状态已到仓标记可编辑
  - [ ] 10.5: BOOKING 状态不能新增货物明细
  - [ ] 10.6: BOOKING 状态不能删除货物明细
  - [ ] 10.7: BOOKING 状态订舱费用可编辑