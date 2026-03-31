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

## 异常处理

### 异常分类

| 类型 | 场景 | 示例 |
|------|------|------|
| **BusinessException** | 业务规则校验失败 | "客户编码已存在"、"只有草稿可提交" |
| **ValidationException** | 输入格式校验失败 | 参数非空、格式错误、范围越界 |

### 使用方式

```java
// ✅ 业务异常
AssertionUtils.must(condition, "客户编码已存在");
// 或
throw BusinessException.of("只有草稿可提交");

// ✅ 校验异常（AssertionUtils 自动封装）
AssertionUtils.must(dto.getCode() != null, "编码不能为空");

// ❌ 避免：直接抛技术异常
throw new RuntimeException("客户不存在");
```

### 错误消息规范

- **面向用户**：描述问题，如"客户编码已存在"
- **简单明了**：不堆砌技术细节

### 异常捕获

Controller 层统一捕获：

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.fail(e.getMessage());
    }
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

## 状态变更（提交/撤销）

### 领域方法 vs 应用用例

**领域方法**（聚合根自身状态流转，写在实体中）：
- `submit()` — DRAFT → EFFECTIVE
- `revoke()` — EFFECTIVE → CANCELED/REVOKED
- `tidy()` — 整理子项、计算汇总

```java
// 实体中的领域方法
public class BulkOrder extends AbstractDomainRoot {
    
    public void submit() {
        AssertionUtils.must(this.status == BulkOrderStatus.DRAFT, "只有草稿可提交");
        this.status = BulkOrderStatus.SUBMITTED;
    }
    
    public void revoke() {
        AssertionUtils.must(this.status == BulkOrderStatus.SUBMITTED, "只有已提交可撤销");
        this.status = BulkOrderStatus.REVOKED;
    }
}
```

**应用用例**（跨聚合编排，写在 Service/Manager 中）：

```java
// Service 中调用领域方法 + 跨聚合逻辑
@Transactional(rollbackFor = Exception.class)
public void submit(Long id) {
    BulkOrder order = repo.require(id, "订单不存在");
    order.submit(); // 调用领域方法
    developManager.submit(order); // 跨聚合逻辑
    repo.save(order);
}
```

### 区分原则

| 类型 | 位置 | 职责 |
|------|------|------|
| 领域方法 | 实体中（**可选**） | 单聚合状态变更、内部校验；复杂逻辑可放 Service |
| 应用用例 | Service/Manager | 跨聚合编排、外部调用、事务边界；Manager 可选 |

---

## Action 场景（后台控制前端按钮/交互）

### 定位

Action 用于 **后台控制前端 GUI 的可操作性**，例如：

- 列表行操作按钮（提交/撤销/删除）是否可点
- 详情页「编辑」按钮是否可点、是否允许双击进入编辑（入口控制）

Action 的目标是让前端 **不写业务状态判断**，而是消费后端返回的 `$action` 来控制按钮与交互入口。

### 设计思想

- **可读性**：理论上开发人员打开某个聚合对应的 `XxxActionChecker`，就能集中看到该领域模型在**何种状态**下，各 **GUI 可操作项**（提交、删除、编辑、撤销等）是允许还是拒绝；状态与「按钮级」控制逻辑尽量收敛在这一处，便于理解与 code review。
- **分层**：`ActionChecker` 属于**应用层**对「界面可操作入口」的编排，**不包含业务校验**（例如 SKU 非空、是否已排产、关联数据是否满足提交条件等仍应在 Service 写方法里用断言/校验完成）。

### 边界（必须快、必须简单）

- **只依赖数据本身状态 + 当前用户信息**：例如单据状态、是否已撤销、当前用户是否创建人/所属部门等
- **不做复杂查询**：不引入多表 join、跨聚合扫描、统计聚合等"重计算"
- **不做数据权限/复杂设计**：Action 不是数据权限系统，不承担"看得见/看不见"的职责
- **只包含数据操作功能**：Action 仅控制数据操作按钮（edit、submit、delete、revoke 等），**不包含导航/跳转类功能**（如"去结算"、"去付款"）。导航功能由前端根据状态自行判断。

### DTO 字段定义

Action 字段必须使用 `@JsonProperty("$action")` 注解，确保 JSON 序列化时字段名为 `$action`：

```java
@JsonProperty("$action")
@Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
private XxxAction action;
```

### 分工（Action 只是 UI 入口，写操作仍要二次校验）

- Action 负责“此刻在界面上按钮能不能点/能不能进入编辑”的快速判定
- **真正的业务限制必须在写接口中再次校验**，即使 Action 放行也不能省略，例如：
  - 提交时必须绑定报价、SKU 不能为空等（依赖其它上下文/约束）
  - 撤销时检查是否已排产/已采购等（可能需要额外查询）

### 推荐实现形态（参考 `BulkOrderActionChecker`）

Action 对象实现 `Action`，字段为若干 `Allow`，默认 deny；Checker 只做快速条件判断并可携带拒绝原因：

```java
boolean isDraft = order.getStatus() == BulkOrderStatus.DRAFT;
boolean isRevoked = order.getStatus() == BulkOrderStatus.REVOKED;

var action = new BulkOrderAction();
action.setSubmit(Allow.allowWhen(isDraft || isRevoked, "只有草稿或已撤销可提交"));
action.setDelete(Allow.allowWhen(isDraft || isRevoked, "只有草稿或已撤销可删除"));
```

写操作处仍应使用权限/动作校验（或同等断言）进行最终兜底：

```java
var permission = actionManager.getPermission(order, BulkOrderAction.class);
permission.getSubmit().mustAllow();
```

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

## 跨聚合关联数据查询

当一个聚合根通过外键关联另一个聚合根时，提供专用查询方法。

