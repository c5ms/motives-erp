# API 封装（`application/api`）

按资源一个文件，方法名与后端 Controller 的映射路径一致，供 Mgr / Edit / 选择器调用。

## 固定依赖（勿抄错路径）

| 用途 | 导入 |
|------|------|
| HTTP 客户端 | `import client from "@/framework/util/apiClient.ts"` |
| 分页类型 | `import type { PageQuery, PageResult } from "@/framework/util/Query.ts"` |

**常见错误**：使用不存在的 `@/framework/api/client.ts`、`@/framework/api/PageResult.ts` 等 — 工程内只有 `framework/util/apiClient` 与 `framework/util/Query`。

DTO / Query / Command 从 `@/application/model/...` 按类型导入即可。

## 命名与导出

- 文件名：`XxxApi.ts`（camelCase，与后端资源前缀一致，如 `bulkOrder` → `bulkOrderApi.ts`）。
- 对象名：`const bulkOrderApi = { ... }`。
- **API 模块使用 `export default xxxApi`**，与全仓库现有 `customerApi`、`bulkOrderApi` 一致。  
  Skill 中「禁止 default 导出」仅针对 **`application/model` 下的 DTO / Query / Command**（须命名导出），不适用于 API 文件。

## 路由字符串

须与后端 `@GetMapping` / `@PostMapping` 的完整路径一致（通常为 `资源.动作`）：

```ts
client.get<PageResult<BulkOrderDto>>("bulkOrder.query", { ...params, ...page });
client.get<BulkOrderDto>(`bulkOrder.getById?id=${id}`);
client.post<BulkOrderDto>("bulkOrder.save", body);
client.post(`bulkOrder.delete?id=${id}`);
```

- **分页列表**：`GET`，第一个参数为路径，第二个为 **Query 条件对象与 `PageQuery` 合并**：`{ ...params, ...page }`（与 `useDataGrid` 传入的 `pagination` 对齐）。
- **简单 query 参数**：用模板字符串拼在 URL 上（`?id=`、`?orderId=`），与后端 `@RequestParam` 一致。
- **请求体**：`post` 第二参数为 body；若后端是 `@RequestBody` 的 Command，类型用对应 `XxxCommand`。

## 与后端查询接口对齐

后端为 `@GetMapping("xxx.query")` + `@ParameterObject XxxQuery` + `Pageable` 时，前端：

```ts
query(params: XxxQuery, page: PageQuery) {
  return client.get<PageResult<XxxDto>>("xxx.query", { ...params, ...page });
}
```

详见后端 Skill：`backend-development/references/query-api.md`。

## 搜索（autocomplete）

若后端提供 `xxx.search`（`keyword` + 分页），不要误用成 `xxx.query` 除非刻意复用列表接口；参考 `customerApi.search` 与 `backend-development/references/search-api.md`。

## 完整参考

复制同形态业务的 API 文件改资源名即可，例如：

- 仅列表查询：`materialRequestApi.ts`（含 `query` 等）
- 完整 CRUD + 子表：`bulkOrderApi.ts`
