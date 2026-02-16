---
name: 开发前端组件
description: 根据「开发前端页面」与 view 目录结构，指导编写 domain 组件以支撑 manager 页。
---

# 开发前端组件

## 基本约定

- **目录**：`src/application/view/domain/<domain>/`，如 bulk、purchase、material、settlement。详情页 `XxxEdit.vue`；子面板 `XxxItems.vue`、`XxxOrders.vue`；弹窗/选择器 `XxxSelector.vue`、`XxxImport.vue`。
- **详情页（复杂模式）**：入参 `defineProps<{ id: number }>()`。用 `useDataDetail`：detail.load(data)、detail.startEdit/endEdit、detail.startWriting/finishWriting。onMounted 里 getById(id) 再 detail.load(result)；子数据单独接口则同流程请求并写 state。根布局 `<app-page use-scroll>`，主内容 `v-if="detail.isReady"`，主信息与子块用 `<app-panel>`。保存：validate → api.save(detail.data) → detail.load(saved)、detail.endEdit()，按需 emit('saved')。删除后必须 **emit('deleted')**，manager 里 backToList()。按钮用 XxxService.canEdit/canSubmit 等控制。
- **子面板**：props 主实体或主实体 id + 子数据；保存/删除/创建后 emit('saved'/'deleted'/'created')，父组件在回调里重新 load 详情。
- **弹窗/选择器**：v-model 或 props+emit 控制显隐；选择器确认后 emit('confirm', selectedItems)；导入成功后 emit('imported')。

## 场景与方案

| 类型 | 位置 | 与 Manager 衔接 |
|------|------|------------------|
| 详情/编辑页 | domain/<domain>/XxxEdit.vue | Manager 传 id，监听 @deleted 做 backToList |
| 子面板 | 同域子组件 | 父 Edit 在 @saved/@deleted 中重新 load 详情 |
| 弹窗/选择/导入 | 同域或公共 | Manager 或 Edit 挂载，监听 @imported/@confirm 刷新 |

## 典型示例

参考 BulkBomEdit.vue、MaterialReceiptEdit.vue（useDataDetail、多面板、子组件）；BulkBomOrders.vue、MaterialReceiptItems.vue（子面板 @saved 后父 load）；BulkQuotationSelector.vue（emit confirm）。父组件：`<xxx-edit :id="id" @deleted="backToList"/>`，子组件：`@saved="loadPlan"`。
