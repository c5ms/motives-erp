# Controller 设计

> **应用场景**：提供 REST API、处理 HTTP 请求
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 1. 创建标准 Controller

**核心规则**：
- 只依赖 Service
- 查询用 GET，写操作用 POST
- 分页返回 `PageResult<Dto>`
- 路由命名：资源.动作 ，例如：`Xxx.query`、`Xxx.search`、`Xxx.getById`、`Xxx.save`、`Xxx.delete`

**关键示例**：
```java
@RestController
@RequiredArgsConstructor
public class MaterialPurchaseContractController {

    private final MaterialPurchaseContractService service;

    @GetMapping("MaterialPurchaseContract.query")
    public PageResult<MaterialPurchaseContractDto> query(
        @ParameterObject MaterialPurchaseContractQuery query,
        @PageableDefault(sort = "id", size = 20, direction = DESC) Pageable pageable
    ) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @PostMapping("MaterialPurchaseContract.save")
    public MaterialPurchaseContractDto save(@Valid @RequestBody MaterialPurchaseContractDto dto) {
        return service.save(dto);
    }

    @PostMapping("MaterialPurchaseContract.submit")
    public MaterialPurchaseContractDto submit(@RequestParam Long id) {
        return service.submit(id);
    }
}
```

**注意要点**：
- ✅ 只依赖 Service，不依赖 Repository/Manager/Converter
- ✅ 入参/出参均为 DTO
- ✅ 路由命名 `Xxx.query`、`Xxx.search`、`Xxx.getById`、`Xxx.save`、`Xxx.delete`