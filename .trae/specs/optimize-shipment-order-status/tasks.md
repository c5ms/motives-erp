# Tasks

- [x] Task 1: 修改状态枚举定义
  - [x] SubTask 1.1: 修改 ShipmentOrderStatus.java，新增 PENDING、DECLARED，删除 EFFECTIVE、COMPLETED
  - [x] SubTask 1.2: 修改 ShipmentOrderStatus.ts，同步更新前端状态枚举

- [x] Task 2: 修改实体状态流转方法
  - [x] SubTask 2.1: 修改 ShipmentOrder.java，新增 applyDeclare()、completeDeclare()、revoke() 方法
  - [x] SubTask 2.2: 删除原有的 effect()、complete() 方法，替换为新的流转方法

- [x] Task 3: 修改 Service 层业务逻辑
  - [x] SubTask 3.1: 修改 ShipmentOrderService.java，新增 applyDeclare()、completeDeclare()、revoke() 方法
  - [x] SubTask 3.2: 修改 createExportOrder() 方法，创建后状态为 PENDING

- [x] Task 4: 修改 Controller 接口
  - [x] SubTask 4.1: 修改 ShipmentOrderController.java，新增 applyDeclare、completeDeclare、revoke 接口

- [x] Task 5: 修改操作权限
  - [x] SubTask 5.1: 修改 ShipmentOrderAction.java，新增 applyDeclare、completeDeclare、revoke 操作
  - [x] SubTask 5.2: 修改 ShipmentOrderActionChecker.java，调整权限判断逻辑

- [x] Task 6: 修改前端页面
  - [x] SubTask 6.1: 修改出口单详情页面，调整按钮显示逻辑
  - [x] SubTask 6.2: 修改出口单列表页面，调整状态显示

- [x] Task 7: 验证
  - [x] SubTask 7.1: 后端编译验证（./mvnw clean compile -f motives-erp-service/pom.xml）
  - [x] SubTask 7.2: 前端类型验证（npm run typecheck）

# Task Dependencies

- Task 2 depends on Task 1
- Task 3 depends on Task 2
- Task 4 depends on Task 3
- Task 5 depends on Task 1
- Task 6 depends on Task 1, Task 4
- Task 7 depends on Task 1-6