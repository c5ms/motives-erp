# 列表+详情

> **应用场景**：业务单据，列表 + 详情页切换

**核心特征**：
- 单文件：`XxxMgr.vue`（列表入口 + 创建弹窗）
- Hooks：`useDataGrid` + `useDataEditor` + `useOpenById`
- 切换逻辑：`v-show="!id"` + `v-if="id"`（通过 URL 参数控制）
- 创建弹窗：选择器关联预填 + 显示信息
- 适用：业务单据、需要独立详情页

---

## 完整代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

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

<template>
  <!-- 选择器：注意 @select 事件 -->
  <supplier-select-v2 
    v-model="creator.data.supplierId" 
    @select="handleSupplierSelect"/>
</template>
```

---

## 创建弹窗选择器关联显示信息

> **应用场景**：选择器选择后显示关联信息，确认选择正确

```vue
<script setup lang="ts">
// === 关联实体 ref（关键）===
const selectedContract = ref<ContractDto | null>(null)

// === 选择器选择回调 ===
const handleSelectContract = (contract: ContractDto | null) => {
  selectedContract.value = contract
  creator.data.contractId = contract?.id  // 同时设置 ID
}
</script>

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