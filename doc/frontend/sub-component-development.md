# 子组件开发

> **应用场景**：开发详情页子组件、明细面板等子组件

---

## 核心规则

1. **Props 设计**：优先传递聚合根 DTO
2. **数据同步**：watch version 感知数据变化
3. **父组件通信**：通过 emit 通知父组件刷新

---

## 完整代码示例

### 父组件

```vue
<template>
  <app-page>
    <!-- 子组件：传递聚合根 DTO，@saved 触发刷新 -->
    <xxx-items :xxx="detail.data" @saved="load"/>
  </app-page>
</template>

<script setup lang="ts">
// === 1. 引入依赖 ===
import { onMounted } from 'vue'
import useDataDetail from '@/framework/util/useDataDetail'
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import XxxItems from '@/application/view/domain/xxx/XxxItems.vue'

// === 2. 核心状态 ===
const detail = useDataDetail<XxxDto>()

// === 3. 加载逻辑 ===
const load = async () => {
  const data = await xxxApi.getById(props.id)
  detail.load(data)
}

onMounted(load)
</script>
```

### 子组件

```vue
<template>
  <app-panel title="明细列表">
    <template #buttons>
      <el-button v-if="isAnyEditing" @click="saveAll">保存</el-button>
    </template>
    
    <el-table :data="editableItems">
      <!-- 名称：单元格编辑 -->
      <el-table-column label="名称" v-slot="{row}">
        <rich-cell-editor 
          v-model="row.item.name" 
          :is-editing="row.isEditing" 
          @change="markChanged(row)"/>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
// === 1. 引入依赖 ===
import { watch } from 'vue'
import { useArrayEditor } from '@/framework/util/useArrayEditor'
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxItemDto } from "@/application/model/dto/XxxItemDto"

// === 2. Props 定义（只接收聚合根 DTO）===
const props = defineProps<{
  xxx: XxxDto
}>()

const emit = defineEmits<{
  saved: []  // 保存后通知父组件刷新
}>()

// === 3. 核心状态 ===
const { initial, editableItems, merge, isAnyEditing } = useArrayEditor(props.xxx.items || [])

// === 4. watch version 感知数据变化 ===
watch(() => props.xxx.version, () => {
  initial(props.xxx.items || [])
})

// === 5. 保存逻辑 ===
const saveAll = async () => {
  // ... 保存逻辑
  merge()
  emit('saved')  // 通知父组件刷新
}
</script>
```

---

## Props 设计规范

### 核心原则

- Props 要少而精
- 优先传递聚合根 DTO
- 子组件只负责渲染，不理解业务逻辑

### 设计对比

| ❌ 错误做法 | ✅ 正确做法 |
|-----------|-----------|
| 传递多个基础类型 props | 传递聚合根 DTO |
| `:id :name :code :status` | `:xxx="xxx"` |
| 子组件需要理解业务逻辑 | 子组件只负责渲染 |

---

## 数据同步规范

### watch version 感知数据变化

**原理**：后端 DTO 包含 `version` 字段，每次保存后 version 递增

**用法**：子组件 watch version 感知数据变化

```vue
<script setup lang="ts">
// ✅ 首选：watch version（性能好，语义清晰）
watch(() => props.xxx.version, () => {
  initial(props.xxx.items || [])
})

// ⚠️ 备选：watch items deep（仅当无 version 字段）
watch(() => props.xxx.items, (newItems) => {
  initial(newItems || [])
}, { deep: true })

// ❌ 禁止：getter 模式单独使用（不会响应 props 变化）
const { rows } = useArrayEditor(() => props.xxx.items ?? [])  // 错误
</script>
```

**优势**：
- ✅ 性能好，只在 version 变化时刷新
- ✅ 语义清晰，版本号递增表示数据变化
- ✅ 单向数据流，易于理解

---

## 父组件通信规范

### emit 通知父组件刷新

```vue
<!-- 父组件 -->
<xxx-items :xxx="detail.data" @saved="load"/>

<!-- 子组件 -->
<script setup lang="ts">
const emit = defineEmits<{
  saved: []  // 保存后通知父组件刷新
}>()

const saveAll = async () => {
  // ... 保存逻辑
  emit('saved')  // 通知父组件刷新
}
</script>
```

### 常用 emit 事件

| 事件 | 说明 | 使用场景 |
|------|------|---------|
| `saved` | 保存成功 | 子组件保存后通知父组件刷新 |
| `changed` | 数据变更 | 子组件数据变更通知父组件 |
| `deleted` | 删除成功 | 子组件删除后通知父组件 |

---

## 常见错误对比

| ❌ 错误做法 | ✅ 正确做法 |
|-----------|-----------|
| 传递多个基础类型 props | 传递聚合根 DTO |
| `:id :name :code :status` | `:xxx="xxx"` |
| 不 watch version，导致数据不同步 | `watch(() => props.xxx.version, ...)` |
| getter 模式单独使用 `useArrayEditor(() => props.xxx)` | 先初始化，再 watch version |
| 子组件保存后不通知父组件 | 通过 `emit('saved')` 通知父组件刷新 |

---

## 参考

- `application/view/domain/bulk/BulkOrderEdit.vue`
- `application/view/domain/bulk/BulkOrderItems.vue`
- `framework/util/useArrayEditor.ts`