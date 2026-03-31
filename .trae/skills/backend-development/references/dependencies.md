# 依赖关系

## 依赖方向

```
稳定方向：领域 ← 应用 ← 接口
           ↑
           └── 单向依赖
```

## 调用关系

| 调用方 | 仅允许调用 | 禁止 |
|--------|------------|------|
| **Controller** | Service | Converter、Repository、Manager、infra；其它 Controller |
| **Service** | Repository、Manager、infra、Converter | Controller；其它 Service |
| **Manager** | Repository、领域实体、infra | Service、Controller、Converter；其它 Manager |
| **Converter** | 模型类（DTO/VO/实体）、BeanUtil、ModelMapper、Repository | Service、Manager |

## 核心约定

- **Controller 只依赖 Service**：入参/出参均为 DTO
- **实体↔DTO 转换在 Service 内由 Converter 完成**
- **listXxx 等列表类接口**：Service 返回 DTO/VO，Controller 直接透传

## 包结构

```
com.motiveschina.erp/
├── domain/                  # 领域层（最稳定）
│   ├── bulk/
│   ├── material/
│   └── ...
├── application/             # 应用层
│   ├── controller/          # REST 入口
│   ├── service/             # 用例入口
│   │   └── manager/         # 跨聚合逻辑
│   ├── converter/           # 实体↔DTO
│   └── model/               # DTO/Query/VO
└── framework/               # 通用能力
    ├── DomainRepository
    ├── Specifications
    └── AssertionUtils
```

## 违反示例

❌ **Controller 调用 Repository**
```java
@RestController
public class CustomerController {
    @Autowired
    private CustomerRepository repo; // ❌ 禁止
    
    public CustomerDto getById(Long id) {
        return converter.toDto(repo.findById(id)); // ❌
    }
}
```

✅ **正确：Controller 调用 Service**
```java
@RestController
public class CustomerController {
    @Autowired
    private CustomerService service; // ✅
    
    public CustomerDto getById(Long id) {
        return service.getById(id); // ✅
    }
}
```

❌ **Service 调用其它 Service**
```java
@Service
public class BulkOrderService {
    @Autowired
    private CustomerService customerService; // ❌ 禁止
}
```

✅ **建议：通过 Manager 跨聚合（不强制）**
```java
@Service
public class BulkOrderService {
    @Autowired
    private DevelopManager manager; // 可选：跨聚合逻辑
    
    public void submit(Long id) {
        BulkOrder order = repo.require(id);
        manager.submit(order); // 建议方式，简单场景也可直接在 Service 内编排
    }
}
```

> **说明**：Manager 是建议而非强制；简单跨聚合逻辑可直接在 Service 内完成。
