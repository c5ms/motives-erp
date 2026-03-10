---
name: 前端开发
description: 当用户要开发前端代码时，先阅读本 SKILL 的「代码结构」「模式总结」「依赖关系」「场景方案」「字典定义」「跨页快捷操作」，再编码；表格、枚举、常量以本 SKILL 为准。首先判定你要开发的前端属于简单模式还是高级模式，然后去阅读相关的典型示例，绝对不可以自己发挥，一定要在约束框架下开发。
---

# 前端开发

执行前端页面/组件相关任务时，先阅读本 SKILL 的「代码结构」「模式总结」「依赖关系」「场景方案」「字典定义」「跨页快捷操作」，再编码；表格、枚举、常量以本 SKILL 为准。首先判定你要开发的前端属于简单模式还是高级模式，然后去阅读相关的典型示例，绝对不可以自己发挥，一定要在约束框架下开发。

---

## 1. 代码结构

前端工程 `motives-erp-ui`，源码在 `src` 下，业务代码在 **application**，通用能力在 **framework**。

- **application.view.manager**（列表入口）：每个业务一个 XxxMgr.vue，如 CustomerMgr.vue、BulkOrderMgr.vue、SampleUsageMgr.vue。负责列表、查询、新建入口、打开详情、删除；简单模式时也在此文件内用 AppEditorWindow 做弹窗编辑。
- **application.view.domain.\***（详情与子组件）：按业务分子目录，如 `domain/bulk`、`domain/develop`、`domain/material`。详情页为 XxxEdit.vue（如 BulkOrderEdit.vue、SampleUsageEdit.vue）；同目录下放该业务的子面板（如 BulkOrderItems.vue、SampleOrderCharges.vue），通过 props 接主数据、emit('saved'/'deleted') 通知父组件刷新。
- **application.view.support**：选择器（select）、链接（link）、单元格（cell）等可复用组件，被 Mgr/Edit 引用。
- **application.view.common**：通用布局或区块，如 HeroHeader.vue、HeroStat.vue，供详情页标题区使用。
- **application.api**：按资源一个文件，如 bulkOrderApi.ts、sampleUsageApi.ts，封装后端 资源名.动作 的请求。
- **application.model**：**dto**、**query**、**vo**、**enums**（状态等枚举）。与后端 DTO/枚举一致。**application.dictionary**：SysDictionary、BizDictionary，枚举的展示注册与业务字典定义在此。**DTO 一个聚合根一个文件**，主 DTO 与子项可同文件或子项单独文件（典型见 MaterialPurchaseContractDto）；**全部命名导出**（`export interface XxxDto`），禁止 default；关联对象用 `Partial<XxxDto>`，外键与嵌套成对（xxxId + xxx）。
- **application.service**：前端业务规则，如 XxxService.canEdit、canSubmit、canDelete，供模板里按钮禁用与展示逻辑使用，不请求接口。
- **framework**：**layout**（AppLayout、AppPage）、**component**（AppGridView、AppPanel、AppEditorWindow、AppDictSelect 等）、**util**（useDataGrid、useDataEditor、useDataDetail、useOpenById、Notifier、appGridFormatter 等）。业务代码只依赖 framework，不反向依赖。AppLayout 为顶层布局（菜单 + router-view），AppPage 为页面级容器（导航条 + #buttons + main slot）；AppPanel 有 `interactive` 属性，为 true 时呈可点击卡片样式（hover 阴影、边框高亮、@click）。

单业务一条线：Mgr 调 api 与 useDataGrid/useOpenById；详情 Edit 调 api 与 useDataDetail；子面板接收 props、emit saved/deleted。

**Layout 层级**（`framework/layout`）：AppLayout（顶层，菜单 + router-view）→ AppPage（页面级，导航条 + #buttons + main slot）。高级模式 Mgr 入口用 `<app-page v-show="!id">` 包裹 `<app-grid-view>`；详情页用 `<app-page>` 作根，`<template #buttons>` 放流程控制，`<hero-header>` 显示单据头信息，编辑按钮在 app-panel #buttons。

---

## 2. 模式总结

