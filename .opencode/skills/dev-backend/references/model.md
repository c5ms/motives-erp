# Model 设计

> **应用场景**：定义 DTO/VO/Query/Command、定义操作权限

---

## 1. 创建 DTO

**核心规则**：

- 使用 `@Data`（全部字段可选）
- 外键与嵌套成对：`xxxId` + `xxxVo`
- 添加 `$action` 权限字段（只读）
- 子列表用 `List<XxxEntryDto>`

**典型代码**：

```java
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "采购合同")
public class MaterialPurchaseContractDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "合同编号")
    private OrderNo no;

    // 外键与嵌套成对
    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "状态")
    private MaterialPurchaseContractStatus status;

    // 金额字段（只读）
    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    // $action 权限（只读，JSON 字段名必须是 $action）
    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseContractAction action;

    // 子列表（高级模式）
    @Valid
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "合同条目列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<MaterialPurchaseContractEntryDto> entries;
}
```

**注意要点**：

- ✅ 一个领域根实体一个 DTO 类
- ✅ 外键与嵌套成对 `supplierId` + `supplier`
- ✅ `$action` 必须是只读字段

---

## 2. 创建 VO

**核心规则**：

- 只包含原生数据类型和枚举，值对象，不包含符合对象，是一个平层的简单类，用于展示基本信息（id、code、name、shortName）
- 不包含子列表，其他VO嵌套

**典型代码**：

```java
@Data
@Schema(description = "供应商简单信息")
public class SupplierVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "供应商编码")
    private String code;

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "简称")
    private String shortName;

    // ...其他基本属性
}
```

---

## 3. 创建 Query

**核心规则**：

- 仅查询条件字段
- 使用 `@Schema` 描述
- 字段类型与实体一致

**典型代码**：

```java
@Data
@Schema(description = "采购合同查询条件")
public class MaterialPurchaseContractQuery {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料大类")
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Schema(description = "合同状态")
    private MaterialPurchaseContractStatus status;

    @Schema(description = "合同编号")
    private String no;
}
```

---

## 4. 创建 Command

**核心规则**：

- 入参有额外校验规则（`@NotNull`、`@NotBlank`）
- 字段名/类型与 DTO 不一致时使用

**典型代码**：

```java
@Data
@Schema(description = "采购合同条款更新命令")
public class MaterialPurchaseContractUpdateClauseCommand {

    @Schema(description = "条款ID")
    @NotNull(message = "条款ID不能为空")
    private Long clauseId;

    @Schema(description = "条款内容")
    @NotBlank(message = "条款内容不能为空")
    private String clauseContent;
}
```

---

## 5. 定义 Action

**核心规则**：

- 实现 `Action` 接口
- 默认值 `Allow.deny()`
- 字段名与前端约定一致（camelCase）
- **序列化机制**：`Allow` 有 `@JsonValue` 在 `allow` 字段上，序列化时只输出 boolean 值

**典型代码**：

```java
@Getter
@Setter
@Accessors(chain = true)
public class MaterialPurchaseContractAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow review = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow regenerateContract = Allow.deny();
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

**注意要点**：

- ✅ 前端接收的是简单 boolean，不是 `{ allow: boolean, denyReason?: string }` 对象
- ✅ `denyReason` 在后端用于校验失败时抛异常，不传递给前端
- ❌ 前端 DTO 不要写成 `edit?: { allow: boolean }`

---

## 6. 实现 ActionChecker

**核心规则**：

- 使用 `@Component`
- 继承 `AbstractActionChecker<领域实体, XxxAction>`
- 实现 `doAuthorize()` 方法
- 只依赖实体状态，不做复杂查询

**典型代码**：

```java
@Component
public class MaterialPurchaseContractActionChecker extends AbstractActionChecker<MaterialPurchaseContract, MaterialPurchaseContractAction> {

    @Override
    protected MaterialPurchaseContractAction doAuthorize(MaterialPurchaseContract contract) {
        MaterialPurchaseContractStatus status = contract.getStatus();

        boolean isDraftOrRevokedOrRefuse =
            status == MaterialPurchaseContractStatus.DRAFT ||
            status == MaterialPurchaseContractStatus.REVOKED ||
            status == MaterialPurchaseContractStatus.REFUSE;

        boolean isEffective = status == MaterialPurchaseContractStatus.EFFECTIVE;

        return new MaterialPurchaseContractAction()
            .setEdit(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可编辑"))
            .setSubmit(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可提交"))
            .setDelete(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可删除"))
            .setReview(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可审核"))
            .setRevoke(Allow.allowWhen(isEffective, "只有已生效状态的合同可撤销"))
            .setRegenerateContract(Allow.allowWhen(isDraftOrRevokedOrRefuse, "只有草稿、撤销或拒绝状态的合同可重新生成"));
    }
}
```

**注意要点**：

- ✅ 一个领域根实体一个 Action 类
- ✅ 只依赖实体状态，不做复杂查询
- ❌ 禁止默认值用 `null` 或 `Allow.allow()`

