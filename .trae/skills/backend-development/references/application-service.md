# 应用层设计

应用层位于 `application/*`，包含 Controller、Service、Manager、Converter。

## 目录结构

```
application/
├── controller/          # REST 入口
├── service/             # 用例入口
│   └── manager/         # 跨聚合逻辑（可选）
├── converter/           # 实体↔DTO/VO 转换
└── model/               # DTO/Query/VO/Command
```

---

## Service 设计

### 方法顺序

```java
@Service
public class BulkOrderService {
    // 写方法优先
    public BulkOrderDto save(BulkOrderDto dto) { ... }
    public void delete(Long id) { ... }
    public void submit(Long id) { ... }
    
    // 读方法其次
    public BulkOrderDto getById(Long id) { ... }
    public Page<BulkOrderDto> query(BulkOrderQuery query, Pageable pageable) { ... }
}
```

### 简单模式 Service

**前置条件**：已定义 `Customer` 实体、`CustomerRepository`、`CustomerConverter`、`CustomerDto`。

```java
@Service
@RequiredArgsConstructor
public class CustomerService {
    
    private final CustomerRepository repo;
    private final CustomerConverter converter;
    
    @Transactional(rollbackFor = Exception.class)
    public CustomerDto save(CustomerDto dto) {
        Customer customer = Optional.ofNullable(dto.getId())
            .map(repo::require)
            .orElseGet(Customer::new);
        
        // 唯一性校验
        List<Customer> existing = repo.findByIdNotEqualAndCode(dto.getId(), dto.getCode());
        AssertionUtils.must(existing.isEmpty(), "客户编码已存在");
        
        // 设值
        customer.setCode(dto.getCode());
        customer.setName(dto.getName());
        
        // 新建时初始化
        if (customer.isNew()) {
            customer.setNo(generateNo());
            customer.setStatus(CustomerStatus.DRAFT);
        }
        
        return converter.toDto(repo.save(customer));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Customer customer = repo.require(id);
        repo.delete(customer);
    }
}
```

### 高级模式 Service

```java
@Service
public class MaterialPurchaseContractService {
    
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto save(MaterialPurchaseContractDto dto) {
        MaterialPurchaseContract contract = Optional.ofNullable(dto.getId())
            .map(repo::require)
            .orElseGet(MaterialPurchaseContract::new);
        
        // 子项处理
        for (var itemDto : dto.getItems()) {
            var item = contract.findItem(itemDto.getId())
                .orElseGet(MaterialPurchaseContractItem::new);
            item.setQuantity(itemDto.getQuantity());
            contract.addItem(item);
        }
        
        contract.tidy();
        return converter.toDto(repo.save(contract));
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long id) {
        MaterialPurchaseContract contract = repo.require(id);
        // 状态校验
        manager.submit(contract); // 跨聚合逻辑
        repo.save(contract);
    }
}
```

---

## Manager 设计

### 职责

Manager 处理跨聚合协调逻辑，入参为领域对象。

```java
@Component
public class DevelopManager {
    
    @Autowired
    private BulkOrderRepository bulkOrderRepository;
    @Autowired
    private ProductionScheduleRepository scheduleRepository;
    
    public void submit(BulkOrder order) {
        // 跨聚合操作
        order.submit();
        var schedules = scheduleRepository.findByOrderId(order.getId());
        for (var schedule : schedules) {
            schedule.linkOrder(order);
        }
    }
}
```

---

## 何时抽取 Manager

### 判断标准（基于职责）

| 标准 | 说明 |
|------|------|
| **跨聚合协调** | 涉及 ≥2 个聚合的 Repository（查询或更新） |
| **有价值封装** | 复杂到需要独立封装，或有多处复用价值 |

**两条都命中 → 抽取 Manager**

### 反例（不需要 Manager）

```java
// ❌ 只涉及一个 Repository，不跨聚合
private void validateUniqueCode(Customer customer, String code) {
    var existing = customerRepository.findByIdNotEqualAndCode(customer.getId(), code);
    AssertionUtils.must(existing.isEmpty(), "编码已存在");
}
// → 留在 Service 内

// ❌ 虽然跨聚合，但只有 3 行，过度抽取
private void linkOrder(Shipment shipment, Long orderId) {
    var order = orderRepository.require(orderId);
    shipment.setOrder(order);
}
// → 留在 Service 内

// ❌ 简单转发，没有协调逻辑
private BigDecimal getTotalAmount(Long paymentRequestId) {
    return paymentRequestRepository.require(paymentRequestId).getTotalAmount();
}
// → 留在 Service 内
```

### 正例（需要 Manager）

```java
// ✅ 跨聚合 + 汇总计算（有协调逻辑）
@Component
public class PaymentRequestManager {
    
    @Autowired
    private MaterialSettlementRepository materialSettlementRepository;
    @Autowired
    private ProductionSettlementRepository productionSettlementRepository;
    
    public void recalculateTotalAmount(PaymentRequest paymentRequest) {
        var materialSettlements = materialSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        var productionSettlements = productionSettlementRepository.findByPaymentRequestId(paymentRequest.getId());
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (var s : materialSettlements) {
            totalAmount = NumberUtil.add(totalAmount, s.getTotalAmount());
        }
        for (var s : productionSettlements) {
            totalAmount = NumberUtil.add(totalAmount, s.getTotalAmount());
        }
        
        paymentRequest.setTotalAmount(totalAmount);
    }
}

// ✅ 跨聚合 + 状态联动（提交 A 时同步更新 B）
@Component
public class DevelopManager {
    
    public void submitOrder(BulkOrder order) {
        order.submit();
        var schedules = scheduleRepository.findByOrderId(order.getId());
        for (var schedule : schedules) {
            schedule.linkOrder(order);
        }
    }
}
```

### 不要过度抽取

- 只涉及一个 Repository 的方法留在 Service 内
- 过短的方法（3-5 行）抽取会增加间接层，得不偿失
- 简单转发/单行调用不需要 Manager

---

## Converter 设计

详见 `dto-converter.md`。

```java
@Component
public class BulkOrderConverter {
    
    public BulkOrderDto toQueryResult(BulkOrder entity) { ... }
    
    public BulkOrderDto toDto(BulkOrder entity) { ... }
}
```

---

## Controller 设计

Controller 只依赖 Service，入参/出参均为 DTO。

详见 `dependencies.md`。