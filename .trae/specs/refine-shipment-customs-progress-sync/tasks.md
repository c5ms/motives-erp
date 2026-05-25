# Tasks

- [x] Task 1: 删除添加物料时设置 shipmentProgress = ONGOING 的代码
  - [x] SubTask 1.1: 在 DeliveryRequestService.java 第481行删除 `item.setShipmentProgress(ShipmentProgress.ONGOING);`

- [x] Task 2: 分配订舱时同步更新批次 shipmentProgress = ONGOING
  - [x] SubTask 2.1: 在 DeliveryBookingService.addDeliveryRequests 方法中，物料类型时同步更新批次 shipmentProgress = ONGOING

- [x] Task 3: 撤销订舱时回退批次 shipmentProgress = PENDING
  - [x] SubTask 3.1: 在 DeliveryBookingService.revoke 方法中，将批次回退到 PENDING（当前是ONGOING）

- [x] Task 4: 撤销报关生效时回退批次 customsProgress = PENDING
  - [x] SubTask 4.1: 在 CustomsDeclarationService.revoke 方法中，将批次回退到 PENDING（当前是ONGOING）

- [x] Task 5: 验证
  - [x] SubTask 5.1: 运行后端测试 `./mvnw test`（通过）

# Task Dependencies
- Task 2、Task 3、Task 4 可与 Task 1 并行
- Task 5 依赖 Task 1-4 完成