| 模式 | 参考 | 形态说明 |
|------|------|----------|
| **简单模式** | Customer、Factory | 单文件 XxxMgr.vue：列表 + AppEditorWindow 弹窗编辑；useDataGrid + useDataEditor；新建 `editor.edit({ status: XxxStatus.DRAFT.name })`，编辑 getById → editor.edit。 |
| **高级模式** | BulkOrder、采购合同 | Mgr 入口：`<app-page v-show="!id">` 包裹 `<app-grid-view>`，`<XxxEdit v-if="id" />` 展示详情；详情页：`<app-page>` 根 + `<template #buttons>` 流程控制 + `<hero-header>` 单据头 + app-panel 多区块；编辑按钮在 app-panel #buttons；子面板 @saved 刷新、@deleted → backToList。 |
| **卡片模式** | 采购合同 | Mgr 列表用 app-panel（interactive）替代表格；grid 布局，每项一个 app-panel；#title、#buttons、默认 slot、#footer；左信息右图用 flex。 |

目录：view/manager/ 列表入口；view/domain/<domain>/ 详情与子组件（XxxEdit、XxxItems）。

---

## 3. 依赖关系（从入口到最底层）

**页面与数据流**：Mgr（入口）→ API → 后端；Mgr 内列表用 useDataGrid + useDataGridParams，编辑/新建用 useDataEditor 或 useOpenById 打开详情。

| 层级 | 职责 | 依赖 |
|------|------|------|
| **Mgr 页** | 列表、查询、新建入口、打开详情、删除 | api、useDataGrid、useDataEditor/useOpenById、XxxService（canXxx） |
| **详情/Edit 页** | 主信息表单、子面板、保存/提交/撤销 | useDataDetail、api、formRef、子组件（emit saved/deleted） |
| **子面板/Items** | 明细表格、行内编辑或弹窗、保存/删除 | props 接收主数据、api.saveItems/removeItems、emit('saved') |
| **选择器** | 搜索、选择、回填 | api.query/getById、v-model 或 emit('confirm', selected) |

禁止：在模板里写 `status === 'DRAFT'`，用 XxxService.canEdit/canSubmit/canDelete；日期/金额/状态列手写格式化，用 appGridFormatter；魔法字符串，用 const/SystemFormats/SystemPages/枚举；DTO/query/vo 用 default 导出，应全部命名导出。

**DTO 约定**（典型模式见 MaterialPurchaseContractDto）：一个聚合根一个文件；主 DTO 与子项可同文件或子项单独文件（复杂聚合如采购合同子项单独）；全部 `export interface XxxDto` 命名导出，禁止 default；字段全部 `?` 可选；外键与嵌套成对 `xxxId?: number` + `xxx?: Partial<XxxDto>`；关联对象统一用 Partial 包裹；子列表 `items?: Array<XxxItemDto>`；用 `import type` 引入关联 DTO。

---

## 4. 场景方案

