# Framework 工具

## 组合式 Hooks

| Hook | 作用 | 使用场景 |
|------|------|----------|
| `useDataGrid` | 表格状态管理（分页、加载、选择） | 列表页面表格 |
| `useDataGridParams` | 查询参数管理（重置功能） | 列表查询条件 |
| `useDataEditor` | 编辑器状态管理（新建/编辑、加载、日志） | 弹窗编辑、详情编辑 |
| `useDataDetail` | 详情状态管理（加载、编辑切换） | 详情页查看/编辑 |
| `useOpenById` | 路由 ID 参数管理（列表/详情切换） | 列表页打开详情页 |
| `useArrayEditor` | 数组/子表可编辑管理 | 子表、可编辑表格 |
| `useLoading` | 加载状态管理（防抖） | 加载状态控制 |

## 工具类

| 工具 | 作用 | 使用场景 |
|------|------|----------|
| `http` (apiClient.ts) | 统一 HTTP 客户端 | 所有 API 请求 |
| `Dictionary` | 字典数据管理与查询 | 下拉框、状态渲染 |
| `Checks` | 状态判断、空值检查 | 条件判断、表单校验 |
| `Notifier` | 统一消息通知 | 成功/警告/错误提示、确认框 |
| `Utils` | 综合工具集（formatter/dates） | 金额/数字/日期格式化 |
| `Security` | 权限定义与用户主题 | 菜单权限、功能权限 |

## 布局组件

| 组件 | 作用 | 使用场景 |
|------|------|----------|
| `AppLayout` | 顶部菜单布局 | 主应用框架 |
| `AppPage` | 标准页面容器（含导航条、刷新） | 所有业务页面 |

## 通用组件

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

## 表格格式化工具

```typescript
import appGridFormatter from '@/framework/component/AppGridFormatter'
import { SystemFormats } from '@/application/common/const'
```

**空值与占位符（默认）**

无特殊说明时：**不要为了占格**使用 `appGridFormatter.onEmpty('-')`，也不要在模板里对表格展示写 `|| '-'` / `?? '-'`；空就空着。`onEmpty`、`dict(..., empty)` 的第二参数仅在**需求明确要求**该列空值显示某段固定文案时使用（如「暂无」「未设置」），且避免用 `'-'` 作为通用默认。

### 方法总览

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
| `money` | `(currency?, digits?)` | 金额格式化（整列固定币种） |
| `moneyFromRow` | `(getCurrency, digits?)` | 金额格式化（币种由行推导） |
| `prefix` | `(prefix)` | 添加前缀 |
| `suffix` | `(suffix)` | 添加后缀 |
| `array` | `(splitter?)` | 数组显示 |

### 链接

```typescript
// 可点击跳转的链接列
appGridFormatter.link((row) => handleOpen(row))
```

### 字典

```typescript
// 字典值渲染（带状态标签样式）
appGridFormatter.dict(SysDictionary.BulkOrderStatus)

// 空值时显示自定义文本（仅当需求明确要求；不要默认用 '-'）
appGridFormatter.dict(SysDictionary.BulkOrderStatus, '未设置')
```

### 布尔值

```typescript
// 是/否标签（默认：是-success，否-warning）
appGridFormatter.yesOrNo()

// 自定义文本
appGridFormatter.yesOrNo('已启用', '未启用')

// 反转颜色（是-warning，否-success）
appGridFormatter.yesOrNo('是', '否', true)

// 仅 true 时显示标签
appGridFormatter.onTrue('已审核', 'success')
```

### 空值处理

```typescript
// 仅当需求明确要求空值展示固定文案时使用（不要默认 onEmpty('-')）
appGridFormatter.onEmpty('暂无')
```

### 日期时间

```typescript
// 日期
appGridFormatter.date(SystemFormats.date)

// 日期时间
appGridFormatter.date(SystemFormats.datetime)

// 相对时间（如"3天前"）
appGridFormatter.timeAge()
```

### 数字金额

```typescript
// 数字（默认 2 位小数）
appGridFormatter.number(2)

// 金额（默认 CNY，2 位小数）
appGridFormatter.money()

// 指定币种
appGridFormatter.money('USD', 2)

// 币种随列数据变化（如每行 currency 字段不同）
appGridFormatter.moneyFromRow((row) => row.currency)
appGridFormatter.moneyFromRow((row) => row.currency, 4)
```

### 前后缀

```typescript
// 前缀
appGridFormatter.prefix('¥')

// 后缀
appGridFormatter.suffix('%')
appGridFormatter.suffix('件')
```

### 数组

```typescript
// 多个标签显示（默认样式）
appGridFormatter.array()

// 用分隔符连接
appGridFormatter.array(', ')
appGridFormatter.array(' / ')
```

## 常量

```typescript
import { SystemFormats, SystemDefaults, SystemPages } from '@/application/common/const'

// 日期格式
SystemFormats.date      // 'YYYY-MM-DD'
SystemFormats.datetime  // 'YYYY-MM-DD HH:mm:ss'

// 默认值
SystemDefaults.pageSize  // 20

// 页面路径
SystemPages.BulkOrder  // '/BulkOrderMgr'
```
