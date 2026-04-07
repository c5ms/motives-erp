# 查询设计

> **应用场景**：实现列表查询、搜索接口、Repository 查询方法

---

## 1. 创建 Query 条件类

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

## 2. 创建 Repository

**核心规则**：
- 继承 `DomainRepository<实体, Long>`
- 使用 `@EntityGraph` 解决 N+1
- 方法命名：`find` + [条件] + `By` + [字段]
- 自定义查询用 `@Query` + `@Param`

**典型代码**：
```java
@Repository
public interface MaterialPurchaseContractRepository extends DomainRepository<MaterialPurchaseContract, Long> {

    Optional<MaterialPurchaseContract> findByNo(OrderNo no);

    @EntityGraph(attributePaths = {
        MaterialPurchaseContract.Fields.supplier,
        MaterialPurchaseContract.Fields.customer
    })
    @NonNull
    Page<MaterialPurchaseContract> findAll(@Nullable Specification<MaterialPurchaseContract> spec, @NonNull Pageable pageable);

    List<MaterialPurchaseContract> findByStatusAndSupplierId(Status status, Long supplierId);

    Optional<Customer> findByIdNotEqualAndCode(Long id, String code);

    boolean existsByCode(String code);

    @Query("SELECT o FROM BulkOrder o WHERE o.status IN :statuses")
    List<BulkOrder> findAvailableForBudget(@Param("statuses") List<BulkOrderStatus> statuses);

    @Query("SELECT COALESCE(SUM(t.changeQty), 0) FROM StockTransaction t WHERE t.stock.id = :stockId")
    BigDecimal sumChangeQtyByStockId(@Param("stockId") Long stockId);
}
```

**注意要点**：
- ✅ 继承 DomainRepository 后自动拥有 require/findById/save/delete
- ✅ @EntityGraph 的 attributePaths 只包含列表行真实用到的关联
- ✅ 避免手写复杂 JPQL，优先用 Specifications

---

## 3. 实现搜索接口

**核心规则**：
- Controller 用 GET + keyword + 小 Pageable
- Service 用多列 `or like` + Specifications
- 搜索字段：no、name、shortName、code

**典型代码**：
```java
// Controller
@GetMapping("MaterialPurchaseContract.search")
public PageResult<MaterialPurchaseContractDto> search(
    @Parameter(description = "搜索关键词") @RequestParam String keyword,
    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = DESC) Pageable pageable
) {
    var result = service.search(keyword, pageable);
    return PageResult.of(result.getContent(), result.getTotalElements());
}

// Service
@Transactional(readOnly = true)
public Page<MaterialPurchaseContractDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(MaterialPurchaseContract.class)
        .and((r,q,b) -> b.or(
            b.like(r.get(MaterialPurchaseContract.Fields.no).as(String.class), "%" + keyword + "%"),
            b.like(r.get(MaterialPurchaseContract.Fields.name), "%" + keyword + "%"),
            b.like(r.get(MaterialPurchaseContract.Fields.shortName), "%" + keyword + "%"),
            b.like(r.get(MaterialPurchaseContract.Fields.code), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```

**注意要点**：
- ✅ 搜索字段选择：no（单据编号）、name（全称）、shortName（简称）、code（编码）
- ✅ 使用 `Specifications` 链式拼装查询条件