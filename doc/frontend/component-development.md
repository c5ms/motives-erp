# 子组件开发

> **解决场景**：子组件开发（行编辑模式、Props设计规范、单元格组件）

***

# 行编辑模式

> **应用场景**：批量编辑表格行（明细子表、费用清单、批量编辑场景）

**核心特征**：

- 批量编辑表格行：新增/编辑/删除/批量保存
- Hooks：`useArrayEditor`（EditableItem 状态管理）
- 单元格编辑器：`RichCellEditor` + `RichCellCheckbox`
- 状态显示：`AppArrayEditorState`（新增/删除/变更标记）
- 适用：明细子表、费用清单、批量编辑场景

***

## 三种初始化模式

### 模式A：直接传数组（推荐）

适用场景：数据直接从父组件 props 传入，父组件负责刷新。

```typescript
const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,      // 批量编辑
  addItem,
  insertItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<XxxItemDto>(props.xxx.items ?? [])

// 无需 watch version，props 变化时父组件会重新传入 items
```

**典型案例**：

- `BulkOrderItems.vue`（订单明细）
- `BulkShipmentItems.vue`（出货明细）

***

### 模式B：Getter 函数

适用场景：需要响应 props 变化，但不想依赖父组件刷新。

```typescript
const {
  ...  // 同上
} = useArrayEditor<XxxItemDto>(() => props.xxx?.items ?? [])

// getter 模式：自动响应 props 变化
```

**典型案例**：

- `SampleOrderItems.vue`（打样条目）
- `SampleOrderCharges.vue`（打样费用）

***

### 模式C：独立 API 加载

适用场景：数据需要独立 API 获取，不从父组件 props 传入。

```typescript
const {
  ...  // 同上
  initial,           // 重置数据
} = useArrayEditor<XxxItemDto>([])

const load = async () => {
  if (!props.xxx?.id) {
    initial([])
    return
  }
  const data = await xxxApi.listItems(props.xxx.id)
  initial(data || [])
}

// 必须 watch version 感知父组件数据变化
watch(() => props.xxx?.version, load, { immediate: true })
```

**典型案例**：

- `MaterialPurchaseContractFees.vue`（附加费用）

***

## 代码示例（模式A - 推荐）

```vue
<template>
  <app-panel title="明细列表">
    <template #buttons>
      <el-button v-if="xxx.$action?.edit" :icon="Plus" @click="addNew()">添加</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && xxx.$action?.edit" :icon="Edit" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" type="primary" @click="cancelEdit()">取消</el-button>
    </template>

    <el-table :data="editableItems" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
      <!-- 状态列 -->
      <el-table-column v-slot="{row}" align="center" label="状态" width="60">
        <app-array-editor-state :item="row"/>
      </el-table-column>

      <!-- 名称：文本编辑 -->
      <el-table-column v-slot="{row}" label="名称">
        <rich-cell-editor v-model="row.item.name" :is-editing="row.isEditing && xxx.$action?.edit" @change="markChanged(row)"/>
      </el-table-column>

      <!-- 金额：数字编辑 -->
      <el-table-column v-slot="{row}" align="right" label="金额">
        <rich-cell-editor v-model="row.item.amount" :is-editing="row.isEditing && xxx.$action?.edit" :precision="2" type="number" @change="markChanged(row)"/>
      </el-table-column>

      <!-- 操作列 -->
      <el-table-column v-slot="{row,$index}" align="center" fixed="right" label="操作" width="160">
        <el-button-group>
          <el-button :disabled="row.isEditing || !xxx.$action?.edit" :icon="Edit" type="primary" @click="startEdit(row)"/>
          <el-button :disabled="!xxx.$action?.edit" :icon="CopyDocument" type="primary" @click="copyOne($index, row.item)"/>
          <el-button :disabled="!xxx.$action?.edit" :icon="Delete" type="warning" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import { useLoading } from "@/framework/util/UseLoading.ts"
import { EditableItem, useArrayEditor } from "@/framework/util/useArrayEditor.ts"
import XEUtils from "xe-utils/ctor"

const props = defineProps<{ xxx: XxxDto }>()
const loading = useLoading()
const emits = defineEmits(['saved'])

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  insertItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<XxxItemDto>(props.xxx.items ?? [])

const addNew = () => addItem({} as XxxItemDto)

const copyOne = (idx: number, from: XxxItemDto) => {
  const cloned = XEUtils.clone(from, true) as XxxItemDto
  delete cloned.id
  insertItem(idx + 1, cloned)
}

const handleRowDblClick = (row: EditableItem<XxxItemDto>) => {
  if (props.xxx.$action?.edit && !row.isEditing) startEdit(row)
}

const getRowClass = ({row}: { row: EditableItem<XxxItemDto> }) => 
  row.isDeleted ? 'text-gray-300 line-through' : ''

const cancelEdit = async () => {
  if (isAnyChange.value) await Notifier.messageConfirm('您有更改未保存，确认取消？')
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const { deleted, changed } = getChangedItems()
    
    if (deleted.length > 0) {
      const ids = deleted.map(item => item?.id).filter(id => id != null)
      await xxxApi.deleteItems(props.xxx.id!, ids)
    }
    
    if (changed.length > 0) {
      const savedItems = await xxxApi.saveItems(props.xxx.id!, changed)
      XEUtils.merge(changed!, savedItems)
    }
    
    merge()
    emits('saved')
    Notifier.messageSuccess("已保存")
  } catch (e) {
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}
</script>
```

