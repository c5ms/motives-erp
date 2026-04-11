# 多状态操作

> **应用场景**：业务单据有多个状态切换按钮（提交、启用、停用、审核等）

**核心特征**：
- 多按钮：每个状态对应一个操作按钮
- 权限分离：每个按钮有独立的权限判断
- Service 层：前端 Service 封装权限逻辑
- 适用：供应商管理、客户管理、业务单据状态流转

---

## 完整代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`

```vue
<script setup lang="ts">
import XxxService from "@/application/service/XxxService"
import XxxStatus from "@/application/model/enums/XxxStatus"

// === 1. 多状态操作（关键）===
const handleSubmit = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定提交？')
  try {
    editor.startWriting()
    const resp = await xxxApi.submit(row.id!)
    editor.merge(resp)
    Notifier.messageSuccess("已提交")
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleEnable = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定启用？')
  try {
    editor.startWriting()
    const resp = await xxxApi.enable(row.id!)
    editor.merge(resp)
    Notifier.messageSuccess("已启用")
    await query()
  } finally {
    editor.finishWriting()
  }
}

const handleDisable = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定停用？')
  try {
    editor.startWriting()
    const resp = await xxxApi.disable(row.id!)
    editor.merge(resp)
    Notifier.messageSuccess("已停用")
    await query()
  } finally {
    editor.finishWriting()
  }
}
</script>

<template>
  <!-- === 2. 列表操作列：多按钮（关键）=== -->
  <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
    <el-button-group>
      <!-- 提交：只有 DRAFT 状态可操作 -->
      <el-button v-if="XxxService.canSubmit(row)" :icon="Upload" @click="handleSubmit(row)"/>
      <!-- 启用：只有 DISABLED 状态可操作 -->
      <el-button v-if="XxxService.canEnable(row)" :icon="Check" @click="handleEnable(row)"/>
      <!-- 停用：只有 ENABLED 状态可操作 -->
      <el-button v-if="XxxService.canDisable(row)" :icon="Close" @click="handleDisable(row)"/>
      <!-- 删除：只有 DRAFT 状态可操作 -->
      <el-button :disabled="!XxxService.canDelete(row)" :icon="Delete" @click="handleDelete(row)"/>
    </el-button-group>
  </el-table-column>
  
  <!-- === 3. 弹窗内多按钮（关键）=== -->
  <app-editor-window :editor="editor">
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!XxxService.canEdit(editor.data)" :icon="Check" @click="save">保存</el-button>
        <el-button :disabled="!XxxService.canSubmit(editor.data)" :icon="Upload" @click="handleSubmit(editor.data)">提交</el-button>
        <el-button :disabled="!XxxService.canEnable(editor.data)" :icon="Check" @click="handleEnable(editor.data)">启用</el-button>
        <el-button :disabled="!XxxService.canDisable(editor.data)" :icon="Close" @click="handleDisable(editor.data)">停用</el-button>
        <el-button :disabled="!XxxService.canDelete(editor.data)" :icon="Delete" @click="handleDelete(editor.data)">删除</el-button>
      </el-button-group>
    </template>
  </app-editor-window>
</template>
```

---

## 前端 Service 封装

> **文件路径**：`application/service/XxxService.ts`

```typescript
import XxxStatus from "@/application/model/enums/XxxStatus"
import {allTrue, isExisting, isStatusEqual} from "@/framework/util/Checks"

function canDelete(dto: XxxDto) {
  return allTrue([
    isExisting(dto.id),
    isStatusEqual(dto.status, XxxStatus.DRAFT)
  ])
}

function canSubmit(dto: XxxDto) {
  return allTrue([
    isExisting(dto.id),
    isStatusEqual(dto.status, XxxStatus.DRAFT)
  ])
}

function canEnable(dto: XxxDto) {
  return allTrue([
    isExisting(dto.id),
    isStatusEqual(dto.status, XxxStatus.DISABLED)
  ])
}

function canDisable(dto: XxxDto) {
  return allTrue([
    isExisting(dto.id),
    isStatusEqual(dto.status, XxxStatus.ENABLED)
  ])
}

export default {
  canDelete,
  canSubmit,
  canEnable,
  canDisable,
}
```

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 多按钮用 `v-if` | 不同状态显示不同按钮，不是 `:disabled` |
| 权限判断用 Service | `XxxService.canSubmit(row)`，不用魔法字符串 |
| 操作后刷新列表 | `await query()` 更新列表状态 |
| 弹窗内用相同逻辑 | 列表和弹窗用相同的 Service 方法 |

---

## 状态流转图示例

```
DRAFT → SUBMIT → ENABLED → DISABLED → ENABLED
                  ↓
                DELETE（仅 DRAFT 可删除）
```

---

## 典型案例

- `application/view/manager/SupplierMgr.vue`（供应商：提交/启用/停用）
- `application/view/manager/CustomerMgr.vue`（客户：提交/启用/停用）