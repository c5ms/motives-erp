# Service 设计

> **应用场景**：实现业务用例、跨模块协调、事务控制、权限校验

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 注入 Repository 和 Converter | 不注入 EntityManager |
| 加载实体用 `repository.require(id)` | 自动抛异常 |
| 唯一性校验用 `AssertionUtils.must()` | 统一错误处理 |
| 新建判断用 `entity.isNew()` | 判断是否有 ID |
| Service 加 `@Transactional` | Manager 不加 |
| 权限校验调用 `mustAllow()` | 与前端 $action 同口径 |

---

## 方法顺序

查询 → 写 → 特殊业务 → 读

---

## 标准 Service 模板

```java
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerConverter converter;

    @Transactional(readOnly = true)
    public Page<CustomerDto> query(CustomerQuery query, Pageable pageable) {
        var spec = Specifications.query(Customer.class)
            .and(nonNull(query.getStatus()), (r,q,b) -> b.equal(r.get("status"), query.getStatus()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    @Transactional(rollbackFor = Exception.class)
    public CustomerDto save(CustomerDto dto) {
        AssertionUtils.must(repository.findByIdNotEqualAndCode(dto.getId(), dto.getCode()).isEmpty(), "编码已存在");

        Customer entity = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(Customer::new);

        entity.setCode(dto.getCode());
        entity.setName(dto.getName());

        if (entity.isNew()) {
            entity.setStatus(CustomerStatus.DRAFT);
        }

        return converter.toDto(repository.save(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        repository.delete(repository.require(id));
    }
}
```

---

## 含 Manager 的 Service

```java
@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository repository;
    private final MaterialPurchaseContractConverter converter;
    private final PurchaseManager manager;
    private final ActionManager actionManager;

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto submit(Long id) {
        var contract = repository.require(id);

        // 权限校验
        var permission = actionManager.getPermission(contract, MaterialPurchaseContractAction.class);
        permission.getSubmit().mustAllow();

        manager.submitContract(contract);  // Manager 可多次 save
        return converter.toDto(contract);
    }
}
```

---

## 注意要点

| ✅ 正确做法 | ❌ 错误做法 |
|-----------|-----------|
| `repository.require(id)` | `getById(id)` + 手动判空 |
| Service 加 `@Transactional` | Manager 加事务 |
| Manager 可多次 save | 循环 save() |
| 权限校验调用 `mustAllow()` | 仅靠前端隐藏按钮 |