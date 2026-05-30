# Tasks

- [x] Task 1: 修改状态枚举定义
  - [x] SubTask 1.1: 修改 ShipmentBookingStatus.java，新增 PENDING、WAREHOUSE_ARRANGING、WAREHOUSED、COMPLETED，删除 SUBMITTED、BOOKING、BOOKED
  - [x] SubTask 1.2: 修改 ShipmentBookingStatus.ts，同步更新前端状态枚举

- [x] Task 2: 修改实体状态流转方法
  - [x] SubTask 2.1: 修改 ShipmentBooking.java，新增 arrangeWarehouse()、confirmWarehoused()、complete()、revoke() 方法
  - [x] SubTask 2.2: 删除原有的 submit()、accept()、confirm() 方法，替换为新的流转方法

- [x] Task 3: 修改 Service 层业务逻辑
  - [x] SubTask 3.1: 修改 ShipmentBookingService.java，新增 arrangeWarehouse()、confirmWarehoused()、complete()、revoke() 方法
  - [x] SubTask 3.2: 修改 createFromShipmentOrder() 方法，创建后状态为 PENDING
  - [x] SubTask 3.3: 修改 save() 方法，船务可在未完成状态编辑主信息

- [x] Task 4: 修改 Controller 接口
  - [x] SubTask 4.1: 修改 ShipmentBookingController.java，新增 arrangeWarehouse、confirmWarehoused、complete、revoke 接口

- [x] Task 5: 修改操作权限
  - [x] SubTask 5.1: 修改 ShipmentBookingAction.java，新增 arrangeWarehouse、confirmWarehoused、complete、revoke 操作
  - [x] SubTask 5.2: 修改 ShipmentBookingActionChecker.java，调整权限判断逻辑

- [x] Task 6: 修改前端页面
  - [x] SubTask 6.1: 修改订舱单详情页面，调整按钮显示逻辑
  - [x] SubTask 6.2: 修改出货单详情页面，"申请订舱"按钮创建 PENDING 状态订舱单

- [x] Task 7: 验证
  - [x] SubTask 7.1: 后端编译验证（./mvnw clean compile -f motives-erp-service/pom.xml）- BUILD SUCCESS
  - [x] SubTask 7.2: 前端类型验证（npm run typecheck）- 本次修改相关文件无错误

# Task Dependencies

- Task 2 depends on Task 1
- Task 3 depends on Task 2
- Task 4 depends on Task 3
- Task 5 depends on Task 1
- Task 6 depends on Task 1, Task 4
- Task 7 depends on Task 1-6