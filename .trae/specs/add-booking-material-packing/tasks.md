# Tasks

## 后端任务

- [x] Task 1: MaterialPacking 实体增加订舱单关联字段
  - [x] SubTask 1.1: 在 MaterialPacking.java 中添加 shipmentBooking 字段（ManyToOne 关联）
  - [x] SubTask 1.2: 添加 shipmentBookingId 冗余字段（便于查询）
  - [x] SubTask 1.3: 更新 MaterialPackingDto.java 添加 shipmentBookingId 字段
  - [x] SubTask 1.4: 更新 ShipmentOrderConverter.toPackingDto 添加字段映射
  - [x] SubTask 1.5: 编写数据库迁移脚本

- [x] Task 2: MaterialPackingRepository 增加查询方法
  - [x] SubTask 2.1: 添加 findByShipmentBookingId 方法
  - [x] SubTask 2.2: 添加 findByShipmentOrderIdIn 方法（批量查询）

- [x] Task 3: ShipmentBookingService 增加关联同步逻辑
  - [x] SubTask 3.1: 在 linkShipmentOrders 方法中，同步更新 MaterialPacking 的 shipmentBookingId
  - [x] SubTask 3.2: 在 unlinkShipmentOrder 方法中，清除 MaterialPacking 的 shipmentBookingId

- [x] Task 4: ShipmentBookingService 增加物料装箱明细管理方法
  - [x] SubTask 4.1: 新增 listMaterialPackings(bookingId) 方法
  - [x] SubTask 4.2: 新增 updateMaterialPacking(dto) 方法（更新到仓和进舱信息）
  - [x] SubTask 4.3: 新增 batchUpdateMaterialPackings(dtos) 方法

- [x] Task 5: ShipmentBookingController 增加接口
  - [x] SubTask 5.1: 新增 GET `shipmentBooking.listMaterialPackings` 接口
  - [x] SubTask 5.2: 新增 POST `shipmentBooking.updateMaterialPacking` 接口
  - [x] SubTask 5.3: 新增 POST `shipmentBooking.batchUpdateMaterialPackings` 接口

## 前端任务

- [x] Task 6: 更新前端 DTO 定义
  - [x] SubTask 6.1: 更新 MaterialPackingDto.ts 添加 shipmentBookingId 字段

- [x] Task 7: 更新前端 API
  - [x] SubTask 7.1: 在 shipmentBookingApi.ts 添加 listMaterialPackings 方法
  - [x] SubTask 7.2: 添加 updateMaterialPacking 方法
  - [x] SubTask 7.3: 添加 batchUpdateMaterialPackings 方法

- [x] Task 8: 创建 ShipmentBookingMaterialPacking.vue 组件
  - [x] SubTask 8.1: 创建组件基础结构
  - [x] SubTask 8.2: 实现可编辑表格（参考 ShipmentOrderGoods.vue 的行编辑模式）
  - [x] SubTask 8.3: 实现到仓状态切换
  - [x] SubTask 8.4: 实现实际件数/重量/体积编辑
  - [x] SubTask 8.5: 实现批量保存功能

- [x] Task 9: 更新 ShipmentBookingEdit.vue 页面
  - [x] SubTask 9.1: 在关联出运单面板下方添加物料装箱明细面板
  - [x] SubTask 9.2: 引入 ShipmentBookingMaterialPacking.vue 组件
  - [x] SubTask 9.3: 添加权限控制（仅 DRAFT/SUBMITTED 状态可编辑）

## 验证任务

- [x] Task 10: 后端测试
  - [x] SubTask 10.1: 执行 `./mvnw compile` 确保编译通过

- [x] Task 11: 前端类型检查
  - [x] SubTask 11.1: 执行 `npm run typecheck` 确保类型正确（本次修改无新增错误）

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3 依赖 Task 1, Task 2
- Task 4 依赖 Task 2
- Task 5 依赖 Task 4
- Task 6 依赖 Task 1
- Task 7 依赖 Task 5, Task 6
- Task 8 依赖 Task 7
- Task 9 依赖 Task 8
- Task 10 依赖 Task 1, Task 2, Task 3, Task 4, Task 5
- Task 11 依赖 Task 6, Task 7, Task 8, Task 9
