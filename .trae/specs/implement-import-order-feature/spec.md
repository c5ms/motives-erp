# 进口单功能实现 Spec

## Why
系统缺少保税手册进口报关功能，业务人员需要基于 PurchaseSchedule 创建进口单，船务人员需要分配物料到电子手册并完成报关流程。当前领域模型已完成，但缺少 Application 层和前端界面，无法实际使用。

## What Changes
- 新增 ImportOrderController（REST接口：CRUD + submit + complete + revoke）
- 新增 ImportOrderService（业务用例：创建、提交、完成、撤销）
- 新增 ImportOrderConverter（DTO ↔ Entity转换）
- 新增 ImportOrderDto、MaterialImportDto、MaterialBondedDto（数据传输对象）
- 新增 ImportOrderVo、MaterialImportVo、MaterialBondedVo（视图对象）
- 新增 ImportOrderQuery（查询对象）
- 新增 MaterialImport 相关接口（新增、编辑、删除物料进口项）
- 新增 MaterialBonded 相关接口（新增、编辑、删除保税物料）
- 新增前端进口单管理页面（列表、详情、编辑）
- 新增前端物料进口组件
- 新增前端保税物料组件

## Impact
- Affected specs: 无（新增功能）
- Affected code:
  - application/controller/ImportOrderController.java
  - application/service/ImportOrderService.java
  - application/converter/ImportOrderConverter.java
  - application/model/dto/ImportOrderDto.java
  - application/model/vo/ImportOrderVo.java
  - application/model/query/ImportOrderQuery.java
  - domain/shipment/imp/ImportOrder.java（已存在）
  - domain/shipment/imp/MaterialImport.java（已存在）
  - domain/shipment/imp/MaterialBonded.java（已存在）
  - 前端页面和组件

## ADDED Requirements

### Requirement: 进口单创建
系统应允许业务人员创建进口单（ImportOrder），支持填写基本信息（货物类型、备注）和物料进口明细（MaterialImport）。

#### Scenario: 创建草稿进口单
- **WHEN** 业务人员提交创建进口单请求
- **THEN** 系统创建进口单（状态=DRAFT），生成进口单号，关联物料进口明细

#### Scenario: 创建进口单时添加物料进口明细
- **WHEN** 业务人员在创建进口单时添加物料进口明细
- **THEN** 系统创建 MaterialImport，关联 PurchaseSchedule、物料、供应商、收货工厂、公司主体，填写进口数量、价格信息、报关信息

#### Scenario: 价格自动计算
- **WHEN** 业务人员填写合同单价、汇率、税率、进口数量
- **THEN** 系统自动计算报关单价、总金额、税金（MaterialImport.tidy()）

### Requirement: 进口单提交
系统应允许业务人员提交进口单，状态从 DRAFT 转换为 SUBMITTED。

#### Scenario: 提交草稿进口单
- **WHEN** 业务人员提交进口单（状态=DRAFT）
- **THEN** 系统验证状态为 DRAFT，状态转换为 SUBMITTED

#### Scenario: 提交非草稿进口单失败
- **WHEN** 业务人员提交进口单（状态≠DRAFT）
- **THEN** 系统拒绝操作，返回错误"仅草稿可提交"

### Requirement: 进口单完成
系统应允许船务人员完成进口单，状态从 SUBMITTED 转换为 COMPLETED，锁定数据。

#### Scenario: 完成已提交进口单
- **WHEN** 船务人员完成进口单（状态=SUBMITTED）
- **THEN** 系统验证状态为 SUBMITTED，状态转换为 COMPLETED，数据锁定

#### Scenario: 完成非已提交进口单失败
- **WHEN** 船务人员完成进口单（状态≠SUBMITTED）
- **THEN** 系统拒绝操作，返回错误"仅已提交可完成"

### Requirement: 进口单撤销
系统应允许业务人员撤销进口单，状态从 SUBMITTED 转换为 DRAFT。

