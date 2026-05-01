# Service 设计

> **应用场景**：实现业务用例、聚合根处理、流程编排、事务控制、权限校验
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 定位

| 层级 | DDD 定位 | 定位 | 对象 |
|------|---------|------|------|
| Service | Application Service | 聚合根处理者、流程编排 | 聚合根 |
| Manager | Domain Service | 领域经理、业务核心逻辑 | 实体 |

> **校验分工**：参见 `manager.md` → "Service 与 Manager 校验分工"章节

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
| 流程编排 | Service 协调多个 Manager | Manager 调用其他 Manager | Manager 之间隔离，Service 负责协调 |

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

## 含 Manager 的 Service（流程编排）

```java
/**
 * 成本单服务
 * 定位：Application Service，负责聚合根处理 + 流程编排
 */
@Service
@RequiredArgsConstructor
public class BulkShipmentCostService {

    private final BulkShipmentCostRepository costRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final CostManager costManager;
    private final ProfitManager profitManager;
    private final BulkCostCalculator bulkCostCalculator;  // 可直接调用辅助类

    /**
     * 成本单生效（流程编排）
     */
    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto submit(Long id) {
        var cost = costRepository.require(id);

        // Service 校验：业务触发合理性
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.DRAFT, "只有草稿可提交");
        AssertionUtils.must(!cost.getMaterialCosts().isEmpty(), "请先添加出货单");
        AssertionUtils.must(cost.hasAllExchangeRates(), "请输入所有币种的汇率");

        // 步骤1：计算FOB金额、保存出货单
        var shipments = shipmentRepository.findByShipmentCost_IdWithDetails(id);
        calculateFobAmounts(cost, shipments);
        saveShipments(shipments);

        // 步骤2：更新成本单状态
        cost.setStatus(BulkShipmentCostStatus.EFFECTIVE);
        costRepository.save(cost);

        // 步骤3：调用 CostManager
        costManager.generateSummary(cost);

        // 步骤4：调用 ProfitManager
        profitManager.generateProfitLedgers(shipments);

        // 步骤5：调用其他 Manager
        for (var shipment : shipments) {
            garmentInvoiceCounterpartManager.autoCreateIfNeeded(shipment);
        }

        return converter.toDto(cost);
    }

    /**
     * 成本单撤销（流程编排）
     */
    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentCostDto revoke(Long id) {
        var cost = costRepository.require(id);

        // Service 校验：业务触发合理性
        AssertionUtils.must(cost.getStatus() == BulkShipmentCostStatus.EFFECTIVE, "只有生效可撤销");

        var shipments = shipmentRepository.findByShipmentCost_Id(id);

        // 步骤1：前置检查
        for (var shipment : shipments) {
            garmentInvoiceCounterpartManager.checkAndDeleteDraftCounterpart(shipment);
        }

        // 步骤2：调用 CostManager
        costManager.revokeSummary(cost);

        // 步骤3：调用 ProfitManager
        for (var shipment : shipments) {
            profitManager.revokeProfitLedgers(shipment);
        }

        // 步骤4：更新成本单状态
        cost.setStatus(BulkShipmentCostStatus.DRAFT);
        costRepository.save(cost);

        return converter.toDto(cost);
    }
}
```

---

## Service 与 Manager 协作原则

| 原则 | 说明 |
|------|------|
| Service 负责"是否应该调用" | 判断业务触发合理性（状态、规则、前置条件） |
| Manager 负责"调用的是否合理" | 判断业务执行合理性（循环内判断、调度校验） |
| Service 流程编排 | 协调多个 Manager 完成完整业务流程 |
| Service 可直接调用辅助类 | 纯计算逻辑不需要 Manager 包装 |
| Manager 之间隔离 | Service 协调 Manager，Manager 不互相调用 |

---

## 复杂业务校验示例（关键片段）

```java
// Service 校验：业务触发合理性
AssertionUtils.must(
    receipt.getStatus() == MaterialPurchaseReceiptStatus.DRAFT, 
    "只有草稿可提交"
);

// Service 校验：关联数据完整性
AssertionUtils.must(receipt.getItems() != null && !receipt.getItems().isEmpty(), "必须有明细");

// Service 校验：字段有效性
AssertionUtils.must(
    receipt.getItems().stream().allMatch(item -> item.getQty() != null), 
    "明细数量必填"
);

// Service 校验：跨实体状态
AssertionUtils.must(contract.getStatus() == ContractStatus.EFFECTIVE, "关联合同必须已生效");
```

---

## 典型案例

- `application/service/BulkShipmentCostService.java`（流程编排示例）
- `application/service/MaterialPurchaseReceiptService.java`（收料单提交校验）
- `application/service/MaterialPurchaseContractService.java`（合同保存校验）