# Tasks

## 后端任务

- [ ] Task 1: 修改状态枚举
  - [ ] 1.1: 修改 `ShipmentOrderStatus.java`，将 EFFECTIVE 改为 BOOKED，保留 SHIPPED
  - [ ] 1.2: 创建数据库迁移脚本，将 EFFECTIVE 数据迁移为 BOOKED
  - **参考**: `ShipmentOrderStatus.java` 现有枚举定义

- [ ] Task 2: 修改 markBooked 方法
  - [ ] 2.1: 新增进舱编号必填校验 `AssertionUtils.must(StringUtils.isNotBlank(order.getLoadingNo()), "请填写进舱编号")`
  - [ ] 2.2: 状态流转改为 DRAFT → BOOKED
  - **参考**: `ShipmentOrderService.markBooked()` 方法

- [ ] Task 3: 修改 save 方法
  - [ ] 3.1: 新增预计数量必填校验（检查 ShipmentOrderGood 的 estimatedQty）
  - **参考**: `ShipmentOrderService.save()` 方法

- [ ] Task 4: 修改 saveGoods 方法
  - [ ] 4.1: 预计数量仅在 DRAFT 状态可编辑
  - [ ] 4.2: 实际数量仅在 BOOKED 状态可编辑
  - **参考**: `ShipmentOrderService.saveGoods()` 方法

- [ ] Task 5: 修改 markShipped 方法
  - [ ] 5.1: 状态流转改为 BOOKED → SHIPPED
  - [ ] 5.2: 确认物料批次出运进度更新逻辑正确
  - **参考**: `ShipmentOrderService.markShipped()` 方法

- [ ] Task 6: 修改 ExportOrderService 创建条件
  - [ ] 6.1: 创建出口单条件改为 `status == SHIPPED`
  - **参考**: `ExportOrderService.save()` 方法

- [ ] Task 7: 更新 DTO 和 Converter
  - [ ] 7.1: 更新 `ShipmentOrderDto.java` 状态字段说明
  - [ ] 7.2: 确认 `ShipmentOrderConverter.java` 状态转换逻辑正确
  - **参考**: `ShipmentOrderDto.java`

## 前端任务

- [ ] Task 8: 修改 ShipmentOrderEdit.vue 按钮权限
  - [ ] 8.1: DRAFT 状态显示：编辑、删除、标记已订舱
  - [ ] 8.2: BOOKED 状态显示：录入实际数量、标记已发货
  - [ ] 8.3: SHIPPED 状态显示：创建出口单
  - **参考**: `ShipmentOrderEdit.vue` 现有按钮逻辑

- [ ] Task 9: 修改 ShipmentOrderEdit.vue 字段编辑权限
  - [ ] 9.1: 预计数量仅在 DRAFT 状态可编辑
  - [ ] 9.2: 实际数量仅在 BOOKED 状态可编辑
  - **参考**: `ShipmentOrderEdit.vue` 现有字段权限

- [ ] Task 10: 修改 ShipmentOrderMgr.vue 状态显示
  - [ ] 10.1: 更新状态列显示（DRAFT/BOOKED/SHIPPED）
  - **参考**: `ShipmentOrderMgr.vue` 现有状态列

- [ ] Task 11: 修改 ShipmentOrderGoods.vue 编辑权限
  - [ ] 11.1: 预计数量仅在 DRAFT 状态可编辑
  - [ ] 11.2: 实际数量仅在 BOOKED 状态可编辑
  - **参考**: `ShipmentOrderGoods.vue` 现有编辑逻辑

- [ ] Task 12: 更新前端字典
  - [ ] 12.1: 更新 `SysDictionary.ts` ShipmentOrderStatus 字典
  - **参考**: `SysDictionary.ts`

## 验证任务

- [ ] Task 13: 后端编译验证
  - **命令**: `./mvnw compile`

- [ ] Task 14: 前端类型验证
  - **命令**: `npm run typecheck`

- [ ] Task 15: 功能验证
  - [ ] 15.1: DRAFT → BOOKED → SHIPPED 状态流转正确
  - [ ] 15.2: 进舱编号必填校验正确
  - [ ] 15.3: 预计数量必填校验正确
  - [ ] 15.4: 实际数量编辑权限正确

# Task Dependencies

- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 1]
- [Task 5] depends on [Task 1]
- [Task 6] depends on [Task 1]
- [Task 8] depends on [Task 1]
- [Task 9] depends on [Task 1]
- [Task 10] depends on [Task 1]
- [Task 11] depends on [Task 1]
- [Task 12] depends on [Task 1]
- [Task 13] depends on [Task 7]
- [Task 14] depends on [Task 12]
- [Task 15] depends on [Task 13, Task 14]