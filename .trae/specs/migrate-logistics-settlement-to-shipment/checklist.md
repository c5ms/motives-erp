# Checklist

## 领域层
- [x] ShipmentFee 包含 `settlement` 和 `isSettled` 字段
- [x] LogisticsSettlement 关联 `ShipmentOrder` 而非 `LogisticsAcceptance`
- [x] LogisticsSettlementFee 关联 `ShipmentFee` 而非 `LogisticsFee`
- [x] LogisticsSettlement 无 `import com.motiveschina.erp.domain.shipment.logistics.*`
- [x] LogisticsSettlementFee 无 `import com.motiveschina.erp.domain.shipment.logistics.*`

## 数据库迁移
- [x] 迁移脚本修改 `logistics_settlement.logistics_acceptance_id` → `shipment_order_id`
- [x] 迁移脚本修改 `logistics_settlement_fee.logistics_fee_id` → `shipment_fee_id`
- [x] 迁移脚本添加 `shipment_fee.is_settled` 和 `shipment_fee.logistics_settlement_id`

## 应用层
- [x] LogisticsSettlementService 无 `LogisticsAcceptance`/`LogisticsFee` 引用
- [x] LogisticsSettlementService.availableFees 返回 `ShipmentFee`
- [x] LogisticsSettlementConverter 无 `LogisticsAcceptance`/`LogisticsFee` 引用
- [x] LogisticsSettlementFeeConverter 无 `LogisticsFee` 引用
- [x] 所有 Service/Converter/Manager 无 `import com.motiveschina.erp.domain.shipment.logistics.*`

## 废弃代码删除
- [x] `com.motiveschina.erp.domain.shipment.logistics` 包已删除
- [x] 无编译错误

## 测试验证
- [x] `./mvnw compile` 编译通过
- [ ] `./mvnw test` 测试通过（待运行）