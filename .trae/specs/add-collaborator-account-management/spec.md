# 工厂协同账号管理功能 Spec（新设计）

## Why

外部工厂需要登入系统进行核料协同作业，当前系统无工厂协同账号管理功能。采用新设计：协同账号持有 partnerId + partnerType 主动关联合作方，管理功能完全独立，不污染工厂管理模块，未来可扩展支持供应商账号。

## What Changes

- 新增 CollaboratorAccount 实体（协同账号，持有 partnerId + partnerType）
- 新增 CollaboratorAccountStatus 枚举（账号状态）
- 新增 PartnerType 枚举（合作方类型：FACTORY/SUPPLIER）
- 新增 CollaboratorAccountRepository（数据访问层）
- 新增 CollaboratorAccountController（REST 接口，简单模式）
- 新增 CollaboratorAccountService（业务逻辑层）
- 新增 PasswordEncryptor（密码加密支持类）
- 新增 CollaboratorAccountDto（数据传输对象）
- 新增 CollaboratorAccountConverter（转换器）
- 新增前端协同账号管理页面（简单模式，独立管理）
- 新增前端 collaboratorAccountApi.ts

## Impact

- Affected specs: 无（完全独立的新功能）
- Affected code: 
  - 后端：domain/sys/collaborator/, application/controller/, application/service/, application/model/
  - 前端：application/view/manager/CollaboratorAccountMgr.vue, application/api/

---

## 设计对比

| 项目 | 原设计 | 新设计 |
|------|--------|--------|
| 关联方式 | partnerId + partnerType | partnerId + partnerType（保留） |
| 管理入口 | 工厂管理页面内嵌 | 独立管理页面 |
| 页面模式 | 弹窗组件 | 简单模式（列表+弹窗） |
| 功能范围 | 创建、禁用、启用、查询 | 创建、启用、禁用、重置密码、删除 |
| 扩展性 | 支持 SUPPLIER 类型 | 支持 SUPPLIER 类型（保留） |

---

## ADDED Requirements

### Requirement: 协同账号实体

系统 SHALL 提供 CollaboratorAccount 实体用于存储协同账号信息，持有 partnerId + partnerType 主动关联合作方。

#### Scenario: 创建协同账号实体
- **WHEN** 系统创建 CollaboratorAccount 实体
- **THEN** 实体包含 partnerId、partnerType、username、password、status 字段
- **AND** 实体继承 AbstractDomainRoot
- **AND** 表名为 sys_collaborator_account

### Requirement: 账号状态枚举

系统 SHALL 提供 CollaboratorAccountStatus 枚举定义账号状态。

#### Scenario: 定义账号状态
- **WHEN** 系统定义 CollaboratorAccountStatus 枚举
- **THEN** 枚举包含 ENABLED 和 DISABLED 两个值

### Requirement: 合作方类型枚举

系统 SHALL 提供 PartnerType 枚举定义合作方类型，支持工厂和供应商。

#### Scenario: 定义合作方类型
- **WHEN** 系统定义 PartnerType 枚举
- **THEN** 枚举包含 FACTORY 和 SUPPLIER 两个值

### Requirement: 创建协同账号接口

系统 SHALL 提供创建协同账号的 REST 接口。

#### Scenario: 成功创建账号
- **WHEN** 用户调用 collaboratorAccount.save 接口
- **AND** 合作方存在且未开通账号
- **AND** 用户名唯一
- **THEN** 系统创建协同账号
- **AND** 密码使用 BCrypt 加密存储
- **AND** 状态设置为 ENABLED

#### Scenario: 合作方已开通账号
- **WHEN** 用户调用 collaboratorAccount.save 接口
- **AND** 合作方已开通账号
- **THEN** 系统返回错误"该合作方已开通协同账号"

#### Scenario: 用户名已存在
- **WHEN** 用户调用 collaboratorAccount.save 接口
- **AND** 用户名已存在
- **THEN** 系统返回错误"用户名已存在"

### Requirement: 启用协同账号接口

系统 SHALL 提供启用协同账号的 REST 接口。

#### Scenario: 成功启用账号
- **WHEN** 用户调用 collaboratorAccount.enable 接口
- **AND** 账号存在且状态为 DISABLED
- **THEN** 系统将账号状态设置为 ENABLED

### Requirement: 禁用协同账号接口

系统 SHALL 提供禁用协同账号的 REST 接口。

#### Scenario: 成功禁用账号
- **WHEN** 用户调用 collaboratorAccount.disable 接口
- **AND** 账号存在且状态为 ENABLED
- **THEN** 系统将账号状态设置为 DISABLED

### Requirement: 重置密码接口

系统 SHALL 提供重置协同账号密码的 REST 接口。

#### Scenario: 成功重置密码
- **WHEN** 用户调用 collaboratorAccount.resetPassword 接口
- **AND** 账号存在
- **THEN** 系统将密码更新为新密码（BCrypt 加密）

### Requirement: 分页查询接口

系统 SHALL 提供协同账号分页查询的 REST 接口。

#### Scenario: 查询账号列表
- **WHEN** 用户调用 collaboratorAccount.query 接口
- **THEN** 系统返回账号列表（含合作方名称关联显示）

#### Scenario: 按合作方类型筛选
- **WHEN** 用户调用 collaboratorAccount.query 接口
- **AND** 指定 partnerType = FACTORY
- **THEN** 系统仅返回工厂类型的协同账号

