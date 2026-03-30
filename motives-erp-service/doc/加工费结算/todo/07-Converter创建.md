# TODO-07: 创建 Converter

## 设计参考
- 开发计划 §3.2 Converter

## 参考代码
- `application/converter/MaterialPurchaseSettlementConverter.java`
- `application/converter/MaterialPurchaseSettlementFeeConverter.java`

## 任务目标
创建 Converter 文件：
1. ProductionSettlementConverter（结算单转换器）
2. ProductionSettlementFeeConverter（扣补款转换器）

## 输出文件
- `application/converter/ProductionSettlementConverter.java`
- `application/converter/ProductionSettlementFeeConverter.java`

## 验收检查
- [ ] ProductionSettlementConverter 包含 toDto(), toDtos() 方法
- [ ] ProductionSettlementFeeConverter 包含 toDto(), toEntity() 方法
- [ ] 转换时正确处理关联关系（customer, style, factory, shipment）