# Checklist

## Phase 1: 后端核心实体修改

- [x] MaterialReceiptReceiveStatus.java 包含 PENDING 和 RECEIVED 枚举值
- [x] MaterialReceipt.java 包含 receiveStatus 字段，默认值为 PENDING
- [x] 数据库迁移脚本已创建并正确迁移存量数据

## Phase 2: 后端服务层修改

- [x] MaterialReceiptService.receive() 正确校验并生成库存
- [x] MaterialReceiptService.revokeReceive() 正确校验并删除库存
- [x] MaterialReceiptService.revoke() 校验 receiveStatus == PENDING
- [x] MaterialReceiptService.complete() 调用 receive() 保持兼容
- [x] MaterialReceiptActionChecker 包含 canReceive 和 canRevokeReceive 逻辑
- [x] MaterialReceiptController 包含 receive() 和 revokeReceive() 接口

## Phase 3: 下游依赖修改

- [x] PurchaseSettlementService 结算条件为 EFFECTIVE + RECEIVED
- [x] ProductionManager.syncMaterialRequestReceivedQty() 条件为 receiveStatus == RECEIVED
- [x] 所有依赖 COMPLETED 状态的代码已修改

## Phase 4: DTO 和 Converter 修改

- [x] MaterialReceiptDto 包含 receiveStatus 字段
- [x] MaterialReceiptConverter 正确转换 receiveStatus
- [x] MaterialReceiptVo 包含 receiveStatus 字段

## Phase 5: 前端修改

- [x] MaterialReceiptReceiveStatus.ts 包含 PENDING 和 RECEIVED 枚举值
- [x] MaterialReceiptDto.ts 包含 receiveStatus 字段
- [x] MaterialReceiptEdit.vue 包含入库和撤销入库按钮
- [x] MaterialReceiptMgr.vue 正确显示组合状态
- [x] materialReceiptApi.ts 包含 receive() 和 revokeReceive() 方法

## Phase 6: 测试验证

- [x] 后端编译成功（./mvnw compile）
- [x] 前端类型检查成功（npm run typecheck）

## 业务逻辑验证

- [x] 供应商运输场景：DRAFT → 入库 → EFFECTIVE + RECEIVED → 库存增加 → 可撤销入库
- [x] 我司运输场景：DRAFT → 提交 → 出运完成 → 入库 → EFFECTIVE + RECEIVED → 库存增加
- [x] 撤销入库限制：已结算禁止撤销入库
- [x] 撤销生效限制：已入库需先撤销入库；出运中禁止撤销
- [x] 结算限制：仅 EFFECTIVE + RECEIVED 可结算
- [x] 产线同步：入库/撤销入库时正确同步已收货数量