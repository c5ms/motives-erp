# 单元格组件开发（rich-cell）

> **应用场景**：自定义单元格渲染

本范式称为 **rich-cell**（富单元格）：表格列内用独立 Vue 组件封装多行/带样式的展示或轻量操作，而非在 `el-table-column` 里堆模板。

---

## 核心规则

- ✅ 复用现有 Cell 组件
- ✅ 无现有组件时创建新 Cell
- ✅ 新 Cell 放在 `application/view/support/cell/` 目录
- ✅ 接受单个对象 prop，使用 TypeScript 类型
- ❌ 禁止在表格中手写复杂模板

---

## 完整代码示例

### 简单单元格（单字段展示）

> **文件路径**：`application/view/support/cell/CustomerCell.vue`
>
> 简单 rich-cell 的根节点常用 `rich-cell-box` 等类名控制边距与排版。

```vue
<template>
  <div :class="{'rich-cell-box': border}">
    <!-- === 1. 主要信息 === -->
    <div class="font-semibold">
      <span>{{ customer?.name }}</span>
    </div>
    <!-- === 2. 辅助信息 === -->
    <div class="text-xs text-gray-500">
      <span>编码：{{ customer?.code }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
// === 3. Props 定义 ===
const props = defineProps<{
  customer?: Partial<CustomerDto>
  border?: boolean
}>()
</script>
```

### 复杂单元格（状态 + 操作）

> **文件路径**：`application/view/support/cell/OrderStatusCell.vue`

```vue
<template>
  <div class="flex items-center gap-2">
    <!-- === 1. 状态标签 === -->
    <el-tag :type="statusTag.type" size="small">
      {{ statusTag.label }}
    </el-tag>
    <!-- === 2. 操作按钮 === -->
    <el-button v-if="canEdit" link type="primary" @click="handleEdit">
      编辑
    </el-button>
  </div>
</template>

<script lang="ts" setup>
import {computed} from 'vue'
import SysDictionary from '@/application/dictionary/SysDictionary'
import OrderService from '@/application/service/OrderService'

// === 3. Props 定义 ===
const props = defineProps<{
  order: OrderDto
}>()

// === 4. 计算属性 ===
const statusTag = computed(() => 
  SysDictionary.OrderStatus.toTag(props.order.status)
)

const canEdit = computed(() => 
  OrderService.canEdit(props.order)
)

// === 5. 操作逻辑 ===
const handleEdit = () => {
  // 编辑逻辑
}
</script>
```

---

## 使用方式

```vue
<el-table-column label="客户" v-slot="{row}">
  <customer-cell :customer="row.customer"/>
</el-table-column>

<el-table-column label="状态" v-slot="{row}">
  <order-status-cell :order="row"/>
</el-table-column>
```

---

## 参考

- `application/view/support/cell/` 目录下的现有 Cell 组件