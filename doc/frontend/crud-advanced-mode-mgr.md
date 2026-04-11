# CRUD 高级模式 - Mgr 入口页

> **应用场景**：业务单据，列表 + 详情页切换

**核心特征**：
- 单文件：`XxxMgr.vue`（列表入口 + 创建弹窗）
- Hooks：`useDataGrid` + `useDataEditor` + `useOpenById`
- 切换逻辑：`v-show="!id"` + `v-if="id"`（通过 URL 参数控制）
- 适用：业务单据、需要独立详情页

---

## 完整代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

```vue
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
```

---

## 核心规则（精简）

- ✅ 列表/详情切换用 `useOpenById`，通过 URL 参数 `id` 控制
- ✅ 列表页用 `v-show="!id"`，详情页用 `v-if="id"`
- ✅ 详情页删除后用 `@deleted="backToList"` 返回列表
- ✅ 创建后用 `openById(saved.id)` 直接打开详情页
- ✅ 返回列表时用 `onBackToList(() => query())` 刷新列表
- ❌ 禁止用 `v-if` 控制列表页（会导致组件重新渲染）

---

## 常见问题（精简）

**Q: 如何打开详情页？**
用 `openById(row.id)`，URL 变为 `?id=123`，详情页自动显示。

**Q: 如何返回列表时刷新？**
用 `onBackToList(() => query())`，参考代码注释 `=== 3. 列表/详情切换 ===`。

**Q: 创建后如何直接打开详情页？**
保存后调用 `openById(saved.id)`，参考代码注释 `=== 5. CRUD 操作 ===`。

**Q: useOpenById API 如何使用？**
详见 `framework-tools.md`。

---

## 典型案例

- `application/view/manager/MaterialPurchaseContractMgr.vue`（采购合同）
- `application/view/manager/BulkOrderMgr.vue`（大货订单）