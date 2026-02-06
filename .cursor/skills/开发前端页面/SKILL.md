---
name: write-manager-page
description: 基于 motives-erp-ui 现有 manager 页面分析，指导如何开发「列表+管理」入口页。涵盖简单模式与复杂模式。
---

# 前端 Manager 列表+管理页开发

## 何时使用此技能

- 用户要求开发 **管理页**、**列表+编辑页**、**XxxMgr** 时
- 用户询问前端 manager 页面结构、简单模式与复杂模式区别、或如何做「列表+详情」时
- 需要新增「列表+管理」类入口页（客户/工厂/供应商等单表，或 BOM/收料等主从+独立详情）时

---

本技能基于 motives-erp-ui 中 `view/manager` 与 `view/domain` 的现有实现归纳，用于开发「列表+管理」类入口页面。

## 两种模式概览

| 维度 | 简单模式 | 复杂模式 |
|------|----------|----------|
| 代表 | CustomerMgr、FactoryMgr、SupplierMgr | BulkBomMgr + BulkBomEdit |
| 编辑入口 | 列表同页弹窗/抽屉（AppEditorWindow） | 列表 + 独立详情页（domain 下 XxxEdit） |
| 数据 | useDataGrid + useDataEditor | useDataGrid + useDataDetail（详情页） |
| 路由 | 单路由单页 | 单路由，通过 query `id` 切换列表/详情 |

---

## 简单模式：列表 + 同页编辑

适用于单表或主从关系简单、编辑表单与列表同屏即可完成的场景（如客户、工厂、供应商、款式、条款等）。

### 文件与结构

- **单文件**：`src/application/view/manager/XxxMgr.vue`
- **布局**：`<app-page>` 内
  1. **列表区**：`<app-grid-view :grid="xxxGrid" pagination show-query-form @query="queryXxx">`
     - `#form`：查询条件（`app-grid-params-field` + 输入/字典选择）
     - `#title`：新建按钮
     - `#buttons`：查询、重置
     - `#data`：`el-table`，行操作（编辑、提交/启用/停用、复制、删除等）
  2. **编辑区**：`<app-editor-window :editor="xxxEditor">` + `<app-editor-view>`，内为 `el-form` 表单

### 数据与 API

- **列表**：`useDataGrid<XxxDto>()`、`useDataGridParams<XxxQuery>({})`。查询：`xxxApi.query(gridParams.query, grid.pagination)` → `grid.updatePage(result)`；分页变化触发 `@query` 时再次请求。
- **编辑**：`useDataEditor<XxxDto>()`。新建：`xxxEditor.edit({ status: DRAFT })`；编辑：`xxxEditor.open()` 后 `await xxxApi.getById(id)` 再 `xxxEditor.edit(detail)`。保存：表单 `validate` → `xxxApi.save(editor.data)` → `editor.merge(response)`，再调用 `queryXxx()` 刷新列表。
- **API 文件**：`src/application/api/xxxApi.ts`，至少提供 `query(params, page)`、`getById(id)`、`save(dto)`、`delete(id)`；若有状态流则增加 `submit`、`enable`、`disable` 等。

### 业务规则与交互

- **显隐/禁用**：使用 `XxxService.canEdit(row)`、`canDelete(row)`、`canSubmit(row)` 等控制表格操作列与编辑区按钮。
- **删除/提交/启用/停用**：`Notifier.messageConfirm` 确认后调用对应 api，成功则 `editor.merge(resp)` 或 `editor.close()`，并 `queryXxx()`。
- **复制**：`XEUtils.clone(row, true)`，删除 `id`，设置 `status` 为草稿，再 `xxxEditor.edit(cloned)`。

### 参考文件

- 列表+表单结构、查询、保存、删除、状态按钮：`CustomerMgr.vue`、`FactoryMgr.vue`
- API 形态：`customerApi.ts`、`factoryApi.ts`
- 规则封装：`CustomerService.ts`、`FactoryService.ts`

---

## 复杂模式：列表 + 独立详情编辑页

适用于主从结构复杂、需多面板/多子模块的编辑页（如 BOM：清单主信息 + 关联订单 + 物料组 + 物料需求表）。

### 列表页（入口）

- **文件**：`src/application/view/manager/XxxMgr.vue`
- **行为**：
  - 默认展示列表：`app-grid-view`（查询、表格、新建、行操作）。
  - 「新建」可弹出**简单创建弹窗**（仅主表必要字段），保存后得到新 id，再**跳转详情**。
  - 行点击或「打开」：不打开同页编辑，而是**带 id 进入详情**（同一路由下通过 query `id` 切换视图）。

### 列表与详情的切换

- 使用 **`useOpenById()`**：得到 `id`（来自 route query）、`openById(id)`、`backToList()`（清空 id）、`onBackToList(fn)`（返回列表时回调，如刷新列表）。
- 模板约定：
  - 列表：`v-show="!id"` 的 `app-grid-view`。
  - 详情：`v-if="id"` 时渲染独立详情组件，如 `<xxx-edit :id="id" @deleted="backToList"/>`。详情页删除或「返回」时 `emit('deleted')`，父组件调用 `backToList()` 并刷新列表。

