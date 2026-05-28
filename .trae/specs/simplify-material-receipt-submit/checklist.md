# Checklist

## 后端验证

- [x] MaterialReceiptService.submit() 提交时自动入库
- [x] MaterialReceiptService.receive() 方法已删除
- [x] MaterialReceiptActionChecker.canReceive() 方法已删除
- [x] MaterialReceiptAction.receive 字段已删除

## 前端验证

- [x] MaterialReceiptEdit.vue 入库按钮已删除
- [x] MaterialReceiptDto.ts $action.receive 字段已删除

## 测试验证

- [x] 后端编译通过
- [x] 前端类型检查通过

## 业务规则验证

- [x] 提交时 receiveQty = expectedQty
- [x] 提交时批次状态 = RECEIVED
- [x] 提交时生成库存记录