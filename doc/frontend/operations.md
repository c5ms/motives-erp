# 操作模式

> **解决场景**：操作模式（复制操作、多状态流转、按钮权限控制）

***

# 复制操作

> **应用场景**：快速创建相似数据，从现有数据复制

**核心特征**：

- 两种模式：前端复制（简单）vs API 复制（复杂）
- 前端复制：`XEUtils.clone()` + 删除 ID + 重置状态
- API 复制：调用后端接口，生成新编号
- 适用：供应商复制、合同复制、订单复制

***

## 前端复制（推荐简单场景）

> **适用场景**：字段少、无复杂关联、无需生成新编号

```vue
<template>
  <el-button :icon="CopyDocument" @click="handleCopy(row)">复制</el-button>
</template>

<script setup lang="ts">
import XEUtils from "xe-utils/ctor"
import XxxStatus from "@/application/model/enums/XxxStatus"

const handleCopy = (row: XxxDto) => {
  const cloned = XEUtils.clone(row, true) as XxxDto
  
  // === 1. 删除 ID（关键）===
  delete cloned.id
  
  // === 2. 重置状态（关键）===
  cloned.status = XxxStatus.DRAFT.name
  
  // === 3. 清除关联数据（可选）===
  cloned.createAt = undefined
  cloned.updateAt = undefined
  cloned.version = undefined
  
  // === 4. 打开编辑弹窗 ===
  editor.edit(cloned)
}
</script>
```

***

## API 复制（推荐复杂场景）

> **适用场景**：字段多、有复杂关联、需要生成新编号、需要后端业务逻辑

```vue
<template>
  <el-button :icon="CopyDocument" @click="handleCopy(row)">复制</el-button>
</template>

<script setup lang="ts">
const handleCopy = async (row: XxxDto) => {
  await Notifier.messageConfirm('确定复制？')
  try {
    grid.startLoading()
    const copied = await xxxApi.copy(row.id!)
    Notifier.messageSuccess("已复制")
    openById(copied.id)  // 打开新数据详情页
    await query()
  } finally {
    grid.finishLoading()
  }
}
</script>
```

***

## 部分复制（选择字段复制）

> **适用场景**：只复制部分字段，其他字段手动填写

```vue
<script setup lang="ts">
const handleCopy = (row: XxxDto) => {
  // === 只复制需要的字段 ===
  const copyData: XxxDto = {
    supplierId: row.supplierId,
    customerId: row.customerId,
    companyId: row.companyId,
    currency: row.currency,
    materialCategory: row.materialCategory,
    isCustomerSpecified: row.isCustomerSpecified,
    purpose: row.purpose,
    incoterms: row.incoterms,
    paymentTerm: row.paymentTerm,
    paymentMethod: row.paymentMethod,
    taxRate: row.taxRate,
    status: XxxStatus.DRAFT.name,
  }
  
  creator.edit(copyData)
}
</script>
```

***

## 选择标准

| 判断条件 | 前端复制   | API 复制          |
| ---- | ------ | --------------- |
| 字段数量 | ≤ 20 个 | > 20 个          |
| 关联数据 | 无复杂关联  | 有明细子表、需要级联复制    |
| 编号生成 | 无需新编号  | 需要后端生成新编号       |
| 业务逻辑 | 无特殊逻辑  | 需要后端业务处理（如重算金额） |

***

## 核心规则

| 规则        | 说明                             |
| --------- | ------------------------------ |
| 必须删除 ID   | `delete cloned.id`，否则会更新原数据    |
| 必须重置状态    | `cloned.status = DRAFT`，复制后是草稿 |
| 清除时间戳     | `createAt/updateAt/version` 清空 |
| 复杂场景用 API | 有明细子表、需要新编号、有业务逻辑              |

***

## 典型案例

- `application/view/manager/SupplierMgr.vue`（前端复制：供应商）
- `application/view/manager/MaterialPurchaseContractMgr.vue`（部分复制：采购合同）

***

# 多状态操作

> **应用场景**：业务单据有多个状态切换按钮（提交、启用、停用、审核等）

**核心特征**：

- 多按钮：每个状态对应一个操作按钮
- 权限分离：每个按钮有独立的权限判断
- Service 层：前端 Service 封装权限逻辑
- 适用：供应商管理、客户管理、业务单据状态流转

***

## 代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`

```vue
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
```

***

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

***

## 核心规则

