# Tasks

## 后端任务

- [ ] Task 1: 扩展 ShipmentOrderAction 权限字段
  - [ ] 1.1: 新增 `editBookingInfo` 权限字段
  - [ ] 1.2: 新增 `editFees` 权限字段
  - [ ] 1.3: 新增 `editActualGoods` 权限字段（合并现有 editActualGoods）
  - **参考**: `ShipmentOrderAction.java`

- [ ] Task 2: 扩展 ShipmentOrderActionChecker 权限判断
  - [ ] 2.1: `editBookingInfo` 在 BOOKING 状态允许
  - [ ] 2.2: `editFees` 在 BOOKING、BOOKED 状态允许
  - [ ] 2.3: `editActualGoods` 在 BOOKING、BOOKED 状态允许（调整现有逻辑）
  - **参考**: `ShipmentOrderActionChecker.java`

- [ ] Task 3: 扩展 ShipmentOrderDto 权限字段
  - [ ] 3.1: 新增 `editBookingInfo` 字段
  - [ ] 3.2: 新增 `editFees` 字段
  - **参考**: `ShipmentOrderDto.java`

- [ ] Task 4: 修改 ShipmentOrderService.save 方法
  - [ ] 4.1: DRAFT 状态允许编辑全部基本信息
  - [ ] 4.2: BOOKING 状态仅允许编辑：进舱编号、启运港、费用分摊方式
  - **参考**: `ShipmentOrderService.java`

- [ ] Task 5: 修改 ShipmentOrderService.saveFees 方法
  - [ ] 5.1: DRAFT 状态禁止编辑费用
  - [ ] 5.2: BOOKING、BOOKED 状态允许编辑费用
  - **参考**: `ShipmentOrderService.java`

- [ ] Task 6: 修改 ShipmentOrderService.saveGoods 方法
  - [ ] 6.1: BOOKING 状态允许编辑实际信息（件数、重量、体积）
  - [ ] 6.2: BOOKING 状态允许编辑已到仓标记
  - **参考**: `ShipmentOrderService.java`

## 前端任务

- [ ] Task 7: 扩展 ShipmentOrderDto.ts 权限字段
  - [ ] 7.1: 新增 `editBookingInfo` 字段
  - [ ] 7.2: 新增 `editFees` 字段
  - **参考**: `ShipmentOrderDto.ts`

- [ ] Task 8: 修改 ShipmentOrderEdit.vue 字段编辑权限
  - [ ] 8.1: DRAFT 状态全部基本信息可编辑
  - [ ] 8.2: BOOKING 状态仅进舱编号、启运港、费用分摊方式可编辑
  - [ ] 8.3: 使用 `$action.editBookingInfo` 控制权限
  - **参考**: `ShipmentOrderEdit.vue`

- [ ] Task 9: 修改 ShipmentOrderFees.vue 编辑权限
  - [ ] 9.1: 使用 `$action.editFees` 控制费用编辑权限
  - [ ] 9.2: DRAFT 状态费用编辑禁用
  - **参考**: `ShipmentOrderFees.vue`

- [ ] Task 10: 修改 ShipmentOrderGoods.vue 编辑权限
  - [ ] 10.1: BOOKING 状态实际信息可编辑
  - [ ] 10.2: BOOKING 状态已到仓标记可编辑
  - [ ] 10.3: 使用 `$action.editActualGoods` 控制权限
  - **参考**: `ShipmentOrderGoods.vue`

## 验证任务

- [ ] Task 11: 后端编译验证
  - **命令**: `./mvnw compile`

- [ ] Task 12: 前端类型验证
  - **命令**: `npm run typecheck`

- [ ] Task 13: 功能验证
  - [ ] 13.1: DRAFT 状态全部基本信息可编辑
  - [ ] 13.2: BOOKING 状态仅进舱编号、启运港、费用分摊方式可编辑
  - [ ] 13.3: DRAFT 状态费用不可编辑
  - [ ] 13.4: BOOKING 状态费用可编辑
  - [ ] 13.5: BOOKING 状态货物实际信息可编辑
  - [ ] 13.6: BOOKING 状态已到仓标记可编辑

# Task Dependencies

- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 2]
- [Task 5] depends on [Task 2]
- [Task 6] depends on [Task 2]
- [Task 7] depends on [Task 3]
- [Task 8] depends on [Task 7]
- [Task 9] depends on [Task 7]
- [Task 10] depends on [Task 7]
- [Task 11] depends on [Task 4, Task 5, Task 6]
- [Task 12] depends on [Task 8, Task 9, Task 10]
- [Task 13] depends on [Task 11, Task 12]