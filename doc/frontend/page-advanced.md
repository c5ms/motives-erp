# 复杂页面开发

> **解决场景**：业务单据开发（列表+详情页切换、详情页开发、卡片列表）

---

## 模式总览

| 模式 | 文件 | Hooks | 适用场景 |
|------|------|-------|---------|
| **列表+详情** | `XxxMgr.vue` + `XxxEdit.vue` | `useOpenById` | 业务单据，列表 + 详情页切换 |
| **详情页** | `XxxEdit.vue` | `useDataDetail` | 业务单据详情页 |
| **卡片列表** | `XxxMgr.vue` | `useOpenById` + `useDataEditor` | 合同、订单等卡片展示 |

---

# 列表+详情模式

> **应用场景**：业务单据，列表 + 详情页切换

**核心特征**：
- 单文件：`XxxMgr.vue`（列表入口 + 创建弹窗）
- Hooks：`useDataGrid` + `useDataEditor` + `useOpenById`
- 切换逻辑：`v-show="!id"` + `v-if="id"`（通过 URL 参数控制）
- 创建弹窗：选择器关联预填 + 显示信息
- 适用：业务单据、需要独立详情页

---

## 代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`


```vue
<template>
  <!-- === 6. 列表页：有 id 时隐藏 === -->
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <!-- 查询表单 -->
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入编号"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.XxxStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>
      
      <!-- 工具栏 -->
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      
      <!-- 表格 -->
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <!-- 编号：点击打开详情页 -->
          <el-table-column label="编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)"/>
          <!-- 状态：字典列 -->
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.XxxStatus)"/>
          <!-- 客户：关联对象 -->
          <el-table-column label="客户" prop="customer.shortName" width="130"/>
          
          <!-- 操作列 -->
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="150">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)"/>
              <el-button :disabled="!row.$action?.delete" :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    
    <!-- === 7. 创建弹窗 === -->
    <app-editor-window :editor="creator" title="创建 XXX" width="1000px">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="10em" @submit.prevent>
          <div class="grid grid-cols-2 pt-8 pr-12">
            <!-- 客户：必填 -->
            <el-form-item :rules="[{required:true}]" label="客户" prop="customerId">
              <customer-select-v2 v-model="creator.data.customerId"/>
            </el-form-item>
            <!-- 日期：必填 -->
            <el-form-item :rules="[{required:true}]" label="日期" prop="orderDate">
              <el-date-picker v-model="creator.data.orderDate" type="date" value-format="YYYY-MM-DD"/>
            </el-form-item>
          </div>
        </el-form>
        
        <div class="text-center">
          <el-button :loading="creator.isLoading" type="primary" @click="save">保存</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>
  
  <!-- === 8. 详情页：有 id 时显示 === -->
  <xxx-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script setup lang="ts">
// === 1. 引入依赖 ===
import { onMounted, useTemplateRef } from "vue"
import { Plus, CopyDocument, Delete, Search, RefreshLeft } from "@element-plus/icons-vue"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/component/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue"
import AppEditorView from "@/framework/component/AppEditorView.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useDataEditor from "@/framework/util/useDataEditor"
import useOpenById from "@/framework/util/useOpenById"
import Notifier from "@/framework/util/Notifier"
import appGridFormatter from "@/framework/component/AppGridFormatter"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import SysDictionary from "@/application/dictionary/SysDictionary"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxQuery } from "@/application/model/query/XxxQuery"
import XxxEdit from '@/application/view/domain/xxx/XxxEdit.vue'

// === 2. 核心状态 ===
const formRef = useTemplateRef<FormInstance>('formRef')
const grid = useDataGrid<XxxDto>()
const creator = useDataEditor<XxxDto>()  // 创建弹窗
const params = useDataGridParams<XxxQuery>({})

// === 3. 列表/详情切换（关键）===
const { id, backToList, openById, onBackToList } = useOpenById()

// 返回列表时刷新
onBackToList(() => {
  query()
})

// === 4. 查询逻辑 ===
const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await xxxApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

// === 5. CRUD 操作 ===
const handleCreate = () => {
  creator.edit({ status: XxxStatus.DRAFT.name })
}

const handleOpen = (row: XxxDto) => {
  openById(row.id)  // 打开详情页，URL 变为 ?id=123
}

const save = async () => {
  await formRef.value?.validate()
  try {
    creator.startWriting()
    const saved = await xxxApi.save(creator.data!)
    creator.close()
    openById(saved.id)  // 创建后直接打开详情页
    await query()
  } finally {
    creator.finishWriting()
  }
}

const handleDelete = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    await xxxApi.delete(row.id!)
    await query()
    Notifier.messageSuccess("已删除")
  } catch (e) {
    Notifier.showError(e as Error)
  }
}

const handleCopy = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定复制？')
  try {
    const copied = await xxxApi.copy(row.id!)
    openById(copied.id)  // 复制后打开新详情页
    await query()
  } catch (e) {
    Notifier.showError(e as Error)
  }
}

onMounted(query)
</script>
```

