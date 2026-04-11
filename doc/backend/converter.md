# Converter 设计

> **应用场景**：实现实体↔DTO 转换、挂 $action 权限、补平外键字段

---

## 1. 创建 Converter 基础结构

**核心规则**：
- 使用 Hutool `BeanUtil.copyProperties()`
- 注入 `ActionManager`（用于挂 $action）
- 提供 `toQueryResult()` 和 `toDto()` 两个核心方法

**典型代码**：
```java
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractConverter {

    private final ActionManager actionManager;

    // 列表查询转换（排除大集合，补平外键）
    public MaterialPurchaseContractDto toQueryResult(MaterialPurchaseContract contract) {
        // ...
    }

    // 详情查询转换（包含完整结构）
    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        // ...
    }
}
```

---

## 2. 实现 toQueryResult（列表查询转换）

**核心规则**：
- 排除大集合（如 `items`、`entries`）
- 补平 `xxxId`（从关联对象提取 ID）
- 挂 `$action`（列表需要按钮时）

**典型代码**：
```java
public MaterialPurchaseContractDto toQueryResult(MaterialPurchaseContract contract) {
    if (contract == null) return null;

    var dto = new MaterialPurchaseContractDto();
    
    // 拷贝基本字段（排除大集合 items/entries）
    BeanUtil.copyProperties(contract, dto, MaterialPurchaseContract.Fields.entries);

    // 补平外键：从关联对象提取 ID
    dto.setSupplierId(Optional.ofNullable(contract.getSupplier())
        .map(DomainRoot::getId)
        .orElse(null));

    dto.setCustomerId(Optional.ofNullable(contract.getCustomer())
        .map(DomainRoot::getId)
        .orElse(null));

    // 挂 $action 权限（列表需要按钮时）
    dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));

    return dto;
}
```

**注意要点**：
- ✅ 排除大集合，避免加载子项
- ✅ 补平外键 `xxxId`，方便前端使用
- ✅ 列表需要按钮才挂 `$action`

---

## 3. 实现 toDto（详情查询转换）

**核心规则**：
- 包含嵌套对象（子列表）
- 挂 `$action`（详情必须）
- 调用 `toQueryResult()` 复用基础逻辑

**典型代码**：
```java
public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
    if (contract == null) return null;

    // 复用 toQueryResult 的基础逻辑
    var dto = toQueryResult(contract);

    // 包含嵌套对象：转换子实体列表
    dto.setEntries(CollectionUtil.emptyIfNull(contract.getEntries())
        .stream()
        .map(this::toEntryDto)
        .toList());

    return dto;
}

// 转换子实体
public MaterialPurchaseContractEntryDto toEntryDto(MaterialPurchaseContractEntry entry) {
    var dto = new MaterialPurchaseContractEntryDto();
    BeanUtil.copyProperties(entry, dto);

    // 补平外键
    dto.setStyleId(Optional.ofNullable(entry.getStyle())
        .map(DomainRoot::getId)
        .orElse(null));

    // 挂关联对象
    dto.setStyle(Optional.ofNullable(entry.getStyle())
        .map(s -> modelMapper.map(s, StyleVo.class))
        .orElse(null));

    return dto;
}
```

**注意要点**：
- ✅ 详情必须挂 `$action`
- ✅ 复用 `toQueryResult()` 基础逻辑
- ✅ 包含子实体列表转换

---

## 4. 补平外键字段

**核心规则**：
- 从关联对象提取 ID
- 使用 `Optional` 避免 NPE
- 成对出现：`xxxId` + `xxxVo`

**典型代码**：
```java
// 补平外键：从关联对象提取 ID
dto.setSupplierId(Optional.ofNullable(contract.getSupplier())
    .map(DomainRoot::getId)
    .orElse(null));

// 挂关联对象
dto.setSupplier(Optional.ofNullable(contract.getSupplier())
    .map(s -> modelMapper.map(s, SupplierVo.class))
    .orElse(null));
```

**注意要点**：
- ✅ 使用 `Optional` 避免 NPE
- ✅ 成对出现：`supplierId` + `supplier`

---

## 5. 挂 $action 权限

**核心规则**：
- 注入 `ActionManager`
- 使用 `getPermission(entity, XxxAction.class)`
- DTO 字段用 `@JsonProperty(value = "$action")`

**典型代码**：
```java
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractConverter {

    private final ActionManager actionManager;

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = new MaterialPurchaseContractDto();
        BeanUtil.copyProperties(contract, dto);

        // 挂 $action 权限
        dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));
        
        return dto;
    }
}

// DTO 定义
@Data
public class MaterialPurchaseContractDto {
    
    // 操作权限（JSON 字段名必须是 $action）
    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    private MaterialPurchaseContractAction action;
}
```

**注意要点**：
- ✅ Java 字段名用 `action`
- ✅ JSON 必须是 `$action`（靠 `@JsonProperty(value = "$action")`）
- ✅ 加 `access = READ_ONLY`，避免客户端回传

---

## 6. 转换子实体列表

**核心规则**：
- 使用 `CollectionUtil.emptyIfNull()` 避免 NPE
- 提供独立的子实体转换方法
- 子实体也需要补平外键

**典型代码**：
```java
// 转换子实体列表
dto.setEntries(CollectionUtil.emptyIfNull(contract.getEntries())
    .stream()
    .map(this::toEntryDto)
    .toList());

// 转换单个子实体
public MaterialPurchaseContractEntryDto toEntryDto(MaterialPurchaseContractEntry entry) {
    var dto = new MaterialPurchaseContractEntryDto();
    BeanUtil.copyProperties(entry, dto);

    // 补平外键
    dto.setStyleId(Optional.ofNullable(entry.getStyle())
        .map(DomainRoot::getId)
        .orElse(null));

    // 挂关联对象
    dto.setStyle(Optional.ofNullable(entry.getStyle())
        .map(s -> modelMapper.map(s, StyleVo.class))
        .orElse(null));

    return dto;
}
```

**注意要点**：
- ✅ 使用 `CollectionUtil.emptyIfNull()` 避免 NPE
- ✅ 子实体也需要补平外键
- ✅ 子实体不需要挂 `$action`（权限在主实体）