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

---

## 复杂业务校验示例

```java
@Transactional(rollbackFor = Exception.class)
public MaterialPurchaseReceiptDto submit(Long id) {
    var receipt = materialPurchaseReceiptRepository.require(id);
    
    // 基础状态校验
    AssertionUtils.must(
        receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT 
        || receipt.getStatus() == MaterialPurchaseReceiptStatus.CANCELED, 
        "只有草稿或撤销状态可提交"
    );
    
    // 关联数据完整性校验
    AssertionUtils.must(receipt.getSupplier() != null, "收料单必须指定供应商");
    AssertionUtils.must(receipt.getMaterialCategory() != null, "收料单必须指定物料类别");
    AssertionUtils.must(receipt.getItems() != null && !receipt.getItems().isEmpty(), "收料单必须有明细");
    
    // 字段有效性校验
    AssertionUtils.must(
        receipt.getItems().stream().allMatch(item -> item.getExpectedQty() != null && item.getExpectedQty().compareTo(BigDecimal.ZERO) > 0),
        "预计数量必须大于 0"
    );
    AssertionUtils.must(
        receipt.getItems().stream().allMatch(item -> item.getReceiveQty() != null && item.getReceiveQty().compareTo(BigDecimal.ZERO) > 0),
        "每个收料批次的入库数量必须大于0"
    );
    
    // 跨实体状态校验
    for (var item : receipt.getItems()) {
        if (item.getContractEntry() != null && item.getContractEntry().isPrepareMaterial()) {
            AssertionUtils.must(item.getReceiveFactory() != null, "备料物料必须指定收料工厂");
        } else {
            AssertionUtils.must(item.getProductionMaterialRequest() != null, "大货物料必须关联产线需求");
        }
    }
    
    receipt.setStatus(MaterialPurchaseReceiptStatus.EFFECTIVE);
    materialPurchaseReceiptRepository.saveAndFlush(receipt);
    
    // 联动更新
    purchaseManager.refreshContractReceiptTotals(receipt.getContract());
    stockManager.confirmMaterialPurchaseReceipt(receipt);
    productionManager.syncMaterialRequestReceivedQty(receipt);
    
    return materialPurchaseReceiptConverter.toDto(receipt);
}
```

---

## 校验规则表格

| 校验类型 | 示例 | 说明 |
|---------|------|------|
| 基础状态校验 | `entity.getStatus() == Status.DRAFT` | 状态机前置条件 |
| 关联数据完整性 | `entity.getItems() != null && !entity.getItems().isEmpty()` | 明细完整性 |
| 字段有效性 | `entity.getItems().stream().allMatch(item -> item.getQty() != null)` | 明细字段校验 |
| 跨实体状态 | `contract.getStatus() == ContractStatus.EFFECTIVE` | 关联实体状态校验 |

---

## 典型案例

- `application/service/MaterialPurchaseReceiptService.java`（收料单提交校验）
- `application/service/MaterialPurchaseContractService.java`（合同保存校验）