- **如果要** 做列表页 **，就** useDataGrid + useDataGridParams，查询 form + 表格 #data，`query-form-label-width="5em"`，表格 border、row-key="id"，操作列 fixed="right"、el-button-group。
- **如果要** 做列表页卡片模式 **，就** 用 `app-panel` + `interactive` 属性，在 Mgr 的 #data 内 `grid` 布局，每个 item 一个 `app-panel`；`interactive` 为 true 时具备 hover 阴影、边框高亮、cursor-pointer 及 @click；`#title` 放主标识，`#buttons` 放操作按钮（@click.stop），默认 slot 放内容，`#footer` 放状态/摘要；左信息右图时 body 用 `flex gap-2`，左 `flex-1 min-w-0 space-y-1 text-xs`，右 `shrink-0` 图片；key-value 行用 `flex items-center gap-1`，标签 `text-gray-500 w-18 shrink-0`，值 `font-medium text-gray-800 truncate`。参考 StyleMgr、MaterialPurchaseContractMgr。
- **如果要** 做弹窗新建/编辑（简单模式） **，就** AppEditorWindow + useDataEditor，新建 `editor.edit({ status: XxxStatus.DRAFT.name, ... })`，编辑 getById → editor.edit；保存前 validate，api.save → editor.close 或 openById。
- **如果要** 做详情页（高级模式） **，就** props { id }、useDataDetail、onMounted load(getById)；**布局**：`<app-page>` 作根，`<template #buttons>` 放流程控制（提交、撤销、删除等），`<hero-header>` 放 title/meta/stats 显示单据头信息，app-panel #buttons 放编辑控制（保存、修改、取消），主信息表单 + 子面板放在 app-panel 内或下方；保存 validate → api.save → load；@deleted → backToList。参考 BulkOrderEdit、MaterialPurchaseContractEdit。
- **如果要** 做子面板（明细表） **，就** 子组件接收主数据，保存/删除后 emit('saved')，父组件在 @saved 里重新 load。
- **如果要** 发现主数据变更时刷新子数据 **，就** 用 `watch(() => detail.data?.version, ...)`（或主数据的 version 所在路径），在回调里重新 load 或刷新子面板依赖的数据，避免主表保存后子区域仍为旧数据。
- **如果要** 状态比较/按钮是否可用 **，就** 用 XxxService.canEdit、canSubmit、canDelete 等，禁止在页面写 `status === 'DRAFT'`。
- **如果要** 表格列展示 **，就** 用 `appGridFormatter.link/dict/date/money/number/onEmpty` 等，禁止列里 `|| '-'` 或手写状态文案；状态列用 `appGridFormatter.dict(SysDictionary.Xxx)` 或 `<app-dict-render>`。
- **如果要** 日期/金额/常量 **，就** SystemFormats.date|datetime、utils.formatter.money、SystemDefaults、SystemPages，禁止手写格式或路由字符串。
- **如果要** 枚举展示或比较 **，就** 从 `@/application/model/enums/XxxStatus.ts` 引入；新建设值用 `XxxStatus.DRAFT.name`；展示用 SysDictionary.Xxx + formatter 或 app-dict-render。
- **如果要** 删除或状态变更 **，就** Notifier.messageConfirm 确认 → api.delete/submit/revoke → query 或 detail.load、emit('saved')；编辑中 startWriting/finishWriting。
- **如果要** 表单校验与重置 **，就** formRef useTemplateRef，提交前 get(formRef)?.validate()，取消或重置后 clearValidate；编辑态 `:disabled="!detail.isEditing"`。
- **如果要** 复制一条 **，就** XEUtils.clone 去掉 id、version、no，status 设为草稿，子项按需过滤。
- **如果要** 输入数字 **，就** 用 `<el-input type="number" v-model="row.quantity" />`，禁止用 el-input-number 或普通 input。
- **如果要** 设计或新增 DTO **，就** 参考 MaterialPurchaseContractDto：一个聚合根一个文件；主 DTO 与子项（ItemDto、EntryDto 等）可同文件或子项单独文件；全部 `export interface XxxDto` 命名导出，禁止 default；字段全部可选 `?`；外键与嵌套成对 `xxxId?: number` + `xxx?: Partial<XxxDto>`，关联对象用 Partial 包裹表示可能部分回填；子列表 `items?: Array<XxxItemDto>`；用 `import type` 引入关联 DTO。禁止在关联 DTO 上写完整类型，统一用 Partial。
- **如果要** 注册新菜单 **，就** 在 `application/AppDescriptor.ts` 的 `menus` 数组中找到对应菜单组，在 `children` 中添加一项：`{label: "菜单名", name: "xxx_mgr", path: "/XxxMgr", component: XxxMgr}`；图标在文件顶部从 `@icon-park/vue-next` 导入，用 `markRaw(Icon)` 包裹；开发中功能加 `isDeveloping: true`。

---

## 5. 字典定义

**系统字典（SysDictionary）**：与后端枚举一一对应，用于状态、类型等固定选项的展示与筛选。

- **定义**：在 `application/model/enums/` 下新增枚举文件，如 `XxxStatus.ts`，格式为 `export default { DRAFT: { name: "DRAFT", label: "草稿", type: "info" }, ... }`（name 与后端枚举值一致，label 为展示文案，type 用于标签颜色）。
- **注册**：在 `application/dictionary/SysDictionary.ts` 中 import 该枚举，并写入 `XxxStatus: Dictionary.fromObject(XxxStatus)`。
- **使用**：模板或表格用 `SysDictionary.XxxStatus`、`appGridFormatter.dict(SysDictionary.XxxStatus)`、`<app-dict-render :dictionary="SysDictionary.XxxStatus" :value="row.status"/>`、`<app-dict-select :dictionary="SysDictionary.XxxStatus" v-model="..."/>`。禁止手写「草稿」「已启用」等文案。

