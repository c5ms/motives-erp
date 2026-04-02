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

**`XxxActionChecker`** 根据领域实体状态填充 **`XxxAction`** 里各个 **`Allow`**。**`ActionManager`** 按实体类型选中对应 Checker 并返回 `XxxAction`。**Converter** 在组装 DTO 时调用 `dto.setAction(actionManager.getPermission(entity, XxxAction.class))`。DTO 里 Java 字段名一般为 `action`，通过 **`@JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")`** 序列化后，前端收到的是 **`$action`**（并且避免客户端回传该字段被反序列化进来）。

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

**DTO** 增加 `private XxxAction action`，并用 **`@JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")`**（同时建议 `@Schema(accessMode = READ_ONLY)`）。**Converter** 注入 **`ActionManager`**，在返回详情或需要带权限的查询结果里 **`setAction`**；若某条列表接口刻意做轻量查询、不需要按钮状态，可不填，与模块内既有做法一致。**Service** 里凡是对应「提交、撤销、保存」等写接口，应在执行业务逻辑前对**同一操作**取权限并调用 **`mustAllow()`**，避免仅靠前端隐藏按钮。

### DTO 写法（更具体，可直接照抄）

#### 1) DTO 字段定义（`$action` + Swagger + JSON 约定）

```java
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MaterialPriceDto {

    private Long id;

    @Schema(description = "物料 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long materialId;

    @Schema(description = "生效日期（YYYY-MM-DD）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String effectiveDate;

    @Schema(description = "单价（建议 BigDecimal）", requiredMode = Schema.RequiredMode.REQUIRED)
    private java.math.BigDecimal price;

    @Schema(description = "币种（优先 SysDictionary/枚举 code）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String currency;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, description = "前端按钮/编辑区权限")
    private MaterialPriceAction action;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMaterialId() { return materialId; }
    public void setMaterialId(Long materialId) { this.materialId = materialId; }
    public String getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(String effectiveDate) { this.effectiveDate = effectiveDate; }
    public java.math.BigDecimal getPrice() { return price; }
    public void setPrice(java.math.BigDecimal price) { this.price = price; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public MaterialPriceAction getAction() { return action; }
    public void setAction(MaterialPriceAction action) { this.action = action; }
}
```

要点：
- DTO Java 字段名仍用 `action`，但 JSON 必须是 **`$action`**（靠 `@JsonProperty(..., value = "$action")`）。
- 建议加 `access = JsonProperty.Access.READ_ONLY`：避免客户端回传 `$action` 被反序列化污染后端对象。
- `@Schema(accessMode = READ_ONLY)` 让接口文档表达“前端只读字段”，避免前端误以为可回传。
- 建议 `@JsonInclude(NON_NULL)`：列表接口不下发 `$action` 时直接为 `null`，JSON 里也不会出现 `$action: null`。

#### 2) List DTO vs Detail DTO（性能与语义更清晰）

列表页一般不需要把“详情字段”和“操作权限”全带上，推荐拆两个 DTO：

```java
public class MaterialPriceListItemDto {
    private Long id;
    private Long materialId;
    private java.math.BigDecimal price;
    private String currency;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPriceAction action; // 如果列表需要按钮，就带；不需要就不填

    // getters/setters...
}

public class MaterialPriceDetailDto extends MaterialPriceDto {
    // 详情扩展字段：创建人、备注、审批信息等
}
```

约定：
- **列表需要按钮**（如行内“编辑/提交”）才填 `$action`；否则不填以减少计算与序列化。
- **详情必须填** `$action`（详情页按钮与编辑区强依赖）。

#### 3) Query DTO（“查询条件”与“写入命令”分离）

`$action` 属于“读模型”，所以 Query DTO 只放查询条件与分页，不要混入 `$action` 或写入字段。

```java
import io.swagger.v3.oas.annotations.media.Schema;

public class MaterialPriceQuery {

    @Schema(description = "物料 ID")
    private Long materialId;

    @Schema(description = "生效日期起（YYYY-MM-DD）")
    private String effectiveDateFrom;

    @Schema(description = "生效日期止（YYYY-MM-DD）")
    private String effectiveDateTo;

    @Schema(description = "页码，从 1 开始")
    private Integer pageNo;

    @Schema(description = "每页大小")
    private Integer pageSize;

    // getters/setters...
}
```

### Converter 写法（带 `$action`）

```java
@Component
public class MaterialPriceConverter {

    @Resource
    private ActionManager actionManager;

    public MaterialPriceDto toDto(MaterialPrice entity) {
        if (entity == null) return null;
        MaterialPriceDto dto = new MaterialPriceDto();
        dto.setId(entity.getId());
        dto.setMaterialId(entity.getMaterialId());
        dto.setEffectiveDate(entity.getEffectiveDate().toString());
        dto.setPrice(entity.getPrice());
        dto.setCurrency(entity.getCurrency());

        dto.setAction(actionManager.getPermission(entity, MaterialPriceAction.class));
        return dto;
    }

    public MaterialPriceListItemDto toListItemDto(MaterialPrice entity, boolean withAction) {
        if (entity == null) return null;
        MaterialPriceListItemDto dto = new MaterialPriceListItemDto();
        dto.setId(entity.getId());
        dto.setMaterialId(entity.getMaterialId());
        dto.setPrice(entity.getPrice());
        dto.setCurrency(entity.getCurrency());
        if (withAction) {
            dto.setAction(actionManager.getPermission(entity, MaterialPriceAction.class));
        }
        return dto;
    }
}
```

建议：
- `withAction` 由 Service/Controller 根据接口语义决定（“列表是否需要按钮”）。
- 仍然保留 Service 写接口里的 `mustAllow()`，不要依赖 DTO 的 `$action` 来做后端授权。

### Service 写接口（与 `$action` 同一口径的双保险）

```java
public void submit(Long id) {
    MaterialPrice entity = materialPriceRepository.getById(id);
    MaterialPriceAction permission = actionManager.getPermission(entity, MaterialPriceAction.class);
    permission.getSubmit().mustAllow(); // 与前端 $action.submit 同一口径

    // ... 执行业务提交 ...
}
```

## 这种场景如何开发

先与前端对齐 **`$action` 下有哪些键**（每个键对应一类按钮或编辑区）。在 **`XxxAction`** 中为这些键各声明一个 **`Allow`**，默认值用 **`Allow.deny()`**。在 **`XxxActionChecker.doAuthorize`** 里只根据**当前实体状态**决定每个 `Allow` 是 `allow()` 还是 `allowWhen(...)`，不要把角色菜单权限写在这里。Converter 在把实体转成带权限的 DTO 时挂上 **`action`**；Service 在真正执行该操作的分支里对 **`getPermission` 得到的同一个 `Allow` 调 `mustAllow()`**。前端按布尔值判断（如 `!!$action?.edit`、`v-if="$action?.submit"`）；若 TypeScript 类型写成带 `allow` 字段的对象，需与实际 JSON 一致，否则容易误判。