### 详情/编辑页（domain）

- **文件**：`src/application/view/domain/xxx/XxxEdit.vue`（与业务域一致，如 `domain/bulk/BulkBomEdit.vue`）。
- **编写规范**：详情页、子面板、弹窗选择器等 domain 组件的具体约定见 **「开发前端组件」** 技能。
- **入参**：通过父组件传入 `id`（即 route query 的 id），如 `defineProps<{ id: number }>()`。
- **数据**：**`useDataDetail<XxxDto>()`**（非 useDataEditor）：`load(data)` 展示、`startEdit()`/`cancelEdit()`/`endEdit()` 切换编辑态，保存时 `api.save(detail.data)` 后 `detail.load(saved)`、`detail.endEdit()`。
- **加载**：在 onMounted 或 watch(id) 中根据 `props.id` 调用 `xxxApi.getById(props.id)`，将结果 `planDetail.load(plan)`；若有子数据（如物料需求），再单独请求并写入本地 state。
- **布局**：`app-page` 内多个 `app-panel`，主信息表单 + 若干子组件（如订单关联、BOM 组、物料需求表）；子组件通过 `@saved`/`@deleted` 触发父组件重新 `loadPlan()` 等以刷新详情。

### 参考文件

- 列表入口、新建弹窗、openById、列表/详情切换：`BulkBomMgr.vue`
- 详情页、useDataDetail、多面板、子组件：`view/domain/bulk/BulkBomEdit.vue`
- 工具：`useOpenById.ts`、`useDataDetail.ts`

---

## 表格列规范

- **列属性顺序**：`label` 写在最前，其次 `prop`，再写 `width`（或 `min-width`），最后如需插槽再写 `v-slot:default="{row}"`。
- **能不用 slot 就不用**：优先用 **formatter** 渲染单元格。框架已提供 `appGridFormatter`，见下「格式化示例」。
- **必须用 slot 时**：列定义采用**单行模式**——属性与 `v-slot:default="{row}"` 写在同一行，不要为单列再包一层 template。例如：`<el-table-column label="颜色" prop="color" width="80" v-slot:default="{row}">`，下一行起写单元格内容，最后 `</el-table-column>`。
- **日期格式**：使用 `application/common/const.ts` 中的 `SystemFormats.date`、`SystemFormats.datetime`，不要手写 `'YYYY-MM-DD'` 等魔法值。

### 格式化示例（AppGridFormatter 全覆盖）

引入：`import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'`。列优先用 formatter 单行写完；需要自定义内容时用 `v-slot:default="{row}"` 单行模式。

| 用途 | 写法（优先 formatter） | 说明 |
|------|------------------------|------|
| 链接可点 | `<el-table-column label="编号" prop="no" min-width="120" :formatter="appGridFormatter.link((row) => openById(row.id))"/>` | 空值显示 `-`，点击执行 handler(row) |
| 字典 | `<el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(StatusDict)"/>` | 可选第二参 `plain: true` 纯文本 |
| 空值占位 | `<el-table-column label="备注" prop="remark" min-width="100" :formatter="appGridFormatter.onEmpty('未填')"/>` | 空时显示标签，有值时显示 cellValue |
| 日期 | `<el-table-column label="交期" prop="deliveryDate" width="110" :formatter="appGridFormatter.date(SystemFormats.date)"/>` | 格式用 SystemFormats.date / SystemFormats.datetime |
| 日期时间 | `<el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>` | 同上 |
| 相对时间 | `<el-table-column label="更新时间" prop="updateAt" width="100" :formatter="appGridFormatter.timeAge()"/>` | 如「3 分钟前」 |
| 为真时标签 | `<el-table-column label="默认" prop="isDefault" width="80" :formatter="appGridFormatter.onTrue('默认', 'primary')"/>` | 第二参 type：primary/success/warning/danger/info |
| 是/否 | `<el-table-column label="启用" prop="enabled" width="80" :formatter="appGridFormatter.yesOrNo()"/>` | 可选 `yesOrNo('是','否', true)` 第三参为 true 时「是」用 warning |
| 后缀 | `<el-table-column label="数量" prop="qty" width="90" :formatter="appGridFormatter.suffix(' 件')"/>` | 空显示 `-`，否则 `cellValue + suffix` |
| 前缀 | `<el-table-column label="金额" prop="amount" width="100" :formatter="appGridFormatter.prefix('¥ ')"/>` | 空显示 `-`，否则 `prefix + cellValue` |
| 数字 | `<el-table-column label="数量" prop="qty" width="100" :formatter="appGridFormatter.number(2)"/>` | 小数位数，默认 2；0 会正常显示 |
| 金额 | `<el-table-column label="金额" prop="amount" width="120" :formatter="appGridFormatter.money(SystemDefaults.currency, 2)"/>` | 币种固定时用 formatter，空显示 `-` |
| 金额（按行币种） | `<el-table-column label="单价" prop="unitPrice" width="110" v-slot:default="{row}">` 内写 `<span>{{ row.unitPrice != null ? utils.formatter.money(row.unitPrice, {currency: row.currency}) : '-' }}</span>` `</el-table-column>` | 币种来自 `row.currency` 或上下文时用 **slot + utils**，引入 `import utils from '@/framework/util/Utils.ts'`；`utils.formatter.money(value, {currency: row.currency, digits: 2})` |
| 数组 Tag | `<el-table-column label="尺码" prop="sizes" min-width="120" :formatter="appGridFormatter.array()"/>` | 数组项用 AppTag 平铺，空或非数组显示空 |
| 搜索高亮 | `<el-table-column label="名称" prop="name" min-width="140" :formatter="appGridFormatter.highlight(gridParams.filter)"/>` | 需传入当前 grid 的 filter（如 gridParams.filter） |
| 操作列（slot） | `<el-table-column label="操作" prop="" align="center" fixed="right" width="130" v-slot:default="{row}">` 内写按钮组 `</el-table-column>` | 操作列必须用 slot，列头单行写 v-slot:default="{row}" |
| 自定义单元格（slot） | `<el-table-column label="颜色" prop="color" width="80" v-slot:default="{row}">` 内写 `{{ row.color }}` 或自定义组件 `</el-table-column>` | formatter 无法满足时用 slot，列头单行模式 |

