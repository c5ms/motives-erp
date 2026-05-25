# 出运委托报关信息编辑功能 Spec

## Why

业务人员在提交出运委托前需要补充报关信息（HS编码、申报要素等），避免报关员重复录入。当前报关信息只能在报关受理页面编辑，业务人员无法提前填写。

## What Changes

- 新增基于出运委托ID的报关信息查询/更新 API
- 在出运委托详情页新增报关信息面板，复用现有行编辑模式
- 报关信息保存到款式/物料主数据，报关受理时自动复用

## Impact

- Affected specs: 出运委托模块、报关受理模块
- Affected code: 
  - `DeliveryRequestController.java`
  - `DeliveryRequestService.java`
  - `deliveryRequestApi.ts`
  - `DeliveryRequestEdit.vue`
  - 新增 `DeliveryRequestElements.vue`

## ADDED Requirements

### Requirement: 出运委托报关信息查询

系统 SHALL 提供基于出运委托ID的报关信息查询接口。

#### Scenario: 查询报关要素列表
- **WHEN** 用户在出运委托详情页查看报关信息
- **THEN** 系统返回该出运委托关联的所有款式/物料的报关信息（HS编码、申报要素、报关单位、境内货源）

#### Scenario: 查询缺失报关信息
- **WHEN** 用户需要查看哪些款式/物料缺少报关信息
- **THEN** 系统返回缺失 HS编码或申报要素的款式/物料列表

### Requirement: 出运委托报关信息编辑

系统 SHALL 允许业务人员在出运委托详情页编辑报关信息。

#### Scenario: 编辑报关信息
- **WHEN** 用户点击"编辑"按钮
- **THEN** 表格进入行编辑模式，可修改 HS编码、申报要素、报关单位

#### Scenario: 保存报关信息
- **WHEN** 用户点击"保存"按钮
- **THEN** 系统将报关信息保存到款式/物料主数据，后续报关自动使用

### Requirement: 报关信息面板展示

系统 SHALL 在出运委托详情页展示报关信息面板。

#### Scenario: 面板位置
- **WHEN** 用户打开出运委托详情页
- **THEN** 报关信息面板显示在商品明细面板之后

#### Scenario: 面板内容
- **WHEN** 报关信息面板加载完成
- **THEN** 显示表格包含：类型（款式/物料）、编号、名称、HS编码、申报要素、报关单位

## MODIFIED Requirements

无

## REMOVED Requirements

无
