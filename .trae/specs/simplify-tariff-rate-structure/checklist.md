# Checklist

## 后端验证
- [ ] TariffRate.java 包含 taxType 和 rate 字段，无 rates 字段
- [ ] TaxRateItem.java 已删除
- [ ] TariffRate 唯一约束为 (country, effective_date, expiry_date, tax_type)
- [ ] TariffRateRepository 查询方法正确
- [ ] TariffRateService 提供标准 CRUD 方法
- [ ] TariffRateController 提供标准 REST API
- [ ] DefaultTaxRateProvider 正确计算总税率
- [ ] 后端编译通过

## 前端验证
- [ ] TariffRateSummaryDto.ts 包含 taxType 和 rate 字段
- [ ] TariffRateCountryDto.ts 包含 taxType 和 rate 字段
- [ ] tariffRateApi.ts 提供标准 CRUD API
- [ ] TariffRateMgr.vue 为标准 CRUD 页面
- [ ] 列表显示国家、生效日期、失效日期、税种、税率、备注
- [ ] 编辑表单包含国家、生效日期、失效日期、税种、税率、备注
- [ ] 前端类型检查通过

## 功能验证
- [ ] 可以创建关税税率记录
- [ ] 可以编辑关税税率记录
- [ ] 可以删除关税税率记录
- [ ] 可以查询关税税率列表
- [ ] 税率计算功能正常（出运委托使用）
- [ ] TaxRateDetailDialog 弹窗正常显示

## 数据迁移验证
- [ ] 数据迁移脚本已编写
- [ ] 现有数据正确拆分为多条记录