---

## 核心规则

- ✅ 列表/详情切换用 `useOpenById`，通过 URL 参数 `id` 控制
- ✅ 列表页用 `v-show="!id"`，详情页用 `v-if="id"`
- ✅ 详情页删除后用 `@deleted="backToList"` 返回列表
- ✅ 创建后用 `openById(saved.id)` 直接打开详情页
- ✅ 返回列表时用 `onBackToList(() => query())` 刷新列表
- ❌ 禁止用 `v-if` 控制列表页（会导致组件重新渲染）

---

## 创建弹窗选择器关联预填

> **应用场景**：选择器选择后自动预填关联数据

```vue
<template>
  <!-- 选择器：注意 @select 事件 -->
  <supplier-select-v2 
    v-model="creator.data.supplierId" 
    @select="handleSupplierSelect"/>
</template>

<script setup lang="ts">
// === 选择器选择回调（关键）===
const handleSupplierSelect = (supplier: SupplierDto | null) => {
  if (!supplier || creator.data?.id) {
    return  // 新建时才预填，编辑时不覆盖
  }
  
  // 预填供应商的默认值
  if (supplier.paymentTerm && !creator.data.paymentTerm) {
    creator.data.paymentTerm = supplier.paymentTerm
  }
  if (supplier.paymentMethod && !creator.data.paymentMethod) {
    creator.data.paymentMethod = supplier.paymentMethod
  }
  if (supplier.settlementCurrency && !creator.data.currency) {
    creator.data.currency = supplier.settlementCurrency
  }
}
</script>
```

---

## 创建弹窗选择器关联显示信息

> **应用场景**：选择器选择后显示关联信息，确认选择正确

```vue
<template>
  <!-- 选择器：注意 @select 事件 -->
  <material-purchase-contract-select 
    v-model="creator.data.contractNo" 
    @select="handleSelectContract"/>
  
  <!-- 关联信息显示（关键）===
  <el-form-item v-if="selectedContract" label="合同信息">
    <div class="text-sm text-gray-600 space-y-0.5">
      <div>供应商：{{ selectedContract.supplier?.shortName }}</div>
      <div>客户：{{ selectedContract.customer?.shortName }}</div>
      <div>物料类型：{{ SysDictionary.MaterialCategory.findLabel(selectedContract.materialCategory) }}</div>
    </div>
  </el-form-item>
</template>

<script setup lang="ts">
// === 关联实体 ref（关键）===
const selectedContract = ref<ContractDto | null>(null)

// === 选择器选择回调 ===
const handleSelectContract = (contract: ContractDto | null) => {
  selectedContract.value = contract
  creator.data.contractId = contract?.id  // 同时设置 ID
}
</script>
```

---

## 核心规则补充

| 规则 | 说明 |
|------|------|
| 预填用 @select | 选择器 `@select` 回调中预填关联数据 |
| 预填判断空值 | `if (!creator.data.xxx)` 只预填空字段，不覆盖已有值 |
| 显示用独立 ref | 关联信息显示用独立的 ref，不放在 creator.data 中 |
| 新建时才预填 | `if (!creator.data?.id)` 判断是新建才预填 |
| 同时设置 ID | `@select` 回调中同时设置关联 ID |

