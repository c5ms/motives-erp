# 工厂协同账号管理功能 Spec

## Why

外部工厂需要登入系统进行核料协同作业，当前系统无工厂协同账号管理功能，工厂无法通过账号登入系统。

## What Changes

- 新增 CollaboratorAccount 实体（协同账号）
- 新增 AccountStatus 枚举（账号状态）
- 新增 PartnerType 枚举（合作方类型）
- 新增 CollaboratorAccountRepository（数据访问层）
- 新增 CollaboratorAccountController（REST 接口）
- 新增 CollaboratorAccountService（业务逻辑层）
- 新增 PasswordEncryptor（密码加密支持类）
- 新增 CreateCollaboratorAccountCommand（命令对象）
- 新增 CollaboratorAccountDto（数据传输对象）
- 新增 CollaboratorAccountConverter（转换器）
- 前端工厂管理页面新增协同账号列和操作按钮
- 前端新增开通账号弹窗组件
- 前端新增 collaboratorAccountApi.ts

## Impact

- Affected specs: 工厂管理模块
- Affected code: 
  - 后端：domain/sys/collaborator/, application/controller/, application/service/, application/model/
  - 前端：application/view/manager/FactoryMgr.vue, application/api/

---

## 原始开发任务文档

> **重要**：开发前请完整阅读以下原始任务文档，理解整体背景和设计意图。

# 开发任务：工厂协同账号管理功能

## 一、改造目标

实现工厂协同账号管理功能，让外部工厂能够登入系统进行核料协同作业，职责分离设计。

## 二、问题诊断

- 外部工厂需要登入系统进行核料协同作业
- 当前系统无工厂协同账号管理功能
- 工厂无法通过账号登入系统

## 三、方案选择

**方案对比**：

| 方案 | 说明 | 优劣 |
|------|------|------|
| 方案A：Factory直接加字段 | Factory 实体上直接添加账号字段 | 简单，但污染工厂主数据 |
| 方案B：单独实体+融入Factory | CollaboratorAccount 单独实体，接口融入 FactoryController | 违反职责分离，不易扩展 |
| 方案C：单独 Controller/Service | CollaboratorAccount 单独实体，独立 Controller/Service | ✅ 已选择，职责分离，易于维护，可扩展 |

**选择理由**：
- 职责分离（每个 Controller 对应一个实体）
- 易于维护（代码职责清晰）
- 可扩展（未来供应商协同账号，按 partnerType 区分）
- 符合开发规范

**设计原则**：
- 工厂单向持有账号（一对一）
- partnerId + partnerType 组合唯一
- 用户从工厂管理界面操作账号（界面统一，后端职责分离）

## 四、数据模型变更

### 新增实体：CollaboratorAccount

**位置**：`domain/sys/collaborator/CollaboratorAccount.java`

**表名**：`sys_collaborator_account`

**字段定义**：

| 字段 | 类型 | 归属域 | 说明 |
|------|------|--------|------|
| partnerId | Long | 身份域（去向） | 关联工厂/供应商 |
| partnerType | PartnerType | 身份域（本体） | 合作方类型（FACTORY/SUPPLIER） |
| username | String | 身份域（本体标识） | 用户名（全局唯一） |
| password | String | 身份域（身份凭证） | 密码（BCrypt加密） |
| status | AccountStatus | 结果域（最终状态） | ENABLED/DISABLED |

**继承自 AbstractDomainRoot**：id、createdBy、createdAt、updatedBy、updatedAt

### 新增枚举：AccountStatus

**位置**：`domain/sys/collaborator/AccountStatus.java`

**取值**：
- ENABLED：已开通
- DISABLED：已禁用

### 新增枚举：PartnerType

**位置**：`domain/sys/collaborator/PartnerType.java`

**取值**：
- FACTORY：工厂
- SUPPLIER：供应商（预留）

### 新增Repository：CollaboratorAccountRepository

**位置**：`domain/sys/collaborator/CollaboratorAccountRepository.java`

**核心方法**：
- `findByPartnerIdAndPartnerType(Long partnerId, PartnerType partnerType)`
- `findByUsername(String username)`
- `require(Long id)`
- `requireByPartnerIdAndPartnerType(Long partnerId, PartnerType partnerType)`

### 关系设计

**Factory ↔ CollaboratorAccount**：一对一（工厂单向持有）

- 一个工厂一个账号
- partnerId + partnerType 组合唯一约束
- username 全局唯一

## 五、后端接口需求

### CollaboratorAccountController（RPC 风格）

**位置**：`application/controller/CollaboratorAccountController.java`

| 接口 | 说明 | 请求参数 |
|------|------|----------|
| `collaboratorAccount.create` | 开通账号 | CreateCollaboratorAccountCommand |
| `collaboratorAccount.disable` | 禁用账号 | id |
| `collaboratorAccount.enable` | 重新开通账号 | id |
| `collaboratorAccount.getByPartner` | 查询账号信息 | partnerId, partnerType |

### CollaboratorAccountService

**位置**：`application/service/CollaboratorAccountService.java`

**核心逻辑**：
1. 校验合作方存在
2. 校验合作方未开通账号
3. 校验用户名唯一
4. 创建账号（密码加密）
5. 保存

### 密码加密支持类

**位置**：`application/service/support/PasswordEncryptor.java`

**加密方式**：BCrypt（Spring Security 提供）

### Converter

**位置**：`application/converter/CollaboratorAccountConverter.java`

**转换**：CollaboratorAccount ↔ CollaboratorAccountDto

### Model 层

**Command**：`model/command/CreateCollaboratorAccountCommand.java`

**Dto**：`model/dto/CollaboratorAccountDto.java`

## 六、前端界面需求

### 工厂管理页面

**位置**：`application/view/manager/FactoryMgr.vue`

