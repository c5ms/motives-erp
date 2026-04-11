# API 封装规范

> **应用场景**：封装后端 API 调用

---

## 核心规则

1. **一个资源一个 API 文件**，放在 `application/api/` 目录
2. 使用 `client` 客户端（来自 `framework/util/apiClient.ts`）
3. **返回类型明确**，使用 TypeScript 泛型
4. **方法名与后端路由一致**

---

## 典型案例

**实际案例**：`application/api/supplierApi.ts`

```typescript
import client from "@/framework/util/apiClient.ts";
import type { SupplierQuery } from "@/application/model/query/SupplierQuery";
import type { SupplierDto } from "@/application/model/dto/SupplierDto";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const supplierApi = {
  query(params: SupplierQuery, page: PageQuery) {
    return client.get<PageResult<SupplierDto>>('supplier.query', {...params, ...page})
  },

  getById(id: number) {
    return client.get<SupplierDto>(`supplier.getById?id=${id}`)
  },

  save(supplier: SupplierDto) {
    return client.post<SupplierDto>('supplier.save', supplier)
  },

  delete(id: number) {
    return client.post(`supplier.delete?id=${id}`)
  },

  disable(id: number) {
    return client.post<SupplierDto>(`supplier.disable?id=${id}`)
  },

  enable(id: number) {
    return client.post<SupplierDto>(`supplier.enable?id=${id}`)
  },

  submit(id: number) {
    return client.post<SupplierDto>(`supplier.submit?id=${id}`)
  },

  search(keyword: string) {
    return client.get<PageResult<SupplierDto>>('supplier.search', { keyword: keyword || '' })
  }
};

export default supplierApi;
```

---

## 标准模板

```typescript
import client from "@/framework/util/apiClient.ts";
import type { XxxDto } from "@/application/model/dto/XxxDto";
import type { XxxQuery } from "@/application/model/query/XxxQuery";
import type { PageQuery, PageResult } from "@/framework/util/Query.ts";

const xxxApi = {
  query(params: XxxQuery, page: PageQuery) {
    return client.get<PageResult<XxxDto>>('Xxx.query', {...params, ...page})
  },

  getById(id: number) {
    return client.get<XxxDto>(`Xxx.getById?id=${id}`)
  },

  save(dto: XxxDto) {
    return client.post<XxxDto>('Xxx.save', dto)
  },

  delete(id: number) {
    return client.post(`Xxx.delete?id=${id}`)
  },

  submit(id: number) {
    return client.post<XxxDto>(`Xxx.submit?id=${id}`)
  }
};

export default xxxApi;
```

---

## 方法命名规范

| 操作 | 方法名 | HTTP 方法 | 返回类型 |
|------|--------|----------|---------|
| 查询列表 | `query` | `client.get` | `PageResult<XxxDto>` |
| 获取详情 | `getById` | `client.get` | `XxxDto` |
| 保存/更新 | `save` | `client.post` | `XxxDto` |
| 删除 | `delete` | `client.post` | `void` |
| 提交 | `submit` | `client.post` | `XxxDto` |
| 启用 | `enable` | `client.post` | `XxxDto` |
| 停用 | `disable` | `client.post` | `XxxDto` |
| 搜索 | `search` | `client.get` | `PageResult<XxxDto>` |

---

## 注意要点

- ✅ 使用 `client` 而不是 `http`
- ✅ 返回类型使用 `PageResult` 而非 `Page`
- ✅ 路由名格式：`资源名.方法名`（如 `supplier.query`）
- ✅ 参数通过 URL 传递：`?id=${id}`
- ✅ export default 导出
- ❌ 禁止在组件中直接调用 client

---

## 参考

- `framework/util/apiClient.ts`
- `application/api/supplierApi.ts`
- `application/api/customerApi.ts`