---

## 典型案例

- `application/view/manager/MaterialPurchaseContractMgr.vue`（采购合同：选择器关联预填）
- `application/view/manager/MaterialPurchaseReceiptMgr.vue`（收料单：选择器关联显示信息）
- `application/view/manager/BulkOrderMgr.vue`（大货订单）

---

# 详情页模式

> **应用场景**：业务单据详情页，展示和编辑完整信息

**核心特征**：
- 单文件：`XxxEdit.vue`（详情页）
- Hooks：`useDataDetail`（加载/编辑/保存）
- 头部展示：`HeroHeader` + `HeroStat`
- 内容组织：`AppPanel` + `el-tabs`
- 内弹窗：`ref` + `open` 方法
- 加载关联实体：独立 ref + watch
- 适用：业务单据详情、字段多、有明细子表

---

## 代码示例

> **文件路径**：`application/view/domain/xxx/XxxEdit.vue`


```vue
<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <!-- === 6. HeroHeader（头部展示）=== -->
    <hero-header :title="detail.data?.no ?? 'XXX 详情'">
      <!-- meta: 重要识别信息（用 · 分隔）-->
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data!.customer?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data!.amount ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data!.currency ?? '-' }}</span>
        </div>
      </template>
      
      <!-- stats: 关键状态/汇总（用 hero-stat）-->
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.XxxStatus" :value="detail.data?.status" text/>
        </hero-stat>
        <hero-stat label="总金额">{{ utils.formatter.money(detail.data?.totalAmount) }}</hero-stat>
        <hero-stat label="币种">{{ bizDictionary.Currency.findLabel(detail.data?.currency!) }}</hero-stat>
      </template>
    </hero-header>
    
    <!-- 工具栏按钮：注意 buttons 是 app-page 的插槽，不在 hero-header 内部 -->
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!detail.data?.$action?.submit" :icon="Upload" type="primary" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="!detail.data?.$action?.revoke" :icon="Close" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    
    <!-- === 7. 内容组织 === -->
    <div class="space-y-1">
      <!-- 基本信息 Panel -->
      <app-panel title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing" :disabled="!detail.data?.$action?.edit" :icon="Check" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" type="success" @click="handleSave()">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" @click="handleCancelEdit()">取消</el-button>
          </el-button-group>
        </template>
        
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data">
          <div class="grid grid-cols-2">
            <!-- 客户：必填 -->
            <el-form-item :rules="[{required:true}]" label="客户" prop="customerId">
              <customer-select-v2 v-model="detail.data.customerId" v-model:customer="detail.data.customer"/>
            </el-form-item>
            <!-- 日期：必填 -->
            <el-form-item :rules="[{required:true}]" label="日期" prop="orderDate">
              <el-date-picker v-model="detail.data.orderDate" type="date" value-format="YYYY-MM-DD"/>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>
      
      <!-- Tabs：明细/费用 -->
      <el-tabs type="border-card">
        <el-tab-pane label="明细">
          <!-- 子组件：传递聚合根 DTO，@saved 触发父组件刷新 -->
          <xxx-items :xxx="detail.data" @saved="load"/>
        </el-tab-pane>
        <el-tab-pane label="费用">
          <xxx-fees :xxx="detail.data" @saved="load"/>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script setup lang="ts">
// === 1. 引入依赖 ===
import { onMounted, useTemplateRef, watch } from "vue"
import { Check, Back, Delete, Upload, Close } from "@element-plus/icons-vue"
import type { FormInstance } from "element-plus"
import AppPage from "@/framework/component/AppPage.vue"
import AppPanel from "@/framework/component/AppPanel.vue"
import HeroHeader from "@/application/view/common/HeroHeader.vue"
import HeroStat from "@/application/view/common/HeroStat.vue"
import useDataDetail from "@/framework/util/useDataDetail"
import Notifier from "@/framework/util/Notifier"
import SysDictionary from "@/application/dictionary/SysDictionary"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import XxxItems from '@/application/view/domain/xxx/XxxItems.vue'
import XxxFees from '@/application/view/domain/xxx/XxxFees.vue'

// === 2. Props 定义 ===
const props = defineProps<{
  id: number  // 从 Mgr 传入
}>()

const emit = defineEmits<{
  deleted: []  // 删除后通知 Mgr
}>()

// === 3. 核心状态 ===
const formRef = useTemplateRef<FormInstance>('formRef')
const detail = useDataDetail<XxxDto>()

// === 4. 加载逻辑 ===
const load = async () => {
  detail.startLoading()
  try {
    const data = await xxxApi.getById(props.id)
    detail.load(data)
  } finally {
    detail.finishLoading()
  }
}

// === 5. CRUD 操作 ===
const handleSave = async () => {
  await formRef.value?.validate()
  try {
    detail.startWriting()
    const saved = await xxxApi.save(detail.data!)
    detail.merge(saved)
    detail.endEdit()
    Notifier.messageSuccess("已保存")
  } finally {
    detail.finishWriting()
  }
}

const handleCancelEdit = async () => {
  if (detail.isChanged) {
    await Notifier.messageConfirm('有未保存的更改，确定取消？')
  }
  detail.cancelEdit()
}

const handleSubmit = async () => {
  await Notifier.messageConfirm('确定提交？')
  try {
    detail.startWriting()
    const saved = await xxxApi.submit(detail.data!.id!)
    detail.merge(saved)
    Notifier.messageSuccess("已提交")
  } finally {
    detail.finishWriting()
  }
}

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除？')
  try {
    detail.startWriting()
    await xxxApi.delete(detail.data!.id!)
    Notifier.messageSuccess("已删除")
    emit('deleted')  // 通知 Mgr 返回列表
  } finally {
    detail.finishWriting()
  }
}

onMounted(load)
</script>
```

