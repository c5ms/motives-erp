# Repository 设计

## 基本规范

### 继承 DomainRepository

**基础**：继承 `DomainRepository<Entity, ID>`，自动拥有 `require`、`getById`、`save`、`delete` 等方法。

```java
public interface CustomerRepository extends DomainRepository<Customer, Long> {
    // 自定义查询方法
}
```

### 方法命名

**查询方法：** `find` + `[条件]` + `By` + `[字段]`

```java
// 简单查询
Optional<Customer> findByCode(String code);
List<Customer> findByStatus(CustomerStatus status);

// 组合条件
List<Customer> findByStatusAndCountry(CustomerStatus status, String country);

// 排除自身
Optional<Customer> findByIdNotEqualAndCode(Long id, String code);
```

---

## listAvailable 场景

下游业务选择有效的上游单据时使用。

### 命名规范

`findAvailableXxxForYxx` 格式：

```java
List<BulkOrder> findAvailableForBudget(List<BulkOrderStatus> statuses);
List<BulkOrder> findAvailableForQuotation(List<BulkOrderStatus> statuses);
```

### 状态列表

用 `List` 传入，`IN` 查询：

```java
@Query("SELECT o FROM BulkOrder o WHERE o.status IN :statuses")
List<BulkOrder> findAvailableForBudget(@Param("statuses") List<BulkOrderStatus> statuses);
```

### Service 无需过滤

Repository 方法一次性查全，过滤逻辑下沉到数据库层：

```java
// ❌ 错误：在 Service 过滤
List<BulkOrder> orders = repository.findAvailableForBudget();
List<BulkOrder> available = orders.stream()
    .filter(o -> o.getStatus() == DRAFT)
    .toList();

// ✅ 正确：Repository 过滤
List<BulkOrder> available = repository.findAvailableForBudget(
    List.of(BulkOrderStatus.DRAFT, BulkOrderStatus.PROCESSING)
);
```

---

##  Specifications 查询

### 使用 Specifications 工具

```java
public Page<Customer> query(CustomerQuery query, Pageable pageable) {
    Specification<Customer> spec = Specifications.query(Customer.class)
        .and(Customer.Fields.code, query.getCode())      // LIKE 查询
        .and(Customer.Fields.name, query.getName())      // LIKE 查询
        .and(Customer.Fields.status, query.getStatus())  // = 查询
        .and(Customer.Fields.country, query.getCountry())
        .getSpec();
    
    return repository.findAll(spec, pageable);
}
```

### 生成的 SQL

```sql
WHERE code LIKE '%:code%'
  AND name LIKE '%:name%'
  AND status = :status
  AND country = :country
```

---

## DomainRepository 方法

继承 `DomainRepository` 后自动拥有以下方法：

| 方法 | 作用 |
|------|------|
| `require(id)` | 按 ID 加载，不存在抛异常 |
| `getById(id)` | 按 ID 加载，可返回 null |
| `findAll(Spec, Pageable)` | 规格查询 + 分页 |
| `save(entity)` | 保存实体 |
| `delete(entity)` | 删除实体 |

---

## 最佳实践

### ✅ 推荐

```java
// 1. 使用 require 加载
Customer customer = repository.require(id);

// 2. 使用 Specifications 查询
Specification<Customer> spec = Specifications.query(Customer.class)
    .and("code", query.getCode())
    .getSpec();

// 3. 状态列表用 List 传入
@Query("SELECT o FROM BulkOrder o WHERE o.status IN :statuses")
List<BulkOrder> findAvailable(@Param("statuses") List<BulkOrderStatus> statuses);
```

### ❌ 避免

```java
// 1. 手动判空
Customer customer = repository.getById(id);
if (customer == null) { ... }

// 2. 手写 JPQL
@Query("SELECT c FROM Customer c WHERE c.code LIKE %:code%")

// 3. 在 Service 过滤状态
orders.stream().filter(o -> o.getStatus() == DRAFT).toList()
```
