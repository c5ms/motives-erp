---
name: 开发前端页面
description: 基于 motives-erp-ui 现有 manager 页面，指导开发「列表+管理」入口页。涵盖简单模式与复杂模式。
---

# 开发前端页面

## 基本约定

- **简单模式**：单文件 `view/manager/XxxMgr.vue`。列表 `useDataGrid` + `useDataGridParams<XxxQuery>`，查询 `xxxApi.query(gridParams.query, grid.pagination)` → `grid.updatePage(result)`。编辑 `useDataEditor`，同页 `AppEditorWindow` + `AppEditorView`，新建 `editor.edit({ status: DRAFT })`，编辑先 `getById` 再 `editor.edit(detail)`，保存 validate → api.save → editor.merge，再刷新列表。API：`xxxApi.ts` 提供 query、getById、save、delete，按需 submit/enable/disable。
- **复杂模式**：列表在 XxxMgr.vue，详情在 `view/domain/<domain>/XxxEdit.vue`。用 `useOpenById()` 得 id、openById、backToList；模板列表 `v-show="!id"`，详情 `v-if="id"` 渲染 `<xxx-edit :id="id" @deleted="backToList"/>`。详情用 `useDataDetail`，不用 useDataEditor；getById 后 detail.load(data)，保存后 detail.load(saved)、detail.endEdit()；删除成功后 emit('deleted')。
- **表格**：列优先 formatter（appGridFormatter），用 `SystemFormats.date/datetime`；必须用 slot 时列头单行写齐属性与 `v-slot:default="{row}"`。金额整表统一用 formatter.money；按行币种用 slot + `utils.formatter.money(value, {currency: row.currency})`。不写 `|| '-'` 等多余格式化。
- **业务规则**：用 XxxService.canEdit/canDelete/canSubmit 控制按钮。错误原则上不 catch，由框架处理；仅需在当前上下文反馈时 catch 并做最小处理（如 editor.addError(e)）。写操作包在 startWriting/finishWriting。

## 场景与方案

| 场景 | 做法 |
|------|------|
| 单表/主从同页可完成 | 简单模式，同页 AppEditorWindow |
| 主从多面板、多子模块 | 复杂模式，useOpenById + domain/XxxEdit.vue |
| 复制 | XEUtils.clone(row, true)，去 id，status 草稿，editor.edit(cloned) |
| 新建后进详情 | 简单创建弹窗保存得 id，再 openById(id) |

## 典型示例

简单模式参考 CustomerMgr.vue、FactoryMgr.vue。复杂模式参考 BulkBomMgr.vue（openById、列表/详情切换）、BulkBomEdit.vue（useDataDetail、多 app-panel、子组件 @saved 后重新 load）。列：`<el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(StatusDict)"/>`。