---

## 核心规则

### HeroHeader 规范

- ✅ **meta slot**：放重要识别信息（客户/供应商 · 款号 · 数量），用 `·` 分隔
- ✅ **stats slot**：放关键状态/汇总（状态、总金额、币种），使用 `hero-stat` 组件
- ❌ 禁止在 meta slot 放状态（状态应在 stats slot）
- ⚠️ **buttons slot 属于 app-page，不在 hero-header 内部**

### 子组件开发规范

- ✅ Props 传递聚合根 DTO（`:xxx="detail.data"`）
- ✅ watch `version` 感知数据变化
- ✅ 通过 `emit('saved')` 通知父组件刷新
- ❌ 禁止使用 `useArrayEditor(() => props.xxx)` 单独初始化

### useDataDetail 规范

- ✅ 状态判断用 `detail.data?.$action?.edit`
- ✅ 保存后用 `detail.merge(saved)` 合并数据
- ✅ 取消编辑用 `detail.cancelEdit()` 回滚数据
- ❌ 禁止直接修改 `detail.data`

---

## 详情页内弹窗

> **应用场景**：详情页内打开弹窗添加数据（如收料明细）

```vue
<template>
  <!-- 弹窗组件：注意 ref 和 @success -->
  <xxx-add-dialog
    ref="addDialogRef"
    :xxx-id="detail.data?.id"
    :entry="addDialog.currentEntry"
    @success="handleAddSuccess"/>
  
  <!-- 触发按钮 -->
  <el-button :icon="Plus" @click="handleOpenAddDialog(entry)">添加</el-button>
</template>

<script setup lang="ts">
// === 1. 弹窗 ref（关键）===
const addDialogRef = ref<InstanceType<typeof XxxAddDialog>>()
const addDialog = reactive({
  currentEntry: null as XxxEntryDto | null
})

// === 2. 打开弹窗（关键）===
const handleOpenAddDialog = (entry: XxxEntryDto) => {
  addDialog.currentEntry = entry
  addDialogRef.value?.open(entry)  // 通过 ref 调用 open 方法
}

// === 3. 弹窗成功回调 ===
const handleAddSuccess = async () => {
  await load()  // 刷新详情页
  emit('saved')
}
</script>
```

