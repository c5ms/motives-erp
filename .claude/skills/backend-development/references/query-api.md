# 查询 API 开发（分页列表）

与 **搜索接口**（`search-api.md`，单关键词 + 小页容）不同：**查询接口**面向管理端列表：多条件筛选、标准分页排序、返回 `PageResult<Dto>`。

下文以大货订单 `bulkOrder.query` 为范本，新模块按同一套路落地。

## 分层与职责

| 层 | 职责 |
|----|------|
| **Query 模型** | `application.model.query.XxxQuery`，仅查询条件字段 + `@Schema` |
| **Controller** | `GET` + `xxx.query`，`@ParameterObject` 绑定 Query 与 `Pageable`，组装 `PageResult` |
| **Service** | `@Transactional(readOnly = true)`，用 `Specifications` 拼 `Specification`，`repository.findAll(spec, pageable).map(converter::…)` |
| **Repository** | 若列表 DTO 需带出关联实体，对 `findAll(Specification, Pageable)` 加 `@EntityGraph`，避免 N+1 |
| **Converter** | 列表行与详情可拆分方法（如 `toQueryResult` / `toDto`），列表避免带出过重集合 |

## Controller

- 路径：`@GetMapping("模块.query")`（与前端 `client.get("模块.query", { …params, …page })` 一致）。
- 使用 `@ParameterObject BulkOrderQuery query` 与 `@ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable`。
- 返回：`PageResult.of(page.getContent(), page.getTotalElements())`，不直接返回 Spring `Page`。

## Query 类

- 位置：`application.model.query`。
- Lombok `@Data`，字段加 `@Schema(description = "…")`。
- 条件类型：字符串模糊用 `String`；外键用 `Long`；状态/枚举用领域枚举类型（如 `BulkOrderStatus`），与实体字段类型一致。

## Service 中拼 Specification

- 入口：`Specifications.query(实体.class)`，链式 `.and(是否生效, (root, q, b) -> …)`，最后 `.getSpec()`。
- **字符串条件**：`StringUtils.isNotBlank(xxx)` 为真时才 `like`，避免 `%%` 全表。
- **ID / 枚举**：`Objects.nonNull(xxx)` 为真时才 `equal`。
- **关联 ID**：`b.equal(root.get(实体.Fields.xxx).get("id"), query.getXxxId())`（注意实体侧关联属性名，如大货订单接单工厂为 `takingFactory` 对应 Query 的 `factoryId`）。
- **值对象 / 可嵌入类型**：若需 `like`，对路径 `.as(String.class)` 再 `like`（与大货订单号一致）。
- 排序与分页交给 `Pageable`，不在 Spec 里写死 `orderBy`（除非有特殊默认需求）。

示例（与大货订单实现对齐的骨架）：

```java
@Transactional(readOnly = true)
public Page<BulkOrderDto> query(BulkOrderQuery query, Pageable pageable) {
    var spec = Specifications.query(BulkOrder.class)
        .and(StringUtils.isNotBlank(query.getNo()),
            (root, q, b) -> b.like(root.get(BulkOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
        .and(StringUtils.isNotBlank(query.getPo()),
            (root, q, b) -> b.like(root.get(BulkOrder.Fields.po), "%" + query.getPo() + "%"))
        .and(Objects.nonNull(query.getCustomerId()),
            (root, q, b) -> b.equal(root.get(BulkOrder.Fields.customer).get("id"), query.getCustomerId()))
        .and(Objects.nonNull(query.getStyleId()),
            (root, q, b) -> b.equal(root.get(BulkOrder.Fields.style).get("id"), query.getStyleId()))
        .and(Objects.nonNull(query.getFactoryId()),
            (root, q, b) -> b.equal(root.get(BulkOrder.Fields.takingFactory).get("id"), query.getFactoryId()))
        .and(Objects.nonNull(query.getStatus()),
            (root, q, b) -> b.equal(root.get(BulkOrder.Fields.status), query.getStatus()))
        .getSpec();
    return bulkOrderRepository.findAll(spec, pageable).map(bulkOrderConverter::toQueryResult);
}
```

**约定**：`XxxQuery` 上出现的业务条件应在 Spec 中有对应分支；若暂不支持，不要长期保留“死字段”，避免前后端误以为已生效。

## Repository：列表加载关联

当 `toQueryResult` / DTO 映射会访问 `customer`、`style`、`bom` 等关联时，在 **Repository** 重载：

```java
@NotNull
@EntityGraph(attributePaths = { BulkOrder.Fields.customer, BulkOrder.Fields.style, /* … */ })
Page<BulkOrder> findAll(@Nullable Specification<BulkOrder> spec, @NotNull Pageable pageable);
```

`attributePaths` 只包含列表行真实用到的关联，避免图过大。

## Converter：列表 vs 详情

- **列表**：可用 `toQueryResult`：排除大集合（如明细 `items`）、补平 `xxxId`、挂 `Vo`、填 `action` 等与行展示相关的字段。
- **详情**：`toDto` 可带出完整结构（含子表等）。

参考：`BulkOrderConverter#toQueryResult` / `toDto`。

## 与搜索接口的分工

| | 查询 `xxx.query` | 搜索 `xxx.search` |
|--|------------------|-------------------|
| 用途 | 列表页筛选 | 下拉/autocomplete |
| 入参 | `XxxQuery` + `Pageable` | `keyword` + 小 `Pageable` |
| 条件 | 多字段、精确/模糊组合 | 多列 `or like` |
| 文档 | 本文 | `search-api.md` |

## 代码锚点（仓库内）

- Controller：`BulkOrderController#query`
- Query：`BulkOrderQuery`
- Service：`BulkOrderService#query`
- Repository：`BulkOrderRepository#findAll(Specification, Pageable)` + `@EntityGraph`
- Converter：`BulkOrderConverter#toQueryResult`

新增模块时复制上述链路并按实体字段改名即可。
