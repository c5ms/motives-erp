# CRUD 高级模式 - Edit 详情页

> **应用场景**：业务单据详情页，展示和编辑完整信息

**核心特征**：
- 单文件：`XxxEdit.vue`（详情页）
- Hooks：`useDataDetail`（加载/编辑/保存）
- 头部展示：`HeroHeader` + `HeroStat`
- 内容组织：`AppPanel` + `el-tabs`
- 适用：业务单据详情、字段多、有明细子表

---

## 完整代码示例

> **文件路径**：`application/view/domain/xxx/XxxEdit.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

```vue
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
```

---

## 核心规则（精简）

### HeroHeader 规范

- ✅ **meta slot**：放重要识别信息（客户/供应商 · 款号 · 数量），用 `·` 分隔
- ✅ **stats slot**：放关键状态/汇总（状态、总金额、币种），使用 `hero-stat` 组件
- ❌ 禁止在 meta slot 放状态（状态应在 stats slot）
- ⚠️ **buttons slot 属于 app-page，不在 hero-header 内部**

### 子组件开发规范

- ✅ Props 传递聚合根 DTO（`:xxx="detail.data"`），不传多个基础类型
- ✅ watch `version` 感知数据变化（`watch(() => props.xxx.version, () => { initial(...) })`）
- ✅ 通过 `emit('saved')` 通知父组件刷新
- ❌ 禁止使用 `useArrayEditor(() => props.xxx)` 单独初始化

### useDataDetail 规范

- ✅ 状态判断用 `detail.data?.$action?.edit` 或 `XxxService.canEdit(detail.data)`
- ✅ 保存后用 `detail.merge(saved)` 合并数据
- ✅ 取消编辑用 `detail.cancelEdit()` 回滚数据
- ❌ 禁止直接修改 `detail.data`（应通过 `merge` 合并）

---

## 常见问题（精简）

**Q: HeroHeader meta slot 应该放什么？**
放重要识别信息（客户、款号、数量），用 `·` 分隔，参考代码注释 `=== 6. HeroHeader ===`。

**Q: HeroHeader stats slot 应该放什么？**
放关键状态/汇总（状态、总金额、币种），使用 `hero-stat` 组件带 label。

**Q: 子组件如何感知数据变化？**
watch `version` 字段：`watch(() => props.xxx.version, () => { initial(...) })`。

**Q: 子组件保存后如何通知父组件？**
通过 `emit('saved')`，父组件监听 `@saved="load"`。

**Q: useDataDetail API 如何使用？**
详见 `framework-tools.md`。

---

## 典型案例

- `application/view/domain/material/MaterialPurchaseContractEdit.vue`（采购合同详情）
- `application/view/domain/bulk/BulkOrderEdit.vue`（大货订单详情）