---

## 加载关联实体

> **应用场景**：详情页需要加载并显示关联实体（如收料单显示合同信息）

```vue
<template>
  <!-- 显示关联实体信息 -->
  <app-panel :is-loading="contractLoading">
    <el-descriptions v-if="contract" :column="4" border>
      <el-descriptions-item label="合同编号">{{ contract.no }}</el-descriptions-item>
      <el-descriptions-item label="供应商">{{ contract.supplier?.shortName }}</el-descriptions-item>
    </el-descriptions>
  </app-panel>
</template>

<script setup lang="ts">
// === 1. 关联实体 ref（关键）===
const contract = ref<ContractDto | null>(null)
const contractLoading = ref(false)

// === 2. 加载关联实体（关键）===
const loadContract = async (contractId: number | undefined) => {
  if (contractId == null) {
    contract.value = null
    return
  }
  try {
    contractLoading.value = true
    contract.value = await contractApi.getById(contractId)
  } catch {
    contract.value = null
  } finally {
    contractLoading.value = false
  }
}

// === 3. watch 同步加载（关键）===
watch(
  () => [detail.data?.contractId, detail.data?.version] as const,
  async ([contractId]) => {
    if (!contractId) {
      contract.value = null
      return
    }
    await loadContract(contractId)
  },
  {immediate: true}
)
</script>
```

---

## 核心规则补充

| 规则 | 说明 |
|------|------|
| 弹窗用 ref | `ref<InstanceType<typeof XxxDialog>>()` 获取组件实例 |
| 打开弹窗用 open | `dialogRef.value?.open(data)` 通过组件方法打开 |
| 关联实体独立 ref | 不放在 detail.data 中，用独立的 ref 管理 |
| watch 多字段 | `watch(() => [detail.data?.xxxId, detail.data?.version], ...)` |
| 加载状态 | 关联实体加载用独立的 loading ref

---

## 典型案例

- `application/view/domain/material/MaterialPurchaseContractEdit.vue`（采购合同详情）
- `application/view/domain/material/MaterialPurchaseReceiptEdit.vue`（收料单详情：内弹窗 + 加载合同）
- `application/view/domain/bulk/BulkOrderEdit.vue`（大货订单详情）

---

# 卡片列表模式

> **应用场景**：数据以卡片形式展示（合同、订单等）

**核心特征**：
- 核心组件：`AppPanel` + `AppTag` + `AppDictRender`
- 布局：`grid grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 3xl:grid-cols-6 gap-1 p-1`
- 交互：`interactive` + `@click` 打开详情页
- 组合：卡片列表 + 创建弹窗 + 详情页
- 适用：合同、订单、业务单据列表

---

## 代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`


