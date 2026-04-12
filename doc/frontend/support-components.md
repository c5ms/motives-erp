# 支持组件

> **解决场景**：支持组件开发（选择器、跨页面操作）

---

# 选择器组件

> **应用场景**：创建带搜索和弹窗选择的下拉选择器组件

---

## SelectV2 核心规则

| 规则 | 说明 |
|------|------|
| 双向绑定 ID | `v-model` 绑定 ID，`@select` 返回完整对象 |
| 搜索 + 弹窗组合 | `el-autocomplete` + `SelectWindow` |
| 双击打开弹窗 | `@dblclick.stop.prevent` |
| suffix 搜索按钮 | 输入框右侧显示搜索图标 |
| 清空触发事件 | 清空时 `emits('select', null)` |
| load ID 防重复 | `watch` 检查 `newId !== selected.value?.id` |
| display 优先级 | `shortName \|\| name \|\| code` |

---

## SelectV2 核心代码

```vue
<template>
  <el-autocomplete v-model="display"
                   :debounce="300"
                   :fetch-suggestions="search"
                   :trigger-on-focus="false"
                   clearable
                   @clear="clear"
                   @dblclick.stop.prevent="showSelectWindow = true"
                   @select="select">
    <template #suffix>
      <el-button :icon="Search" link @click="showSelectWindow = true"/>
    </template>
  </el-autocomplete>

  <xxx-select-window v-model="showSelectWindow" @change="select"/>
</template>

<script setup lang="ts">
const display = ref('')
const selected = ref<XxxDto | null>(null)
const modelValue = defineModel<number | null>()

const load = async (id: number | null) => {
  if (!id) {
    display.value = ''
    selected.value = null
    emits('select', null)
    return
  }
  const item = await xxxApi.getById(id)
  if (item) select(item)
}

const clear = () => {
  modelValue.value = null
  selected.value = null
  display.value = ''
  emits('select', null)
}

const search = async (queryString: string, cb: (list: XxxDto[]) => void) => {
  const res = await xxxApi.search(queryString.trim())
  cb(res?.items ?? [])  // 注意是 items 不是 content
}

const select = (item: XxxDto | null) => {
  if (!item?.id) { clear(); return }
  modelValue.value = item.id
  selected.value = item
  display.value = item.shortName || item.name || ''
  emits('select', item)
}

watch(modelValue, (newId) => {
  if (newId !== selected.value?.id) load(newId!)
}, {immediate: true})
</script>
```

---

## SelectWindow 核心规则

| 规则 | 说明 |
|------|------|
| 默认查询启用状态 | `PartnerStatus.ENABLED` |
| 双击行选择并关闭 | `@row-dblclick="handleSelect"` |
| 弹窗打开时自动查询 | `watch(visible, (newVal) => if (newVal) query())` |

---

## API 必须实现

| 方法 | 用途 | 返回格式 |
|------|------|---------|
| `query(params, pageable)` | 分页查询（弹窗） | `PageResult<XxxDto>` |
| `getById(id)` | 根据 ID 加载 | `XxxDto` |
| `search(keyword)` | 关键字搜索 | `{items: []}` 不是 `{content: []}` |

---

## 使用方式

```vue
<!-- 基本用法 -->
<xxx-select-v2 v-model="form.xxxId"/>

<!-- 获取完整对象 -->
<xxx-select-v2 v-model="form.xxxId" @select="item => form.xxx = item"/>
```

---

## 参考

- `application/view/support/select/CustomerSelectV2.vue`
- `application/view/support/select/MaterialSelectV2.vue`

---

# 跨页面操作

> **应用场景**：从 A 页面跳转到 B 页面创建数据并预填

**核心特征**：
- 核心工具：`QuickActions.ts`（putQuickActions + onQuickAction）
- 数据传递：内存 Map 存储，5 分钟过期
- 适用：快速创建、关联数据预填

---

## 发起方代码示例

> **文件路径**：`application/view/domain/xxx/XxxDetail.vue`
>
> 从详情页发起跨页面操作，创建关联数据。

```vue
<template>
  <el-button type="primary" @click="handleQuickCreate">快速创建</el-button>
</template>

<script setup lang="ts">
// === 1. 引入依赖 ===
import { useRouter } from "vue-router"
import { putQuickActions } from "@/framework/util/QuickActions"
import { SystemConsts, SystemPages } from "@/application/common/const"

const router = useRouter()

// === 2. 发起跨页面操作 ===
const handleQuickCreate = () => {
  // 存储预填数据
  putQuickActions(SystemConsts.quick_action_create_purchase_contract, {
    supplierId: currentSupplier.id,
    customerId: currentCustomer.id,
    currency: currentCurrency,
  })
  
  // 跳转到目标页面（使用路由名称常量）
  router.push({ name: SystemPages.purchase_contract_mgr })
}
</script>
```

---

## 接收方代码示例

> **文件路径**：`application/view/manager/XxxMgr.vue`
>
> 在列表页接收跨页面操作，打开创建弹窗并预填数据。

```vue
<script setup lang="ts">
// === 1. 引入依赖 ===
import { onMounted } from "vue"
import { onQuickAction } from "@/framework/util/QuickActions"
import { SystemConsts } from "@/application/common/const"
import useDataEditor from "@/framework/util/useDataEditor"

const creator = useDataEditor<XxxDto>()

// === 2. 接收跨页面操作（关键）===
onQuickAction(SystemConsts.quick_action_create_purchase_contract, (data) => {
  // 打开创建弹窗，预填数据
  creator.edit({
    supplierId: data.supplierId,
    customerId: data.customerId,
    currency: data.currency,
    status: XxxStatus.DRAFT.name,
  })
})

onMounted(query)
</script>
```

---

## 核心规则

| 规则 | 说明 |
|------|------|
| key 定义 | 在 `SystemConsts` 中统一定义，格式：`quick_action_create_xxx` |
| 路由跳转 | 使用 `router.push({ name: SystemPages.xxx_mgr })`，禁止硬编码路径 |
| 过期机制 | 默认 5 分钟过期，自动清理 |
| 数据清理 | 执行后自动删除，避免重复触发 |
| 错误处理 | 回调失败自动打印错误日志 |
| 必须在 onMounted | `onQuickAction` 在组件挂载时检查 |

---

## 常见用法

| 场景 | 发起方 | 接收方 |
|------|--------|--------|
| 从订单创建合同 | BulkOrderDetail.vue | MaterialPurchaseContractMgr.vue |
| 从合同创建收料单 | MaterialPurchaseContractDetail.vue | MaterialPurchaseReceiptMgr.vue |
| 从 BOM 创建采购需求 | BulkBomDetail.vue | MaterialRequestMgr.vue |

---

## 典型案例

- `application/view/manager/MaterialPurchaseContractMgr.vue`（从其他页面创建合同）
- `application/view/manager/ProductionContractMgr.vue`（从其他页面创建生产合同）
- `application/view/manager/BulkBomMgr.vue`（从其他页面创建 BOM）