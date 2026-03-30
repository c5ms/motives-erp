# TODO-05: 扩展 BulkShipment 结算字段

## 设计参考
- 设计文档 §2.2 BulkShipment 扩展字段（结算属性）
- 设计文档 §3.2 发票单价计算

## 参考代码
- `domain/bulk/shipment/BulkShipment.java`
- `domain/material/receive/MaterialPurchaseReceiptItem.java`（tidy() 方法参考）

## 任务目标
修改 BulkShipment 实体，添加结算相关字段：
- 结算字段：settlementId, settledQty, settledUnitPrice, settledAmount, settlementRemark
- 扣补款字段：totalFeeAmount, invoiceUnitPrice
- 方法：settle(), revokeSettlement(), tidy()

## 输出文件
- `domain/bulk/shipment/BulkShipment.java`（修改）

## 验收检查
- [ ] 新增字段与设计文档一致
- [ ] settle() 方法设置结算属性
- [ ] revokeSettlement() 方法清除结算属性
- [ ] tidy() 计算 settledAmount = settledQty × settledUnitPrice
- [ ] tidy() 计算 invoiceUnitPrice = (settledAmount + totalFeeAmount) / settledQty
- [ ] 不添加 is_settled 字段（通过 settlement_id IS NOT NULL 判断）