# 卡片列表视图

> **应用场景**：数据以卡片形式展示（合同、订单等）

**核心特征**：
- 核心组件：`AppPanel` + `AppTag` + `AppDictRender`
- 布局：`grid grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 3xl:grid-cols-6 gap-1 p-1`
- 交互：`interactive` + `@click` 打开详情页
- 组合：卡片列表 + 创建弹窗 + 详情页
- 适用：合同、订单、业务单据列表

---

## 完整代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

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