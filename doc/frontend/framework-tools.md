# Framework 工具

> **应用场景**：使用框架提供的 Hooks、组件、工具类

---

## 组合式 Hooks（11个）

### useDataGrid

列表页表格状态管理（分页、加载、选择）。

```typescript
const grid = useDataGrid<XxxDto>()

// 查询
const query = async (reset = false) => {
  try {
    grid.startLoading()
    const result = await xxxApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

// 使用
<el-table :data="grid.rows" v-loading="grid.isLoading">
```

---

### useDataEditor

编辑器状态管理（新建/编辑、加载、日志）。

```typescript
const editor = useDataEditor<XxxDto>()

// 新建
const handleCreate = () => {
  editor.edit({ status: XxxStatus.DRAFT.name })
}

// 编辑
const handleEdit = async (row: XxxDto) => {
  editor.open()
  try {
    const detail = await xxxApi.getById(row.id!)
    editor.edit(detail)
  } finally {
    editor.close()
  }
}

// 保存
const save = async () => {
  await formRef.value?.validate()
  try {
    editor.startWriting()
    const res = await xxxApi.save(editor.data!)
    editor.merge(res)
    editor.addSuccess("已保存")
  } finally {
    editor.finishWriting()
  }
}

// 使用
<app-editor-window :editor="editor" title="XXX 管理">
  <app-editor-view :editor="editor" @save="save">
```

---

### useDataDetail

详情页状态管理（加载、编辑切换）。

```typescript
const detail = useDataDetail<XxxDto>()

// 加载
const load = async () => {
  try {
    detail.startLoading()
    const data = await xxxApi.getById(props.id)
    detail.load(data)
  } finally {
    detail.finishLoading()
  }
}

// 保存
const handleSave = async () => {
  await formRef.value?.validate()
  try {
    detail.startWriting()
    const saved = await xxxApi.save(detail.data!)
    detail.merge(saved)
    detail.endEdit()
    Notifier.messageSuccess("已保存")
  } finally {
    detail.finishWriting()
  }
}

// 使用
<el-form :disabled="!detail.isEditing" :model="detail.data">
<el-button v-if="!detail.isEditing" @click="detail.startEdit()">编辑</el-button>
<el-button v-if="detail.isEditing" @click="handleSave">保存</el-button>
<el-button v-if="detail.isEditing" @click="detail.cancelEdit()">取消</el-button>
```

---

### useOpenById

路由 ID 参数管理（列表/详情切换）。

```typescript
const { id, backToList, openById } = useOpenById()

// 打开详情
const handleOpen = (row: XxxDto) => openById(row.id)

// 返回列表
const handleDeleted = () => backToList()

// 使用
<app-page v-show="!id">
  <!-- 列表页 -->
</app-page>
<xxx-edit v-if="id" :id="id" @deleted="backToList"/>
```

---

### useArrayEditor

数组/子表可编辑管理。

```typescript
const { initial, rows, isAnyChange } = useArrayEditor(props.order.items || [])

// 刷新
watch(() => props.order.version, () => {
  initial(props.order.items || [])
})

// 使用
<el-table :data="rows">
```

---

### useDataGridParams

查询参数管理（重置功能）。

```typescript
const params = useDataGridParams<XxxQuery>({})

// 查询
const query = async (reset = false) => {
  reset && params.reset()
  // ...
}

// 使用
<el-input v-model="params.query.name"/>
```

---

### useLoading

加载状态管理（防抖）。

```typescript
const { isLoading, startLoading, finishLoading } = useLoading()

const load = async () => {
  try {
    startLoading()
    // ...
  } finally {
    finishLoading()
  }
}
```

---

### useDataSelector

选择器状态管理。

```typescript
const selector = useDataSelector<XxxDto>()

// 选择
const handleSelect = (row: XxxDto) => {
  selector.select(row)
  emit('selected', row)
}

// 使用
<el-table :data="selector.rows" @row-click="handleSelect">
```

---

### UseHtmlPrint

HTML 打印功能。

```typescript
const { print } = UseHtmlPrint()

const handlePrint = () => {
  print(printRef.value)
}
```

---

### UseHtmlTitle

动态设置页面标题。

```typescript
const { setTitle } = UseHtmlTitle()

setTitle('客户管理')
```

---

### UseQuickSave

快速保存（Ctrl+S）。

```typescript
UseQuickSave(handleSave)
```

---

## 表格格式化工具

```typescript
import appGridFormatter from '@/framework/component/AppGridFormatter'
import { SystemFormats } from '@/application/common/const'
```

### 方法总览（14个）

| 方法 | 参数 | 用途 |
|------|------|------|
| `link` | `(handler)` | 可点击链接 |
| `dict` | `(dictionary, empty?)` | 字典值渲染 |
| `onEmpty` | `(label)` | 空值显示标签 |
| `onTrue` | `(label, type?)` | 布尔值标签（true 时显示） |
| `yesOrNo` | `(yes?, no?, yesIsWarning?)` | 是/否标签 |
| `date` | `(format)` | 日期格式化 |
| `timeAge` | `()` | 相对时间（多久之前） |
| `number` | `(digits?)` | 数字格式化 |
| `percent` | `(digits?)` | 百分比格式化（自动添加%） |
| `money` | `(currency?, digits?)` | 金额格式化（整列固定币种） |
| `moneyFromRow` | `(getCurrency, digits?)` | 金额格式化（币种由行推导） |
| `prefix` | `(prefix)` | 添加前缀 |
| `suffix` | `(suffix)` | 添加后缀 |
| `array` | `(splitter?)` | 数组显示 |