#### Scenario: 撤销已提交进口单
- **WHEN** 业务人员撤销进口单（状态=SUBMITTED）
- **THEN** 系统验证状态为 SUBMITTED，状态转换为 DRAFT

#### Scenario: 撤销非已提交进口单失败
- **WHEN** 业务人员撤销进口单（状态≠SUBMITTED）
- **THEN** 系统拒绝操作，返回错误"仅已提交可撤销"

### Requirement: 进口单删除
系统应允许业务人员删除进口单，仅限草稿状态。

#### Scenario: 删除草稿进口单
- **WHEN** 业务人员删除进口单（状态=DRAFT）
- **THEN** 系统验证状态为 DRAFT，删除进口单及其关联的物料进口明细和保税物料

#### Scenario: 删除非草稿进口单失败
- **WHEN** 业务人员删除进口单（状态≠DRAFT）
- **THEN** 系统拒绝操作，返回错误"仅草稿可删除"

### Requirement: 进口单查询
系统应提供进口单列表查询和详情查询功能。

#### Scenario: 查询进口单列表
- **WHEN** 用户查询进口单列表
- **THEN** 系统返回进口单列表，支持按状态、货物类型、进口单号筛选

#### Scenario: 查询进口单详情
- **WHEN** 用户查询进口单详情
- **THEN** 系统返回进口单基本信息、物料进口明细列表、保税物料列表

### Requirement: 物料进口明细管理
系统应允许业务人员在进口单中管理物料进口明细（MaterialImport）。

#### Scenario: 新增物料进口明细
- **WHEN** 业务人员在进口单中新增物料进口明细
- **THEN** 系统创建 MaterialImport，关联进口单，填写业务信息

#### Scenario: 编辑物料进口明细
- **WHEN** 业务人员编辑物料进口明细
- **THEN** 系统更新 MaterialImport，重新计算价格

#### Scenario: 删除物料进口明细
- **WHEN** 业务人员删除物料进口明细
- **THEN** 系统删除 MaterialImport 及其关联的保税物料

### Requirement: 保税物料管理
系统应允许船务人员在物料进口明细中管理保税物料（MaterialBonded）。

#### Scenario: 新增保税物料
- **WHEN** 船务人员在物料进口明细中新增保税物料
- **THEN** 系统创建 MaterialBonded，关联物料进口、电子手册，填写保税数量，自动计算保税金额

#### Scenario: 编辑保税物料
- **WHEN** 船务人员编辑保税物料
- **THEN** 系统更新 MaterialBonded，重新计算保税金额

#### Scenario: 删除保税物料
- **WHEN** 船务人员删除保税物料
- **THEN** 系统删除 MaterialBonded

### Requirement: 前端进口单管理页面
系统应提供前端进口单管理页面，支持列表查看、详情查看、创建、编辑、提交、完成、撤销、删除操作。

#### Scenario: 查看进口单列表
- **WHEN** 用户访问进口单管理页面
- **THEN** 系统显示进口单列表，支持筛选、排序、分页

#### Scenario: 创建进口单
- **WHEN** 用户点击创建进口单按钮
- **THEN** 系统打开创建进口单表单，填写基本信息和物料进口明细

#### Scenario: 编辑进口单
- **WHEN** 用户点击编辑进口单按钮（状态=DRAFT）
- **THEN** 系统打开编辑进口单表单，修改基本信息和物料进口明细

#### Scenario: 提交进口单
- **WHEN** 用户点击提交进口单按钮（状态=DRAFT）
- **THEN** 系统调用提交接口，状态转换为 SUBMITTED

#### Scenario: 完成进口单
- **WHEN** 用户点击完成进口单按钮（状态=SUBMITTED）
- **THEN** 系统调用完成接口，状态转换为 COMPLETED

#### Scenario: 撤销进口单
- **WHEN** 用户点击撤销进口单按钮（状态=SUBMITTED）
- **THEN** 系统调用撤销接口，状态转换为 DRAFT

#### Scenario: 删除进口单
- **WHEN** 用户点击删除进口单按钮（状态=DRAFT）
- **THEN** 系统调用删除接口，删除进口单