```vue
<template>
  <!-- 列表页：有 id 时隐藏 -->
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination show-query-form @query="query">
      <!-- 查询表单 -->
      <template #form>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.XxxStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>
      
      <!-- 工具栏 -->
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      
      <!-- === 6. 卡片列表（关键）=== -->
      <template #data>
        <div class="grid grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 3xl:grid-cols-6 gap-1 p-1">
          <!-- 卡片：interactive + @click -->
          <app-panel v-for="item in grid.rows" :key="item.id" interactive @click="handleOpen(item)">
            <!-- 标题 -->
            <template #title>{{ item.no }}</template>
            
            <!-- 操作按钮：注意 @click.stop 阻止冒泡 -->
            <template #buttons>
              <el-button :disabled="!item.$action?.delete" :icon="Delete" circle type="danger" @click.stop="handleDelete(item)"/>
            </template>
            
            <!-- 内容：text-xs 小字号 -->
            <div class="space-y-1 text-xs">
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">客户：</span>
                <span class="font-medium truncate">{{ item.customer?.shortName || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">供应商：</span>
                <span class="font-medium truncate">{{ item.supplier?.shortName || '-' }}</span>
              </div>
            </div>
            
            <!-- 底部：状态标签 -->
            <template #footer>
              <div class="space-y-1">
                <div class="flex items-center gap-1">
                  <app-dict-render :dictionary="SysDictionary.XxxStatus" :value="item.status"/>
                  <app-tag v-if="item.isSpecial">特殊标记</app-tag>
                </div>
              </div>
            </template>
          </app-panel>
        </div>
        
        <!-- 空数据提示 -->
        <div v-if="grid.rows.length === 0" class="text-center py-12 text-gray-400">
          <el-empty description="暂无数据"/>
        </div>
      </template>
    </app-grid-view>
    
    <!-- === 7. 创建弹窗（关键）=== -->
    <app-editor-window :editor="creator" title="创建 XXX" width="600px">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="10em" @submit.prevent>
          <div class="grid grid-cols-2 pt-4 pr-8">
            <!-- 客户：必填 -->
            <el-form-item :rules="[{required:true}]" label="客户" prop="customerId">
              <customer-select-v2 v-model="creator.data.customerId"/>
            </el-form-item>
            <!-- 供应商：必填 -->
            <el-form-item :rules="[{required:true}]" label="供应商" prop="supplierId">
              <supplier-select-v2 v-model="creator.data.supplierId"/>
            </el-form-item>
          </div>
        </el-form>
        
        <div class="text-center">
          <el-button :loading="creator.isLoading" type="primary" @click="save">创建</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>
  
  <!-- 详情页 -->
  <xxx-edit v-if="id" :id="id" @deleted="backToList"/>
</template>


<script setup lang="ts">
// === 1. 引入依赖 ===
import { onMounted } from "vue"
import { Plus, CopyDocument, Delete, Check, Search, RefreshLeft } from "@element-plus/icons-vue"
import AppPage from "@/framework/component/AppPage.vue"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppPanel from "@/framework/component/AppPanel.vue"
import AppTag from "@/framework/component/AppTag.vue"
import AppDictRender from "@/framework/component/AppDictRender.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import useOpenById from "@/framework/util/useOpenById"
import Notifier from "@/framework/util/Notifier"
import SysDictionary from "@/application/dictionary/SysDictionary"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxQuery } from "@/application/model/query/XxxQuery"
import XxxEdit from '@/application/view/domain/xxx/XxxEdit.vue'

// === 2. 核心状态 ===
const formRef = useTemplateRef<FormInstance>('formRef')
const grid = useDataGrid<XxxDto>()
const creator = useDataEditor<XxxDto>()  // 创建弹窗（关键）
const params = useDataGridParams<XxxQuery>({})

// === 3. 列表/详情切换 ===
const { id, backToList, openById, onBackToList } = useOpenById()

onBackToList(() => query())

// === 4. 查询逻辑 ===
const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await xxxApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

// === 5. CRUD 操作 ===
const handleCreate = () => {
  creator.edit({ status: XxxStatus.DRAFT.name })
}

const handleOpen = (row: XxxDto) => {
  openById(row.id)
}

const save = async () => {
  await formRef.value?.validate()
  try {
    creator.startWriting()
    const saved = await xxxApi.save(creator.data!)
    creator.close()
    openById(saved.id)  // 创建后直接打开详情页（关键）
    await query()
  } finally {
    creator.finishWriting()
  }
}

const handleDelete = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定删除？')
  try {
    grid.startLoading()
    await xxxApi.delete(row.id!)
    await query()
    Notifier.messageSuccess("已删除")
  } finally {
    grid.finishLoading()
  }
}

onMounted(query)
</script>

```

---

## 核心规则

| 规则 | 说明 |
|------|------|
| `interactive` | AppPanel 必须加此属性才能有交互效果 |
| `@click.stop` | 操作按钮必须阻止冒泡，否则会触发卡片点击 |
| `text-xs` | 卡片内容使用小字号 |
| `w-18 shrink-0` | 标签宽度固定，防止错位 |
| `truncate` | 内容超长截断 |
| 空数据提示 | 用 `v-if="grid.rows.length === 0"` + `el-empty` |

---

## 典型案例

- `application/view/manager/MaterialPurchaseContractMgr.vue`（采购合同卡片列表）