### 使用示例

```vue
<!-- 链接 -->
<el-table-column :formatter="appGridFormatter.link(handleOpen)"/>

<!-- 字典 -->
<el-table-column :formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"/>

<!-- 布尔值 -->
<el-table-column :formatter="appGridFormatter.yesOrNo()"/>
<el-table-column :formatter="appGridFormatter.onTrue('已审核', 'success')"/>

<!-- 日期 -->
<el-table-column :formatter="appGridFormatter.date(SystemFormats.date)"/>
<el-table-column :formatter="appGridFormatter.timeAge()"/>

<!-- 数字金额百分比 -->
<el-table-column :formatter="appGridFormatter.number(2)"/>
<el-table-column :formatter="appGridFormatter.percent(2)"/>
<el-table-column :formatter="appGridFormatter.money()"/>
<el-table-column :formatter="appGridFormatter.moneyFromRow((row) => row.currency)"/>

<!-- 前后缀 -->
<el-table-column :formatter="appGridFormatter.prefix('¥')"/>
<el-table-column :formatter="appGridFormatter.suffix('%')"/>

<!-- 数组 -->
<el-table-column :formatter="appGridFormatter.array(', ')"/>
```

### 空值处理

无特殊说明时：**不要为了占格**使用 `appGridFormatter.onEmpty('-')`，也不要在模板里写 `|| '-'` / `?? '-'`；空就空着。`onEmpty`、`dict(..., empty)` 的第二参数仅在**需求明确要求**该列空值显示某段固定文案时使用（如「暂无」「未设置」），且避免用 `'-'` 作为通用默认。

---

## 工具类（12个）

| 工具 | 作用 | 使用场景 |
|------|------|----------|
| `http` (apiClient.ts) | 统一 HTTP 客户端 | 所有 API 请求 |
| `Application` | 应用生命周期管理 | 应用初始化 |
| `Dictionary` | 字典数据管理与查询 | 下拉框、状态渲染 |
| `Checks` | 状态判断、空值检查 | 条件判断、表单校验 |
| `Exception` | 异常处理 | 错误处理 |
| `Menu` | 菜单管理 | 动态菜单 |
| `Message` | 消息管理 | 通知消息 |
| `Notifier` | 统一消息通知 | 成功/警告/错误提示、确认框 |
| `Query` | 查询工具 | URL 参数解析 |
| `QuickActions` | 快捷操作 | 快捷键管理 |
| `Security` | 权限定义与用户主题 | 菜单权限、功能权限 |
| `Utils` | 综合工具集（formatter/dates） | 金额/数字/日期格式化 |

---

## 布局组件（2个）

| 组件 | 作用 | 使用场景 |
|------|------|----------|
| `AppLayout` | 顶部菜单布局 | 主应用框架 |
| `AppPage` | 标准页面容器（含导航条、刷新） | 所有业务页面 |

---

## 通用组件（16个）

| 组件 | 作用 | 使用场景 |
|------|------|----------|
| `AppGridView` | 标准表格容器（查询表单、工具栏、分页） | 列表页面 |
| `AppGridParam` | 表格查询参数布局 | 查询条件项 |
| `AppEditorWindow` | 编辑器弹窗（集成 useDataEditor） | 新建/编辑弹窗 |
| `AppEditorView` | 编辑器视图容器（骨架屏、状态栏） | 表单编辑页 |
| `AppPanel` | 面板容器（可折叠、可全屏、带标题） | 内容分组、卡片 |
| `AppDictSelect` | 字典下拉选择框 | 字典选择 |
| `AppDictRender` | 字典值渲染（带标签样式） | 状态显示、字典展示 |
| `AppTag` | 标签组件（多状态样式） | 状态标签 |
| `AppArrayEditorState` | 数组编辑器状态显示 | 子表编辑状态 |
| `AppBlock` | 块级容器 | 内容分组 |
| `AppDateRange` | 日期范围选择器 | 日期范围查询 |
| `AppHtmlRender` | HTML 内容渲染 | 富文本显示 |
| `AppIcon` | 图标组件 | 图标显示 |
| `AppStateBar` | 状态栏 | 状态显示 |
| `AppToolbar` | 工具栏 | 操作按钮组 |
| `AppWindow` | 窗口容器 | 弹窗基础组件 |

---

## 主题（theme）

框架提供统一的主题样式系统，业务代码不应直接覆盖基础样式。

---

## 参考

- `framework/util/useDataGrid.ts`
- `framework/util/useDataEditor.ts`
- `framework/util/useDataDetail.ts`
- `framework/util/useOpenById.ts`
- `framework/util/useArrayEditor.ts`
- `framework/util/useDataGridParams.ts`
- `framework/util/useLoading.ts`
- `framework/util/useDataSelector.ts`
- `framework/util/UseHtmlPrint.ts`
- `framework/util/UseHtmlTitle.ts`
- `framework/util/UseQuickSave.ts`
- `framework/component/AppGridFormatter.tsx`