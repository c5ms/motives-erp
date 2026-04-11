# 复制操作

> **应用场景**：快速创建相似数据，从现有数据复制

**核心特征**：
- 两种模式：前端复制（简单）vs API 复制（复杂）
- 前端复制：`XEUtils.clone()` + 删除 ID + 重置状态
- API 复制：调用后端接口，生成新编号
- 适用：供应商复制、合同复制、订单复制

---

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

---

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

---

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

---

## 选择标准

| 判断条件 | 前端复制 | API 复制 |
|---------|---------|---------|
| 字段数量 | ≤ 20 个 | > 20 个 |
| 关联数据 | 无复杂关联 | 有明细子表、需要级联复制 |
| 编号生成 | 无需新编号 | 需要后端生成新编号 |
| 业务逻辑 | 无特殊逻辑 | 需要后端业务处理（如重算金额） |

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 必须删除 ID | `delete cloned.id`，否则会更新原数据 |
| 必须重置状态 | `cloned.status = DRAFT`，复制后是草稿 |
| 清除时间戳 | `createAt/updateAt/version` 清空 |
| 复杂场景用 API | 有明细子表、需要新编号、有业务逻辑 |

---

## 典型案例

- `application/view/manager/SupplierMgr.vue`（前端复制：供应商）
- `application/view/manager/MaterialPurchaseContractMgr.vue`（部分复制：采购合同）