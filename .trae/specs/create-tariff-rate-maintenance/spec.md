# 关税税率维护功能 Spec

## Why
当前 TariffRate 实体已完成简化重构，但缺少维护功能，用户无法管理关税税率数据。需要开发标准的 CRUD 维护功能，支持关税税率的增删改查操作。

## What Changes
- 新增 TariffRateController（标准 REST API）
- 新增 TariffRateService（标准 CRUD 服务）
- 新增 TariffRateRepository 查询方法
- 新增 TariffRateDto、TariffRateQuery
- 新增前端 TariffRateMgr.vue（简单模式）
- 新增前端 tariffRateApi.ts
- 新增前端 TariffRateDto.ts、TariffRateQuery.ts
- 新增路由配置

## Impact
- Affected specs: 关税税率管理功能
- Affected code:
  - 后端：TariffRateController.java, TariffRateService.java, TariffRateRepository.java, TariffRateDto.java, TariffRateQuery.java, TariffRateConverter.java
  - 前端：TariffRateMgr.vue, tariffRateApi.ts, TariffRateDto.ts, TariffRateQuery.ts

## ADDED Requirements

### Requirement: 关税税率维护页面
系统 SHALL 提供关税税率维护页面，使用简单模式（单文件 CRUD）。

#### Scenario: 列表查询
- **WHEN** 用户打开关税税率管理页面
- **THEN** 显示关税税率列表，包含国家、生效日期、失效日期、税种、税率、备注
- **AND** 支持按国家、税种、日期范围查询

#### Scenario: 新建关税税率
- **WHEN** 用户点击新建按钮
- **THEN** 打开编辑窗口，填写国家、生效日期、失效日期、税种、税率、备注
- **AND** 保存时检查同一时间段同一税种不能重复

#### Scenario: 编辑关税税率
- **WHEN** 用户点击列表中的税率记录
- **THEN** 打开编辑窗口，修改该记录的所有字段
- **AND** 保存时检查同一时间段同一税种不能重复

#### Scenario: 删除关税税率
- **WHEN** 用户点击删除按钮
- **THEN** 删除该条关税税率记录

### Requirement: 唯一性校验
系统 SHALL 校验关税税率的唯一性，同一时间段同一税种不能重复。

#### Scenario: 创建时唯一性校验
- **WHEN** 用户创建新的关税税率记录
- **THEN** 系统检查是否存在相同国家、时间段重叠、相同税种的记录
- **AND** 如果存在，返回错误提示"同一时间段同一税种不能重复"

#### Scenario: 更新时唯一性校验
- **WHEN** 用户更新关税税率记录
- **THEN** 系统检查是否存在相同国家、时间段重叠、相同税种的其他记录
- **AND** 如果存在，返回错误提示"同一时间段同一税种不能重复"

### Requirement: 后端 REST API
系统 SHALL 提供标准的关税税率 REST API。

#### Scenario: 查询列表
- **WHEN** 前端调用 GET /api/tariff-rates
- **THEN** 返回关税税率列表，支持分页和查询条件

#### Scenario: 获取详情
- **WHEN** 前端调用 GET /api/tariff-rates/{id}
- **THEN** 返回指定关税税率的详细信息

#### Scenario: 创建记录
- **WHEN** 前端调用 POST /api/tariff-rates
- **THEN** 创建新的关税税率记录，返回创建结果

#### Scenario: 更新记录
- **WHEN** 前端调用 PUT /api/tariff-rates/{id}
- **THEN** 更新指定关税税率记录，返回更新结果

#### Scenario: 删除记录
- **WHEN** 前端调用 DELETE /api/tariff-rates/{id}
- **THEN** 删除指定关税税率记录