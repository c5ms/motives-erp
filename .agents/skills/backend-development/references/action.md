# 操作权限（Action）与前端 `$action`

## 目的

- 后端按**单条业务数据**的状态与规则，计算「编辑 / 提交 / 撤销」等操作是否允许，通过 DTO 字段 **`$action`** 下发给前端，用于控制按钮显隐、禁用与可编辑区域。
- 与 **RBAC 菜单/角色权限**不同：`$action` 是**业务状态机**（如「仅草稿可提交」），不是「有没有某菜单」。

## 分层与数据流

```mermaid
flowchart LR
  entity[DomainEntity]
  checker[XxxActionChecker]
  mgr[ActionManager]
  dto[XxxDto_$action]
  ui[Vue_buttons]
  entity --> checker
  mgr --> checker
  mgr --> dto
  dto --> ui
```

**`XxxActionChecker`** 根据领域实体状态填充 **`XxxAction`** 里各个 **`Allow`**。**`ActionManager`** 按实体类型选中对应 Checker 并返回 `XxxAction`。**Converter** 在组装 DTO 时调用 `dto.setAction(actionManager.getPermission(entity, XxxAction.class))`。DTO 里 Java 字段名一般为 `action`，通过 **`@JsonProperty("$action")`** 序列化后，前端收到的是 **`$action`**。

## 框架类（`motives-erp-service/.../framework/core/action`）

| 类 | 职责 |
|----|------|
| `Allow` | `allow()` / `deny()` / `allowWhen(condition, reason)` 等；`mustAllow()` 在 **Service** 写操作前调用，与前端展示双保险。 |
| `AbstractActionChecker<E, P>` | `E` 为领域根实体，`P` 为 `XxxAction`；实现 `doAuthorize(E)`。 |
| `ActionManager` | `getPermission(entity)` 或 `getPermission(entity, Class<T>)`；带 `Class` 的重载在找不到 Checker 时抛 `IllegalStateException`，新增实体时必须提供对应的 `*ActionChecker` 并交给 Spring 管理。 |

### JSON 与 `Allow`

`Allow` 使用 `@JsonValue` 序列化为**布尔值**，故 JSON 里 `$action.edit`、`$action.submit` 等为 `true` / `false`。**`denyReason` 不下发前端**（仅服务端 `mustAllow()` 抛业务异常时使用）。

## 业务约定（`application/actions`）

在 **`application/actions`** 包下为聚合根准备一对类型：**`XxxAction`** 实现 `Action`，用若干 **`Allow` 字段**表达「前端能点哪些、能不能改」；字段名与前端约定一致（camelCase），一个字段对应一类操作（如 `edit`、`submit`、`revoke`）。**`XxxActionChecker`** 使用 `@Component`，继承 **`AbstractActionChecker<领域实体, XxxAction>`**，在 **`doAuthorize`** 里根据状态枚举用 **`Allow.allowWhen(条件, "说明")`** 赋值。可与现有实现对照，例如 `PaymentRequestActionChecker`、`BulkOrderActionChecker`。

## DTO、Converter、Service

**DTO** 增加 `private XxxAction action`，并 **`@JsonProperty("$action")`**（只读展示可加 `@Schema(accessMode = READ_ONLY)`）。**Converter** 注入 **`ActionManager`**，在返回详情或需要带权限的查询结果里 **`setAction`**；若某条列表接口刻意做轻量查询、不需要按钮状态，可不填，与模块内既有做法一致。**Service** 里凡是对应「提交、撤销、保存」等写接口，应在执行业务逻辑前对**同一操作**取权限并调用 **`mustAllow()`**，避免仅靠前端隐藏按钮。

## 这种场景如何开发

先与前端对齐 **`$action` 下有哪些键**（每个键对应一类按钮或编辑区）。在 **`XxxAction`** 中为这些键各声明一个 **`Allow`**，默认值用 **`Allow.deny()`**。在 **`XxxActionChecker.doAuthorize`** 里只根据**当前实体状态**决定每个 `Allow` 是 `allow()` 还是 `allowWhen(...)`，不要把角色菜单权限写在这里。Converter 在把实体转成带权限的 DTO 时挂上 **`action`**；Service 在真正执行该操作的分支里对 **`getPermission` 得到的同一个 `Allow` 调 `mustAllow()`**。前端按布尔值判断（如 `!!$action?.edit`、`v-if="$action?.submit"`）；若 TypeScript 类型写成带 `allow` 字段的对象，需与实际 JSON 一致，否则容易误判。
