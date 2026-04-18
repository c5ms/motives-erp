## Context

当前系统管理员判断基于 Spring Security 的 `ROLE_admin` 权限。业务需要运维人员在配置文件中设置管理员的钉钉用户ID，实现更灵活的管理员配置。

相关模块：
- `DefaultCurrentUserReader`（用户上下文构建）
- `CurrentUser.isAdmin()`（权限判断）

## Goals / Non-Goals

**Goals:**
- 配置文件新增 `app.admin.user-ids` 配置项
- `CurrentUser.isAdmin()` 判断当前用户 userId 是否在配置列表中
- 系统管理员不受采购权限限制（现有逻辑已满足）

**Non-Goals:**
- 不修改实体、数据库
- 不新增 API、前端界面
- 不移除 Spring Security `ROLE_admin` 权限判断（保留向后兼容）

## Decisions

### D1: 管理员判断采用配置文件方式

**选择：** 配置文件 `app.admin.user-ids` 定义管理员 userId 列表

**原因：**
- 运维人员可直接在配置文件中设置，无需开发干预
- 无需数据库迁移、无需修改前端
- 实现简单，维护成本低

**备选方案：**
- 应用层界面配置（需实体字段、API、前端，复杂度高）

### D2: 管理员判断逻辑

**选择：** `isAdmin() = userId in configuredAdminIds || SecurityUtils.isAdmin()`

**原因：**
- 向后兼容：现有 Security 管理员继续有效
- 灵活：两种方式均可识别管理员

## Risks / Trade-offs

| 风险 | 缓解措施 |
|------|----------|
| 配置文件泄露管理员 userId | userId 不敏感信息，且运维人员管理配置 |
| userId 配置错误 | 启动时校验配置格式，日志记录加载的管理员列表 |

## Migration Plan

1. 配置文件新增 `app.admin.user-ids` 配置项
2. 后端实现配置读取与判断逻辑
3. 无需数据迁移