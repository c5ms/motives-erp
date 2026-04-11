# 单元格组件开发（rich-cell）

> **应用场景**：自定义单元格渲染

---

## 核心规则

| 规则 | 说明 |
|------|------|
| 复用现有 Cell 组件 | 优先使用已有组件 |
| 无现有组件时创建新 Cell | 放在 `application/view/support/cell/` |
| 接受单个对象 prop | 使用 TypeScript 类型 |
| ❌ 禁止在表格中手写复杂模板 | 使用 Cell 组件封装 |

---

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

---

## 使用方式

```vue
<el-table-column label="客户" v-slot="{row}">
  <customer-cell :customer="row.customer"/>
</el-table-column>
```