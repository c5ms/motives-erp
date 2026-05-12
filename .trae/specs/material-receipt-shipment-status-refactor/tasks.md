# Tasks

## Phase 1: 后端核心实体修改

- [x] Task 1.1: 恢复 MaterialReceiptStatus.COMPLETED 状态
  - 在 `MaterialReceiptStatus.java` 中添加 COMPLETED 枚举值

- [x] Task 1.2: 恢复 MaterialBatch.shipmentStatus 字段
  - 在 `MaterialBatch.java` 中添加 shipmentStatus 字段（CompleteStatus 类型）
  - 添加 CompleteStatus import

- [x] Task 1.3: 创建数据库迁移脚本
  - 创建 `V20260511.3__material_batch_restore_shipment_status.sql`
  - 添加 shipment_status 字段并更新现有数据

## Phase 2: 后端服务层修改

- [x] Task 2.1: 修改 MaterialReceiptService.submit() 方法
  - 移除库存生成逻辑（stockManager.confirmMaterialReceipt）
  - 根据 isOwnTransport 设置 shipmentStatus（NA 或 PENDING）
  - 添加 receiveQty 校验

- [x] Task 2.2: 新增 MaterialReceiptService.complete() 方法
  - 校验状态为 DRAFT 或 EFFECTIVE
  - 校验 shipmentStatus（供应商出运无限制，我司出运需 COMPLETED）
  - 调用 stockManager.confirmMaterialReceipt 生成库存
  - 设置状态为 COMPLETED

- [x] Task 2.3: 修改 MaterialReceiptService.revoke() 方法
  - 校验 shipmentStatus != ONGOING
  - COMPLETED 状态撤销时删除库存
  - 清除 shipmentStatus（可选）

- [x] Task 2.4: 修改 MaterialReceiptActionChecker
  - 添加 canComplete 校验逻辑
  - 修改 canRevoke 校验逻辑

- [x] Task 2.5: 修改 MaterialReceiptController
  - 添加 complete() 接口

## Phase 3: 出运委托相关修改

- [x] Task 3.1: 修改 DeliveryRequestService.addMaterials()
  - 校验 shipmentStatus == PENDING
  - 设置 shipmentStatus = ONGOING

- [x] Task 3.2: 修改 DeliveryRequestService.removeMaterialShipment()
  - 清除 materialShipment 关联
  - 回退 shipmentStatus 到 PENDING

- [x] Task 3.3: 修改 DeliveryRequestService.removeMaterial()
  - 清除 materialShipment 关联
  - 回退 shipmentStatus 到 PENDING

- [x] Task 3.4: 修改 MaterialBatchRepository.findItemsForShipment()
  - 添加 shipmentStatus == PENDING 条件

## Phase 4: 订舱完成逻辑

- [x] Task 4.1: 确认订舱完成触发点
  - 搜索 BulkShipment 相关代码，确认订舱完成的触发时机

- [x] Task 4.2: 实现订舱完成设置 shipmentStatus
  - 在订舱完成时设置关联批次的 shipmentStatus = COMPLETED

## Phase 5: 结算条件修改

- [x] Task 5.1: 修改 PurchaseSettlementService
  - 将结算条件从 EFFECTIVE 改为 COMPLETED

- [x] Task 5.2: 修改 MaterialReceiptRepository.findAvailableForSettlement()
  - 查询条件改为 COMPLETED 状态

## Phase 6: DTO 和 Converter 修改

- [x] Task 6.1: 修改 MaterialBatchDto
  - 添加 shipmentStatus 字段

- [x] Task 6.2: 修改 MaterialBatchConverter
  - 添加 shipmentStatus 转换逻辑

- [x] Task 6.3: 修改 MaterialReceiptDto
  - 确保包含必要的状态字段

## Phase 7: 前端修改

- [x] Task 7.1: 修改 MaterialReceiptStatus.ts
  - 添加 COMPLETED 枚举值

- [x] Task 7.2: 修改 MaterialBatchDto.ts
  - 添加 shipmentStatus 字段

- [x] Task 7.3: 修改 MaterialReceiptEdit.vue
  - 添加"完成"按钮
  - 添加 canComplete 计算属性
  - 添加 handleComplete 方法
  - 根据状态显示不同操作按钮

- [x] Task 7.4: 修改 MaterialReceiptItems.vue
  - 添加 shipmentStatus 列显示

- [x] Task 7.5: 修改 materialReceiptApi.ts
  - 添加 complete() API 方法

## Phase 8: 测试验证

- [x] Task 8.1: 后端编译测试
  - 运行 Maven 编译确保无错误

- [x] Task 8.2: 前端类型检查
  - 运行 npm typecheck 确保无错误

# Task Dependencies

- Task 2.x 依赖 Task 1.x（实体修改）
- Task 3.x 依赖 Task 1.x（实体修改）
- Task 4.x 依赖 Task 3.x（出运委托修改）
- Task 5.x 依赖 Task 2.x（服务层修改）
- Task 6.x 依赖 Task 1.x（实体修改）
- Task 7.x 依赖 Task 6.x（DTO 修改）
- Task 8.x 依赖所有其他任务