| 规则            | 说明                                  |
| ------------- | ----------------------------------- |
| 多按钮用 `v-if`   | 不同状态显示不同按钮，不是 `:disabled`           |
| 权限判断用 Service | `XxxService.canSubmit(row)`，不用魔法字符串 |
| 操作后刷新列表       | `await query()` 更新列表状态              |
| 弹窗内用相同逻辑      | 列表和弹窗用相同的 Service 方法                |

***

## 典型案例

- `application/view/manager/SupplierMgr.vue`（供应商：提交/启用/停用）
- `application/view/manager/CustomerMgr.vue`（客户：提交/启用/停用）

***

# 按钮权限控制

> **应用场景**：控制按钮是否可用（编辑/删除/提交等）

***

## 核心概念

- **`$action`** 是后端返回的操作权限对象
- 后端根据业务状态计算可用操作
- 前端直接使用 `$action.xxx` 控制按钮

***

## DTO 定义规范

`$action` 字段定义示例：

```typescript
// BulkOrderDto.ts
export interface BulkOrderDto {
  id?: number;
  status?: string;
  
  // 操作权限字段
  $action?: {
    edit?: boolean;      // 编辑权限
    submit?: boolean;    // 提交权限
    delete?: boolean;    // 删除权限
    revoke?: boolean;    // 撤销权限
  };
}
```

***

## 使用方式

| 场景    | 用法                           | 示例                                             |
| ----- | ---------------------------- | ---------------------------------------------- |
| 列表页表格 | `row.$action?.edit`          | `:disabled="!row.$action?.delete"`             |
| 详情页   | `detail.data?.$action?.edit` | `:disabled="!detail.data?.$action?.submit"`    |
| 子组件   | `props.xxx?.$action?.edit`   | `v-if="props.contract?.$action?.edit"`         |
| 行编辑权限 | `xxx.$action?.editItems`     | `computed(() => props.xxx.$action?.editItems)` |

***

## 代码示例

### 列表页

```vue
<template>
  <el-table-column label="操作" v-slot="{row}" fixed="right">
    <el-button-group>
      <el-button :disabled="!row.$action?.edit" :icon="Edit" @click="handleEdit(row)"/>
      <el-button :disabled="!row.$action?.delete" :icon="Delete" @click="handleDelete(row)"/>
    </el-button-group>
  </el-table-column>
</template>
```

### 详情页

```vue
<template>
  <template #buttons>
    <el-button-group>
      <el-button :disabled="!detail.data?.$action?.submit" :icon="Upload" @click="handleSubmit()">提交</el-button>
      <el-button :disabled="!detail.data?.$action?.revoke" :icon="RefreshLeft" @click="handleRevoke()">撤销</el-button>
      <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" @click="handleDelete()">删除</el-button>
    </el-button-group>
  </template>
  
  <app-panel title="基本信息">
    <template #buttons>
      <el-button v-if="!detail.isEditing" :disabled="!detail.data?.$action?.edit" @click="detail.startEdit()">编辑</el-button>
    </template>
  </app-panel>
</template>
```

### 子组件（行编辑）

```vue
<script setup lang="ts">
const canEdit = computed(() => {
  return props.xxx?.$action?.editItems ?? false
})
</script>

<template>
  <el-button :disabled="!canEdit" :icon="Plus" @click="handleAdd()">新增</el-button>
</template>
```

***

## 最佳实践对比

| 问题   | ✅ 正确做法              | ❌ 错误做法                   | 原因           |
| ---- | ------------------- | ------------------------ | ------------ |
| 按钮权限 | `row.$action?.edit` | `row.status === 'DRAFT'` | 禁止硬编码，后端统一计算 |

***

## Checks.ts 工具（简要）

用于 Service 层组合判断（前端 `$action` 模式通常不需要）：

| 函数                              | 用途            |
| ------------------------------- | ------------- |
| `isExisting(id)`                | 判断 id 是否存在    |
| `isStatusEqual(status, target)` | 判断状态是否等于目标    |
| `isStatusIn(status, range)`     | 判断状态是否在范围内    |
| `allTrue([...])`                | 判断所有条件都为 true |

详见 `doc/frontend/framework-tools.md`

***

## 典型案例

- `application/view/domain/material/MaterialPurchaseContractEdit.vue`（详情页按钮权限）
- `application/view/manager/BulkOrderMgr.vue`（列表页按钮权限）
- `application/view/domain/material/MaterialPurchaseContractFees.vue`（子组件行编辑权限）

