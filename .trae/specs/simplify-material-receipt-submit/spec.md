# 收料单提交直接入库简化 Spec

## Why
当前收料单流程需要两步操作（提交 + 入库确认），增加了用户操作复杂度。实际业务场景中，入库数量通常等于预计数量，可以简化为提交时直接入库。

## What Changes
- **修改 submit() 方法**：提交时自动入库（设置 receiveQty = expectedQty，生成库存）
- **删除 receive() 方法**：不再需要单独的入库确认
- **删除前端入库按钮**：MaterialReceiptEdit.vue 删除"入库"按钮
- **删除入库权限检查**：MaterialReceiptActionChecker 删除 receive 权限

## Impact
- Affected specs: refactor-material-batch-status
- Affected code:
  - 后端：MaterialReceiptService.java, MaterialReceiptActionChecker.java, MaterialReceiptAction.java
  - 前端：MaterialReceiptEdit.vue, MaterialReceiptDto.ts

## ADDED Requirements

### Requirement: 提交时自动入库
MaterialReceiptService.submit() 方法 SHALL 在提交时自动完成入库操作。

#### Scenario: 提交时自动设置入库数量
- **WHEN** 用户提交收料单
- **THEN** 所有批次的 receiveQty = expectedQty
- **AND** 所有批次的状态 = RECEIVED
- **AND** 生成库存记录

## REMOVED Requirements

### Requirement: MaterialReceiptService.receive() 方法
**Reason**：入库操作合并到 submit() 中
**Migration**：删除方法，前端不再调用

### Requirement: MaterialReceiptAction.receive 权限
**Reason**：不再需要单独的入库权限
**Migration**：删除权限字段

### Requirement: 前端入库按钮
**Reason**：不再需要单独的入库操作
**Migration**：删除按钮和相关逻辑