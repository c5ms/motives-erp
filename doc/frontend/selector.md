# 选择器组件开发指南

> **应用场景**：创建带搜索和弹窗选择的下拉选择器组件

---

## 一、核心规则

| 规则 | 说明 |
|------|------|
| ✅ 双向绑定 ID | `v-model` 绑定 ID 值，`@select` 事件返回完整对象 |
| ✅ 搜索 + 弹窗组合 | `el-autocomplete` 搜索 + `SelectWindow` 弹窗双入口 |
| ✅ 双击打开弹窗 | `@dblclick.stop.prevent` 双击输入框打开弹窗 |
| ✅ suffix 搜索按钮 | 输入框右侧显示搜索图标按钮 |
| ✅ 清空触发事件 | 清空时必须触发 `emits('select', null)` |
| ✅ load ID 防重复 | `watch` ID 变化时检查 `newId !== selected.value?.id` |
| ✅ API search 返回 | 返回 `{items: []}` 格式，不是 `{content: []}` |
| ✅ display 优先级 | `shortName || name || code || '-'` 按优先级显示 |

---

## 二、SelectV2 组件模板

> **文件路径**：`application/view/support/select/XxxSelectV2.vue`
>
> **命名规范**：V2 类型组件以 `V2` 结尾，对应 Window 组件不带 V2

### 完整代码

```vue
<template>
  <!-- === 1. el-autocomplete 核心属性 === -->
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled===true?true:undefined"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   :append-to="body"
                   highlight-first-item
                   clearable
                   @clear="clear"
                   placeholder="请选择XXX"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <!-- === 2. 下拉项显示模板 === -->
    <template #default="{ item }">
      <div class="flex items-center justify-center">
        <span class="grow">{{ item.shortName || item.name || '-' }}</span>
        <span v-if="item.name" class="text-gray-400 text-sm ml-1">({{ item.name }})</span>
      </div>
    </template>
    <!-- === 3. suffix 搜索按钮 === -->
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <!-- === 4. 选择弹窗 === -->
  <xxx-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Search} from "@element-plus/icons-vue";
import XxxSelectWindow from "@/application/view/support/select/XxxSelectWindow.vue";
import xxxApi from "@/application/api/xxxApi.ts";
import type {XxxDto} from "@/application/model/dto/XxxDto";
import {useDebounceFn} from "@vueuse/core";

// === 5. Props 定义 ===
defineProps<{
  disabled?: boolean
  // 可选：预定义列表，用于前端过滤而非 API 搜索
  items?: XxxDto[]
}>()

// === 6. 全局常量 ===
const body = window.document.body;

const emits = defineEmits<{
  select: [item: XxxDto | null]
}>()

// === 7. 核心状态 ===
const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<XxxDto | null>(null)
const modelValue = defineModel<number | null>()

// === 8. 加载逻辑（根据 ID 加载完整对象）===
const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    emits('select', null)  // ⚠️ 必须触发事件
    return
  }

  if (loading.value) return

  loading.value = true
  try {
    const item = await xxxApi.getById(id)
    if (item) {
      select(item)
    } else {
      clear()
    }
  } finally {
    loading.value = false
  }
}

// === 9. 清空逻辑 ===
const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)  // ⚠️ 必须触发事件
}

// === 10. 搜索逻辑 ===
const search = async (queryString: string, cb: (list: XxxDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await xxxApi.search(queryString.trim())
    cb(res?.items ?? [])  // ⚠️ 注意是 items 不是 content
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

// === 11. 选择逻辑 ===
const select = (item: XxxDto | null) => {
  if (!item?.id) {
    clear()
    return
  }
  modelValue.value = item.id
  selected.value = item
  display.value = item.shortName || item.name || ''
  emits('select', item)
}

// === 12. 防抖加载 + watch ===
const debouncedLoad = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {  // ⚠️ 防止重复加载
    debouncedLoad(newId!)
  }
}, {immediate: true})
</script>
```

---

## 三、SelectWindow 组件模板

> **文件路径**：`application/view/support/select/XxxSelectWindow.vue`

### 完整代码

```vue
<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择XXX">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
        <!-- === 1. 查询表单 === -->
        <template #form>
          <app-grid-param label="名称">
            <el-input v-model="gridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="简称">
            <el-input v-model="gridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
          </app-grid-param>
        </template>

        <!-- === 2. 查询按钮 === -->
        <template #buttons>
          <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        </template>

        <!-- === 3. 数据表格 === -->
        <template #data>
          <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelect">
            <el-table-column label="#" prop="id" width="60"/>
            <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleSelect)"/>
            <el-table-column label="简称" prop="shortName" width="150"/>
            <!-- 其他业务字段列... -->
            <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" fixed="right" label="状态" prop="status" width="90"/>
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import {watch} from "vue";
import {RefreshLeft, Search} from "@element-plus/icons-vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import xxxApi from "@/application/api/xxxApi.ts";
import type {XxxDto} from "@/application/model/dto/XxxDto";
import type {XxxQuery} from "@/application/model/query/XxxQuery";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";

const emits = defineEmits<{
  change: [item: XxxDto | null]
}>()

const visible = defineModel<boolean>()

const grid = useDataGrid<XxxDto>()
const gridParams = useDataGridParams<XxxQuery>({})

// === 4. 查询逻辑（默认只显示启用状态）===
const query = async (reset: boolean = false) => {
  try {
    reset && gridParams.reset()
    gridParams.query.status = PartnerStatus.ENABLED.name  // ⚠️ 默认启用状态
    grid.startLoading()
    const result = await xxxApi.query(gridParams.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

// === 5. 选择并关闭弹窗 ===
const handleSelect = (row: XxxDto) => {
  emits('change', row)
  visible.value = false
}

const handleClose = () => {
  visible.value = false
}

// === 6. 弹窗打开时自动查询 ===
watch(visible, (newVal) => {
  if (newVal) query()
})
</script>
```

