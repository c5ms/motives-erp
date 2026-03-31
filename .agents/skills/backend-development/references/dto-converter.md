# DTO/Converter 设计

## DTO 约定

### 基本规则

- 一个聚合根一个 DTO 类
- 子实体（Item、Fee 等）作为内部类：`XxxDto.Item`、`XxxDto.Fee`
- 一个聚合根一个 Converter

### 字段规范

- 全部字段可选：`?`
- 外键与嵌套成对：`xxxId?: number` + `xxx?: Partial<XxxDto>`
- 关联对象统一用 `Partial` 包裹
- 子列表：`items?: Array<XxxItemDto>`

### 示例

```typescript
export interface CustomerDto {
  id?: number
  code?: string
  name?: string
  countryId?: number
  country?: Partial<CountryVo>
  items?: Array<CustomerItemDto>
}

export interface CustomerItemDto {
  id?: number
  name?: string
  quantity?: number
}
```

---

## Converter 设计

### 列表查询（toQueryResult）

**目标：** 仅返回主表字段及关联 id，**不**加载子集合。

```java
@Component
public class CustomerConverter {
    
    public CustomerDto toQueryResult(Customer entity) {
        CustomerDto dto = new CustomerDto();
        BeanUtil.copyProperties(entity, dto, "items");
        
        // entity → id
        dto.setCountryId(Optional.ofNullable(entity.getCountry())
            .map(DomainRoot::getId)
            .orElse(null));
        
        return dto;
    }
}
```

**Service 使用：**
```java
public Page<CustomerDto> query(Pageable pageable) {
    return repository.findAll(pageable)
        .map(converter::toQueryResult);
}
```

---

### 详情查看（toDto）

**目标：** 按 id 查询单条时返回完整 DTO（含子项、关联 Vo）。

```java
@Component
public class CustomerConverter {
    
    public CustomerDto toDto(Customer entity) {
        // 1. 先调 toQueryResult
        CustomerDto dto = toQueryResult(entity);
        
        // 2. 填充子项
        dto.setItems(modelMapper.map(entity.getItems(), CustomerItemDto.class));
        
        // 3. id → Vo
        enrichDetail(entity, dto);
        
        return dto;
    }
    
    private void enrichDetail(Customer entity, CustomerDto dto) {
        // id → Vo
        dto.setCountryVo(Optional.ofNullable(entity.getCountryId())
            .flatMap(countryRepo::findById)
            .map(c -> modelMapper.map(c, CountryVo.class))
            .orElse(null));
    }
}
```

**Service 使用：**
```java
public CustomerDto getById(Long id) {
    return repository.findById(id)
        .map(converter::toDto)
        .orElse(null);
}
```

---

## VO 转换工具

### BeanUtil

```java
// 单个对象
BeanUtil.copyProperties(source, TargetClass.class)

// 带忽略
BeanUtil.copyProperties(source, target, "items", "entries")

// List 批量转换
BeanUtil.copyToList(sourceList, TargetClass.class)
// 无需手写：sourceList.stream().map(x -> xxx).toList()
```

**顶层 copy 与嵌套 Vo：**
- 已对聚合根执行 `BeanUtil.copyProperties(entity, dto, ...)` 时，entity 上已加载的**嵌套关联对象**会按属性拷贝到 dto 上**同名**的 Vo 字段，**不需要**再对同一 Vo 字段单独写 `BeanUtil.copyProperties(entity.getXxx(), XxxVo.class)`，也不需要 `Optional.ofNullable(...).map(f -> BeanUtil.copyProperties(f, XxxVo.class)).orElse(null)`。
- **需要单独处理**的主要是 **id 类字段**（如 `xxxId`）：entity 侧是关联对象、dto 侧是 `Long` 等标量时，顶层 copy **不会**把 `getXxx().getId()` 填到 `xxxId`，需显式 `setXxxId(Optional.ofNullable(entity.getXxx()).map(DomainRoot::getId).orElse(null))` 等写法。（子集合、需忽略的字段等仍按各处 `copyProperties` 的 ignore 与单独 `map` 约定处理。）

```java
BeanUtil.copyProperties(entity, dto, "items");

// ❌ 多余：嵌套 Vo 已由顶层 copy 处理
dto.setProductionFactory(BeanUtil.copyProperties(entity.getProductionFactory(), FactoryVo.class));
dto.setProductionFactory(Optional.ofNullable(entity.getProductionFactory())
    .map(f -> BeanUtil.copyProperties(f, FactoryVo.class))
    .orElse(null));

// ✅ 需要：对象 -> 外键 id
dto.setProductionFactoryId(Optional.ofNullable(entity.getProductionFactory())
    .map(DomainRoot::getId)
    .orElse(null));
```

### ModelMapper

```java
// 单个对象
Target target = modelMapper.map(source, Target.class)

// List
List<Target> targets = modelMapper.map(sources, new TypeToken<List<Target>>() {}.getType())
```

---

## 转换场景总结

| 场景 | 原数据 | 目标 | 实现位置 |
|------|--------|------|----------|
| 嵌套关联 → Vo | `entity.getFactory()` | `factory`（Vo） | 顶层 `BeanUtil.copyProperties(entity, dto, ...)` 已含，**勿**再单独对同一字段 `BeanUtil` |
| entity → id | `entity.getSupplier()` | `supplierId` | `enrichIds()` |
| id → Vo | `item.getPurchaseId()` | `purchase` | `enrichDetail()` |
| 子项列表 | `items` | `ItemDto[]` | `modelMapper.map()` |

---

## Converter 依赖

Converter **可注入 Repository**（仅用于 id→Vo 查库），**不依赖 Service/Manager**：

```java
@Component
public class CustomerConverter {
    
    @Autowired
    private CountryRepository countryRepository; // ✅ 允许
    
    // ❌ 禁止
    // @Autowired
    // private CustomerService customerService;
}
```
