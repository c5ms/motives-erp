---
name: write-controller
description: 根据当前项目 controller 包的设计模式编写或新增 Controller。在用户要求编写/新增 Controller、REST 接口或按现有风格实现 API 时使用。
---

# Controller 编写规则

根据 `motives-erp-service` 中 `com.motiveschina.erp.application.controller` 的现有实现，归纳以下规则。编写或新增 Controller 时先分析同模块或相近业务的 Controller，再按本规则实现。

## 何时使用本技能

- 用户要求新增或修改 Controller、REST 接口时
- 用户要求“按现有风格”或“按 controller 规范”实现 API 时

## 类级约定

- 使用 `@RestController`，不单独使用 `@Controller`。
- 使用 `@Tag(name = "模块中文名", description = "模块的管理接口")`（OpenAPI）。
- 使用 `@RequiredArgsConstructor` 注入依赖，不写 `@RequestMapping` 类级路径。
- 依赖：对应 `XxxService`、`XxxConverter`；若返回多种 DTO 可注入多个 Converter。

## 路径与 HTTP 方法

- 路径格式：`资源名.动作`，例如 `material.save`、`material.getById`、`supplier.query`。
- 读操作：`@GetMapping("资源名.动作")`。
- 写操作（保存、删除、提交、审核等）：`@PostMapping("资源名.动作")`。

## 方法模式

### 根据 ID 获取

- 路径：`资源名.getById`。
- 参数：`@Parameter(description = "ID") @RequestParam Long id`。
- 实现：`return xxxConverter.toDto(id);`
- 返回类型：`Optional<XxxDto>`。

### 保存（新增/更新）

- 路径：`资源名.save`。
- 参数：`@Valid @RequestBody XxxDto dto`。
- 实现：`var entity = xxxService.save(dto); return xxxConverter.toDto(entity);`
- 返回类型：`XxxDto`。

### 删除

- 路径：`资源名.delete`。
- 参数：`@Parameter(description = "ID") @RequestParam Long id`。
- 实现：`xxxService.delete(id);`
- 返回类型：`void`。

### 分页查询

- 路径：`资源名.query`。
- 参数：`@ParameterObject XxxQuery query`，`@ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable`。
- 实现：`var result = xxxService.query(query, pageable); return PageResult.of(result.getContent(), result.getTotalElements()).map(xxxConverter::toDto);`
- 返回类型：`PageResult<XxxDto>`。
- 若列表需简化 DTO，使用 `xxxConverter::toSimpleDto` 等已有方法。

### 列表查询（不分页）

- 路径：`资源名.list`。
- 参数：`@ParameterObject XxxQuery query`，`@ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort`。
- 实现：`var list = xxxService.list(query, sort); return list.stream().map(xxxConverter::toDto).toList();`
- 返回类型：`List<XxxDto>`。

### 仅 ID 即可的写操作（提交、启用、禁用、审核、撤销等）

- 路径：`资源名.动作`，如 `material.submit`、`supplier.enable`。
- 参数：`@Parameter(description = "ID") @RequestParam Long id`（或业务含义明确的参数名，如 `contractId`）。
- 实现：`var entity = xxxService.动作(id); return xxxConverter.toDto(entity);`
- 返回类型：`XxxDto` 或 `void`（按业务是否需要返回体）。

### 复杂写操作（多参数或结构化入参）

- 入参使用 Command：`@Valid @RequestBody XxxCommand command`。
- 路径：`资源名.动作`，如 `bulkShipment.create`、`purchaseSettlement.createOrder`。
- 实现：调用 `xxxService.方法(command)`，返回 DTO 时用 `xxxConverter.toDto(...)`。

### 子资源或关联操作

- 路径：`主资源.动作`，如 `purchaseContract.addItemsFromSchedules`、`bulkOrder.saveItems`。
- 参数：主键用 `@RequestParam`（如 `contractId`、`orderId`），体用 `@RequestBody`（Dto 或 `List<Long>` 等）。
- 实现：调用 Service 对应方法，再用 Converter 转成 DTO 返回。

## OpenAPI 与校验

- 每个接口方法加 `@Operation(summary = "简短中文说明")`。
- `@RequestParam` 参数加 `@Parameter(description = "参数说明")`。
- Query、Pageable、Sort 等对象参数加 `@ParameterObject`（springdoc）。
- 与前端交互的 DTO/Command 在 model 层已带 OpenAPI、Jackson、Jakarta Validation 注解；Controller 中对 Body 使用 `@Valid` 或 `@Validated`。

## 其他约束

- 只提供当前业务需要的方法，不预写“可能以后会用到”的接口。
- 查询类操作在 Controller 中通过调用 Service 的 query/list 或 Converter 的 toDto(id) 完成；写操作一律通过 Service。
- 尽量不写注释，保持方法简短；链式调用可换行。

## 示例片段

```java
@RestController
@Tag(name = "物料管理", description = "物料的管理接口")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;
    private final MaterialConverter materialConverter;

    @Operation(summary = "保存")
    @PostMapping("material.save")
    public MaterialDto save(@Valid @RequestBody MaterialDto dto) {
        var material = materialService.save(dto);
        return materialConverter.toDto(material);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("material.getById")
    public Optional<MaterialDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("material.query")
    public PageResult<MaterialDto> query(@ParameterObject MaterialQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialConverter::toDto);
    }
}
```

使用 Command 的写操作示例：

```java
@Operation(summary = "创建大货出运单")
@PostMapping("bulkShipment.create")
public BulkShipmentDto create(@Valid @RequestBody BulkShipmentCreateCommand command) {
    var shipment = bulkShipmentService.create(command);
    return bulkShipmentConverter.toDto(shipment);
}
```