**新增功能**：
- 工厂列表新增"协同账号"列（显示用户名、状态）
- 操作列新增"开通账号"按钮

### 开通账号弹窗

**位置**：`application/view/domain/factory/CollaboratorAccountCreateDialog.vue`

**弹窗内容**：
- 工厂名称（显示，不可编辑）
- 用户名（必填，校验唯一性）
- 密码（必填，最少6位）
- 确认密码（必填，需一致）

### API 封装

**位置**：`application/api/collaboratorAccountApi.ts`

**新增方法**：
- `createCollaboratorAccount(command)`
- `disableCollaboratorAccount(id)`
- `enableCollaboratorAccount(id)`
- `getCollaboratorAccountByPartner(partnerId, partnerType)`

## 七、业务规则

### 一对一约束

- 一个工厂只能有一个协同账号
- partnerId + partnerType 组合唯一
- 开通前校验：该合作方是否已开通账号

### 用户名唯一性

- username 全局唯一（跨工厂、跨供应商）
- 开通前校验：用户名是否已存在

### 密码加密规则

- 密码必须加密存储（BCrypt）
- 密码长度：6-100 个字符

### 状态流转

| 操作 | 状态变更 |
|------|----------|
| 开通账号 | status = ENABLED |
| 禁用账号 | status = DISABLED |
| 重新开通 | status = ENABLED |

### 合作方校验

- 开通账号前，校验合作方存在（Factory/Supplier）
- partnerType 决定校验哪个 Repository

---

## ADDED Requirements

### Requirement: 协同账号实体

系统 SHALL 提供 CollaboratorAccount 实体用于存储协同账号信息。

#### Scenario: 创建协同账号实体
- **WHEN** 系统创建 CollaboratorAccount 实体
- **THEN** 实体包含 partnerId、partnerType、username、password、status 字段
- **AND** 实体继承 AbstractDomainRoot
- **AND** 表名为 sys_collaborator_account

### Requirement: 账号状态枚举

系统 SHALL 提供 AccountStatus 枚举定义账号状态。

#### Scenario: 定义账号状态
- **WHEN** 系统定义 AccountStatus 枚举
- **THEN** 枚举包含 ENABLED 和 DISABLED 两个值

### Requirement: 合作方类型枚举

系统 SHALL 提供 PartnerType 枚举定义合作方类型。

#### Scenario: 定义合作方类型
- **WHEN** 系统定义 PartnerType 枚举
- **THEN** 枚举包含 FACTORY 和 SUPPLIER 两个值

### Requirement: 开通协同账号接口

系统 SHALL 提供开通协同账号的 REST 接口。

#### Scenario: 成功开通账号
- **WHEN** 用户调用 collaboratorAccount.create 接口
- **AND** 合作方存在且未开通账号
- **AND** 用户名唯一
- **THEN** 系统创建协同账号
- **AND** 密码使用 BCrypt 加密存储
- **AND** 状态设置为 ENABLED

#### Scenario: 合作方已开通账号
- **WHEN** 用户调用 collaboratorAccount.create 接口
- **AND** 合作方已开通账号
- **THEN** 系统返回错误"该合作方已开通协同账号"

#### Scenario: 用户名已存在
- **WHEN** 用户调用 collaboratorAccount.create 接口
- **AND** 用户名已存在
- **THEN** 系统返回错误"用户名已存在"

### Requirement: 禁用协同账号接口

系统 SHALL 提供禁用协同账号的 REST 接口。

#### Scenario: 成功禁用账号
- **WHEN** 用户调用 collaboratorAccount.disable 接口
- **AND** 账号存在
- **THEN** 系统将账号状态设置为 DISABLED

### Requirement: 重新开通协同账号接口

系统 SHALL 提供重新开通协同账号的 REST 接口。

#### Scenario: 成功重新开通
- **WHEN** 用户调用 collaboratorAccount.enable 接口
- **AND** 账号存在且状态为 DISABLED
- **THEN** 系统将账号状态设置为 ENABLED

### Requirement: 查询协同账号接口

系统 SHALL 提供按合作方查询协同账号的 REST 接口。

#### Scenario: 成功查询账号
- **WHEN** 用户调用 collaboratorAccount.getByPartner 接口
- **AND** 合作方已开通账号
- **THEN** 系统返回账号信息（不含密码）

#### Scenario: 合作方未开通账号
- **WHEN** 用户调用 collaboratorAccount.getByPartner 接口
- **AND** 合作方未开通账号
- **THEN** 系统返回空结果

### Requirement: 前端工厂管理页面增强

系统 SHALL 在工厂管理页面显示协同账号信息。

#### Scenario: 显示协同账号列
- **WHEN** 用户查看工厂列表
- **THEN** 列表显示协同账号列（用户名、状态）

#### Scenario: 显示开通账号按钮
- **WHEN** 工厂未开通协同账号
- **THEN** 操作列显示"开通账号"按钮

#### Scenario: 显示禁用/启用按钮
- **WHEN** 工厂已开通协同账号
- **THEN** 根据账号状态显示"禁用"或"重新开通"按钮

### Requirement: 开通账号弹窗

系统 SHALL 提供开通账号弹窗组件。

#### Scenario: 填写账号信息
- **WHEN** 用户点击"开通账号"按钮
- **THEN** 显示弹窗包含工厂名称、用户名、密码、确认密码字段

#### Scenario: 密码校验
- **WHEN** 用户输入密码和确认密码
- **AND** 两次密码不一致
- **THEN** 系统提示"密码不一致"

#### Scenario: 成功开通
- **WHEN** 用户填写正确信息并提交
- **THEN** 系统调用 collaboratorAccount.create 接口
- **AND** 弹窗关闭
- **AND** 列表刷新显示新账号信息