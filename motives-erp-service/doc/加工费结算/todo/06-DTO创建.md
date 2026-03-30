# TODO-06: 创建 DTO

## 设计参考
- 开发计划 §3.1 DTO
- 设计文档 §6.2 结算金额追溯

## 参考代码
- `application/model/dto/MaterialPurchaseSettlementDto.java`
- `application/model/dto/MaterialPurchaseSettlementFeeDto.java`
- `application/model/dto/BulkShipmentDto.java`

## 任务目标
创建 DTO 文件：
1. ProductionSettlementDto（结算单 DTO）
2. ProductionSettlementFeeDto（扣补款 DTO）
3. 扩展 BulkShipmentDto（添加结算和扣补款字段）

## 输出文件
- `application/model/dto/ProductionSettlementDto.java`
- `application/model/dto/ProductionSettlementFeeDto.java`
- `application/model/dto/BulkShipmentDto.java`（修改）

## 验收检查
- [ ] ProductionSettlementDto 包含 shipments, settlementFees 列表
- [ ] ProductionSettlementFeeDto 包含 shipmentId 字段
- [ ] BulkShipmentDto 扩展：settlementId, settledQty, settledUnitPrice, settledAmount, settlementRemark
- [ ] BulkShipmentDto 扩展：totalFeeAmount, invoiceUnitPrice