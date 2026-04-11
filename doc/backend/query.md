# 查询设计

> **应用场景**：实现列表查询、搜索接口、Repository 查询方法

---

## Query 条件类

| 规则 | 说明 |
|------|------|
| 仅查询条件字段 | 不包含结果字段 |
| 使用 `@Schema` 描述 | Swagger 文档 |
| 字段类型与实体一致 | 保持一致性 |

---

## Repository 核心规则

| 规则 | 说明 |
|------|------|
| 继承 `DomainRepository<实体, Long>` | 自动拥有 require/findById/save/delete |
| 使用 `@EntityGraph` 解决 N+1 | 只包含列表行真实用到的关联 |
| 方法命名：`find` + [条件] + `By` + [字段] | JPA 命名规范 |
| 自定义查询用 `@Query` + `@Param` | 复杂查询 |

```java
@Repository
public interface MaterialPurchaseContractRepository extends DomainRepository<MaterialPurchaseContract, Long> {

    Optional<MaterialPurchaseContract> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {"supplier", "customer"})
    Page<MaterialPurchaseContract> findAll(Specification<MaterialPurchaseContract> spec, Pageable pageable);

    List<MaterialPurchaseContract> findByStatusAndSupplierId(Status status, Long supplierId);

    boolean existsByCode(String code);

    @Query("SELECT COALESCE(SUM(t.changeQty), 0) FROM StockTransaction t WHERE t.stock.id = :stockId")
    BigDecimal sumChangeQtyByStockId(@Param("stockId") Long stockId);
}
```

---

## 搜索接口

| 规则 | 说明 |
|------|------|
| Controller 用 GET + keyword | 搜索关键词 |
| Service 用多列 `or like` | no、name、shortName、code |
| 使用 `Specifications` 链式拼装 | 动态条件 |

```java
@GetMapping("MaterialPurchaseContract.search")
public PageResult<MaterialPurchaseContractDto> search(
    @RequestParam String keyword,
    @PageableDefault(sort = "id", size = 20, direction = DESC) Pageable pageable
) {
    var result = service.search(keyword, pageable);
    return PageResult.of(result.getContent(), result.getTotalElements());
}

@Transactional(readOnly = true)
public Page<MaterialPurchaseContractDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(MaterialPurchaseContract.class)
        .and((r,q,b) -> b.or(
            b.like(r.get("no").as(String.class), "%" + keyword + "%"),
            b.like(r.get("name"), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```