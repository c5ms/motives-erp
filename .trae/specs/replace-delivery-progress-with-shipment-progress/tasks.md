# Tasks

- [x] Task 1: 后端 DeliveryRequest 实体字段变更
  - [x] SubTask 1.1: 修改 DeliveryRequest.java 的 import，改为 ShipmentProgress
  - [x] SubTask 1.2: 修改字段定义，deliveryProgress 改为 shipmentProgress
  - [x] SubTask 1.3: 修改所有业务校验和状态设置代码

- [x] Task 2: 后端 DeliveryRequestDto 字段变更
  - [x] SubTask 2.1: 修改 DeliveryRequestDto.java 的 import
  - [x] SubTask 2.2: 修改字段定义，deliveryProgress 改为 shipmentProgress

- [x] Task 3: 后端其他引用更新
  - [x] SubTask 3.1: 更新 DeliveryBookingService.java 中的注释

- [x] Task 4: 删除 DeliveryProgress 枚举
  - [x] SubTask 4.1: 删除 DeliveryProgress.java 文件

- [x] Task 5: 前端 DTO 和字典更新
  - [x] SubTask 5.1: 修改 DeliveryRequestDto.ts，deliveryProgress 改为 shipmentProgress
  - [x] SubTask 5.2: 删除 SysDictionary.ts 中的 DeliveryProgress 映射
  - [x] SubTask 5.3: 修改 DeliveryRequestMgr.vue，改用 SysDictionary.ShipmentProgress

- [x] Task 6: 数据库迁移脚本
  - [x] SubTask 6.1: 创建 Flyway 迁移脚本，执行字段重命名

- [x] Task 7: 验证
  - [x] SubTask 7.1: 执行 `./mvnw test` 确保编译和测试通过
  - [x] SubTask 7.2: 执行 `npm run typecheck` 确保前端类型正确

# Task Dependencies
- [Task 4] depends on [Task 1, Task 2, Task 3]
- [Task 7] depends on [Task 1, Task 2, Task 3, Task 4, Task 5, Task 6]