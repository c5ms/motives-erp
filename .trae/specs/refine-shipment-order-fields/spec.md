# 出货单创建与编辑字段优化 Spec

## Why

当前出货单创建页面字段过于简单（仅交付日期），编辑页面字段排列混乱，缺少业务属性与物流属性的清晰划分，影响用户体验和数据录入效率。

## What Changes

- 创建页面增加必填字段：客户、货物类型、走货发票号、交付日期、收料工厂
- 客户、货物类型、收料工厂创建后不可修改
- 编辑页面使用 fieldset 划分为"走货信息"和"订舱信息"两组

## Impact

- Affected specs: 出货单创建流程、出货单编辑页面
- Affected code:
  - `ShipmentOrderMgr.vue` - 创建表单字段
  - `ShipmentOrderEdit.vue` - 编辑页面布局
  - `ShipmentOrderService.java` - 必填校验

## ADDED Requirements

### Requirement: 创建页面必填字段

系统 SHALL 在创建出货单时要求用户填写以下必填字段：
- 客户（customerId）：关联客户实体
- 货物类型（goodType）：BULK/MATERIAL 枚举
- 走货发票号：字符串
- 交付日期：日期类型
- 收料工厂：关联工厂实体

#### Scenario: 创建出货单成功
- **GIVEN** 用户点击"新建出货单"
- **WHEN** 用户填写客户、货物类型、走货发票号、交付日期、收料工厂
- **AND** 点击"保存并进入编辑"
- **THEN** 系统创建出货单，状态为 DRAFT
- **AND** 客户、货物类型、收料工厂字段被锁定，不可修改

#### Scenario: 必填字段未填写
- **GIVEN** 用户点击"新建出货单"
- **WHEN** 用户未填写客户
- **AND** 点击"保存并进入编辑"
- **THEN** 系统提示"请选择客户"

### Requirement: 字段锁定规则

系统 SHALL 锁定以下字段，创建后不可修改：
- 客户（customerId）
- 货物类型
- 收料工厂

#### Scenario: 编辑时修改锁定字段
- **GIVEN** 出货单已创建
- **WHEN** 用户进入编辑模式
- **THEN** 客户、货物类型、收料工厂字段显示为禁用状态

### Requirement: 编辑页面字段分组

系统 SHALL 使用 fieldset 将编辑页面字段划分为两组：

**走货信息**（业务属性，创建时填写）：
- 客户
- 货物类型
- 走货发票号
- 交付日期
- 收料工厂

**订舱信息**（物流属性，物流人员填写）：
- 进舱编号
- 启运港
- 目的港
- 运输方式
- 发货人
- 收货人
- 收货地址
- 通知人
- 装运联系人
- 箱型
- 箱量
- 包装描述
- 备注

#### Scenario: 查看编辑页面
- **GIVEN** 用户打开出货单编辑页面
- **WHEN** 页面加载完成
- **THEN** 显示两个 fieldset 分组："走货信息"和"订舱信息"
- **AND** 走货信息组包含客户、货物类型、走货发票号、交付日期、收料工厂
- **AND** 订舱信息组包含其余字段

## MODIFIED Requirements

### Requirement: 后端必填校验

后端 SHALL 在创建出货单时校验以下字段必填：
- 客户ID
- 货物类型
- 走货发票号
- 交付日期
- 收料工厂ID

## REMOVED Requirements

无
