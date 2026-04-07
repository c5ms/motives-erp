# Service 设计

> **应用场景**：实现业务用例、跨模块协调、事务控制、权限校验

---

## 1. 创建简单 Service（单表 CRUD）

**核心规则**：
- 注入 `Repository` 和 `Converter`
- 方法顺序：查询 → 写 → 特殊业务 → 读
- 加载实体用 `repository.require(id)`
- 唯一性校验用 `AssertionUtils.must()`

**典型代码**：
```java
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerConverter converter;

    // 查询方法（只读事务，提高性能）
    @Transactional(readOnly = true)
    public Page<CustomerDto> query(CustomerQuery query, Pageable pageable) {
        var spec = Specifications.query(Customer.class)
            .and(nonNull(query.getStatus()), (r,q,b) -> b.equal(r.get("status"), query.getStatus()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    // 保存方法（写事务，自动回滚）
    @Transactional(rollbackFor = Exception.class)
    public CustomerDto save(CustomerDto dto) {
        // 唯一性校验（排除自身）
        AssertionUtils.must(repository.findByIdNotEqualAndCode(dto.getId(), dto.getCode()).isEmpty(), "编码已存在");

        // 加载或新建
        Customer entity = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(Customer::new);

        // 设值
        entity.setCode(dto.getCode());
        entity.setName(dto.getName());

        // 新建时初始化
        if (entity.isNew()) {
            entity.setStatus(CustomerStatus.DRAFT);
        }

        return converter.toDto(repository.save(entity));
    }

    // 删除方法（写事务，自动回滚）
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Customer entity = repository.require(id);
        repository.delete(entity);
    }
}
```

**注意要点**：
- ✅ 加载实体用 `repository.require(id)`（自动抛异常）
- ✅ 唯一性校验用 `AssertionUtils.must()`
- ✅ 新建判断用 `entity.isNew()`

---

## 2. 创建高级 Service（含 Manager）

**核心规则**：
- 注入 `Manager`（跨模块协调）
- Service 加 `@Transactional(rollbackFor = Exception.class)`
- Manager 不加事务
- Service 调用 Manager，Manager 可以多次 save

**典型代码**：
```java
@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository repository;
    private final MaterialPurchaseContractConverter converter;
    private final PurchaseManager manager;

    // 查询方法（只读事务）
    @Transactional(readOnly = true)
    public Page<MaterialPurchaseContractDto> query(MaterialPurchaseContractQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseContract.class)
            .and(nonNull(query.getSupplierId()), (r,q,b) -> b.equal(r.get("supplier").get("id"), query.getSupplierId()))
            .getSpec();
        return repository.findAll(spec, pageable).map(converter::toQueryResult);
    }

    // 保存方法（写事务，Manager 可多次 save）
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto save(MaterialPurchaseContractDto dto) {
        var contract = Optional.ofNullable(dto.getId())
            .map(repository::require)
            .orElseGet(MaterialPurchaseContract::new);

        contract.setSigningPlace(dto.getSigningPlace());

        if (contract.isNew()) {
            contract.setNo(nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_CONTRACT));
            contract.setStatus(MaterialPurchaseContractStatus.DRAFT);
        }

        repository.save(contract);
        manager.generateContractFileIfPossible(contract);  // Manager 内部可以多次 save
        return converter.toDto(contract);
    }

    // 提交方法（写事务，Manager 处理跨模块逻辑）
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto submit(Long id) {
        var contract = repository.require(id);
        manager.submitContract(contract);  // Manager 内部可以多次 save
        return converter.toDto(contract);
    }
}
```

**注意要点**：
- ✅ Service 控制事务边界
- ✅ Manager 可以多次 save
- ❌ Manager 不加 `@Transactional`

---

## 3. 权限校验

**核心规则**：
- 加载实体后调用 `mustAllow()`
- 与前端 `$action` 同口径（双保险）

**典型代码**：
```java
@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository repository;
    private final ActionManager actionManager;

    // 提交方法（权限校验，与前端 $action.submit 同口径）
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto submit(Long id) {
        var contract = repository.require(id);

        // 权限校验（与前端 $action.submit 同一口径）
        var permission = actionManager.getPermission(contract, MaterialPurchaseContractAction.class);
        permission.getSubmit().mustAllow();

        manager.submitContract(contract);
        return converter.toDto(contract);
    }
}
```

**注意要点**：
- ✅ 避免**仅靠前端隐藏按钮**
- ✅ 在 Service 真正执行业务逻辑前调用
- ✅ 与前端 `$action` 使用同一个 `Allow` 对象