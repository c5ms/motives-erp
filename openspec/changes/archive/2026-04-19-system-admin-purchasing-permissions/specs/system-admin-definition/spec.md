## ADDED Requirements

### Requirement: 配置文件支持管理员用户ID列表

系统 SHALL 通过配置文件 `app.admin.user-ids` 定义系统管理员的钉钉用户ID列表。

#### Scenario: 配置文件包含管理员 userId 列表

- **WHEN** 配置文件包含 `app.admin.user-ids: ["user001", "user002"]`
- **THEN** 系统启动时加载这些 userId 作为管理员列表

#### Scenario: 配置为空或未设置

- **WHEN** 配置文件未设置 `app.admin.user-ids` 或为空列表
- **THEN** 仅通过 Spring Security `ROLE_admin` 判断管理员

### Requirement: 系统管理员判断逻辑

系统 SHALL 判断当前用户 userId 是否在配置的管理员列表中，或具有 `ROLE_admin` 权限。

#### Scenario: userId 在配置列表中被识别为管理员

- **WHEN** 当前用户 userId 在 `app.admin.user-ids` 配置列表中
- **THEN** `CurrentUser.isAdmin()` 返回 true

#### Scenario: Security 管理员被识别

- **WHEN** 用户具有 Spring Security `ROLE_admin` 权限
- **THEN** `CurrentUser.isAdmin()` 返回 true

#### Scenario: 非管理员不被误判

- **WHEN** 用户 userId 不在配置列表且无 `ROLE_admin` 权限
- **THEN** `CurrentUser.isAdmin()` 返回 false

### Requirement: 系统管理员不受采购权限限制

系统 SHALL 使系统管理员不受采购权限过滤限制。

#### Scenario: 系统管理员查询采购数据

- **WHEN** 系统管理员查询采购相关数据
- **THEN** 系统不按采购角色过滤，返回全部数据