---

## 四、API 方法规范

### 必须实现的 3 个方法

```typescript
const xxxApi = {
  // 1. 分页查询（用于弹窗）
  query(params: XxxQuery, page: PageQuery) {
    return client.get<PageResult<XxxDto>>('xxx.query', {...params, ...page})
  },

  // 2. 根据 ID 获取详情（用于加载已选对象）
  getById(id: number) {
    return client.get<XxxDto>(`xxx.getById?id=${id}`)
  },

  // 3. 关键字搜索（用于 autocomplete）
  // ⚠️ 返回格式必须是 {items: []}，不是 {content: []}
  search(keyword: string) {
    return client.get<PageResult<XxxDto>>('xxx.search', { keyword: keyword || '' })
  },

  // 可选：如果需要额外参数
  search(keyword: string, category?: string, supplierId?: number) {
    return client.get<PageResult<XxxDto>>('xxx.search', { keyword, category, supplierId })
  }
}
```

---

## 五、使用方式

### 基本用法

```vue
<!-- v-model 绑定 ID -->
<xxx-select-v2 v-model="editor.data.xxxId"/>
```

### 获取完整对象

```vue
<!-- v-model 绑定 ID，@select 事件获取完整对象 -->
<xxx-select-v2 v-model="editor.data.xxxId" @select="item => editor.data.xxx = item"/>
```

### 禁用状态

```vue
<xxx-select-v2 v-model="form.xxxId" disabled/>
```

### 预定义列表（前端过滤）

```vue
<!-- 不调用 API，直接在传入列表中搜索 -->
<xxx-select-v2 v-model="form.xxxId" :items="xxxList"/>
```

### SelectWindow Props 透传

```vue
<!-- SelectWindow 支持额外过滤条件 -->
<material-select-v2 v-model="editor.data.materialId" 
                    :category="MaterialCategory.FABRIC.name"
                    :supplier-id="editor.data.supplierId"/>
```

---

## 六、常见问题

### Q1: display 显示逻辑

```typescript
// 优先级：shortName > name > code
display.value = item.shortName || item.name || item.code || ''

// 特殊情况：物料多字段
display.value = item.invoiceName || item.internalArticle || item.supplierArticle || item.code || ''
```

### Q2: load 清空是否需要触发事件？

```typescript
// ✅ 必须触发，否则父组件的关联对象不会清空
if (!id) {
  display.value = ''
  selected.value = null
  emits('select', null)  // 必须有这行
  return
}
```

### Q3: watch ID 如何防止重复加载？

```typescript
// 检查 ID 是否变化，避免 select() 触发后再次 load
watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {  // 关键判断
    debouncedLoad(newId!)
  }
}, {immediate: true})
```

### Q4: 复杂业务 Props 如何处理？

```typescript
// V2 组件透传给 Window 组件
const props = defineProps<{
  disabled?: boolean
  category?: string      // 业务过滤
  supplierId?: number    // 业务过滤
}>()

// Window 接收 Props
const props = defineProps<{
  category?: string
  supplierId?: number
}>()

// Window 使用 Props 初始化查询参数
const gridParams = useDataGridParams<XxxQuery>({
  supplierId: props.supplierId  // 初始化
})

// 重置时恢复 Props 默认值
const query = async (reset: boolean = false) => {
  if (reset) {
    gridParams.query.supplierId = props.supplierId  // 重置恢复
  }
}
```

### Q5: search 方法返回格式

```typescript
// ❌ 错误：使用 content
const res = await xxxApi.search(keyword)
cb(res?.content ?? [])  // 错误

// ✅ 正确：使用 items
const res = await xxxApi.search(keyword)
cb(res?.items ?? [])  // 正确
```

---

## 七、参考示例

| 组件 | 特点 |
|------|------|
| `CustomerSelectV2.vue` | 标准 V2 选择器 |
| `FactorySelectV2.vue` | 支持预定义 `factories` 列表 |
| `MaterialSelectV2.vue` | 多字段显示 + Props 透传 |
| `ThirdCompanySelect.vue` | 已改造为 V2 类型 |

---

## 八、检查清单

开发完成后，逐项检查：

- [ ] el-autocomplete 有 `:append-to="body"`
- [ ] el-autocomplete 有 `highlight-first-item`
- [ ] el-autocomplete 有 `@dblclick.stop.prevent`
- [ ] suffix 模板有搜索按钮
- [ ] clear() 触发 `emits('select', null)`
- [ ] load 清空时触发 `emits('select', null)`
- [ ] search 使用 `res?.items ?? []`
- [ ] watch 检查 `newId !== selected.value?.id`
- [ ] Window 默认查询 `PartnerStatus.ENABLED`
- [ ] Window `@row-dblclick` 双击选择
- [ ] API 有 `search(keyword)` 方法