**状态颜色规范**：定义字典时必须遵守以下颜色规则，确保语义一致。

| 状态类型 | 颜色 | 说明 | 典型值 |
|----------|------|------|--------|
| **待处理/需关注** | `warning` | 需要用户处理或待办 | 草稿中、待办、待生产、待结算、待排产、未完成 |
| **进行中/中性** | `primary` | 正常进行中的状态 | 进行中、开发中、执行中、审批中、合同草稿、盘点中 |
| **已完成/成功** | `success` | 已完成或生效 | 已完成、已生效、已启用、正常、已排产、已结算、合同生效 |
| **终止/重要** | `danger` | 已取消/撤销/禁用/作废/拒绝 | 已取消、已撤销、已禁用、已作废、审批拒绝、已结束、已终止 |

**示例**：
```typescript
// 正确：草稿用 warning
DRAFT: {name: "DRAFT", label: "草稿中", type: "warning"}

// 正确：待办用 warning
PENDING: {name: "PENDING", label: "待办", type: "warning"}

// 正确：已完成用 success
COMPLETED: {name: "COMPLETED", label: "已完成", type: "success"}

// 正确：已取消用 danger
CANCELED: {name: "CANCELED", label: "已取消", type: "danger"}

// 错误：已禁用不应该是 primary
DISABLED: {name: "DISABLED", label: "已禁用", type: "danger"} // ✅ 应该是 danger
```

**业务字典（BizDictionary）**：来自后端字典表或配置，用于币种、支付方式、国家、单位等可配置选项。

- **定义**：在 `application/dictionary/BizDictionary.ts` 中增加一项，格式为 `Xxx: Dictionary.fromSchema({ code: 'Xxx', label: '中文名', extension: [] })`，code 与后端字典 code 一致，数据由 bizDictApi 等按需加载到 Dictionary。
- **使用**：与系统字典相同，用 `bizDictionary.Currency`、`appGridFormatter.dict(bizDictionary.Currency)`、`<app-dict-select :dictionary="bizDictionary.Currency"/>` 等。禁止魔法字符串。

---

## 6. 跨页快捷操作（快捷跳转并带参执行）

**场景**：从 A 页发起「跳转到 B 页并携带上下文自动执行某操作」（例如在排产/采购计划页点击「创建采购合同」→ 跳转到采购合同管理页并自动打开新建弹窗且带供应商、客户等参数）。

**实现**：

- **常量**：在 `application/common/const.ts` 的 `SystemDefaults` 中定义 `QUICK_ACTION_XXX: 'quick-action-xxx'`，key 全局唯一，禁止魔法字符串。
- **发起方（A 页）**：在跳转前调用 `putQuickActions(SystemDefaults.QUICK_ACTION_XXX, data)` 写入 key 与携带数据（如 `{ supplierId, customerId, ... }`），然后执行路由跳转到 B 页（如 `router.push(...)` 或菜单导航）。数据默认约 5 分钟过期，可传 `{ expiresIn }` 调整。
- **接收方（B 页）**：在目标页的 setup 中调用 `onQuickAction(SystemDefaults.QUICK_ACTION_XXX, (data) => { ... })`，在 onMounted 时若存在该 key 的未过期数据则执行回调（如 `editor.edit(data)` 打开新建并回填），执行后该次数据会被消费删除，避免重复执行。
- **工具**：`putQuickActions`、`onQuickAction`、`hasQuickAction(key)`、`getQuickAction(key)` 来自 `@/framework/util/QuickActions.ts`。

参考：MaterialPurchaseContractMgr（onQuickAction 打开新建并回填）、MaterialPurchaseMgr / MaterialSchedules（putQuickActions 后跳转）、InventoryTransferOrderMgr（onQuickAction 创建调拨单并带工厂等参数）。

---

## 7. 典型示例

| 模式 | 示例文件 |
|------|----------|
| 简单模式（列表 + 弹窗编辑、useDataGrid、useDataEditor） | 同目录 **`examples/简单模式-基础模块.md`** |
| 高级模式（Mgr + Edit、useOpenById、app-page、hero-header、子面板） | 同目录 **`examples/高级模式-大货模块.md`** |

需要抄写或对照时再打开对应示例文件。
