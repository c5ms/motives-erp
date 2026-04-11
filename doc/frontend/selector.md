# 选择器组件

> **应用场景**：创建带搜索和弹窗选择的下拉选择器组件

---

## SelectV2 核心规则

| 规则 | 说明 |
|------|------|
| 双向绑定 ID | `v-model` 绑定 ID，`@select` 返回完整对象 |
| 搜索 + 弹窗组合 | `el-autocomplete` + `SelectWindow` |
| 双击打开弹窗 | `@dblclick.stop.prevent` |
| suffix 搜索按钮 | 输入框右侧显示搜索图标 |
| 清空触发事件 | 清空时 `emits('select', null)` |
| load ID 防重复 | `watch` 检查 `newId !== selected.value?.id` |
| display 优先级 | `shortName || name || code` |

---

## SelectV2 核心代码

```vue
<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   clearable
                   @clear="clear"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #suffix>
      <el-button :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <xxx-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script setup lang="ts">
const display = ref('')
const selected = ref<XxxDto | null>(null)
const modelValue = defineModel<number | null>()

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    emits('select', null)
    return
  }
  const item = await xxxApi.getById(id)
  if (item) select(item)
}

const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

const search = async (queryString: string, cb: (list: XxxDto[]) => void) => {
  const res = await xxxApi.search(queryString.trim())
  cb(res?.items ?? [])  // 注意是 items 不是 content
}

const select = (item: XxxDto | null) => {
  if (!item?.id) { clear(); return }
  modelValue.value = item.id
  selected.value = item
  display.value = item.shortName || item.name || ''
  emits('select', item)
}

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) load(newId!)
}, {immediate: true})
</script>
```

---

## SelectWindow 核心规则

| 规则 | 说明 |
|------|------|
| 默认查询启用状态 | `PartnerStatus.ENABLED` |
| 双击行选择并关闭 | `@row-dblclick="handleSelect"` |
| 弹窗打开时自动查询 | `watch(visible, (newVal) => if (newVal) query())` |

---

## API 必须实现

| 方法 | 用途 | 返回格式 |
|------|------|---------|
| `query(params, pageable)` | 分页查询（弹窗） | `PageResult<XxxDto>` |
| `getById(id)` | 根据 ID 加载 | `XxxDto` |
| `search(keyword)` | 关键字搜索 | `{items: []}` 不是 `{content: []}` |

---

## 使用方式

```vue
<!-- 基本用法 -->
<xxx-select-v2 v-model="form.xxxId"/>

<!-- 获取完整对象 -->
<xxx-select-v2 v-model="form.xxxId" @select="item => form.xxx = item"/>
```

---

## 参考

- `application/view/support/select/CustomerSelectV2.vue`
- `application/view/support/select/MaterialSelectV2.vue`