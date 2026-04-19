# Converter 设计

> **应用场景**：实现实体↔DTO 转换、挂 $action 权限、补平外键字段
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 使用 Hutool `BeanUtil.copyProperties()` | 批量拷贝 |
| 注入 `ActionManager` | 用于挂 $action |
| 提供 `toQueryResult()` 和 `toDto()` | 列表和详情 |
| 补平 `xxxId` | 从关联对象提取 ID |
| 挂 `$action` | 使用 `getPermission(entity, XxxAction.class)` |

---

## toQueryResult（列表转换）

| 规则 | 说明 |
|------|------|
| 排除大集合 | items、entries |
| 补平外键 `xxxId` | 从关联对象提取 |
| 列表需要按钮才挂 `$action` | 减少计算 |

```java
/**
 * 采购合同转换器
 * 定位：数据转换层
 */
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractConverter {

    private final ActionManager actionManager;

    public MaterialPurchaseContractDto toQueryResult(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = new MaterialPurchaseContractDto();
        BeanUtil.copyProperties(contract, dto, MaterialPurchaseContract.Fields.entries);

        dto.setSupplierId(Optional.ofNullable(contract.getSupplier())
            .map(DomainRoot::getId)
            .orElse(null));

        dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));
        return dto;
    }
}
```

---

## toDto（详情转换）

| 规则 | 说明 |
|------|------|
| 复用 `toQueryResult()` | 基础逻辑 |
| 包含子实体列表 | 完整结构 |
| 详情必须挂 `$action` | 权限显示 |

```java
public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
    if (contract == null) return null;

    var dto = toQueryResult(contract);

    dto.setEntries(CollectionUtil.emptyIfNull(contract.getEntries())
        .stream()
        .map(this::toEntryDto)
        .toList());

    return dto;
}
```

---

## 补平外键

| 规则 | 说明 |
|------|------|
| 从关联对象提取 ID | 使用 `Optional` 避免 NPE |
| 成对出现 | `xxxId` + `xxxVo` |

```java
dto.setSupplierId(Optional.ofNullable(contract.getSupplier())
    .map(DomainRoot::getId)
    .orElse(null));

dto.setSupplier(Optional.ofNullable(contract.getSupplier())
    .map(s -> modelMapper.map(s, SupplierVo.class))
    .orElse(null));
```

---

## 挂 $action

| 规则 | 说明 |
|------|------|
| Java 字段名 `action` | 内部命名 |
| JSON 必须是 `$action` | `@JsonProperty(value = "$action")` |
| 加 `access = READ_ONLY` | 避免客户端回传 |

```java
@JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
private MaterialPurchaseContractAction action;
```

---

## 转换子实体

| 规则 | 说明 |
|------|------|
| 使用 `CollectionUtil.emptyIfNull()` | 避免 NPE |
| 子实体也需要补平外键 | 保持一致性 |
| 子实体不需要挂 `$action` | 权限在主实体 |