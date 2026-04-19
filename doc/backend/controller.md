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

**典型代码**：
```java
@RestController
@RequiredArgsConstructor
public class MaterialPurchaseContractController {

    private final MaterialPurchaseContractService service;

    // 分页查询（GET + @ParameterObject + PageResult）
    @Operation(summary = "分页查询")
    @GetMapping("MaterialPurchaseContract.query")
    public PageResult<MaterialPurchaseContractDto> query(
        @ParameterObject MaterialPurchaseContractQuery query,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = DESC) Pageable pageable
    ) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    // 搜索（GET + keyword + 小 Pageable）
    @Operation(summary = "搜索")
    @GetMapping("MaterialPurchaseContract.search")
    public PageResult<MaterialPurchaseContractDto> search(
        @Parameter(description = "搜索关键词") @RequestParam String keyword,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = DESC) Pageable pageable
    ) {
        var result = service.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    // 按ID查询（GET + @RequestParam）
    @Operation(summary = "按ID查询")
    @GetMapping("MaterialPurchaseContract.getById")
    public Optional<MaterialPurchaseContractDto> getById(
        @Parameter(description = "ID") @RequestParam Long id
    ) {
        return service.getById(id);
    }

    // 保存（POST + @RequestBody DTO）
    @Operation(summary = "保存")
    @PostMapping("MaterialPurchaseContract.save")
    public MaterialPurchaseContractDto save(@Valid @RequestBody MaterialPurchaseContractDto dto) {
        return service.save(dto);
    }

    // 删除（POST + @RequestParam id）
    @Operation(summary = "删除")
    @PostMapping("MaterialPurchaseContract.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    // 特殊业务（POST + @RequestParam id）
    @Operation(summary = "提交")
    @PostMapping("MaterialPurchaseContract.submit")
    public MaterialPurchaseContractDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }
}
```

**注意要点**：
- ✅ 只依赖 Service，不依赖 Repository/Manager/Converter
- ✅ 入参/出参均为 DTO
- ✅ 路由命名 `Xxx.query`、`Xxx.search`、`Xxx.getById`、`Xxx.save`、`Xxx.delete`