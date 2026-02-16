---
name: 开发接口层
description: 根据当前项目 controller 包的设计模式编写或新增 Controller。
---

# 开发接口层

## 基本约定

- 类：`@RestController`、`@Tag(name = "模块中文名", description = "模块的管理接口")`、`@RequiredArgsConstructor`。依赖：对应 XxxService、XxxConverter。
- 路径：`资源名.动作`，如 `material.save`、`supplier.getById`、`supplier.query`。读操作用 `@GetMapping`，写操作用 `@PostMapping`。
- 方法：getById → `xxxConverter.toDto(id)` 返回 `Optional<XxxDto>`；save → `@Valid @RequestBody XxxDto dto`，`var entity = xxxService.save(dto); return xxxConverter.toDto(entity)`；delete → `xxxService.delete(id)` 无返回；分页查询 → `XxxQuery` + `Pageable`，`PageResult.of(result.getContent(), result.getTotalElements()).map(xxxConverter::toDto)`；仅 ID 的写操作（submit/enable/disable）→ `@RequestParam Long id`，调 Service 后 toDto。
- 每个方法加 `@Operation(summary = "简短中文说明")`；RequestParam 加 `@Parameter(description = "参数说明")`；Query/Pageable 加 `@ParameterObject`；Body 用 `@Valid`。只提供当前业务需要的接口，尽量不写注释。

## 场景与方案

| 场景 | 路径/参数 | 返回 |
|------|-----------|------|
| 根据 ID 获取 | `资源名.getById`，`@RequestParam Long id` | `Optional<XxxDto>` |
| 保存 | `资源名.save`，`@RequestBody XxxDto dto` | `XxxDto` |
| 删除 | `资源名.delete`，`@RequestParam Long id` | void |
| 分页查询 | `资源名.query`，XxxQuery + Pageable | `PageResult<XxxDto>` |
| 列表不分页 | `资源名.list`，XxxQuery + Sort | `List<XxxDto>` |
| 多参数写操作 | `资源名.动作`，`@RequestBody XxxCommand command` | 按业务 |

## 典型示例

```java
@RestController
@Tag(name = "供应商管理", description = "供应商的管理接口")
@RequiredArgsConstructor
public class SupplierController {
    private final SupplierService supplierService;
    private final SupplierConverter supplierConverter;

    @Operation(summary = "保存")
    @PostMapping("supplier.save")
    public SupplierDto save(@Valid @RequestBody SupplierDto dto) {
        var supplier = supplierService.save(dto);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("supplier.getById")
    public Optional<SupplierDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return supplierConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("supplier.query")
    public PageResult<SupplierDto> query(@ParameterObject SupplierQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = supplierService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(supplierConverter::toDto);
    }
}
```
