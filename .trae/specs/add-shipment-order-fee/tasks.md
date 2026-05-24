# Tasks

- [x] Task 1: 创建 ShipmentFee 实体
  - [x] SubTask 1.1: 创建 domain/shipment/order/ShipmentFee.java
  - [x] SubTask 1.2: 字段：shipmentOrder、company、forwarder、feeType、currency、expectedAmount、actualAmount、remark

- [x] Task 2: 创建 ShipmentFeeRepository
  - [x] SubTask 2.1: 创建 ShipmentFeeRepository.java
  - [x] SubTask 2.2: 增加 findByShipmentOrderId 方法

- [x] Task 3: 创建 ShipmentFeeDto
  - [x] SubTask 3.1: 创建 ShipmentFeeDto.java
  - [x] SubTask 3.2: 字段：id、version、shipmentOrderId、companyId、companyVo、forwarderId、forwarderVo、feeType、currency、expectedAmount、actualAmount、remark

- [x] Task 4: 创建 ShipmentFeeConverter
  - [x] SubTask 4.1: 创建 ShipmentFeeConverter.java
  - [x] SubTask 4.2: 实现 toDto、toDtoList 方法

- [x] Task 5: 修改后端 Service
  - [x] SubTask 5.1: ShipmentOrderService 增加 findFees 方法查询费用列表
  - [x] SubTask 5.2: ShipmentOrderService 增加 saveFees 方法保存费用列表
  - [x] SubTask 5.3: 费用编辑权限校验（PENDING_BOOKING/BOOKED 可编辑）

- [x] Task 6: 修改后端 Controller
  - [x] SubTask 6.1: ShipmentOrderController 增加 findFees 接口
  - [x] SubTask 6.2: ShipmentOrderController 增加 saveFees 接口

- [x] Task 7: 创建前端 DTO
  - [x] SubTask 7.1: 创建 ShipmentFeeDto.ts

- [x] Task 8: 修改前端 API
  - [x] SubTask 8.1: shipmentOrderApi.ts 增加 findFees 方法
  - [x] SubTask 8.2: shipmentOrderApi.ts 增加 saveFees 方法

- [x] Task 9: 创建前端费用组件
  - [x] SubTask 9.1: 创建 ShipmentOrderFees.vue 组件，参考 LogisticsAcceptanceFees.vue
  - [x] SubTask 9.2: 表格行编辑模式：往来账户、货代公司、费用类型、币种、预计金额、备注
  - [x] SubTask 9.3: 支持新增、编辑、删除、保存操作

- [x] Task 10: 集成费用组件到编辑页面
  - [x] SubTask 10.1: ShipmentOrderEdit.vue 引入 ShipmentOrderFees 组件
  - [x] SubTask 10.2: 根据 canEdit 控制编辑权限

- [x] Task 11: 验证
  - [x] SubTask 11.1: 后端编译测试通过
  - [x] SubTask 11.2: 前端类型检查通过

# Task Dependencies

- Task 2 依赖 Task 1
- Task 3, Task 4 可并行
- Task 5 依赖 Task 1, Task 2, Task 3, Task 4
- Task 6 依赖 Task 5
- Task 7, Task 8 可并行
- Task 9 依赖 Task 7, Task 8
- Task 10 依赖 Task 9
- Task 11 依赖 Task 1-10
