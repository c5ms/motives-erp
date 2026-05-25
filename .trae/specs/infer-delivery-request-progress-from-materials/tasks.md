# Tasks

- [x] Task 1: 修改 DeliveryRequest.java 初始值和添加推断方法
  - [x] SubTask 1.1: 将 shipmentProgress 初始值改为 NA（约207行）
  - [x] SubTask 1.2: 将 customsProgress 初始值改为 NA（约211行）
  - [x] SubTask 1.3: 添加 inferProgressFromMaterials 方法
  - [x] SubTask 1.4: 添加 inferProgressFromBulks 方法

- [x] Task 2: 删除 CustomsType.NA 枚举值
  - [x] SubTask 2.1: 在 CustomsType.java 中删除 NA 枚举值
  - [x] SubTask 2.2: 搜索并清理所有 CustomsType.NA 的引用

- [x] Task 3: DeliveryRequestService 调用推断方法
  - [x] SubTask 3.1: addMaterials() 结尾添加推断调用（约508行）
  - [x] SubTask 3.2: removeMaterial() 结尾添加推断调用（约588行）
  - [x] SubTask 3.3: removeMaterialShipment() 结尾添加推断调用（约558行）
  - [x] SubTask 3.4: addBulks() 结尾添加推断调用（约296行）
  - [x] SubTask 3.5: removeBulk() 结尾添加推断调用（约308行）

- [x] Task 4: 添加提交时动态校验
  - [x] SubTask 4.1: 在 DeliveryRequestService.submit() 中添加 validateRequiredFieldsBeforeSubmit 方法
  - [x] SubTask 4.2: 实现 shipmentProgress != NA 时的出运字段校验
  - [x] SubTask 4.3: 实现 customsProgress != NA 时的报关字段校验

- [x] Task 5: 前端改动
  - [x] SubTask 5.1: SysDictionary.ts 中 CustomsType 只保留 EXPORT/IMPORT（无需修改，自动生成）
  - [x] SubTask 5.2: DeliveryRequestMgr.vue 移除 customsType 下拉中的 NA 选项（无需修改，自动渲染）

- [x] Task 6: 数据库迁移脚本
  - [x] SubTask 6.1: 更新草稿状态委托的 shipment_progress 为 NA
  - [x] SubTask 6.2: 更新草稿状态委托的 customs_progress 为 NA
  - [x] SubTask 6.3: 清理 customs_type = 'NA' 的数据

- [x] Task 7: 验证
  - [x] SubTask 7.1: 运行后端测试 `./mvnw test`（通过）
  - [x] SubTask 7.2: 运行前端类型检查 `npm run typecheck`（通过）

# Task Dependencies
- Task 1、Task 2 可并行
- Task 3 依赖 Task 1 完成
- Task 4 依赖 Task 1 完成
- Task 5 可与 Task 1-4 并行
- Task 6 依赖 Task 1-5 完成
- Task 7 依赖 Task 1-6 完成