---
name: frontend-development
description: 为 motives-erp 开发 Vue 3 + Element Plus 前端页面。用于创建列表页、详情页、弹窗、表单或修改前端业务逻辑。不用于后端 Java 代码、数据库查询或 API 设计。
---

# 前端开发

执行前端页面/组件任务时，按以下流程进行。

## 工作流程

1. **判定模式**：简单模式 or 高级模式？→ `references/modes.md`
2. **阅读结构**：目录结构与层级 → `references/code-structure.md`
3. **复制模板**：从 `assets/` 复制对应模板
4. **查阅字典**：状态/枚举 → `references/dictionaries.md`
5. **使用工具**：framework 工具 → `references/framework-tools.md`
6. **跨页操作**：快捷跳转带参执行 → `references/quick-actions.md`

## 快速索引

| 任务 | 参考文件 |
|------|----------|
| 开发模式选择 | `references/modes.md` |
| 代码结构 | `references/code-structure.md` |
| 依赖关系与禁止行为 | `references/dependencies.md` |
| 字典与状态颜色 | `references/dictionaries.md` |
| Framework 工具 | `references/framework-tools.md` |
| 跨页快捷操作 | `references/quick-actions.md` |
| 选择器组件开发 | `references/select-component.md` |
| 单元格组件开发 | `references/cell-component.md` |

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

- **禁止魔法字符串**：状态比较用 `XxxService.canEdit()`，禁止 `status === 'DRAFT'`
- **禁止手写格式化**：日期/金额/状态列用 `appGridFormatter`
- **禁止 default 导出**：DTO/query/vo 全部命名导出
- **优先使用 framework**：不重复造轮子（useDataGrid、useDataEditor、Notifier 等）
