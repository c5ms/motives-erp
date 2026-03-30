# 代码结构

后端工程 `motives-erp-service`，根包 `com.motiveschina.erp`。

## 目录结构

| 目录 | 职责 | 说明 |
|------|------|------|
| `domain/*` | 领域层 | 按限界上下文分子包（bulk、material、develop 等） |
| `application.controller` | 接口层 | REST 入口，按资源分文件 |
| `application.service` | 应用层 | 用例入口，按聚合或资源分文件 |
| `application.service.manager` | 跨聚合逻辑 | 如 DevelopManager、InventoryManager |
| `application.converter` | 转换器 | 实体↔DTO/VO 转换 |
| `application.model` | 模型类 | dto、query、vo、command |
| `framework` | 通用能力 | DomainRepository、Specifications、AssertionUtils |

## 领域层（domain）

按限界上下文分子包：

```
domain/
├── bulk/
│   ├── order/
│   │   ├── BulkOrder.java           # 聚合根
│   │   ├── BulkOrderItem.java       # 子实体
│   │   ├── BulkOrderStatus.java     # 枚举
│   │   └── BulkOrderRepository.java # Repository 接口
│   ├── shipment/
│   ├── bom/
│   └── budget/
├── material/
├── develop/
└── sys/
```

**聚合根子实体操作方法：**

```java
public class BulkOrder extends AbstractDomainRoot {
    
    @OneToMany(mappedBy = "bulkOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkOrderItem> items = new ArrayList<>();
    
    // 提供：按 ID 查找子实体
    public Optional<BulkOrderItem> findItem(Long itemId) {
        if (itemId == null) return Optional.empty();
        return items.stream().filter(item -> item.hasTheSameId(itemId)).findFirst();
    }
    
    // 提供：移除子实体
    public void removeItem(Long itemId) {
        items.removeIf(item -> item.hasTheSameId(itemId));
    }
    
    // 不提供：updateItem（破坏封装）
}
```

**Repository 继承：**
```java
public interface BulkOrderRepository extends DomainRepository<BulkOrder, Long> {
}
```

## 应用层（application）

### Service

```java
@Service
public class BulkOrderService {
    // 写方法优先
    public BulkOrderDto save(BulkOrderDto dto) { ... }
    public void delete(Long id) { ... }
    
    // 读方法其次
    public BulkOrderDto getById(Long id) { ... }
    public Page<BulkOrderDto> query(BulkOrderQuery query, Pageable pageable) { ... }
}
```

### Manager

```java
@Component
public class DevelopManager {
    // 跨聚合逻辑，入参为领域对象
    public void submit(BulkOrder order) { ... }
}
```

### Converter

```java
@Component
public class BulkOrderConverter {
    // 列表查询：排除子集合
    public BulkOrderDto toQueryResult(BulkOrder entity) { ... }
    
    // 详情查看：填充子项及 id→Vo
    public BulkOrderDto toDto(BulkOrder entity) { ... }
}
```

## 单业务一条线

```
Controller → Service → Repository/Manager
               ↓
           Converter
```

- Controller 只依赖 Service
- Service 编排 Repository/Manager
- Converter 负责实体↔DTO 转换
- Manager 处理跨聚合逻辑
