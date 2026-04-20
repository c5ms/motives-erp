# Model 设计

> **应用场景**：定义 DTO/VO/Query/Command、定义操作权限
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 1. DTO 核心规则

| 规则 | 说明 |
|------|------|
| 使用 `@Data` | 全部字段可选 |
| 外键与嵌套成对 | `xxxId` + `xxxVo` |
| `$action` 权限字段 | 只读，JSON 字段名必须是 `$action` |
| 子列表用 `List<XxxEntryDto>` | 嵌套 DTO |

```java
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "采购合同")
public class MaterialPurchaseContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractAction action;

    @Schema(description = "合同条目列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseContractEntryDto> entries;
}
```

---

## 2. VO 核心规则

| 规则 | 说明 |
|------|------|
| 只包含基本类型和枚举 | 不包含复杂对象 |
| 用于展示基本信息 | id、code、name、shortName |
| 不包含子列表 | 平层结构 |

---

## 3. Query 核心规则

| 规则 | 说明 |
|------|------|
| 仅查询条件字段 | 不包含结果字段 |
| 使用 `@Schema` 描述 | Swagger 文档 |
| 字段类型与实体一致 | 保持一致性 |

---

## 4. Command 核心规则

| 规则 | 说明 |
|------|------|
| 入参有额外校验 | `@NotNull`、`@NotBlank` |
| 字段名/类型与 DTO 不一致时使用 | 特殊入参 |

---

## 5. Action 核心规则

| 规则 | 说明 |
|------|------|
| 实现 `Action` 接口 | 统一接口 |
| 默认值 `Allow.deny()` | 禁止用 null 或 Allow.allow() |
| 字段名与前端约定一致 | camelCase |
| **序列化只输出 boolean** | `@JsonValue` 在 allow 字段 |

```java
@Getter @Setter
@Accessors(chain = true)
public class MaterialPurchaseContractAction implements Action {
    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
}
```

**序列化结果**：

```json
{
  "$action": {
    "edit": false,
    "submit": true,
    "delete": false
  }
}
```

**前端接收的是简单 boolean，不是 `{ allow: boolean }` 对象**。

---

## 6. ActionChecker 核心规则

| 规则 | 说明 |
|------|------|
| 使用 `@Component` | Spring 管理 |
| 继承 `AbstractActionChecker<实体, Action>` | 统一基类 |
| 只依赖实体状态 | 不做复杂查询 |
| 使用 `Allow.allowWhen(condition, reason)` | 条件判断 |

```java
@Component
public class MaterialPurchaseContractActionChecker 
    extends AbstractActionChecker<MaterialPurchaseContract, MaterialPurchaseContractAction> {

    @Override
    protected MaterialPurchaseContractAction doAuthorize(MaterialPurchaseContract contract) {
        MaterialPurchaseContractStatus status = contract.getStatus();

        boolean isDraftOrRevokedOrRefuse =
            status == DRAFT || status == REVOKED || status == REFUSE;

        return new MaterialPurchaseContractAction()
            .setEdit(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿可编辑"))
            .setSubmit(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿可提交"));
    }
}
```