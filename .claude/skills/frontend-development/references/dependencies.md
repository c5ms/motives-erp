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

❌ **禁止手写格式化**
```vue
<!-- 错误 -->
<el-table-column :formatter="(row) => row.amount || '-'"/>
<el-table-column :formatter="(row) => formatDate(row.date)"/>

<!-- 正确 -->
<el-table-column :formatter="appGridFormatter.number()"/>
<el-table-column :formatter="appGridFormatter.date(SystemFormats.date)"/>
```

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
