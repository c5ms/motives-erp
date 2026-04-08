# 行编辑模式

> **应用场景**：批量编辑表格行（明细子表、费用清单、批量编辑场景）

**核心特征**：
- 批量编辑表格行：新增/编辑/删除/批量保存
- Hooks：`useArrayEditor`（EditableItem 状态管理）
- 单元格编辑器：`RichCellEditor` + `RichCellCheckbox`
- 状态显示：`AppArrayEditorState`（新增/删除/变更标记）
- 适用：明细子表、费用清单、批量编辑场景

---

## 完整代码示例

> **文件路径**：`application/view/domain/xxx/XxxItems.vue`
>
> 直接复制改业务字段名即可使用，关键点已用 `===` 注释标记。

```vue
<script setup lang="ts">
// === 1. 引入依赖 ===
import { watch, computed } from 'vue'
import { Plus, Check, Back, Delete, Edit } from "@element-plus/icons-vue"
import { useArrayEditor, EditableItem } from '@/framework/util/useArrayEditor'
import AppPanel from "@/framework/component/AppPanel.vue"
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue"
import RichCellEditor from "@/application/view/common/RichCellEditor.vue"
import RichCellCheckbox from "@/application/view/common/RichCellCheckbox.vue"
import Notifier from "@/framework/util/Notifier"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxItemDto } from "@/application/model/dto/XxxItemDto"

// === 2. Props 定义（接收聚合根 DTO）===
const props = defineProps<{
  xxx: XxxDto
}>()

const emit = defineEmits<{
  saved: []  // 保存后通知父组件刷新
}>()

// === 3. 核心状态 ===
const {
  markChanged,      // 标记变更
  markDeleted,      // 标记删除
  startEdit,        // 开始编辑
  addItem,          // 新增行
  getChangedItems,  // 获取变更项
  merge,            // 保存后合并
  restore,          // 取消编辑回滚
  editableItems,    // EditableItem[] 数组
  isAnyEditing,     // 是否有任何编辑项
  isAnyChange       // 是否有任何变更
} = useArrayEditor<XxxItemDto>(props.xxx.items || [])

// === 4. watch version 感知数据变化 ===
watch(() => props.xxx.version, () => {
  initial(props.xxx.items || [])
})

// === 5. 编辑权限 ===
const canEdit = computed(() => {
  return props.xxx.$action?.editItems ?? false
})

// === 6. 新增与编辑 ===
const handleAdd = () => {
  const newItem: XxxItemDto = {
    name: undefined,
    amount: undefined,
    enabled: false
  }
  addItem(newItem)
  // 自动进入编辑状态
  const newRow = editableItems.find(item => !item.item.id && item.item === newItem)
  if (newRow) {
    startEdit(newRow)
  }
}

const handleRowDblClick = (row: EditableItem<XxxItemDto>) => {
  if (!row.isEditing && canEdit.value) {
    startEdit(row)
  }
}

// === 7. 批量保存 ===
const saveAll = async () => {
  try {
    loading.startLoading()
    const {deleted, changed} = getChangedItems()

    // 校验
    for (let i = 0; i < editableItems.length; i++) {
      const item = editableItems[i]
      if (item.isDeleted) continue

      // 业务校验：名称必填
      if (!item.item.name) {
        Notifier.messageError(`第${i + 1}行：名称必填`)
        return
      }
    }

    // 删除已标记项
    if (deleted.length > 0) {
      for (const item of deleted) {
        if (item.id) {
          await xxxApi.deleteItem(props.xxx.id, item.id)
        }
      }
    }

    // 保存变更项
    if (changed.length > 0) {
      const savedItems = await xxxApi.saveItems(props.xxx.id, changed)
      XEUtils.merge(changed, savedItems)
    }

    merge()  // 更新状态
    Notifier.messageSuccess("已保存")
    emit('saved')  // 通知父组件刷新
  } catch (e) {
    if (e !== 'cancel') {
      Notifier.messageError("保存失败: " + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

// === 8. 取消编辑 ===
const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您有更改未保存，确认要取消编辑吗？')
  }
  restore()
}

// === 9. 样式控制 ===
const getRowClass = ({row}: { row: EditableItem<XxxItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

<template>
  <app-panel title="明细列表">
    <!-- === 10. 工具栏 === -->
    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" @click="handleAdd()">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" @click="cancelEdit()">取消</el-button>
    </template>

    <!-- === 11. 表格 === -->
    <el-table :data="editableItems" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
      <!-- 状态列 -->
      <el-table-column v-slot="{row}" align="center" label="状态" width="60">
        <app-array-editor-state :item="row"/>
      </el-table-column>

      <!-- 名称：文本编辑 -->
      <el-table-column v-slot="{row}" label="名称">
        <rich-cell-editor 
          v-model="row.item.name" 
          :is-editing="row.isEditing && canEdit" 
          type="text" 
          @change="markChanged(row)"/>
      </el-table-column>

      <!-- 金额：数字编辑 -->
      <el-table-column v-slot="{row}" align="right" label="金额">
        <rich-cell-editor 
          v-model="row.item.amount" 
          :is-editing="row.isEditing && canEdit" 
          :precision="2" 
          type="number" 
          @change="markChanged(row)"/>
      </el-table-column>

      <!-- 启用：布尔编辑 -->
      <el-table-column v-slot="{row}" align="center" label="启用">
        <rich-cell-checkbox 
          v-model="row.item.enabled" 
          :is-editing="row.isEditing && canEdit" 
          @change="markChanged(row)"/>
      </el-table-column>

      <!-- 操作列 -->
      <el-table-column v-slot="{row}" align="center" label="操作" width="130">
        <el-button-group>
          <el-button :disabled="row.isEditing || !canEdit" :icon="Edit" @click="startEdit(row)"/>
          <el-button :disabled="!canEdit" :icon="Delete" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>
```

---

## 核心规则（精简）

### 状态管理

- ✅ 使用 `useArrayEditor` 管理编辑状态
- ✅ 通过 `watch version` 感知父组件数据变化
- ✅ 状态显示使用 `AppArrayEditorState`
- ❌ 禁止手动管理 `isEditing`/`isChanged` 状态
- ❌ 禁止使用 `useArrayEditor(() => props.xxx)` 单独初始化

### 单元格编辑

- ✅ 单元格编辑使用 `RichCellEditor`/`RichCellCheckbox`
- ✅ 编辑时调用 `@change="markChanged(row)"` 标记变更
- ❌ 禁止在单元格中直接使用 `el-input`/`el-select`

### 保存流程

- ✅ 保存前调用 `getChangedItems()` 获取变更
- ✅ 保存后调用 `merge()` 更新状态
- ✅ 取消时调用 `restore()` 回滚
- ✅ 保存后通过 `emit('saved')` 通知父组件刷新

---

## 常见问题（精简）

**Q: 如何新增一行？**
用 `addItem(newItem)`，然后 `startEdit(newRow)` 进入编辑状态。

**Q: 如何标记行变更？**
单元格编辑时调用 `@change="markChanged(row)"`。

**Q: 如何获取变更数据？**
用 `getChangedItems()` 返回 `{deleted, changed}`。

**Q: 如何感知父组件数据变化？**
watch `version` 字段：`watch(() => props.xxx.version, () => { initial(...) })`。

**Q: useArrayEditor API 如何使用？**
详见 `framework-tools.md`。

---

## 典型案例

- `application/view/domain/material/MaterialPurchaseContractFees.vue`（采购合同费用）
- `application/view/domain/bulk/BulkOrderItems.vue`（订单明细）