# Tasks

## Phase 1: 后端修改

- [x] Task 1: 修改 MaterialReceiptService.submit()
  - [x] SubTask 1.1: 提交时设置 receiveQty = expectedQty
  - [x] SubTask 1.2: 提交时设置批次状态为 RECEIVED
  - [x] SubTask 1.3: 提交时调用 stockManager.confirmMaterialReceipt 生成库存
  - [x] SubTask 1.4: 提交时调用 productionManager.syncMaterialRequestReceivedQty
  - [x] SubTask 1.5: 编译验证

- [x] Task 2: 删除 MaterialReceiptService.receive() 方法
  - [x] SubTask 2.1: 删除 receive() 方法
  - [x] SubTask 2.2: 编译验证

- [x] Task 3: 修改 MaterialReceiptActionChecker
  - [x] SubTask 3.1: 删除 canReceive() 方法
  - [x] SubTask 3.2: 删除 doAuthorize() 中的 receive 权限设置
  - [x] SubTask 3.3: 编译验证

- [x] Task 4: 修改 MaterialReceiptAction
  - [x] SubTask 4.1: 删除 receive 字段
  - [x] SubTask 4.2: 编译验证

## Phase 2: 前端修改

- [x] Task 5: 修改 MaterialReceiptEdit.vue
  - [x] SubTask 5.1: 删除"入库"按钮
  - [x] SubTask 5.2: 删除 handleReceive 方法
  - [x] SubTask 5.3: 删除 canReceive 计算属性
  - [x] SubTask 5.4: 运行 typecheck 验证

- [x] Task 6: 修改 MaterialReceiptDto.ts
  - [x] SubTask 6.1: 删除 $action.receive 字段
  - [x] SubTask 6.2: 运行 typecheck 验证

## Phase 3: 测试验证

- [x] Task 7: 后端编译验证
  - [x] SubTask 7.1: 运行 ./mvnw compile

- [x] Task 8: 前端类型检查
  - [x] SubTask 8.1: 运行 npm run typecheck

# Task Dependencies

- Task 2-4 依赖 Task 1（先修改 submit 再删除 receive）
- Task 5-6 依赖 Task 3-4（前端依赖后端权限修改）
- Task 7-8 依赖 Task 1-6