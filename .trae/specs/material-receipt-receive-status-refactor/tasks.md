# Tasks

## Phase 1: 后端核心实体修改

- [x] Task 1.1: 创建 MaterialReceiptReceiveStatus 枚举
  - 创建 `MaterialReceiptReceiveStatus.java`，定义 PENDING（待入库）和 RECEIVED（已入库）两个枚举值
  - 不复用 CompleteStatus，避免语义混淆

- [x] Task 1.2: 新增 MaterialReceipt.receiveStatus 字段
  - 在 `MaterialReceipt.java` 中添加 `receiveStatus` 字段
  - 默认值为 PENDING

- [x] Task 1.3: 创建数据库迁移脚本
  - 创建迁移脚本添加 `receive_status` 字段
  - 存量数据迁移：COMPLETED → EFFECTIVE + RECEIVED
  - 存量数据迁移：非 COMPLETED → PENDING

## Phase 2: 后端服务层修改

- [x] Task 2.1: 新增 MaterialReceiptService.receive() 方法
  - 校验状态为 DRAFT 或 EFFECTIVE
  - 校验 shipmentStatus（供应商出运无限制，我司出运需 COMPLETED）
  - 设置 `receiveStatus = RECEIVED`
  - 调用 `stockManager.confirmMaterialReceipt` 生成库存
  - 调用 `productionManager.syncMaterialRequestReceivedQty` 同步产线需求

- [x] Task 2.2: 新增 MaterialReceiptService.revokeReceive() 方法
  - 校验 `receiveStatus == RECEIVED`
  - 校验未结算（`purchaseSettlement == null`）
  - 设置 `receiveStatus = PENDING`
  - 调用 `stockManager.cancelMaterialReceipt` 删除库存
  - 调用 `productionManager.syncMaterialRequestReceivedQty` 同步产线需求

- [x] Task 2.3: 修改 MaterialReceiptService.revoke() 方法
  - 校验 `receiveStatus == PENDING`（已入库需先撤销入库）
  - 校验 `shipmentStatus != ONGOING`
  - 设置 `status = CANCELED`

- [x] Task 2.4: 修改 MaterialReceiptService.complete() 方法（兼容过渡）
  - 调用 `receive()` 方法实现
  - 保持接口兼容性

- [x] Task 2.5: 修改 MaterialReceiptActionChecker
  - 新增 `canReceive()` 校验逻辑
  - 新增 `canRevokeReceive()` 校验逻辑
  - 修改 `canRevoke()` 校验逻辑（增加 receiveStatus 校验）

- [x] Task 2.6: 修改 MaterialReceiptController
  - 新增 `receive()` 接口
  - 新增 `revokeReceive()` 接口
  - 保持 `complete()` 接口兼容（调用 receive）

## Phase 3: 下游依赖修改

- [x] Task 3.1: 修改 PurchaseSettlementService
  - 将结算条件从 `status == COMPLETED` 改为 `status == EFFECTIVE && receiveStatus == RECEIVED`

- [x] Task 3.2: 修改 ProductionManager.syncMaterialRequestReceivedQty()
  - 将同步条件从 `status == COMPLETED` 改为 `receiveStatus == RECEIVED`

- [x] Task 3.3: 搜索并修改其他依赖 COMPLETED 状态的代码
  - 搜索所有 `MaterialReceiptStatus.COMPLETED` 引用
  - 逐一修改判断逻辑

## Phase 4: DTO 和 Converter 修改

- [x] Task 4.1: 修改 MaterialReceiptDto
  - 新增 `receiveStatus` 字段

- [x] Task 4.2: 修改 MaterialReceiptConverter
  - 添加 `receiveStatus` 转换逻辑

- [x] Task 4.3: 修改 MaterialReceiptVo
  - 新增 `receiveStatus` 字段

## Phase 5: 前端修改

- [x] Task 5.1: 新增 MaterialReceiptReceiveStatus.ts 枚举
  - 定义 PENDING 和 RECEIVED 枚举值

- [x] Task 5.2: 修改 MaterialReceiptDto.ts
  - 新增 `receiveStatus` 字段

- [x] Task 5.3: 修改 MaterialReceiptEdit.vue
  - "完成"按钮改为"入库"按钮
  - 新增"撤销入库"按钮
  - 新增 `canReceive` 和 `canRevokeReceive` 计算属性
  - 新增 `handleReceive` 和 `handleRevokeReceive` 方法
  - 根据状态组合显示不同操作按钮

- [x] Task 5.4: 修改 MaterialReceiptMgr.vue
  - 状态列显示改为组合状态（status + receiveStatus）
  - 状态筛选逻辑调整

- [x] Task 5.5: 修改 materialReceiptApi.ts
  - 新增 `receive()` API 方法
  - 新增 `revokeReceive()` API 方法

## Phase 6: 测试验证

- [x] Task 6.1: 后端编译测试
  - 运行 `./mvnw compile` 确保无错误

- [x] Task 6.2: 前端类型检查
  - 运行 `npm run typecheck` 确保无错误

# Task Dependencies

- Task 2.x 依赖 Task 1.x（实体修改）
- Task 3.x 依赖 Task 2.x（服务层修改）
- Task 4.x 依赖 Task 1.x（实体修改）
- Task 5.x 依赖 Task 4.x（DTO 修改）
- Task 6.x 依赖所有其他任务