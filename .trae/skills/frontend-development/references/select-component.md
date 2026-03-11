# 选择器组件开发

## 组件结构

选择器组件分为两部分：
1. **SelectV2 组件**：`XxxSelectV2.vue` - 用于表单中的下拉选择（autocomplete）
2. **SelectWindow 组件**：`XxxSelectWindow.vue` - 弹窗式选择器（支持单选/多选）

## SelectV2 组件模板

```vue
<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :disabled="disabled"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   highlight-first-item
                   clearable
                   @clear="clear"
                   placeholder="请选择 XXX"
                   @dblclick.stop.prevent="showSelectWindow = true">
    <template #default="{ item }">
      <div class="flex items-center">
        <span class="grow">{{ item.shortName || item.name || '-' }}</span>
        <span v-if="item.code" class="text-gray-400 text-sm ml-1">({{ item.code }})</span>
      </div>
    </template>
    <template #suffix>
      <el-button :disabled="disabled" :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <xxx-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue"
import { Search } from "@element-plus/icons-vue"
import XxxSelectWindow from "@/application/view/support/select/XxxSelectWindow.vue"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import { useDebounceFn } from "@vueuse/core"

const body = window.document.body

const emits = defineEmits<{
  select: [item: XxxDto | null]
}>()

const display = ref('')
const loading = ref(false)
const showSelectWindow = ref(false)
const selected = ref<XxxDto | null>(null)
const modelValue = defineModel<number | null>()

// 根据 ID 加载详情
const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    return
  }
  if (loading.value) return
  
  loading.value = true
  try {
    const item = await xxxApi.getById(id)
    if (item) select(item)
    else clear()
  } finally {
    loading.value = false
  }
}

// 清空
const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

// 搜索接口（模糊搜索）
const search = async (queryString: string, cb: (list: XxxDto[]) => void) => {
  if (!queryString?.trim()) {
    cb([])
    return
  }
  try {
    loading.value = true
    const res = await xxxApi.search(queryString.trim())
    cb(res?.items ?? [])
  } catch {
    cb([])
  } finally {
    loading.value = false
  }
}

// 选中项
const select = (item: XxxDto | null) => {
  if (!item?.id) {
    clear()
    return
  }
  modelValue.value = item.id
  selected.value = item
  display.value = `${item.shortName || item.name}(${item.code})`
  emits('select', item)
}

// 监听 modelValue 变化
const debouncedLoad = useDebounceFn(load, 300)

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) {
    debouncedLoad(newId!)
  }
}, { immediate: true })
</script>
```

## SelectWindow 组件模板

```vue
<template>
  <el-dialog v-model="visible" title="选择 XXX" width="1200px" :close-on-click-modal="false">
    <app-grid-view :grid="grid" pagination show-query-form @query="query">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable/>
        </app-grid-param>
        <app-grid-param label="名称">
          <el-input v-model="params.query.name" clearable/>
        </app-grid-param>
      </template>
      
      <template #buttons>
        <el-button :icon="Search" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" @click="query(true)">重置</el-button>
      </template>
      
      <template #data>
        <el-table :data="grid.rows" border row-key="id" highlight-current-row
                  @current-change="handleCurrentChange">
          <el-table-column label="编号" prop="no" width="130"/>
          <el-table-column label="名称" prop="name" width="200"/>
          <el-table-column label="简称" prop="shortName" width="150"/>
        </el-table>
      </template>
    </app-grid-view>
    
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="confirm" :disabled="!selected">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue"
import { Search, RefreshLeft } from "@icon-park/vue-next"
import AppGridView from "@/framework/component/AppGridView.vue"
import AppGridParam from "@/framework/component/AppGridParam.vue"
import useDataGrid from "@/framework/util/useDataGrid"
import useDataGridParams from "@/framework/util/useDataGridParams"
import xxxApi from "@/application/api/xxxApi"
import type { XxxDto } from "@/application/model/dto/XxxDto"
import type { XxxQuery } from "@/application/model/query/XxxQuery"

const visible = defineModel<boolean>({ required: true })
const emits = defineEmits<{ change: [item: XxxDto | null] }>()

const grid = useDataGrid<XxxDto>()
const params = useDataGridParams<XxxQuery>({})
const selected = ref<XxxDto | null>(null)

const query = async (reset = false) => {
  try {
    reset && params.reset()
    grid.startLoading()
    const result = await xxxApi.query(params.query, grid.pagination)
    grid.updatePage(result)
  } finally {
    grid.finishLoading()
  }
}

const handleCurrentChange = (row: XxxDto | null) => {
  selected.value = row
}

const confirm = () => {
  emits('change', selected.value)
  visible.value = false
}

// 打开时重置选择
watch(visible, (v) => {
  if (v) {
    selected.value = null
    query(true)
  }
})
</script>
```

## API 接口规范

### search 接口

```typescript
// xxxApi.ts
const xxxApi = {
  // 搜索接口：用于 autocomplete
  search(keyword: string) {
    return client.get<PageResult<XxxDto>>("xxx.search", { keyword: keyword || "" })
  },
  
  // 详情接口
  getById(id: number) {
    return client.get<XxxDto>(`xxx.getById?id=${id}`)
  },
  
  // 分页查询
  query(params: XxxQuery, page: PageQuery) {
    return client.get<PageResult<XxxDto>>("xxx.query", { ...params, ...page })
  }
}
```

## 后端搜索接口

```java
// Controller
@Operation(summary = "搜索")
@GetMapping("xxx.search")
public PageResult<XxxDto> search(
    @Parameter(description = "搜索关键词") @RequestParam String keyword,
    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable
) {
    var result = xxxService.search(keyword, pageable);
    return PageResult.of(result.getContent(), result.getTotalElements());
}

// Service
@Transactional(readOnly = true)
public Page<XxxDto> search(String keyword, Pageable pageable) {
    var spec = Specifications.query(Xxx.class)
        .and((root, query, cb) -> cb.or(
            cb.like(root.get(Xxx.Fields.no), "%" + keyword + "%"),
            cb.like(root.get(Xxx.Fields.name), "%" + keyword + "%"),
            cb.like(root.get(Xxx.Fields.shortName), "%" + keyword + "%"),
            cb.like(root.get(Xxx.Fields.code), "%" + keyword + "%")
        ))
        .getSpec();
    return repository.findAll(spec, pageable).map(converter::toDto);
}
```

## 使用示例

```vue
<template>
  <el-form-item label="客户" prop="customerId">
    <customer-select-v2 v-model="form.customerId" @select="handleCustomerSelect"/>
  </el-form-item>
</template>

<script setup>
const form = ref({ customerId: null })

const handleCustomerSelect = (customer) => {
  console.log('选中客户:', customer)
}
</script>
```

## 组件命名规范

| 组件类型 | 命名格式 | 示例 |
|---------|---------|------|
| SelectV2 | `XxxSelectV2.vue` | `CustomerSelectV2.vue` |
| SelectWindow | `XxxSelectWindow.vue` | `CustomerSelectWindow.vue` |
| 多选窗口 | `XxxSelectWindowMulti.vue` | `InventorySelectWindowMulti.vue` |

## 核心属性

- **modelValue**: `number | null` - 绑定的 ID
- **disabled**: `boolean` - 是否禁用
- **@select**: 选中事件，返回完整 DTO 或 null
