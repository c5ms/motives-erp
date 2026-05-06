# Checklist

## 后端验证
- [x] 领域层实体重命名完成（PurchaseSettlement、PurchaseSettlementFee、PurchaseSettlementStatus）
- [x] Repository 重命名完成
- [x] 应用层文件重命名完成（Service、Controller、Converter、DTO、VO、Query、Action）
- [x] 所有 Java 文件中的引用已更新
- [x] 后端编译通过

## 前端验证
- [x] API 文件重命名完成
- [x] DTO/Query 文件重命名完成
- [x] Vue 组件文件重命名完成
- [x] 所有 TypeScript 文件中的类型引用已更新
- [x] **所有 Vue 文件中的 import 语句已更新**
- [x] **所有 Vue 模板中的 kebab-case 标签名已更新**
- [x] 字典定义已更新（SysDictionary.ts）
- [x] 路由配置已更新（AppDescriptor.ts）
- [x] 前端类型检查通过

## 数据库验证
- [x] 数据库迁移脚本已创建
- [x] 表重命名 SQL 正确（material_purchase_settlement → purchase_settlement）
- [x] 表重命名 SQL 正确（material_purchase_settlement_fee → purchase_settlement_fee）

## 一致性验证
- [x] 实体名与表名一致
- [x] 前端组件名与后端实体名对应
- [x] 前端组件标签名（kebab-case）与组件名（PascalCase）对应
- [x] 没有遗漏的 MaterialPurchaseSettlement 引用
