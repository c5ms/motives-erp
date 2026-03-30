# 依赖关系

## 页面与数据流

```
Mgr（入口）→ API → 后端
  ├─ 列表：useDataGrid + useDataGridParams
  └─ 编辑：useDataEditor 或 useOpenById

详情 Edit → API → 后端
  ├─ 主信息：useDataDetail
  └─ 子面板：props 接收主数据，emit('saved')
```

## 层级依赖

| 层级 | 职责 | 依赖 |
|------|------|------|
| **Mgr 页** | 列表、查询、新建入口、打开详情、删除 | api、useDataGrid、useDataEditor/useOpenById、XxxService（canXxx） |
| **详情/Edit 页** | 主信息表单、子面板、保存/提交/撤销 | useDataDetail、api、formRef、子组件（emit saved/deleted） |
| **子面板/Items** | 明细表格、行内编辑或弹窗、保存/删除 | props 接收主数据、api.saveItems/removeItems、emit('saved') |
| **选择器** | 搜索、选择、回填 | api.query/getById、v-model 或 emit('confirm', selected) |

## 禁止行为

❌ **禁止在模板里写状态判断**
```vue
<!-- 错误 -->
<el-button v-if="row.status === 'DRAFT'">提交</el-button>

<!-- 正确 -->
<el-button v-if="XxxService.canSubmit(row)">提交</el-button>
```

✅ **按钮/编辑入口优先使用后端 `$action`**

- `$action` 是后台给前端的 GUI 操作许可：用于控制按钮是否可点、是否允许进入编辑等入口
- `$action` 只做“快判断”（依赖数据状态 + 当前用户），涉及其它上下文约束以后端写接口校验为准
- 若当前 DTO 未返回 `$action`，才退化使用 `XxxService.canXxx(row)` 这类纯前端判断（仍禁止直接比对魔法状态字符串）

❌ **禁止手写格式化**
```vue
<!-- 错误 -->
<el-table-column :formatter="(row) => row.amount || '-'"/>
<el-table-column :formatter="(row) => formatDate(row.date)"/>

<!-- 正确 -->
<el-table-column :formatter="appGridFormatter.number()"/>
<el-table-column :formatter="appGridFormatter.date(SystemFormats.date)"/>
```

**列表列格式化决策（避免误用）**

| 场景 | 做法 |
|------|------|
| 单列日期/金额/字典/数字 | `appGridFormatter.date` / `money` / `moneyFromRow` / `dict` / `number` 等（见 `references/framework-tools.md`） |
| 关联对象单一展示字段 | 优先 `prop="a.b.c"`（如 `customer.shortName`），无需 formatter |
| 同一列需多字段 fallback（如名称或编码） | `v-slot` 或 `(row, …) => string`；**第一个参数为行对象**（Element Plus：`row, column, cellValue, index`） |
| 金额币种随行动态 | `appGridFormatter.moneyFromRow((row) => row.currency)` 或 `v-slot` + `utils.formatter.money` |
| 一格内拼多段业务信息 | `v-slot`（复合列），不要求强行塞进单一 `prop` |
| 空值长什么样 | **默认留空**：不要为「好看」批量加 `onEmpty('-')`、`dict(..., '-')` 或模板里 `x \|\| '-'`；仅在需求**明确**要求某列空值显示固定文案（如「未设置」）时再写 |

❌ **禁止魔法字符串**
```typescript
// 错误
const path = "/BulkOrderMgr"
const status = "DRAFT"

// 正确
const path = SystemPages.BulkOrder
const status = BulkOrderStatus.DRAFT.name
```

❌ **禁止 default 导出**
```typescript
// 错误
export default interface XxxDto { ... }

// 正确
export interface XxxDto { ... }
```

## DTO 约定

- 一个聚合根一个文件
- 主 DTO 与子项可同文件或子项单独文件
- 全部命名导出：`export interface XxxDto`
- 字段全部可选：`?`
- 外键与嵌套成对：`xxxId?: number` + `xxx?: Partial<XxxDto>`
- 关联对象统一用 `Partial` 包裹
- 子列表：`items?: Array<XxxItemDto>`
- 用 `import type` 引入关联 DTO

**示例：**
```typescript
import type { Partial<CustomerDto> } from './CustomerDto'

export interface CustomerDto {
  id?: number
  code?: string
  name?: string
  country?: string
  countryVo?: Partial<CountryVo>
  items?: Array<CustomerItemDto>
}
```

## 可选：ESLint 与 `:formatter`

`motives-erp-ui` 当前未集成 ESLint。若后续接入，可考虑对模板中 `:formatter="` 且**非** `appGridFormatter` 来源的箭头函数给出 warning，并排除复合列（仅用 `v-slot` 的列）。维护成本较高，非必选。
