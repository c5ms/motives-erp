# Checklist

## 风险评估

- [x] 财务逻辑迁移方案已确认
- [x] 文档生成迁移方案已确认
- [x] 数据迁移策略已确认

## 第一阶段：财务逻辑迁移

- [x] ExportOrderService.complete() 调用 LedgerManager
- [x] ExportOrderService.complete() 调用 ProfitManager
- [x] LedgerManager 支持以 ExportOrder 为参数
- [x] ProfitManager 支持以 ExportOrder 为参数
- [x] 成本台账出账逻辑使用 ExportOrder.status

## 第二阶段：文档生成迁移

- [x] ExportOrderDocumentBuilder 已创建
- [x] ExportOrderExcelFiller 已创建
- [x] ExportOrderService 支持文档生成

## 第三阶段：验证

- [x] 出口单完成时财务逻辑正确
- [x] 文档生成功能正确
- [x] 后端编译通过
- [x] 前端类型检查通过

## 第四阶段：代码删除

- [x] CustomsAcceptance.java 已删除
- [x] CustomsAcceptanceService.java 已删除
- [x] CustomsAcceptanceController.java 已删除
- [x] 相关 Converter/DTO/Query 已删除
- [x] customsAcceptanceId 字段已删除
- [x] 前端页面已删除
- [x] 前端 API/DTO 已删除
- [x] 路由配置已删除

## 第五阶段：数据库迁移

- [x] V2026.05.25__remove_customs_acceptance.sql 已创建
- [x] customs_acceptance_id 列已删除
- [x] customs_acceptance 表已删除

## 最终验证

- [x] 后端编译测试通过 ✅
- [x] 前端类型检查通过 ✅
