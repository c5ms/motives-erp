---
name: frontend-development
description: 为 motives-erp 开发 Vue 3 + Element Plus 前端页面。用于创建列表页、详情页、弹窗、表单或修改前端业务逻辑。不用于后端 Java 代码、数据库查询或 API 设计。
---

# 前端开发

执行前端页面/组件任务时，按以下流程进行。

## 工作流程

1. **判定模式**：简单模式 or 高级模式？→ `references/modes.md`
2. **阅读结构**：目录结构与层级 → `references/code-structure.md`
3. **注册菜单**（新入口页）→ `references/menu-registration.md`
4. **复制模板**：从 `assets/` 复制对应模板
5. **查阅字典与常量**：状态/枚举 → `references/dictionaries.md`；**前端共享常量**（日期/时间格式、币种、页面 key、快捷操作 key 等）→ `src/application/common/const.ts` 命名导出，禁止在页面内重复散落
6. **使用工具**：framework 工具 → `references/framework-tools.md`；**列表列**先查 `appGridFormatter`（日期/金额/字典/数字等禁止手写箭头函数格式化，见 `references/dependencies.md`）
7. **跨页操作**：快捷跳转带参执行 → `references/quick-actions.md`
8. **API 封装**：路径、client、分页参数 → `references/api-layer.md`

## 快速索引

| 任务 | 参考文件 |
|------|----------|
| 开发模式选择 | `references/modes.md` |
| 代码结构 | `references/code-structure.md` |
| **前端常量** | `src/application/common/const.ts`（见 `references/code-structure.md`） |
| **注册新菜单** | `references/menu-registration.md` |
| 依赖关系与禁止行为 | `references/dependencies.md` |
| 字典与状态颜色 | `references/dictionaries.md` |
| Framework 工具 | `references/framework-tools.md` |
| **表格列格式化（appGridFormatter）** | `references/framework-tools.md`（「表格格式化工具」） |
| Action（按钮/编辑权限） | `references/action.md` |
| 跨页快捷操作 | `references/quick-actions.md` |
| 选择器组件开发 | `references/select-component.md` |
| 单元格组件开发 | `references/cell-component.md` |
| API 封装（`application/api`） | `references/api-layer.md` |

| 模板 | 文件 |
|------|------|
| 简单模式（列表 + 弹窗） | `assets/simple-mode-template.vue` |
| 高级模式（Mgr 入口） | `assets/advanced-mode-mgr-template.vue` |
| 高级模式（详情页） | `assets/advanced-mode-edit-template.vue` |
| 卡片模式（列表） | `assets/card-mode-template.vue` |

## 模式决策树

```
是否需要详情页（多面板/单据头）？
├─ 否 → 简单模式（XxxMgr.vue + AppEditorWindow）
│   └─ 模板：assets/simple-mode-template.vue
│
└─ 是 → 高级模式（Mgr + Edit 分离）
    ├─ 列表入口 → Mgr with <app-page> + <app-grid-view>
    │   └─ 模板：assets/advanced-mode-mgr-template.vue
    │
    └─ 详情页 → Edit with hero-header + app-panels
        └─ 模板：assets/advanced-mode-edit-template.vue
```

## 验证指南

**应该触发此 Skill：**
- "创建客户管理页面"
- "为订单添加列表页"
- "修改详情页的保存逻辑"
- "创建一个弹窗表单"
- "添加状态筛选条件"

**不应该触发：**
- "创建 REST API 接口" → 使用 `backend-development`
- "设计数据库表结构" → 无对应 Skill
- "重命名类/文件" → 使用 `refactoring`
- "评审代码" → 使用 `code-review`

## 核心约定

- **前端常量统一入口**：跨页面/模块复用的字面量（格式、币种、页面标识、快捷 key 等）放在 `src/application/common/const.ts` 命名导出；与 AGENTS「禁止魔法值」一致，不在组件内重复定义
- **禁止魔法字符串**：状态比较用 `XxxService.canEdit()`，禁止 `status === 'DRAFT'`
- **禁止手写格式化**：日期/金额/状态列用 `appGridFormatter`
- **列表空值默认留空**：无特殊说明时，不要用 `appGridFormatter.onEmpty('-')`、不要用 `|| '-'` / `?? '-'` 等把空单元格统一改成横线；空白即空白（`appGridFormatter` 里日期/金额/数字等已用 `-` 的属于组件内置样式，不必再叠一层占位符）
- **禁止 default 导出**：`application/model` 下 DTO/query/command 须命名导出；`application/api` 的 `XxxApi` 使用 `export default`（见 `references/api-layer.md`）
- **优先使用 framework**：不重复造轮子（useDataGrid、useDataEditor、Notifier 等）
- **Edit 子组件 props 规范**：详情页的子组件（Items/Fees/Receipts/Schedules 等）**优先只接收聚合根 DTO**（而不是拆成一堆零散 props）；子组件只要存在本地缓存/编辑态（如 `useArrayEditor`、本地 rows），就必须 watch 聚合根的关键字段/数组变化来刷新本地状态（见 `references/dto-props-and-refresh.md`）
