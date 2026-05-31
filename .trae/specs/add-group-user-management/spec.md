# 用户组用户管理功能 Spec

## Why
当前用户组管理页面（GroupMgr）只能管理组本身的信息，无法直接管理组下的用户。用户需要通过单独的 UserDeptMgr 页面来授权用户到组，操作分散且不直观。需要将用户组授权功能整合到 GroupMgr 页面中，并删除冗余的 UserDeptMgr 页面。

## What Changes
- **BREAKING** 删除 UserDeptMgr 前端页面及相关注册
- **BREAKING** 删除 UserDeptController 后端接口（保留 UserDeptService 和 UserGroupRepository 用于新接口）
- 在 GroupMgr.vue 中添加用户管理功能（查看组下用户、添加用户、移除用户）
- 新增后端接口：查询组下用户、查询可添加用户、添加用户到组、从组移除用户

## Impact
- Affected specs: add-group-management（用户组管理基础功能）
- Affected code:
  - 前端：`UserDeptMgr.vue`（删除）、`GroupMgr.vue`（扩展）、`userDeptApi.ts`（删除）、`AppDescriptor.ts`（移除菜单）
  - 后端：`UserDeptController.java`（删除）、`GroupController.java`（新增接口）、`GroupService.java`（新增方法）

## ADDED Requirements

### Requirement: 用户组用户管理
系统应允许管理员在用户组管理页面直接管理组下的用户。

#### Scenario: 查看组下用户
- **WHEN** 管理员在用户组列表点击"管理用户"按钮
- **THEN** 显示该组下所有用户的列表

#### Scenario: 添加用户到组
- **WHEN** 管理员选择可添加的用户并确认
- **THEN** 用户被添加到该组，组下用户列表刷新

#### Scenario: 从组移除用户
- **WHEN** 管理员点击移除用户按钮并确认
- **THEN** 用户从该组移除，组下用户列表刷新

### Requirement: 后端接口
系统应提供用户组用户管理的后端接口。

#### Scenario: 查询组下用户
- **WHEN** 调用 `group.listUsers` 接口，传入 groupId
- **THEN** 返回该组下所有用户列表

#### Scenario: 查询可添加用户
- **WHEN** 调用 `group.listAvailableUsers` 接口，传入 groupId 和搜索条件
- **THEN** 返回可添加到该组的用户列表（排除已在组中的用户）

#### Scenario: 添加用户到组
- **WHEN** 调用 `group.addUser` 接口，传入 groupId 和 userId
- **THEN** 用户被添加到组

#### Scenario: 从组移除用户
- **WHEN** 调用 `group.removeUser` 接口，传入 groupId 和 userId
- **THEN** 用户从组移除

## REMOVED Requirements

### Requirement: UserDeptMgr 页面
**Reason**: 功能已整合到 GroupMgr 页面，避免操作分散
**Migration**: 用户组授权操作迁移到 GroupMgr 页面的"管理用户"功能

### Requirement: UserDeptController 接口
**Reason**: 接口设计不合理（从用户角度管理组），改为从组角度管理用户
**Migration**: 使用新的 GroupController 接口（group.listUsers、group.addUser、group.removeUser）