***

## 核心规则

### 初始化选择

| 场景           | 选择模式                | watch version |
| ------------ | ------------------- | ------------- |
| 数据从 props 传入 | 模式A（直接传数组）          | ❌ 不需要         |
| 需响应 props 变化 | 模式B（getter 函数）      | ❌ 不需要         |
| 独立 API 加载    | 模式C（initial + load） | ✅ 必须          |

### 状态管理

- ✅ 使用 `useArrayEditor` 管理编辑状态
- ✅ 状态显示使用 `AppArrayEditorState`
- ❌ 禁止手动管理 `isEditing`/`isChanged` 状态

### 编辑操作

| 方法                      | 用途        |
| ----------------------- | --------- |
| `startEdit(row)`        | 单行编辑      |
| `startEditAll()`        | 批量编辑所有行   |
| `markChanged(row)`      | 标记变更      |
| `markDeleted(row)`      | 标记删除      |
| `addItem(item)`         | 新增行       |
| `insertItem(idx, item)` | 插入行（用于复制） |

### 保存流程

- ✅ 保存前调用 `getChangedItems()`
- ✅ 保存后调用 `merge()`
- ✅ 取消时调用 `restore()`
- ✅ 保存后通过 `emit('saved')` 通知父组件刷新

***

## 典型案例

| 文件                                 | 模式 | 说明           |
| ---------------------------------- | -- | ------------ |
| `BulkOrderItems.vue`               | A  | 订单明细         |
| `SampleOrderItems.vue`             | B  | 打样条目         |
| `MaterialPurchaseContractFees.vue` | C  | 附加费用（独立 API） |

***

# 子组件开发规范

> **应用场景**：开发详情页子组件、明细面板等子组件

***

## 核心规则

| 规则                 | 说明                                    |
| ------------------ | ------------------------------------- |
| Props 传递聚合根 DTO    | `:xxx="xxx"`，不传多个基础类型                 |
| watch version 感知变化 | `watch(() => props.xxx.version, ...)` |
| 通过 emit 通知父组件      | `emit('saved')` 触发父组件刷新               |

***

## Props 设计规范

| ❌ 错误做法                    | ✅ 正确做法       |
| ------------------------- | ------------ |
| `:id :name :code :status` | `:xxx="xxx"` |
| 传递多个基础类型 props            | 传递聚合根 DTO    |

***

## 数据同步规范

```typescript
// ✅ 首选：watch version（性能好，语义清晰）
watch(() => props.xxx.version, () => {
  initial(props.xxx.items || [])
})

// ❌ 禁止：getter 模式单独使用
const { rows } = useArrayEditor(() => props.xxx.items ?? [])  // 错误
```

***

## 父组件通信

```vue
<!-- 父组件 -->
<xxx-items :xxx="detail.data" @saved="load"/>

<!-- 子组件 -->
<script setup lang="ts">
const emit = defineEmits<{
  saved: []  // 保存后通知父组件刷新
}>()

const saveAll = async () => {
  emit('saved')
}
</script>
```

***

## 常用 emit 事件

| 事件        | 说明           |
| --------- | ------------ |
| `saved`   | 保存成功，通知父组件刷新 |
| `changed` | 数据变更         |
| `deleted` | 删除成功         |

***

# 单元格组件开发

> **应用场景**：自定义单元格渲染

***

## 核心规则

| 规则             | 说明                                  |
| -------------- | ----------------------------------- |
| 复用现有 Cell 组件   | 优先使用已有组件                            |
| 无现有组件时创建新 Cell | 放在 `application/view/support/cell/` |
| 接受单个对象 prop    | 使用 TypeScript 类型                    |
| ❌ 禁止在表格中手写复杂模板 | 使用 Cell 组件封装                        |

***

## 简单单元格模板

```vue
<template>
  <div :class="{'rich-cell-box': border}">
    <div class="font-semibold">{{ customer?.name }}</div>
    <div class="text-xs text-gray-500">编码：{{ customer?.code }}</div>
  </div>
</template>

<script lang="ts" setup>
const props = defineProps<{
  customer?: Partial<CustomerDto>
  border?: boolean
}>()
</script>
```

***

## 使用方式

```vue
<el-table-column label="客户" v-slot="{row}">
  <customer-cell :customer="row.customer"/>
</el-table-column>
```

