# 数据层

> **解决场景**：数据层开发（API封装、DTO定义、表格列格式化、字典规范）

---

# API 封装规范

> **应用场景**：封装后端 API 调用

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 一个资源一个 API 文件 | 放在 `application/api/` 目录 |
| 使用 `client` 客户端 | 来自 `framework/util/apiClient.ts` |
| 返回类型明确 | 使用 TypeScript 泛型 |
| 方法名与后端路由一致 | 格式：`资源名.方法名` |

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

## 注意要点

- ✅ 使用 `client` 而不是 `http`
- ✅ 返回类型使用 `PageResult` 而非 `Page`
- ✅ 参数通过 URL 传递：`?id=${id}`
- ✅ export default 导出
- ❌ 禁止在组件中直接调用 client

---

# DTO 定义规范

> **应用场景**：定义前端 DTO 接口类型

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 一个聚合根一个 DTO 文件 | 放在 `application/model/dto/XxxDto.ts` |
| 全部字段可选 | 使用 `?` |
| 外键与嵌套成对 | `xxxId?: number` + `xxx?: Partial<XxxDto>` |
| 禁止创建独立 Vo 文件 | 前端不需要 `XxxVo.ts`，用 `Partial<XxxDto>` |
| `$action` 字段名固定 | 与后端 `@JsonProperty(value = "$action")` 对应 |
| `$action` 是简单 boolean | 不是 `{ allow: boolean }` 对象 |

---

## $action 字段规范

```typescript
// ✅ 正确写法
$action?: {
  edit?: boolean;        // 简单 boolean
  submit?: boolean;
  delete?: boolean;
  revoke?: boolean;
};

// ❌ 错误写法
$action?: {
  edit?: { allow: boolean; denyReason?: string };  // 多了一层嵌套
};
```

**原因**：后端 `Allow.java` 有 `@JsonValue` 注解，序列化时只输出 boolean。

---

## 外键与嵌套规范

```typescript
// ✅ 成对出现
supplierId?: number;
supplier?: Partial<SupplierDto>;

customerId?: number;
customer?: Partial<CustomerDto>;
```

---

## 枚举字段

使用字符串类型：

```typescript
status?: string;            // 后端枚举序列化为字符串
testType?: string;          // MaterialTestType 枚举
```

---

## 子列表

```typescript
entries?: Array<MaterialPurchaseContractEntryDto>;
items?: Array<BulkOrderItemDto>;
```

---

## 常见错误

| 错误 | 正确 |
|------|------|
| `$action?: { edit?: { allow: boolean } }` | `$action?: { edit?: boolean }` |
| `supplier?: SupplierDto` | `supplier?: Partial<SupplierDto>` |
| `status?: MaterialTestRequestStatus` | `status?: string` |

---

# 表格列格式化

> **应用场景**：列表页表格列渲染、格式化

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 禁止手写格式化函数 | 使用 `appGridFormatter` |
| 列表空值默认留空 | 不要批量加 `-` 占位符 |
| 关联对象用 prop 路径 | `prop="customer.shortName"` |

---

## appGridFormatter 方法速查

### 链接与导航

| 方法 | 用途 | 示例 |
|------|------|------|
| `link(handler)` | 可点击链接 | `:formatter="appGridFormatter.link(handleOpen)"` |

### 字典与状态

| 方法 | 用途 | 示例 |
|------|------|------|
| `dict(dictionary)` | 字典渲染 | `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"` |
| `yesOrNo()` | 是/否标签 | `:formatter="appGridFormatter.yesOrNo()"` |
| `onTrue(label, type?)` | 布尔标签 | `:formatter="appGridFormatter.onTrue('已审核', 'success')"` |

### 日期与时间

| 方法 | 用途 | 示例 |
|------|------|------|
| `date(format)` | 日期格式化 | `:formatter="appGridFormatter.date()"` |
| `timeAge()` | 相对时间 | `:formatter="appGridFormatter.timeAge()"` |

### 数字与金额

| 方法 | 用途 | 示例 |
|------|------|------|
| `number(digits?)` | 数字格式化 | `:formatter="appGridFormatter.number(2)"` |
| `percent(digits?)` | 百分比 | `:formatter="appGridFormatter.percent()"` |
| `money()` | 金额（固定币种） | `:formatter="appGridFormatter.money()"` |
| `moneyFromRow(getCurrency)` | 金额（动态币种） | `:formatter="appGridFormatter.moneyFromRow((row) => row.currency)"` |

### 文本处理

| 方法 | 用途 | 示例 |
|------|------|------|
| `prefix(text)` | 添加前缀 | `:formatter="appGridFormatter.prefix('¥')"` |
| `suffix(text)` | 添加后缀 | `:formatter="appGridFormatter.suffix('%')"` |
| `array(splitter?)` | 数组显示 | `:formatter="appGridFormatter.array(', ')"` |
| `onEmpty(label)` | 空值显示 | `:formatter="appGridFormatter.onEmpty('暂无')"` |

---

## 关联对象显示

