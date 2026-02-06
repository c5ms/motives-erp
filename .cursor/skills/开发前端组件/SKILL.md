---
name: write-domain-component
description: 根据「开发前端页面」技能与 view 目录结构，指导如何编写 domain 组件以支撑 manager 页面。
---

# Domain 组件开发（支撑 Manager 页面）

## 何时使用此技能

- 用户要求开发 **domain 详情页**、**子面板**、**弹窗选择器/导入** 时
- 用户询问 domain 与 manager 如何配合、或如何写 XxxEdit/子组件/选择器时
- 复杂模式 manager 页需要独立详情页（view/domain 下 XxxEdit）或子模块、弹窗时

---

本技能基于 **「开发前端页面」** 与 `view/manager`、`view/domain` 的现有实现，说明如何编写 **domain 组件**，使复杂模式的 manager 页面（列表 + 独立详情）能正确工作，并尽量满足 manager 相关约定。

## 与 Manager 的关系

| Manager 模式 | 是否使用 domain 组件 | 说明 |
|-------------|---------------------|------|
| 简单模式 | 通常不用 | 列表 + 同页 `AppEditorWindow` + `useDataEditor`，编辑在 manager 内完成 |
| 复杂模式 | 必须用 | 列表由 manager 负责；**详情/编辑**放在 `view/domain/<域>/XxxEdit.vue`，通过 `id` 切换 |

复杂模式下，manager 使用 **`useOpenById()`**：列表 `v-show="!id"`，详情 `v-if="id"` 时渲染 `<xxx-edit :id="id" @deleted="backToList"/>`。Domain 组件需按下列约定实现，才能与 manager 无缝衔接。

---

## Domain 目录与组件类型

### 目录结构

- **路径**：`src/application/view/domain/<domain>/`
- **&lt;domain&gt;**：按业务域划分，与后端/菜单语义一致。现有示例：`bulk`、`purchase`、`production`、`settlement`、`approval`、`order`、`technic`、`user`、`bizdict`、`file`。

### 三类组件

| 类型 | 典型命名 | 用途 | 被谁引用 |
|------|----------|------|----------|
| 详情/编辑页 | `XxxEdit.vue` | 主实体完整详情 + 多面板编辑 | Manager（复杂模式）通过 `id` 进入 |
| 子面板/子模块 | `XxxItems.vue`、`XxxOrders.vue`、`XxxGroup.vue` 等 | 主实体的子数据块（列表、关联表） | 详情页 `XxxEdit.vue` |
| 弹窗/选择器/导入 | `XxxSelector.vue`、`XxxImport.vue`、`XxxEditDialog.vue` 等 | 选择、导入、弹窗内编辑 | Manager 或 详情页 |

---

## 详情页组件（XxxEdit.vue）

用于复杂模式下的**独立详情编辑页**，对应「开发前端页面」中的「详情/编辑页（domain）」约定。

### 文件与入参

- **文件**：`src/application/view/domain/<domain>/XxxEdit.vue`
- **入参**：由 manager 传入当前记录 id，例如 `defineProps<{ id: number }>()`（与 route query 的 id 一致）。

### 数据与状态

- **使用 `useDataDetail<XxxDto>()`**（不要用 `useDataEditor`）：
  - `detail.load(data)`：初次加载或刷新时注入服务端数据；
  - `detail.data`：当前展示/编辑的数据，表单绑定此对象；
  - `detail.startEdit()` / `cancelEdit()` / `endEdit()`：切换编辑态；
  - `detail.startWriting()` / `finishWriting()`：写操作期间 loading；
  - `detail.startLoading()` / `finishLoading()`：拉取数据期间 loading。
- **加载时机**：在 `onMounted` 或 `watch(props.id)` 中根据 `props.id` 调用 `xxxApi.getById(props.id)`，将结果 `detail.load(result)`；若有子数据（如物料需求、订单列表）需单独接口，则在同一次加载流程中请求并写入本地 state。
- **通常不需要 watch**：采用 useDataDetail 时，父页面一般会用 **app-window** 包裹该 domain 组件；app-window 关闭时会自动销毁内部 UI，下次打开时组件会重新挂载。因此只需在 **onMounted** 里根据 `props.id` 加载一次即可，无需 `watch(props.id)`。仅当父页面不用 app-window（例如同一页内通过 v-if 切换详情）且 id 会变化时，才需要 watch id 并重新 load。

### 布局与子组件

- **根布局**：`<app-page :is-loading="detail.isLoading" use-scroll>`，内部用 `v-if="detail.isReady"` 包住主内容。
- **主信息区**：使用 `<app-panel>`，标题区可展示编号、名称、状态等；内容区为 `el-form`，只读时用 `<span>` 展示，编辑时用 `el-input` 等，通过 `detail.isEditing` 切换。
- **子模块**：每个子块（如「相关订单」「收料单条目」「BOM 组」）再包一层 `<app-panel>`，或复用现有 domain 子组件（如 `MaterialReceiptItems`、`BulkBomOrders`）。子组件通过 **props 传入主实体或主实体 id + 子数据**，通过 **`@saved`、`@deleted`、`@created`** 等通知父组件；父组件在回调中**重新调用 load 方法**（如 `loadPlan()`、`loadReceipt()`）刷新详情。

### 操作与事件

- **保存**：表单 `validate` → `xxxApi.save(detail.data)` → `detail.load(saved)` 或 `detail.merge(saved)`，再 `detail.endEdit()`；成功后如需通知 manager 刷新列表可 `emit('saved')`（按需）。
- **删除**：确认后调用 `xxxApi.delete(detail.data.id)`，成功后 **`emit('deleted')`**，manager 收到后执行 `backToList()` 并刷新列表。
- **提交/撤销/关闭等**：调用对应 api，更新后 `detail.merge(resp)` 或 `detail.load(resp)`，必要时 `emit('saved')` 或 `emit('submit')`。
- **写操作**：包在 `detail.startWriting()` / `finishWriting()` 中；错误处理遵循「开发前端页面」：不在无意义处 catch，仅在需向编辑器/用户反馈时 catch 并做最小处理。

