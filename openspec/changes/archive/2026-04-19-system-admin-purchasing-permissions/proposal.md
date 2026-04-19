## Why

当前系统管理员身份由 Spring Security 的 "ROLE_admin" 权限决定，这是技术层面定义。业务需要运维人员在后台配置文件中指定管理员的钉钉用户ID，系统管理员不受采购权限限制。

## What Changes

- 新增配置项：`app.admin.user-ids` 配置管理员钉钉用户ID列表
- 修改权限判断：`CurrentUser.isAdmin()` 判断当前用户 userId 是否在配置列表中

## Capabilities

### New Capabilities

- `system-admin-config`: 通过配置文件定义系统管理员的能力

### Modified Capabilities

- `purchasing-permission-filter`: 系统管理员不受限制（当前实现已满足）

## Impact

- 后端：`application.yml` 配置文件、`DefaultCurrentUserReader` 实现
- 无需修改：实体、数据库、前端