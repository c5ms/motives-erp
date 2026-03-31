# 常见问题模式

记录评审中高频出现的问题，作为快速参考。

---

## P0 常见问题

### 魔法字符串

```java
if (order.getStatus() == "DRAFT") { ... }  // ❌
if (order.getStatus() == BulkOrderStatus.DRAFT) { ... }  // ✓
```

```typescript
if (row.status === 'DRAFT') { ... }  // ❌
if (BulkOrderService.canEdit(row)) { ... }  // ✓
```

### 跨层调用

```java
@RestController
public class OrderController {
    @Autowired
    private OrderRepository repo;  // ❌ Controller 直接调用 Repository
    
    public OrderDto getById(Long id) {
        return repo.findById(id);  // ❌
    }
}
```

### Service 互调

```java
@Service
public class OrderService {
    @Autowired
    private CustomerService customerService;  // ❌ Service 调用其他 Service
}
```

---

## P1 常见问题

### 字段命名歧义

```java
private String status;  // ⚠ 什么的状态？
private OrderStatus orderStatus;  // ✓ 或直接用枚举类型
```

### 方法命名技术化

```java
public void setStatus(OrderStatus status) { ... }  // ⚠ 应表达业务意图
public void submit() { ... }  // ✓
```

### DTO 冗余字段

```java
public class OrderDto {
    private String customerName;      // ⚠ 冗余
    private String customerCode;      // ⚠ 冗余
    private CustomerVo customer;      // ✓ 嵌入 VO
}
```

---

## P2 常见问题

### 过度注释

```java
/**
 * 获取订单 ID
 * @return 订单 ID
 */
public Long getId() { return id; }  // ⚠ 无必要
```

### 冗余空值处理

```vue
<el-table-column :formatter="(row) => row.name || '-'"/>  // ⚠ 默认留空即可
<el-table-column prop="name"/>  // ✓
```

### 手写格式化

```vue
<el-table-column :formatter="(row) => formatDate(row.createdAt)"/>  // ⚠
<el-table-column :formatter="appGridFormatter.date(SystemFormats.date)"/>  // ✓
```

---

## 评审快速判断

| 看到这个 | 想到 |
|----------|------|
| `status === "DRAFT"` | 魔法字符串 → P0 |
| `Controller` 注入 `Repository` | 跨层调用 → P0 |
| `Service` 注入其他 `Service` | Service 互调 → P0 |
| 字段名 `status` | 命名歧义 → P1 |
| 方法名 `setStatus()` | 技术化命名 → P1 |
| DTO 有 `xxxName`、`xxxCode` | 冗余字段 → P1 |
| 无业务含义的注释 | 过度注释 → P2 |
| 手写 formatter | 可优化 → P2 |