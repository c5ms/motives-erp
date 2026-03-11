# 开发模式

## 模式对比

| 模式 | 参考 | 形态说明 |
|------|------|----------|
| **简单模式** | Customer、Factory | 单文件 `XxxMgr.vue`：列表 + AppEditorWindow 弹窗编辑 |
| **高级模式** | BulkOrder、采购合同 | Mgr 入口 + Edit 详情页，多区块面板 |
| **卡片模式** | 采购合同 | Mgr 列表用 `app-panel`（interactive）替代表格 |

---

## 简单模式

**适用场景：** 单表 CRUD，无需详情页，主从同页编辑。

**参考：** `CustomerMgr.vue`、`FactoryMgr.vue`

**形态：**
- 单文件 `XxxMgr.vue`
- 列表：`<app-grid-view>` + `useDataGrid`
- 编辑：`AppEditorWindow` + `useDataEditor`
- 新建：`editor.edit({ status: XxxStatus.DRAFT.name })`
- 编辑：`getById()` → `editor.edit()`

**模板：** `assets/simple-mode-template.vue`

---

## 高级模式

**适用场景：** 主从多面板、需单据头区、详情页复杂的核心业务。

**参考：** `BulkOrderMgr.vue`、`BulkOrderEdit.vue`、`MaterialPurchaseContractMgr.vue`

**形态：**
- Mgr 入口：`<app-page v-show="!id">` 包裹 `<app-grid-view>`
- 详情页：`<XxxEdit v-if="id" />`
- 详情页布局：
  - `<app-page>` 为根
  - `<template #buttons>` 放流程控制（提交、撤销、删除）
  - `<hero-header>` 显示单据头信息
  - `<app-panel>` 多区块
- 编辑按钮：在 `app-panel #buttons`
- 子面板：`@saved` 刷新、`@deleted` → `backToList`

**模板：**
- Mgr 入口：`assets/advanced-mode-mgr-template.vue`
- 详情页：`assets/advanced-mode-edit-template.vue`

---

## 卡片模式

**适用场景：** 列表项适合卡片展示，如合同、款式等。

**参考：** `MaterialPurchaseContractMgr.vue`

**形态：**
- Mgr 列表：用 `<app-panel interactive>` 替代表格
- 布局：`grid grid-cols-3 xl:grid-cols-4`
- 每个 item 一个 `<app-panel>`：
  - `#title`：主标识
  - `#buttons`：操作按钮（`@click.stop`）
  - 默认 slot：内容
  - `#footer`：状态/摘要
- 左信息右图：`flex gap-2`，左 `flex-1`，右 `shrink-0`

**模板：** `assets/card-mode-template.vue`

---

## 模式选择指南

```
1. 是否需要详情页（多面板/单据头）？
   ├─ 否 → 简单模式
   └─ 是 → 高级模式

2. 列表项是否适合卡片展示（有图/多信息）？
   ├─ 是 → 卡片模式（高级模式的一种）
   └─ 否 → 表格模式
```
