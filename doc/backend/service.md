# Service 设计

> **应用场景**：实现业务用例、跨模块协调、事务控制、权限校验
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 核心规则

| 规则 | ✅ 正确做法 | ❌ 错误做法 | 原因 |
|-----|-----------|-----------|------|
| Service 加事务 | Service 加 `@Transactional` | Manager 加事务 | Service 是事务边界，Manager 跨模块 |
| 加载实体 | `repository.require(id)` | `getById()` + 手动判空 | require 自动抛异常，代码简洁 |
| 唯一性校验 | `AssertionUtils.must()` | if-throw | 统一错误处理 |
| 新建判断 | `entity.isNew()` | `getId() == null` | isNew 语义清晰 |
| Manager 多次 save | Manager 可多次 save | 循环 `save()` | Manager 在 Service 事务内可多次保存 |
| 权限校验 | `mustAllow()` | 仅靠前端隐藏按钮 | 前端隐藏不能保证后端安全 |

---

## 方法顺序

查询 → 写 → 特殊业务 → 读

---

## 常规 Service 模板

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
/**
 * 采购合同服务
 * 定位：应用层业务用例
 */
@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository repository;
    private final MaterialPurchaseContractConverter converter;
    private final PurchaseManager manager;
    private final ActionManager actionManager;

    /**
     * 权限校验后提交，Manager处理跨模块协调
     */
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto submit(Long id) {
        // 步骤1：加载实体
        var contract = repository.require(id);

        // 步骤2：权限校验
        var permission = actionManager.getPermission(contract, MaterialPurchaseContractAction.class);
        permission.getSubmit().mustAllow();

        // 步骤3：调用Manager处理业务
        manager.submitContract(contract);

        return converter.toDto(contract);
    }
}
```

---

## 复杂业务校验示例（关键片段）

```java
// 基础状态校验
AssertionUtils.must(
    receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT, 
    "只有草稿可提交"
);

// 关联数据完整性校验
AssertionUtils.must(receipt.getItems() != null && !receipt.getItems().isEmpty(), "必须有明细");

// 字段有效性校验
AssertionUtils.must(
    receipt.getItems().stream().allMatch(item -> item.getQty() != null), 
    "明细数量必填"
);

// 跨实体状态校验
AssertionUtils.must(contract.getStatus() == ContractStatus.EFFECTIVE, "关联合同必须已生效");
```

---

## 典型案例

- `application/service/MaterialPurchaseReceiptService.java`（收料单提交校验）
- `application/service/MaterialPurchaseContractService.java`（合同保存校验）