- **formatter 列**：整列单行结束，如 `... :formatter="appGridFormatter.dict(StatusDict)"/>`。
- **slot 列**：开标签单行写齐属性与 `v-slot:default="{row}"`，换行写内容，再 `</el-table-column>`。
- **金额与币种**：整表统一币种时用 `appGridFormatter.money(currency, digits)`；**每行/每笔金额对应不同币种**（如 `row.currency`、`settlement.currency`、`props.currency`）时，用 slot + `utils.formatter.money(value, {currency: row.currency, digits: 2})`，引入 `utils from '@/framework/util/Utils.ts'`。

## Framework 组件与常量

- **优先使用 framework 下组件**：列表与编辑相关见 `src/framework/component/`，如 `AppPage`、`AppGridView`、`AppGridParamsField`、`AppEditorWindow`、`AppEditorView`、`AppDictSelect`、`AppDictRender`、`AppTag`、`AppPanel` 等；表格展示逻辑尽量用 `AppGridFormatter.tsx` 的 formatter，少写自定义列 slot。
- **常量**：`src/application/common/const.ts` 中
  - **SystemFormats**：`date`、`datetime`，用于日期/时间展示与提交格式。
  - **SystemDefaults**：如 `currency`、`BUDGET_CURRENCY` 等业务默认值。
  - **SystemPages**：各页面标识，菜单或权限用 `SystemPages.xxx_mgr`，避免魔法字符串。
- 新增业务常量时在 const 中集中定义，不在组件内写魔法值。

## 错误处理

- **原则上不写 catch**：接口错误由框架统一处理（如 http 拦截器弹窗或上报），业务代码无需 `catch (e) { console.error(...) }` 或 `catch (e) { Notifier.messageError(...) }`，让错误自然冒泡即可。
- **仅在有“当前上下文”需求时 catch**：例如在编辑窗内保存失败时，需要把错误展示在**编辑器日志区**（如 `receiptCreator.addError(e as Error)`），而不是仅靠全局提示——这类 catch 有意义，且 catch 内只做 `editor.addError(e)`，不再 `console.error` 或 `Notifier`。
- **不要**：无意义的 `catch (error) { console.error('xxx失败', error); }` 或 `catch (error) { Notifier.messageError('xxx失败'); }`，既不恢复状态也不向用户提供额外信息，应删除，由框架统一处理。
- **可以**：`try { ... await api.xxx(); ... } finally { editor.finishWriting(); }` 不写 catch；或仅在需向编辑器内日志追加错误时 `catch (e) { editor.addError(e as Error); }`。

## 通用约定

- **命名**：管理页组件 `XxxMgr.vue`，API `xxxApi.ts`，查询模型 `XxxQuery`，DTO `XxxDto`，业务规则 `XxxService`。
- **表格**：`el-table` 使用 `row-key="id"`，操作列 `fixed="right"`；列顺序与 formatter 用法见上文「表格列规范」。
- **表单**：`el-form` 配 `rules`，提交前 `formRef.value?.validate()`；编辑区用 `editor.data` 绑定，保存后 `editor.merge(response)` 或 `editor.close()`。
- **加载**：写操作包在 `editor.startWriting()`/`finishWriting()` 或 `detail.startWriting()`/`finishWriting()`；错误处理见上文「错误处理」。
- **菜单**：在 `AppDescriptor.ts` 的 `menus` 中注册 path 与 component，页面 name 优先用 `SystemPages.xxx`；简单模式只注册 Mgr 组件，复杂模式同一 path 注册 Mgr 组件（Mgr 内部根据 id 渲染列表或详情）。

---

## 如何选择模式

- **简单模式**：单表或主从字段少、编辑在一个表单内可完成、无需多 Tab/多面板。
- **复杂模式**：主从/多子实体、编辑需多块区域或子组件、有「主表 + 关联列表 + 嵌套编辑」时，用列表页 + 独立 domain 详情页，并通过 `id` 切换。