```vue
<!-- ✅ 正确：prop 路径 -->
<el-table-column label="客户" prop="customer.shortName"/>

<!-- ❌ 错误：手写 formatter -->
<el-table-column label="客户" :formatter="row => row.customer?.shortName"/>
```

---

## 空值处理规则

| 场景 | 做法 |
|------|------|
| 默认情况 | 空就空着，不加占位符 |
| 需求明确要求 | `appGridFormatter.onEmpty('暂无')` 或 `dict(..., '未设置')` |
| **禁止** | `|| '-'` 或 `?? '-'` 批量加占位符 |

---

## 常见错误

| ❌ 错误做法 | ✅ 正确做法 |
|-----------|-----------|
| 手写 formatter | `appGridFormatter.dict(...)` |
| 金额列无格式化 | `appGridFormatter.money()` |
| 魔法字符串比较状态 | `row.$action?.edit` |
| 批量加 `-` 占位符 | 空就空着 |

---

## 布尔列格式化对比

| 方法 | 适用场景 | 示例 | 显示效果 |
|------|---------|------|---------|
| `onTrue('是', 'success')` | 单一布尔值，成功状态显示绿色标签 | `:formatter="appGridFormatter.onTrue('是', 'success')"` | true → 绿色标签"是"，false → 空 |
| `onTrue('需要', 'success')` | 单一布尔值，需要状态显示标签 | `:formatter="appGridFormatter.onTrue('需要', 'success')"` | true → 绿色标签"需要"，false → 空 |
| `yesOrNo('是', '否')` | 单一布尔值，是/否二选一都显示 | `:formatter="appGridFormatter.yesOrNo()"` | true → "是"，false → "否" |
| checkbox | 可编辑布尔值，需要交互 | `<el-checkbox v-model="row.isBulk"/>` | 可勾选的复选框 |
| v-if 条件渲染 | 不同状态显示不同内容 | `<app-tag v-if="row.isSpecial">特殊</app-tag>` | true → 显示标签，false → 不显示 |

**选择标准**：

| 判断条件 | 推荐方法 |
|---------|---------|
| 只有 true 需要显示标签，false 空着 | `onTrue('标签', 'success')` |
| true/false 都需要显示文字 | `yesOrNo()` |
| 需要用户勾选交互 | checkbox |
| 不同状态显示不同组件 | v-if 条件渲染 |

---

# 字典规范（BizDictionary vs SysDictionary）

> **应用场景**：定义和使用字典数据

---

## 核心判定逻辑（按后台）

- **后台有 enum（或已定义为有限状态/类型枚举）** → 前端放 `SysDictionary`
- **后台没有 enum（更像业务主数据/配置字典，需要用户维护后才可用）** → 前端放 `BizDictionary`

---

## SysDictionary（系统枚举字典）

- **定义位置**：
  - 前端枚举：`motives-erp-ui/src/application/model/enums/Xxx.ts`
  - 系统字典：`motives-erp-ui/src/application/dictionary/SysDictionary.ts`
- **定义方式**：`Dictionary.fromObject(XxxEnum)`
- **适用场景**：
  - 状态/类型/进度等**稳定枚举**
  - 跨模块复用
  - 需要 `AppDictRender` / `appGridFormatter.dict(...)` / `AppDictSelect` 渲染与选择

### 模板

```ts
// motives-erp-ui/src/application/model/enums/MaterialStockType.ts
export default {
  NORMAL_MATERIAL: { name: "NORMAL_MATERIAL", label: "普通物料", type: "success" },
  LEFTOVER_MATERIAL: { name: "LEFTOVER_MATERIAL", label: "余料物料", type: "warning" },
}
```

```ts
// motives-erp-ui/src/application/dictionary/SysDictionary.ts
import MaterialStockType from "@/application/model/enums/MaterialStockType.ts";

export default {
  MaterialStockType: Dictionary.fromObject(MaterialStockType),
  // ...
}
```

---

## BizDictionary（业务主数据/配置字典）

- **定义位置**：`motives-erp-ui/src/application/dictionary/BizDictionary.ts`
- **定义方式**：`Dictionary.fromSchema({ code, label, extension })`
- **适用场景**：
  - 国家、币种、单位、贸易术语等**可配置/可维护**的业务字典
  - 通常需要用户/管理员在系统中维护后才有值（"手动添加之后使用"）

### 模板

```ts
// motives-erp-ui/src/application/dictionary/BizDictionary.ts
const BizDictionary = {
  Currency: Dictionary.fromSchema({
    code: "Currency",
    label: "币种",
    extension: [],
  }),
}
```

---

## 使用范式（常见组件）

- **下拉选择**：
  - `SysDictionary`：`:dictionary="SysDictionary.Xxx"`
  - `BizDictionary`：`:dictionary="bizDictionary.Xxx"`
- **表格字典列**：
  - `:formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"`
- **取 label**：
  - `SysDictionary.Xxx.findLabel(code)`
  - `bizDictionary.Xxx.findLabel(code)`

---

## 注意事项

- **禁止魔法值**：能用枚举就不要在页面/组件里手写字符串判断。
- **不要把"稳定枚举"放 BizDictionary**：BizDictionary 更偏"需要维护的主数据/配置字典"。