### 权限与按钮

- **显隐/禁用**：使用与 manager 一致的 **XxxService**（如 `BulkPlanService.canEdit(row)`、`MaterialReceiptService.canSubmit(row)`）控制按钮的显示与禁用。
- **按钮组**：放在 `app-panel` 的 `#buttons` 中，常见：保存、修改、取消、提交、撤销、关闭、删除等，与业务状态一致。

### 参考文件

- 详情页结构、useDataDetail、多面板、子组件与 @saved/@deleted：`view/domain/bulk/BulkBomEdit.vue`、`view/domain/purchase/MaterialReceiptEdit.vue`
- Manager 如何挂载与传参：`view/manager/BulkBomMgr.vue`、`view/manager/MaterialReceiptMgr.vue`

---

## 子面板/子模块组件

被 **XxxEdit.vue** 引用，负责主实体下某一块子数据的展示与编辑（如订单列表、收料单条目、BOM 组、合同明细）。

### 职责

- **只关心一块子数据**：通过 props 接收「主实体」或「主实体 id + 子数据列表」；内部可维护本地 state（如勾选、弹窗显隐）。
- **写操作后通知父组件**：保存/删除/创建成功后 **`emit('saved')` / `emit('deleted')` / `emit('created')`**，父组件在监听中**重新拉取主数据**（例如 `@saved="loadPlan"`），保证详情页数据一致。

### Props 与事件约定

- **Props**：至少包含主实体或主实体 id，以及当前子数据（如 `items`、`orders`）。若子数据来自主实体嵌套（如 `detail.data.items`），可由父组件传入 `:items="detail.data.items || []"`。
- **Events**：`saved`、`deleted`、`created`（或 `orders-changed` 等与业务语义一致的事件名），无负载或仅传必要标识；父组件统一在回调里执行一次「重新 load 详情」的逻辑。

### 参考文件

- 子面板 + 表格 + 弹窗选择 + @saved/@deleted：`view/domain/bulk/BulkBomOrders.vue`、`view/domain/purchase/MaterialReceiptItems.vue`
- 父组件如何使用：`BulkBomEdit.vue` 中的 `<bulk-bom-orders … @orders-changed="loadPlan"/>`、`<material-receipt-items … @saved="loadReceipt"/>`

---

## 弹窗/选择器/导入组件

由 **manager** 或 **详情页** 打开，完成「选择一条/多条」「导入」「弹窗内编辑」等操作。

### 显隐与数据

- **显隐**：通过 `v-model`（如 `v-model="showOrderSelector"`）或 props + emit 控制；挂载在 manager 或 domain 页内。
- **选择器**：内部使用 `useDataGrid` 等拉取候选数据，用户确认后 **`emit('confirm', selectedItems)`** 或等价事件；父组件在回调中拿到选中数据并写入当前编辑上下文。
- **导入**：上传/解析完成后调用后端接口，成功后 **`emit('imported')`**，父组件在回调中刷新列表或详情。

### 参考文件

- Manager 引用 domain 弹窗：`view/manager/UserMgr.vue`（UserImportDialog）、`view/manager/BizDictMgr.vue`（BizDictImport）
- Domain 内选择器：`view/domain/bulk/BulkQuotationSelector.vue`（emit confirm）

---

## 与 Manager 规则的对齐

为尽量满足 **「开发前端页面」** 的 manager 规则，domain 组件应做到：

1. **数据**：详情页统一用 **useDataDetail**；加载用 `api.getById(id)` + `detail.load(data)`；子数据单独接口时在同流程内请求并更新 state。
2. **布局**：使用 **AppPage、AppPanel**；表格列优先 **formatter**，必要时再用 slot；日期用 **SystemFormats.date/datetime**。
3. **权限与按钮**：与 manager 共用 **XxxService** 的 `canEdit`、`canDelete`、`canSubmit` 等，保证列表与详情行为一致。
4. **事件**：详情页删除后必须 **emit('deleted')**，以便 manager 执行 `backToList()`；子组件写操作后 **emit('saved'/'deleted'/'created')**，父组件统一「重新 load」。
5. **错误与 loading**：写操作包在 `startWriting`/`finishWriting` 中；不写无意义的 catch，错误由框架统一处理，仅在需向当前上下文反馈时做最小 catch。
6. **命名**：详情页 `XxxEdit.vue`；子组件与业务语义一致（如 `XxxItems`、`XxxOrders`）；API、Dto、Query、Service 命名与 manager 层一致。

---

## 小结

| 你要写的 | 位置 | 数据/状态 | 与 Manager 的衔接 |
|----------|------|------------|-------------------|
| 详情/编辑页 | `domain/<domain>/XxxEdit.vue` | `useDataDetail`，getById + load | Manager 传 `id`，监听 `@deleted` 做 `backToList` |
| 子面板/子模块 | 同域下子组件 | props 主实体+子数据，内部 state 可选 | 父 Edit 在 `@saved`/`@deleted` 中重新 load 详情 |
| 弹窗/选择/导入 | 同域或公共 | 内部 grid/表单 | Manager 或 Edit 挂载，监听 `@imported`/`@confirm` 等刷新 |

按上述约定编写 domain 组件，即可支撑复杂模式下的 manager 页面，并与「开发前端页面」的列表、openById、详情切换、刷新规则保持一致。