### 场景

- BOM 详情页展示绑定的订单列表
- 成本单详情页展示绑定的出货单列表
- 工艺书详情页展示绑定的订单列表

### 实现方式

**1. Repository 添加查询方法**

```java
// BulkOrderRepository.java
@Query("SELECT s FROM BulkOrder s WHERE s.bom.id = :bomId")
List<BulkOrder> findByBulkBomId(@Param("bomId") Long bomId);

// BulkShipmentRepository.java
List<BulkShipment> findByCostId(Long costId);
```

**2. Service 提供 listBoundXxx 方法**

```java
// BulkBomService.java
@Transactional(readOnly = true)
public List<BulkOrderDto> listBoundOrders(Long bomId) {
    return bulkOrderRepository.findByBulkBomId(bomId).stream()
        .map(bulkOrderConverter::toDto)
        .toList();
}

// BulkShipmentCostService.java
@Transactional(readOnly = true)
public List<BulkShipmentDto> listBoundShipments(Long costId) {
    return shipmentRepository.findByCostId(costId).stream()
        .map(converter::toShipmentDto)
        .toList();
}
```

**3. Controller 暴露接口**

```java
@GetMapping("bulkBom.listBoundOrders")
public List<BulkOrderDto> listBoundOrders(@RequestParam Long bomId) {
    return service.listBoundOrders(bomId);
}
```

### 命名规范

| 方法 | 用途 |
|------|------|
| `findByXxxId` | Repository 层，按外键查询 |
| `listBoundXxx` | Service 层，返回绑定的关联数据 |
| `listAvailableXxx` | Service 层，返回可绑定的候选数据 |

### 与 findByIdWithDetails 的区别

| 方式 | 适用场景 | 特点 |
|------|----------|------|
| `findByXxxId` + `listBoundXxx` | 关联数据是独立聚合根，需要独立接口 | 解耦，可独立调用 |
| `findByIdWithDetails` | 关联数据是子实体或值对象，随主实体一起加载 | 一次请求，数据完整 |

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

---

## 汇总字段更新（事件回放）

从子表汇总数据到主表时，避免 N+1 查询，采用「一次查询 + 事件回放」模式：

```java
// ❌ 错误：N+1 查询（每个 entry 执行 5 次 SUM）
for (var entry : entries) {
    var receivedQty = repository.sumReceivedQty(entry.getId());
    var bookQty = repository.sumBookQty(entry.getId());
    // ...
    entry.applyTotals(receivedQty, bookQty, ...);
}

// ✅ 正确：一次查询 + 事件回放
var items = itemRepository.findByContractIdAndStatus(contractId, statuses);
for (var entry : entries) {
    var entryItems = items.stream()
        .filter(item -> item.getContractEntry().hasTheSameId(entry))
        .toList();
    entry.update(entryItems);
}
repository.saveAll(entries);
```

实体 `update` 方法实现：

```java
// 根据子项更新汇总字段（事件回放方式）
public void update(List<ReceiptItem> items) {
    BigDecimal receivedQty = BigDecimal.ZERO;
    BigDecimal bookQty = BigDecimal.ZERO;
    boolean hasFinal = false;

    for (var item : items) {
        receivedQty = NumberUtil.add(receivedQty, item.getReceiveQty());
        bookQty = NumberUtil.add(bookQty, item.getBookQty());
        hasFinal = BooleanUtil.or(hasFinal, item.getIsFinal());
    }

    this.receivedQty = receivedQty;
    this.bookQty = bookQty;
    this.isCompleted = hasFinal;
    this.tidy();
}
```

**要点：**
- 使用 `hasTheSameId` 判断实体关联
- 一次遍历完成多个字段聚合 + 状态判断

---

## 使用 Hutool 简化代码

Hutool 工具类自动处理 null，避免繁琐的空指针判断。

### 数字操作

```java
// ❌ 繁琐的空指针判断
BigDecimal total = BigDecimal.ZERO;
if (value != null) {
    total = total.add(value);
}

// ✅ NumberUtil 自动处理 null
BigDecimal total = NumberUtil.add(BigDecimal.ZERO, value);
BigDecimal result = NumberUtil.mul(price, quantity);
```

### 布尔操作

```java
// ❌ 繁琐的空指针判断
if (Boolean.TRUE.equals(flag)) { ... }
hasFinal = hasFinal || (flag != null && flag);

// ✅ BooleanUtil 自动处理 null
if (BooleanUtil.isTrue(flag)) { ... }
if (BooleanUtil.isFalse(flag)) { ... }
hasFinal = BooleanUtil.or(hasFinal, flag);  // 任意一个为 true 即返回 true
boolean result = BooleanUtil.toBoolean(strValue);
```

### 字符串操作

```java
// ❌ 繁琐的空指针判断
if (str != null && !str.isEmpty()) { ... }
String result = str != null ? str.trim() : "";

// ✅ StrUtil 自动处理 null
if (StrUtil.isNotEmpty(str)) { ... }
if (StrUtil.isNotBlank(str)) { ... }
String result = StrUtil.trim(str);
String result = StrUtil.emptyToDefault(str, "默认值");
```

### 集合操作

```java
// ❌ 繁琐的空指针判断
if (list != null && !list.isEmpty()) { ... }

// ✅ CollUtil 自动处理 null
if (CollUtil.isNotEmpty(list)) { ... }
if (CollUtil.isEmpty(list)) { ... }
```

### 日期操作

```java
// ✅ DateUtil 简化日期操作
Date now = DateUtil.date();
String formatted = DateUtil.format(now, "yyyy-MM-dd");
Date parsed = DateUtil.parse("2024-01-01");
```

**原则：** 优先使用 Hutool 工具类，减少手写 null 检查，代码更简洁可靠。
