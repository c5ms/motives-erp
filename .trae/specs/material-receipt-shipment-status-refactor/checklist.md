# Checklist

## Phase 1: 后端核心实体修改

- [x] MaterialReceiptStatus.java 包含 COMPLETED 枚举值
- [x] MaterialBatch.java 包含 shipmentStatus 字段（CompleteStatus 类型）
- [x] 数据库迁移脚本已创建并正确更新现有数据

## Phase 2: 后端服务层修改

- [x] MaterialReceiptService.submit() 不生成库存，正确设置 shipmentStatus
- [x] MaterialReceiptService.complete() 正确校验并生成库存
- [x] MaterialReceiptService.revoke() 正确校验 shipmentStatus
- [x] MaterialReceiptActionChecker 包含 canComplete 和正确的 canRevoke 逻辑
- [x] MaterialReceiptController 包含 complete() 接口

## Phase 3: 出运委托相关修改

- [x] DeliveryRequestService.addMaterials() 校验 shipmentStatus == PENDING 并设置 ONGOING
- [x] DeliveryRequestService.removeMaterialShipment() 回退 shipmentStatus 到 PENDING
- [x] DeliveryRequestService.removeMaterial() 回退 shipmentStatus 到 PENDING
- [x] MaterialBatchRepository.findItemsForShipment() 包含 shipmentStatus 条件

## Phase 4: 订舱完成逻辑

- [x] 订舱完成时正确设置 shipmentStatus = COMPLETED

## Phase 5: 结算条件修改

- [x] PurchaseSettlementService 结算条件为 COMPLETED
- [x] MaterialReceiptRepository.findAvailableForSettlement() 查询 COMPLETED 状态

## Phase 6: DTO 和 Converter 修改

- [x] MaterialBatchDto 包含 shipmentStatus 字段
- [x] MaterialBatchConverter 正确转换 shipmentStatus

## Phase 7: 前端修改

- [x] MaterialReceiptStatus.ts 包含 COMPLETED 枚举值
- [x] MaterialBatchDto.ts 包含 shipmentStatus 字段
- [x] MaterialReceiptEdit.vue 包含完成按钮和相关逻辑
- [x] MaterialReceiptItems.vue 显示 shipmentStatus 列
- [x] materialReceiptApi.ts 包含 complete() 方法

## Phase 8: 测试验证

- [x] 后端编译成功（mvnw compile）
- [x] 前端类型检查成功（npm run typecheck）

## 业务逻辑验证

- [x] 供应商出运场景：DRAFT → COMPLETED → 库存增加 → 可撤销
- [x] 我司出运场景：DRAFT → EFFECTIVE → 加入出运 → 订舱完成 → COMPLETED → 库存增加
- [x] 撤销限制：shipmentStatus == ONGOING 时禁止撤销
- [x] 结算限制：仅 COMPLETED 状态可结算