# Tasks

## 后端任务

- [x] Task 1: 创建 CreateBookingFromShipmentOrderCommand 命令对象
  - [x] SubTask 1.1: 在 application/model/command 目录下创建 CreateBookingFromShipmentOrderCommand.java
  - [x] SubTask 1.2: 定义 remark 字段（备注，必填）

- [x] Task 2: ShipmentOrderService 新增 createBooking 方法
  - [x] SubTask 2.1: 在 ShipmentOrderService.java 中新增 createBooking 方法
  - [x] SubTask 2.2: 校验出货单状态为 EFFECTIVE
  - [x] SubTask 2.3: 校验出货单未关联订舱单（bookingId 为空）
  - [x] SubTask 2.4: 根据出货单信息创建订舱委托 DTO
  - [x] SubTask 2.5: 调用 ShipmentBookingService.save 创建订舱单
  - [x] SubTask 2.6: 调用 ShipmentBookingService.linkShipmentOrders 关联出货单
  - [x] SubTask 2.7: 根据收货方类型自动填充收货人信息（Customer 或 Factory）

- [x] Task 3: ShipmentOrderController 新增 createBooking REST 接口
  - [x] SubTask 3.1: 在 ShipmentOrderController.java 中新增 createBooking 接口
  - [x] SubTask 3.2: 接口路径：POST /api/shipment-orders/{id}/booking
  - [x] SubTask 3.3: 接收 CreateBookingFromShipmentOrderCommand 参数
  - [x] SubTask 3.4: 返回新创建的订舱单 DTO

- [x] Task 4: ShipmentOrderAction 新增 createBooking 权限判断
  - [x] SubTask 4.1: 在 ShipmentOrderAction.java 中新增 createBooking 字段
  - [x] SubTask 4.2: 在 ShipmentOrderActionChecker.java 中新增 createBooking 权限判断逻辑
  - [x] SubTask 4.3: 权限条件：状态为 EFFECTIVE 且未关联订舱单

- [x] Task 5: ShipmentOrderConverter 更新权限转换
  - [x] SubTask 5.1: 在 ShipmentOrderConverter.java 中添加 createBooking 权限转换

## 前端任务

- [x] Task 6: 更新前端 DTO 定义
  - [x] SubTask 6.1: 在 ShipmentOrderDto.ts 中添加 createBooking 权限字段（如果需要）
  - [x] SubTask 6.2: 在 ShipmentOrderAction.ts 中添加 createBooking 字段

- [x] Task 7: shipmentOrderApi.ts 新增 createBooking API 方法
  - [x] SubTask 7.1: 新增 createBooking 方法
  - [x] SubTask 7.2: 接口路径：POST /api/shipment-orders/{id}/booking
  - [x] SubTask 7.3: 参数：备注字符串
  - [x] SubTask 7.4: 返回：ShipmentBookingDto

- [x] Task 8: 创建 CreateBookingDialog.vue 对话框组件
  - [x] SubTask 8.1: 创建对话框组件，使用 el-dialog
  - [x] SubTask 8.2: 添加备注输入框（必填）
  - [x] SubTask 8.3: 添加确认和取消按钮
  - [x] SubTask 8.4: Props: shipmentOrderId, visible
  - [x] SubTask 8.5: Events: success, close

- [x] Task 9: ShipmentOrderEdit.vue 新增"提交订舱委托"按钮
  - [x] SubTask 9.1: 在按钮组中添加"提交订舱委托"按钮
  - [x] SubTask 9.2: 添加 canCreateBooking 权限判断
  - [x] SubTask 9.3: 点击按钮时显示 CreateBookingDialog 对话框
  - [x] SubTask 9.4: 创建成功后刷新页面数据

## 验证任务

- [x] Task 10: 后端单元测试
  - [x] SubTask 10.1: 测试 createBooking 方法正常流程
  - [x] SubTask 10.2: 测试状态校验（非 EFFECTIVE 状态抛出异常）
  - [x] SubTask 10.3: 测试已关联订舱单校验（抛出异常）
  - [x] SubTask 10.4: 测试收货方为 Customer 时自动填充收货人信息
  - [x] SubTask 10.5: 测试收货方为 Factory 时自动填充收货人信息

- [x] Task 11: 前端类型检查
  - [x] SubTask 11.1: 执行 `npm run typecheck` 确保类型正确

- [x] Task 12: 后端测试
  - [x] SubTask 12.1: 执行 `./mvnw test` 确保测试通过

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3 依赖 Task 2
- Task 4 依赖 Task 2
- Task 5 依赖 Task 4
- Task 7 依赖 Task 6
- Task 8 依赖 Task 7
- Task 9 依赖 Task 6, Task 8
- Task 10 依赖 Task 1, Task 2, Task 3, Task 4, Task 5
- Task 11 依赖 Task 6, Task 7, Task 8, Task 9
- Task 12 依赖 Task 1, Task 2, Task 3, Task 4, Task 5