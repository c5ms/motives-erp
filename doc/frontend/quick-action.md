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
<script setup lang="ts">
// === 1. 引入依赖 ===
import { useRouter } from "vue-router"
import { putQuickActions } from "@/framework/util/QuickActions"
import { SystemConsts } from "@/application/common/const"

const router = useRouter()

// === 2. 发起跨页面操作 ===
const handleQuickCreate = () => {
  // 存储预填数据
  putQuickActions(SystemConsts.quick_action_create_xxx, {
    supplierId: currentSupplier.id,
    customerId: currentCustomer.id,
    currency: currentCurrency,
  })
  
  // 跳转到目标页面
  router.push('/xxx/mgr')
}
</script>

<template>
  <el-button type="primary" @click="handleQuickCreate">快速创建</el-button>
</template>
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
onQuickAction(SystemConsts.quick_action_create_xxx, (data) => {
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