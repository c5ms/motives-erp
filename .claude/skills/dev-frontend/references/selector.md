# 选择器组件开发

> **应用场景**：创建 autocomplete 选择器

---

## 核心规则

- ✅ 使用 `el-autocomplete` + 弹窗组合
- ✅ `v-model` 绑定 ID（双向绑定）
- ✅ `select` 事件返回完整对象
- ✅ 支持清空和重新加载
- ❌ 禁止在父组件 watch ID 变化重新加载

---

## 完整代码示例

> **文件路径**：`application/view/support/select/CustomerSelect.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

```vue
<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled===true?true:undefined"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   clearable
                   @clear="clear"
                   placeholder="请选择客户"
                   @select="select">
    <!-- === 1. 下拉项模板 === -->
    <template #default="{ item }">
      <div class="flex items-center gap-2">
        <span>{{ item.name }}</span>
        <span class="text-gray-400 text-sm">({{ item.code }})</span>
      </div>
    </template>
    <!-- === 2. 搜索按钮 === -->
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <!-- === 3. 选择弹窗 === -->
  <customer-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from 'vue'
import {Search} from "@element-plus/icons-vue"
import {useDebounceFn} from '@vueuse/core'
import customerApi from '@/application/api/customerApi.ts'
import CustomerSelectWindow from '@/application/view/support/select/CustomerSelectWindow.vue'
import type {CustomerDto} from '@/application/model/dto/CustomerDto.ts'

// === 4. Props 定义 ===
const props = defineProps<{
  disabled?: boolean
}>()

const emits = defineEmits<{
  select: [customer: CustomerDto | null]
}>()

// === 5. 核心状态 ===
const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<CustomerDto | null>(null)
const modelValue = defineModel<number | null>()

// === 6. 清空逻辑 ===
const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

// === 7. 搜索逻辑 ===
const search = async (queryString: string, cb: (list: CustomerDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await customerApi.search(queryString.trim(), {page: 0, size: 20})
    cb(res?.items ?? [])
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

// === 8. 选择逻辑 ===
const select = (customer: CustomerDto | null) => {
  if (!customer?.id) {
    clear()
    return
  }
  modelValue.value = customer.id
  selected.value = customer
  display.value = `${customer.name} (${customer.code})`
  emits('select', customer)
}

// === 9. 加载逻辑 ===
const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    return
  }
  if (loading.value) return
  loading.value = true
  try {
    const c = await customerApi.getById(id)
    c ? select(c) : clear()
  } catch {
    clear()
  } finally {
    loading.value = false
  }
}

const debouncedLoad = useDebounceFn(load, 300)

// === 10. watch modelValue 重新加载 ===
watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) debouncedLoad(newId!)
}, {immediate: true})
</script>
```

---

## 使用方式

```vue
<!-- v-model 绑定 ID，select 事件获取完整对象 -->
<customer-select v-model="editor.data.customerId" @select="editor.data.customer = $event"/>

<!-- 或使用 v-model:customer 同时绑定对象 -->
<customer-select-v2 v-model="editor.data.customerId" v-model:customer="editor.data.customer"/>
```

---

## 参考

- `application/view/support/select/` 目录下的现有选择器组件