### Requirement: 前端协同账号管理页面

系统 SHALL 提供独立的协同账号管理页面（简单模式）。

#### Scenario: 显示账号列表
- **WHEN** 用户进入协同账号管理页面
- **THEN** 页面显示账号列表（用户名、合作方名称、合作方类型、状态）

#### Scenario: 查询筛选
- **WHEN** 用户输入查询条件
- **THEN** 系统按用户名、合作方名称、合作方类型、状态筛选

#### Scenario: 创建账号弹窗
- **WHEN** 用户点击"新建"按钮
- **THEN** 显示弹窗包含合作方类型选择器、合作方选择器、用户名、密码、确认密码字段

#### Scenario: 编辑账号弹窗
- **WHEN** 用户点击账号链接
- **THEN** 显示弹窗包含账号信息，可重置密码

#### Scenario: 启用/禁用按钮
- **WHEN** 用户查看账号列表
- **THEN** 根据账号状态显示"启用"或"禁用"按钮

---

## 数据模型设计

### CollaboratorAccount 实体

**位置**：`domain/sys/collaborator/CollaboratorAccount.java`

**表名**：`sys_collaborator_account`

| 字段 | 类型 | 说明 |
|------|------|------|
| partnerId | Long | 关联合作方ID（工厂ID或供应商ID） |
| partnerType | PartnerType | 合作方类型（FACTORY/SUPPLIER） |
| username | String | 用户名（全局唯一） |
| password | String | 密码（BCrypt加密） |
| status | CollaboratorAccountStatus | ENABLED/DISABLED |

**继承自 AbstractDomainRoot**：id、createdBy、createdAt、updatedBy、updatedAt

**唯一约束**：partnerId + partnerType 组合唯一

### CollaboratorAccountStatus 枚举

**位置**：`domain/sys/collaborator/CollaboratorAccountStatus.java`

| 值 | 说明 |
|------|------|
| ENABLED | 已启用 |
| DISABLED | 已禁用 |

### PartnerType 枚举

**位置**：`domain/sys/collaborator/PartnerType.java`

| 值 | 说明 |
|------|------|
| FACTORY | 工厂 |
| SUPPLIER | 供应商（预留扩展） |

---

## 后端接口设计

### CollaboratorAccountController

**位置**：`application/controller/CollaboratorAccountController.java`

| 接口 | 说明 | 请求参数 |
|------|------|----------|
| `collaboratorAccount.save` | 创建账号 | CollaboratorAccountDto |
| `collaboratorAccount.enable` | 启用账号 | id |
| `collaboratorAccount.disable` | 禁用账号 | id |
| `collaboratorAccount.resetPassword` | 重置密码 | id, password |
| `collaboratorAccount.getById` | 获取账号详情 | id |
| `collaboratorAccount.query` | 分页查询 | CollaboratorAccountQuery |
| `collaboratorAccount.delete` | 删除账号 | id |

---

## 前端界面设计

### 协同账号管理页面

**位置**：`application/view/manager/CollaboratorAccountMgr.vue`

**模式**：简单模式（列表+弹窗）

**查询表单**：
- 用户名（包含）
- 合作方名称（包含）
- 合作方类型（下拉选择：工厂/供应商/全部）
- 状态（下拉选择）

**列表显示**：
- 用户名（可点击链接）
- 合作方名称
- 合作方类型
- 状态
- 创建时间

**操作按钮**：
- 新建：打开创建弹窗
- 启用/禁用：根据状态切换
- 删除：删除账号

**创建弹窗**：
- 合作方类型选择器（必填，下拉选择：工厂/供应商）
- 合作方选择器（必填，根据类型动态切换：工厂选择器/供应商选择器）
- 用户名（必填）
- 密码（必填，最少6位）
- 确认密码（必填，需一致）

**编辑弹窗**：
- 用户名（显示）
- 合作方名称（显示）
- 合作方类型（显示）
- 状态（显示）
- 重置密码输入框

---

## 业务规则

### 一对一约束

- 一个合作方只能有一个协同账号
- partnerId + partnerType 组合唯一
- 创建前校验：该合作方是否已开通账号

### 用户名唯一性

- username 全局唯一（跨工厂、跨供应商）
- 创建前校验：用户名是否已存在

### 密码加密规则

- 密码必须加密存储（BCrypt）
- 密码长度：6-100 个字符

### 状态流转

| 操作 | 状态变更 |
|------|----------|
| 创建账号 | status = ENABLED |
| 禁用账号 | status = DISABLED |
| 启用账号 | status = ENABLED |

### 合作方校验

- 创建账号前，校验合作方存在
- partnerType 决定校验哪个 Repository（FactoryRepository/SupplierRepository）

---

## REMOVED Requirements（原设计移除）

### Requirement: 工厂管理页面集成
**Reason**: 新设计让协同账号功能与工厂管理彻底独立
**Migration**: 不再在 FactoryMgr.vue 中添加协同账号列和操作按钮，使用独立的 CollaboratorAccountMgr.vue 页面

### Requirement: 按合作方查询接口（getByPartner）
**Reason**: 新设计使用独立的协同账号管理页面，使用分页查询替代
**Migration**: 使用 collaboratorAccount.query 分页查询替代，支持按 partnerType 筛选