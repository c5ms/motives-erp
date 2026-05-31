# 用户组管理功能 Spec

## Why
前端缺少用户组（Group）管理页面，管理员无法对用户组进行增删改查和启用禁用操作。后端API已完整，需要补充前端管理界面。

## What Changes
- 新增 `GroupMgr.vue` 用户组管理页面，支持增删改查和启用禁用
- 在 `SystemPages.ts` 中添加页面名称常量
- 在 `AppDescriptor.ts` 中注册页面组件和菜单项
- 在 `permissions.ts` 中添加权限定义（如需要）

## Impact
- Affected specs: 无
- Affected code:
  - `src/application/view/manager/GroupMgr.vue`（新建）
  - `src/application/common/SystemPages.ts`
  - `src/application/AppDescriptor.ts`
  - `src/application/common/permissions.ts`（可能需要）

## ADDED Requirements

### Requirement: 用户组管理页面
系统应提供用户组管理页面，管理员可以管理用户组信息。

#### Scenario: 查询用户组列表
- **WHEN** 管理员进入用户组管理页面
- **THEN** 显示用户组列表，包含组编号、组名称、钉钉部门、是否启用、组类型等信息

#### Scenario: 创建用户组
- **WHEN** 管理员点击"新建"按钮，填写组编号、组名称、钉钉部门、组类型等信息并保存
- **THEN** 创建新的用户组记录，列表刷新显示新记录

#### Scenario: 编辑用户组
- **WHEN** 管理员点击用户组名称进入编辑，修改信息并保存
- **THEN** 用户组信息更新成功，列表刷新显示更新后的信息

#### Scenario: 删除用户组
- **WHEN** 管理员点击删除按钮并确认
- **THEN** 用户组被删除，列表刷新移除该记录

#### Scenario: 启用/禁用用户组
- **WHEN** 管理员在编辑页面修改"是否启用"状态并保存
- **THEN** 用户组启用状态更新

### Requirement: 用户组授权管理（已存在）
系统已提供用户组授权管理页面（UserDeptMgr.vue），管理员可以将用户添加到用户组或从用户组移除。

#### Scenario: 用户组授权已实现
- **WHEN** 管理员在用户组织架构授权页面操作
- **THEN** 可以设置用户所属的用户组（支持多选）

## MODIFIED Requirements
无

## REMOVED Requirements
无