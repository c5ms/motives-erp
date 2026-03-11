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

## 格式化器

```typescript
import appGridFormatter from '@/framework/component/AppGridFormatter'
import SystemFormats from '@/application/common/const'

// 链接
appGridFormatter.link(handleOpen)

// 字典
appGridFormatter.dict(SysDictionary.BulkOrderStatus)

// 日期
appGridFormatter.date(SystemFormats.date)
appGridFormatter.datetime(SystemFormats.datetime)

// 金额
appGridFormatter.money()

// 数字
appGridFormatter.number({ digits: 2 })

// 空值
appGridFormatter.onEmpty('-')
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
