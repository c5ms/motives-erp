# 迁移报关受理功能到出口单 Spec

## Why

报关受理作为独立单据，增加了业务流程复杂度。出口单已经包含了报关所需的全部信息，可以直接在出口单上完成报关单生成，简化流程。

## What Changes

- 在出口单上新增"申报信息补充"功能，支持编辑物料申报要素
- 在出口单上新增"报关单生成"功能，支持预览、生成、导出Excel
- 出口单提交后直接进入"待报关"状态，可生成报关单
- **BREAKING**: 报关受理模块标记为过时，后续版本将移除

## Impact

- Affected specs: 出口单状态流转、报关单生成
- Affected code:
  - `ExportOrderService.java` - 新增申报信息更新、报关单生成方法
  - `ExportOrderController.java` - 新增API端点
  - `ExportOrderEdit.vue` - 新增申报信息、报关单Tab页
  - `CustomsAcceptanceDocumentBuilder.java` - 复用报关单构建逻辑
  - `CustomsAcceptanceExcelFiller.java` - 复用Excel填充逻辑

## ADDED Requirements

### Requirement: 出口单申报信息补充

系统应允许用户在出口单详情页补充申报信息。

#### Scenario: 物料出口单补充申报要素
- **GIVEN** 一个物料类型的出口单
- **WHEN** 用户点击"申报信息"Tab页
- **THEN** 系统显示该出口单关联的所有物料的申报要素列表
- **AND** 用户可编辑物料的HS编码、申报要素、报关单位
- **AND** 修改保存到物料主数据

#### Scenario: 大货出口单补充申报信息
- **GIVEN** 一个大货类型的出口单
- **WHEN** 用户点击"申报信息"Tab页
- **THEN** 系统显示该出口单关联的所有大货出货的申报信息
- **AND** 用户可编辑项号、备案号、项序号等

### Requirement: 出口单报关单生成

系统应允许用户在出口单详情页生成报关单。

#### Scenario: 预览报关单
- **GIVEN** 一个已生效的出口单
- **WHEN** 用户点击"报关单"Tab页
- **THEN** 系统显示报关单预览（报关单头信息、商品明细）
- **AND** 显示发票号、商品项数、总金额等汇总信息

#### Scenario: 生成报关单
- **GIVEN** 一个已生效的出口单
- **WHEN** 用户点击"生成报关单"按钮
- **THEN** 系统生成报关单数据并保存
- **AND** 报关单与出口单关联

#### Scenario: 导出报关单Excel
- **GIVEN** 一个已生成报关单的出口单
- **WHEN** 用户点击"导出Excel"按钮
- **THEN** 系统生成包含发票、箱单、合同、报关单、申报要素的Excel文件
- **AND** 文件下载到用户本地

### Requirement: 出口单状态流转调整

系统应调整出口单的状态流转以支持报关流程。

#### Scenario: 提交出口单
- **GIVEN** 一个草稿状态的出口单
- **WHEN** 用户点击"提交"按钮
- **THEN** 出口单状态变为"已生效"
- **AND** 报关状态变为"待报关"

#### Scenario: 完成报关
- **GIVEN** 一个已生效且已生成报关单的出口单
- **WHEN** 用户点击"完成报关"按钮
- **THEN** 出口单报关状态变为"已报关"
- **AND** 物料批次的出口进度更新为"已完成"
- **AND** 生成跨公司台账（物料出口场景）
- **AND** 生成利润账

## MODIFIED Requirements

### Requirement: 复用报关受理的报关单构建逻辑

报关单构建逻辑应从报关受理服务中抽取，支持单出口单场景。

#### Scenario: 构建物料出口报关单
- **GIVEN** 一个物料类型的出口单
- **WHEN** 调用报关单构建服务
- **THEN** 系统根据出口单关联的物料出口记录构建报关单
- **AND** 按发票号+拆分标签分组

#### Scenario: 构建大货出口报关单
- **GIVEN** 一个大货类型的出口单
- **WHEN** 调用报关单构建服务
- **THEN** 系统根据出口单关联的大货出货记录构建报关单
- **AND** 按备案号分组

## REMOVED Requirements

### Requirement: 报关受理模块

**Reason**: 功能已迁移到出口单，报关受理模块不再需要

**Migration**:
- 现有报关受理数据保留，但标记为过时
- 新业务使用出口单直接生成报关单
- 后续版本移除报关受理模块
