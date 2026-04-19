## Context

工厂核料单（MaterialRequest）需要临时分享给工厂外部人员确认。当前系统无临时访问机制，只能通过登录系统或人工沟通。

**约束**：
- 需要使用JWT实现临时令牌（与现有认证体系一致）
- 底层数据需通用化，支持未来扩展到其他业务对象（采购合同、生产订单等）
- 需遵循现有分层架构（domain/application/framework）
- 无需用户注册登录即可访问（匿名访问）

**相关现有代码**：
- `IdentificationToken` / `Identification`（JWT认证已有基础设施）
- `UserDetailsReader`（当前用户读取）
- `MaterialRequest` / `MaterialRequestController`（核料单领域）

## Goals / Non-Goals

**Goals**:
- 实现通用JWT链接系统，支持任意业务对象临时分享
- 可配置有效期（系统参数配置）
- 记录访问日志（便于审计）
- 初期支持核料单分享，未来扩展无需改底层模型

**Non-Goals**:
- 不替代现有认证系统（内部用户仍用钉钉登录）
- 不支持复杂权限控制（链接只有"查看"权限，无编辑）
- 不支持链接密码保护（简化实现）

## Decisions

### 1. 数据模型设计

**选择**: 创建通用 `ShareLink` 实体 + `ShareLinkAccess` 访问记录

```java
// ShareLink - 通用链接实体
@Entity
class ShareLink {
  String token;         // JWT token（唯一）
  String targetType;    // 目标对象类型（MATERIAL_REQUEST, PURCHASE_CONTRACT...）
  Long targetId;        // 目标对象ID
  Instant expireAt;     // 过期时间
  Instant createdAt;    // 创建时间
  Long createdBy;       // 创建人（内部用户ID）
  boolean active;       // 是否有效（可手动失效）
}

// ShareLinkAccess - 访问记录
@Entity  
class ShareLinkAccess {
  Long shareLinkId;     // 链接ID
  Instant accessAt;     // 访问时间
  String clientIp;      // 访问IP
  String userAgent;     // 客户端信息
}
```

**理由**:
- `targetType/targetId` 组合支持任意业务对象扩展
- 不在链接中存储业务数据（避免数据冗余）
- `ShareLinkAccess` 便于审计（谁访问过、何时访问）

**备选方案**:
- 方案B: 每种业务对象单独建表（MaterialRequestShareLink等）→ ❌ 扩展成本高
- 方案C: 在业务对象上添加linkToken字段 → ❌ 业务对象污染，耦合度高

### 2. JWT令牌结构

**选择**: 使用标准JWT Claims + 自定义字段

```json
{
  "sub": "share:link",
  "targetType": "MATERIAL_REQUEST",
  "targetId": 123,
  "exp": 1712345678,  // 过期时间戳
  "iat": 1712345678,  // 签发时间
  "jti": "uuid-xxx"   // JWT ID（对应数据库token）
}
```

**理由**:
- 标准字段便于JWT库解析
- `jti` 对应数据库记录，便于查询和失效管理
- 不存储敏感业务数据（JWT可解码）

### 3. JWT库选择

**选择**: 使用 jjwt（已有依赖）

**理由**: 项目已有JWT基础设施（IdentificationToken），保持一致性

### 4. 有效期配置

**选择**: 系统参数配置（SysParameter表）

```java
// 配置项
SHARE_LINK_DEFAULT_EXPIRE_DAYS = 7  // 默认7天
SHARE_LINK_MAX_EXPIRE_DAYS = 30     // 最大30天
```

**理由**: 
- 系统参数便于管理员调整
- 最大天数限制避免过长有效期

### 5. 访问入口设计

**选择**: `/share/{token}` 作为统一入口

```java
// Controller
@GetMapping("/share/{token}")
public Object accessByToken(@PathVariable String token) {
  // 1. 验证JWT
  // 2. 查询ShareLink记录
  // 3. 根据targetType路由到对应Controller
  // 4. 返回业务对象详情
}
```

**理由**: 
- 统一入口便于管理
- 前端URL简洁（直接分享 `/share/{token}`）
- 路由逻辑可扩展（新增targetType只需添加分支）

### 6. 鉴权策略

**选择**: 创建临时 `UserDetails`（匿名但有访问权限）

```java
// 临时用户详情
UserDetails shareUser = new UserDetails(
  userId: -2L,  // 特殊ID标识分享用户
  nick: "访客",
  permissions: Set.of("SHARE_" + targetType + "_" + targetId),
  anonymous: true
);
```

**理由**: 
- 保持现有鉴权体系（基于 UserDetails）
- 临时权限精确到单个对象（避免全局权限泄露）
- 不污染真实用户数据

## Risks / Trade-offs

### [Risk 1] JWT泄露风险

**Mitigation**: 
- JWT有效期限制（最多30天）
- 支持手动失效（active=false）
- 访问日志记录（发现异常可追溯）

### [Risk 2] 业务对象变更后链接失效

**Mitigation**: 
- 前端提示"对象可能已变更"
- 不删除ShareLink记录（历史链接保留）

### [Risk 3] 高频访问性能问题

**Mitigation**: 
- ShareLinkAccess写入异步化（不影响访问响应）
- ShareLink查询可缓存（Redis缓存token验证结果）

### [Trade-off] 不实现链接密码保护

**简化实现**: 需求不明确，初期不实现。如需可后续扩展（token + password双层验证）。

## Migration Plan

1. **Phase 1**: 基础设施（ShareLink实体、JWT服务）
2. **Phase 2**: 核料单分享（MaterialRequest集成）
3. **Phase 3**: 前端功能（链接生成、管理页面）
4. **Rollback**: 新增功能，无破坏性变更，可随时禁用

## Open Questions

无