# 详情页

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

## 完整代码示例

> **文件路径**：`application/view/domain/xxx/XxxEdit.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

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
```

---

## 加载关联实体

> **应用场景**：详情页需要加载并显示关联实体（如收料单显示合同信息）

```vue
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

<template>
  <!-- 显示关联实体信息 -->
  <app-panel :is-loading="contractLoading">
    <el-descriptions v-if="contract" :column="4" border>
      <el-descriptions-item label="合同编号">{{ contract.no }}</el-descriptions-item>
      <el-descriptions-item label="供应商">{{ contract.supplier?.shortName }}</el-descriptions-item>
    </el-descriptions>
  </app-panel>
</template>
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