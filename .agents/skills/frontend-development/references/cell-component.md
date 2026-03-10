# 单元格组件开发

## 组件分类

单元格组件用于表格列展示、卡片信息展示等场景，分为：

1. **Cell 组件**：`XxxCell.vue` - 丰富的单元格展示（多行信息）
2. **Link 组件**：`XxxLink.vue` - 可点击跳转的链接

## Cell 组件模板

```vue
<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold">
      <span>{{ props.xxx?.shortName }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>{{ props.xxx?.name }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>编码：</span>
      <span>{{ props.xxx?.code }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import type { XxxDto } from "@/application/model/dto/XxxDto"

const props = defineProps<{
  xxx?: Partial<XxxDto>
  border?: boolean  // 是否显示边框
}>()
</script>
```

## Link 组件模板

```vue
<template>
  <el-button v-if="display && id" 
             :icon="Document" 
             link 
             type="primary"
             @click="handleClick">
    {{ display }}
  </el-button>
  <span v-else class="text-gray-400">-</span>
</template>

<script lang="ts" setup>
import { computed } from "vue"
import { Document } from "@icon-park/vue-next"
import router from "@/framework/util/Menu"

const props = defineProps<{
  id?: number
  display?: string  // 显示文本，通常是 no 或 name
}>()

const handleClick = () => {
  // 跳转到详情页
  router.push(`/XxxMgr?id=${props.id}`)
}
</script>
```

## 使用场景

### 表格列 Formatter

```vue
<el-table-column label="客户" prop="customer" :formatter="appGridFormatter.cell(CustomerCell)"/>
<el-table-column label="合同" prop="contract" :formatter="appGridFormatter.link(handleOpenContract)"/>
```

### 卡片模式

```vue
<app-panel>
  <template #default>
    <customer-cell :customer="item.customer" :border="true"/>
  </template>
</app-panel>
```

## 样式规范

### rich-cell-box 样式

```css
.rich-cell-box {
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  background: #f9fafb;
}

.rich-cell-box .font-semibold {
  font-weight: 600;
  color: #1f2937;
}

.rich-cell-box .text-gray-500 {
  color: #6b7280;
}
```

## Cell 组件命名规范

| 组件 | 命名格式 | 示例 |
|------|---------|------|
| Cell | `XxxCell.vue` | `CustomerCell.vue`、`FactoryCell.vue` |
| Link | `XxxLink.vue` | `BulkOrderLink.vue`、`MaterialPurchaseContractLink.vue` |

## 典型示例

### CustomerCell.vue

```vue
<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold">{{ props.customer?.shortName }}</div>
    <div class="text-xs text-gray-500">{{ props.customer?.name }}</div>
    <div class="text-xs text-gray-500">编码：{{ props.customer?.code }}</div>
  </div>
</template>

<script lang="ts" setup>
import type { CustomerDto } from "@/application/model/dto/CustomerDto"

const props = defineProps<{
  customer?: Partial<CustomerDto>
  border?: boolean
}>()
</script>
```

### BulkOrderLink.vue

```vue
<template>
  <el-button v-if="display && id" 
             :icon="Document" 
             link 
             type="primary"
             @click="handleClick">
    {{ display }}
  </el-button>
  <span v-else class="text-gray-400">-</span>
</template>

<script lang="ts" setup>
import { Document } from "@icon-park/vue-next"

const props = defineProps<{
  id?: number
  display?: string
}>()

const handleClick = () => {
  window.open(`/BulkOrderMgr?id=${props.id}`, '_blank')
}
</script>
```

## 与表格 Formatter 配合

```typescript
// AppGridFormatter.tsx
const appGridFormatter = {
  // Cell 渲染
  cell(component: Component, propsFn: (row: any) => object) {
    return (row: any) => {
      return h(component, propsFn(row))
    }
  },
  
  // Link 渲染
  link(callback: (row: any) => void) {
    return (row: any) => {
      return h('button', { onClick: () => callback(row) }, row.no)
    }
  }
}
```

## 使用规范

1. **Cell 组件**：用于展示丰富信息（多行），支持 border 属性
2. **Link 组件**：用于可点击跳转的场景，显示单据编号或名称
3. **Props**：使用 `Partial<XxxDto>` 允许部分数据回填
4. **命名**：与领域对象一致，如 `CustomerCell`、`BulkOrderLink`
