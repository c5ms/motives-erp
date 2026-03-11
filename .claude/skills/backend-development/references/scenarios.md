# 通用业务场景

## 按 ID 加载实体

```java
// ✅ 正确
Customer customer = repository.require(id,"客户不存在");

// ❌ 错误
Customer customer = repository.getById(id);
if (customer == null) {
    throw new BusinessException("客户不存在");
}
```

---

## 判断实体 id 是否相同

```java
// ✅ 正确
if (customer.hasTheSameId(otherCustomer)) { ... }
if (customer.hasTheSameId(id)) { ... }

// ❌ 错误
if (Objects.equals(customer.getId(), otherCustomer.getId())) { ... }
```

---

## 唯一性校验

```java
// 检查编码是否唯一（排除自身）
List<Customer> existing = repository.findByIdNotEqualAndCode(id, dto.getCode());
AssertionUtils.must(existing.isEmpty(), "客户编码已存在");
```

---

## 业务校验

```java
// ✅ 方式 1
AssertionUtils.must(condition, "业务规则校验失败");

// ✅ 方式 2
if (!condition) {
    throw BusinessException.of("业务规则校验失败");
}
```

---

## 事务注解

```java
// 写操作
@Transactional(rollbackFor = Exception.class)
public CustomerDto save(CustomerDto dto) { ... }

// 只读操作
@Transactional(readOnly = true)
public CustomerDto getById(Long id) { ... }
```

---

## 单表保存

```java
@Transactional(rollbackFor = Exception.class)
public CustomerDto save(CustomerDto dto) {
    // 1. 加载或新建
    Customer customer = Optional.ofNullable(dto.getId())
        .map(repo::require)
        .orElseGet(Customer::new);
    
    // 2. 唯一性校验
    List<Customer> existing = repo.findByIdNotEqualAndCode(dto.getId(), dto.getCode());
    AssertionUtils.must(existing.isEmpty(), "客户编码已存在");
    
    // 3. 设值
    customer.setCode(dto.getCode());
    customer.setName(dto.getName());
    // ...
    
    // 4. 新建时初始化
    if (customer.isNew()) {
        customer.setNo(generateNo());
        customer.setStatus(CustomerStatus.DRAFT);
    }
    
    // 5. 保存
    return converter.toDto(repo.save(customer));
}
```

---

## 主从保存

```java
@Transactional(rollbackFor = Exception.class)
public OrderDto save(OrderDto dto) {
    // 主实体
    Order order = Optional.ofNullable(dto.getId())
        .map(repo::require)
        .orElseGet(Order::new);
    
    // 子项
    for (ItemDto itemDto : dto.getItems()) {
        OrderItem item = order.findItem(itemDto.getId())
            .orElseGet(() -> new OrderItem());
        item.setQuantity(itemDto.getQuantity());
        order.addItem(item);
    }
    
    // 整理
    order.tidy();
    
    repo.save(order);
    return converter.toDto(order);
}
```

---

## 状态变更（提交/启用/禁用）

```java
@Transactional(rollbackFor = Exception.class)
public void submit(Long id) {
    Order order = repo.require(id,"订单不存在");
    AssertionUtils.must(order.getStatus() == OrderStatus.DRAFT, "只有草稿可提交");
    order.setStatus(OrderStatus.SUBMITTED);
    repo.save(order);
}
```

**不在实体里写 submit 方法**，状态变更逻辑在 Service 层完成。

---

## 跨聚合逻辑

```java
// Service
@Transactional(rollbackFor = Exception.class)
public void submit(Long id) {
    BulkOrder order = orderRepo.require(id,"订单不存在");
    // 状态校验
    developManager.submit(order); // 跨聚合逻辑
    orderRepo.save(order);
}

// Manager
@Component
public class DevelopManager {
    public void submit(BulkOrder order) {
        // 跨聚合操作
        // 1. 检查关联
        // 2. 生成文件
        // 3. 调用外部 API
    }
}
```

**Manager 入参为领域对象，不依赖 Service。**

---

## 分页查询

```java
@Transactional(readOnly = true)
public Page<CustomerDto> query(CustomerQuery query, Pageable pageable) {
    Specification<Customer> spec = Specifications.query(Customer.class)
        .and(Customer.Fields.code, query.getCode())
        .and(Customer.Fields.name, query.getName())
        .and(Customer.Fields.status, query.getStatus())
        .getSpec();
    
    return repository.findAll(spec, pageable).map(converter::toQueryResult);
}
```

---

## 避免魔法值

```java
// ✅ 正确：使用常量
String no = DomainConstants.BIZ_CUSTOMER;
int precision = DomainConstants.DECIMAL_PRICE;
OrderStatus status = OrderStatus.DRAFT;

// ❌ 错误：魔法值
String no = "CUS";
int precision = 2;
String status = "DRAFT";
```

---

## 暴露 REST

```java
@RestController
public class CustomerController {
    
    // 读：GetMapping
    @GetMapping("customer.getById")
    public Result<CustomerDto> getById(@RequestParam Long id) {
        return Result.success(service.getById(id));
    }
    
    // 写：PostMapping
    @PostMapping("customer.save")
    public Result<CustomerDto> save(@RequestBody CustomerDto dto) {
        return Result.success(service.save(dto));
    }
    
    // 列表：返回 Page
    @GetMapping("customer.query")
    public Result<PageResult<CustomerDto>> query(CustomerQuery query, Pageable pageable) {
        return Result.success(PageResult.of(service.query(query, pageable)));
    }
}
```

**路径规范：** `资源名.动作`，如 `customer.save`、`bulkOrder.getById`
