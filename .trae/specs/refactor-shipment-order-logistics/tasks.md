# 任务列表

## 后端任务

- [x] Task 1: 修改 ShipmentOrder 实体
  - [x] SubTask 1.1: 新增 shipmentProgress 字段（默认 PENDING）
  - [x] SubTask 1.2: 新增 containerType 字段（箱型）
  - [x] SubTask 1.3: 新增 containerQuantity 字段（箱量）
  - [x] SubTask 1.4: 新增 transportType 字段（运输方式）
  - [x] SubTask 1.5: 新增 packingDescription 字段（包装描述）
  - [x] SubTask 1.6: 更新 ShipmentOrderDto、ShipmentOrderVo

- [x] Task 2: 扩展 ShipmentOrderService
  - [x] SubTask 2.1: 新增 markBooked() 方法（标记已订舱）
  - [x] SubTask 2.2: 新增 markShipped() 方法（标记已发货）
  - [x] SubTask 2.3: markShipped() 中同步更新 MaterialBatch.shipmentProgress
  - [x] SubTask 2.4: 新增 Controller 接口（markBooked、markShipped）

- [x] Task 3: 修改 ExportOrder 实体
  - [x] SubTask 3.1: 删除 logisticsAcceptanceId 字段
  - [x] SubTask 3.2: 删除 shipmentProgress 字段
  - [x] SubTask 3.3: 删除 assignTo() 方法
  - [x] SubTask 3.4: 删除 unassignDelivery() 方法
  - [x] SubTask 3.5: 删除 completeDelivery() 方法
  - [x] SubTask 3.6: 更新 ExportOrderDto、ExportOrderVo

- [x] Task 4: 修改 ExportOrderService
  - [x] SubTask 4.1: 删除 addExportOrders() 方法（LogisticsAcceptance 相关）
  - [x] SubTask 4.2: 删除 removeExportOrders() 方法（LogisticsAcceptance 相关）
  - [x] SubTask 4.3: 修改 save() 方法，新增 ShipmentOrder 订舱状态校验
  - [x] SubTask 4.4: 更新查询逻辑，移除 logisticsAcceptanceId 相关查询

- [x] Task 5: 标记 LogisticsAcceptance 为过时
  - [x] SubTask 5.1: LogisticsAcceptance 类添加 @Deprecated 注解
  - [x] SubTask 5.2: LogisticsAcceptanceService 类添加 @Deprecated 注解
  - [x] SubTask 5.3: LogisticsAcceptanceController 类添加 @Deprecated 注解
  - [x] SubTask 5.4: 添加注释说明"已废弃，请使用 ShipmentOrder 进行物流订舱"

- [x] Task 6: 调整 MaterialBatch 状态流转
  - [x] SubTask 6.1: ExportOrderService.addMaterials() 中设置 MaterialBatch.shipmentProgress = PENDING
  - [x] SubTask 6.2: ShipmentOrderService.markShipped() 中更新 MaterialBatch.shipmentProgress = COMPLETED

- [x] Task 7: 数据库迁移脚本
  - [x] SubTask 7.1: 创建 V2026.05.23__refactor_shipment_order_logistics.sql
  - [x] SubTask 7.2: shipment_order 表新增字段（shipment_progress、container_type 等）
  - [x] SubTask 7.3: export_order 表删除字段（logistics_acceptance_id、shipment_progress）
  - [x] SubTask 7.4: 数据迁移：将 ExportOrder.shipmentProgress 迁移到 ShipmentOrder

## 前端任务

- [x] Task 8: 修改 ShipmentOrderDto.ts
  - [x] SubTask 8.1: 新增 shipmentProgress 字段
  - [x] SubTask 8.2: 新增 containerType、containerQuantity、transportType、packingDescription 字段

- [x] Task 9: 修改 ShipmentOrderEdit.vue
  - [x] SubTask 9.1: 新增"物流状态"显示（基于 shipmentProgress）
  - [x] SubTask 9.2: 新增"标记已订舱"按钮（条件：status=EFFECTIVE 且 shipmentProgress=PENDING）
  - [x] SubTask 9.3: 新增"标记已发货"按钮（条件：shipmentProgress=ONGOING）
  - [x] SubTask 9.4: 进舱编号输入框保持可编辑（无需单独按钮）
  - [x] SubTask 9.5: 新增箱型、箱量、运输方式、包装描述输入框

- [x] Task 10: 修改 ShipmentOrderMgr.vue
  - [x] SubTask 10.1: 列表页新增"物流状态"列
  - [x] SubTask 10.2: 调整筛选条件

- [x] Task 11: 修改 ExportOrderDto.ts
  - [x] SubTask 11.1: 删除 logisticsAcceptanceId 字段
  - [x] SubTask 11.2: 删除 shipmentProgress 字段

- [x] Task 12: 修改 ExportOrderEdit.vue
  - [x] SubTask 12.1: 删除"物流状态"显示
  - [x] SubTask 12.2: 删除物流相关按钮和操作
  - [x] SubTask 12.3: 创建时校验 ShipmentOrder 订舱状态

- [x] Task 13: 修改 ExportOrderMgr.vue
  - [x] SubTask 13.1: 删除"物流状态"列
  - [x] SubTask 13.2: 调整筛选条件

- [x] Task 14: 修改 MaterialBatchDto.ts
  - [x] SubTask 14.1: 确认 shipmentProgress 字段语义正确

- [x] Task 15: 修改 MaterialBatchMgr.vue
  - [x] SubTask 15.1: 确认"出运状态"列显示正确

## 测试任务

- [x] Task 16: 后端单元测试
  - [x] SubTask 16.1: ShipmentOrderService.markBooked() 测试
  - [x] SubTask 16.2: ShipmentOrderService.markShipped() 测试
  - [x] SubTask 16.3: ExportOrderService.save() 订舱状态校验测试

- [x] Task 17: 集成测试
  - [x] SubTask 17.1: 完整业务流程测试（创建出货单 → 标记订舱 → 创建出口单 → 标记发货 → 报关）
  - [x] SubTask 17.2: MaterialBatch 状态流转测试

## 文档任务

- [x] Task 18: 更新 API 文档
  - [x] SubTask 18.1: 新增 ShipmentOrder 标记订舱/发货接口文档
  - [x] SubTask 18.2: 更新 ExportOrder 创建接口文档（新增订舱状态校验说明）

# 任务依赖关系

- Task 2 依赖 Task 1（ShipmentOrderService 需要 ShipmentOrder 实体字段）
- Task 4 依赖 Task 3（ExportOrderService 需要 ExportOrder 实体修改）
- Task 7 依赖 Task 1-6（数据库迁移需要在代码修改后执行）
- Task 9-10 依赖 Task 8（前端页面需要 DTO 定义）
- Task 12-13 依赖 Task 11（前端页面需要 DTO 定义）
- Task 16-17 依赖 Task 1-15（测试需要所有功能完成）

# 并行任务

以下任务可以并行执行：
- Task 1 和 Task 3（实体修改互不影响）
- Task 8-10 和 Task 11-13（前端任务互不影响）
- Task 16 和 Task 17（测试任务互不影响）
