# Checklist

## 后端枚举验证

- [x] MaterialBatchStatus 枚举已创建，包含 PENDING 和 RECEIVED
- [x] MaterialReceiveStatus 枚举已删除（垃圾代码清理）

## 后端实体验证

- [x] MaterialBatch.receiveStatus 已重命名为 status
- [x] MaterialBatch.status 类型为 MaterialBatchStatus
- [x] MaterialReceipt.receiveStatus 字段已删除

## 后端 DTO/VO/Query 验证

- [x] MaterialBatchDto.receiveStatus 类型已改为 MaterialBatchStatus
- [x] MaterialReceiptDto.receiveStatus 字段已删除
- [x] MaterialReceiptVo.receiveStatus 字段已删除
- [x] MaterialBatchQuery 已添加 receiveStatus 查询条件

## 后端 Converter 验证

- [x] MaterialBatchConverter.toDto 已修改 receiveStatus 映射
- [x] MaterialReceiptConverter 已删除 receiveStatus 映射

## 后端 Repository 验证

- [x] MaterialBatchRepository.findByMrIdAndReceiveStatus 参数类型已改为 MaterialBatchStatus
- [x] MaterialBatchRepository.findItemsForShipment 已修改查询条件
- [x] MaterialReceiptRepository.findAvailableForSettlement 已修改查询条件

## 后端 Service/Manager 验证

- [x] MaterialReceiptService.receive() 已修改入库同步逻辑
- [x] MaterialReceiptService.revoke() 已修改撤销同步逻辑
- [x] MaterialReceiptActionChecker.canReceive() 已修改校验逻辑
- [x] MaterialReceiptActionChecker.canRevoke() 已修改校验逻辑
- [x] ProductionManager.syncMaterialRequestReceivedQtyByIds 已修改查询逻辑
- [x] PurchaseSettlementService.addReceipts 已修改校验逻辑
- [x] MaterialBatchService 已添加 receiveStatus 查询支持

## 前端枚举验证

- [x] MaterialBatchStatus.ts 已创建
- [x] MaterialReceiveStatus.ts 已删除（垃圾代码清理）

## 前端 DTO/Query 验证

- [x] MaterialBatchDto.ts.receiveStatus 类型已修改
- [x] MaterialReceiptDto.ts.receiveStatus 字段已删除
- [x] MaterialBatchQuery.ts.receiveStatus 类型已修改
- [x] MaterialReceiptQuery.ts.receiveStatus 字段已删除

## 前端字典验证

- [x] SysDictionary.ts 已删除 MaterialReceiveStatus 字典
- [x] SysDictionary.ts 已新增 MaterialBatchStatus 字典

## 前端页面验证

- [x] MaterialBatchMgr.vue 入库状态列已使用 MaterialBatchStatus 字典
- [x] MaterialReceiptMgr.vue 入库状态查询条件已删除
- [x] MaterialReceiptMgr.vue 入库状态列已删除
- [x] MaterialReceiptEdit.vue 入库状态显示已删除
- [x] PurchaseSettlementReceipts.vue 入库状态列已删除

## 数据库迁移验证

- [ ] Flyway 迁移脚本已创建（material_batch 表）- 暂不执行
- [ ] Flyway 迁移脚本已创建（material_receipt 表）- 暂不执行

## 测试验证

- [x] 后端编译 `./mvnw compile` 通过
- [x] 前端类型检查 `npm run typecheck` 通过

## 业务规则验证

- [x] 入库确认时 MaterialBatch.status 同步为 RECEIVED
- [x] 撤销入库时 MaterialBatch.status 回退为 PENDING
- [x] MaterialReceipt.status 承担入库状态语义（DRAFT=待入库，EFFECTIVE=已入库）