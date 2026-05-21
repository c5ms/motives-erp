# 简化关税税率实体结构 Spec

## Why
当前 TariffRate 实体使用 JSON 数组存储多个税率明细（TaxRateItem），导致：
- 数据结构复杂，查询和维护不便
- 前端需要复杂的嵌套表格编辑模式
- 业务语义不够清晰（每条记录代表一个国家在某时间段的所有税率）

简化为单条记录代表一个国家在某时间段的一个税种税率，使数据模型更直观、维护更简单。

## What Changes
- **BREAKING**: 取消 TaxRateItem 类，将 taxType 和 rate 属性直接内联到 TariffRate
- **BREAKING**: 修改 TariffRate 实体结构，从"一对多"改为"一对一"
- **BREAKING**: 修改唯一约束，从 (country, effective_date, expiry_date) 改为 (country, effective_date, expiry_date, tax_type)
- **BREAKING**: 前端页面从复杂嵌套编辑改为标准 CRUD 模式
- 删除 rates JSON 字段，新增 taxType 和 rate 字段
- 删除 TaxRateItem.java 文件
- 修改 Repository、Service、Controller、DTO
- 修改前端 API、DTO、Vue 组件

## Impact
- Affected specs: 关税税率管理功能
- Affected code:
  - 后端：TariffRate.java, TaxRateItem.java, TariffRateRepository.java, TariffRateService.java, TariffRateController.java, TariffRateCountryDto.java, TariffRateSummaryDto.java, TaxRateMaintainResult.java, DefaultTaxRateProvider.java
  - 前端：tariffRateApi.ts, TariffRateSummaryDto.ts, TariffRateCountryDto.ts, TariffRateMgr.vue, TaxRateMaintainResult.ts, TaxRateDetailDialog.vue

## ADDED Requirements

### Requirement: 简化的关税税率实体
系统 SHALL 提供简化的关税税率实体，每条记录代表一个国家在某时间段的一个税种税率。

#### Scenario: 创建关税税率
- **WHEN** 用户创建一条关税税率记录
- **THEN** 系统保存 country, effectiveDate, expiryDate, taxType, rate, remark

#### Scenario: 唯一性约束
- **WHEN** 用户创建或更新关税税率
- **THEN** 系统检查 (country, effective_date, expiry_date, tax_type) 组合是否唯一

### Requirement: 标准 CRUD 页面
系统 SHALL 提供标准的关税税率增删改查页面。

#### Scenario: 列表查询
- **WHEN** 用户打开关税税率管理页面
- **THEN** 显示所有关税税率记录列表，包含国家、生效日期、失效日期、税种、税率、备注

#### Scenario: 新建记录
- **WHEN** 用户点击新建按钮
- **THEN** 打开编辑窗口，填写国家、生效日期、失效日期、税种、税率、备注

#### Scenario: 编辑记录
- **WHEN** 用户点击编辑按钮
- **THEN** 打开编辑窗口，修改该记录的所有字段

#### Scenario: 删除记录
- **WHEN** 用户点击删除按钮
- **THEN** 删除该条关税税率记录

## MODIFIED Requirements

### Requirement: 关税税率计算
系统 SHALL 根据国家和日期查询所有生效的关税税率，计算总税率。

#### Scenario: 计算总税率
- **WHEN** 系统需要计算某国家在某日期的总税率
- **THEN** 查询该国家该日期生效的所有关税税率记录，累加所有 rate 值

## REMOVED Requirements

### Requirement: 多税率明细维护
**Reason**: 简化数据模型，每条记录只包含一个税种税率
**Migration**: 将现有数据拆分为多条记录，每个 TaxRateItem 变为一条 TariffRate

### Requirement: TaxRateItem 嵌入式类
**Reason**: 不再需要嵌入式值对象，属性直接内联到实体
**Migration**: 删除 TaxRateItem.java 文件