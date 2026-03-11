# 跨页快捷操作

## 场景

从 A 页发起「跳转到 B 页并携带上下文自动执行某操作」：

- 在排产/采购计划页点击「创建采购合同」→ 跳转到采购合同管理页并自动打开新建弹窗且带供应商、客户等参数
- 在订单页点击「创建 BOM」→ 跳转到 BOM 管理页并自动打开新建弹窗且带订单 ID

## 实现

### 1. 定义常量

在 `application/common/const.ts` 的 `SystemDefaults` 中：

```typescript
export const SystemDefaults = {
  QUICK_ACTION_CREATE_CONTRACT: 'quick-action-create-contract',
  QUICK_ACTION_CREATE_BOM: 'quick-action-create-bom'
}
```

### 2. 发起方（A 页）

```typescript
import { putQuickActions } from '@/framework/util/QuickActions'
import { SystemDefaults } from '@/application/common/const'

const handleCreateContract = () => {
  // 写入快捷操作数据
  putQuickActions(SystemDefaults.QUICK_ACTION_CREATE_CONTRACT, {
    supplierId: row.supplierId,
    customerId: row.customerId,
    orderId: row.id
  })
  
  // 跳转
  router.push('/MaterialPurchaseContractMgr')
}
```

### 3. 接收方（B 页）

```typescript
import { onQuickAction } from '@/framework/util/QuickActions'
import { SystemDefaults } from '@/application/common/const'

const editor = useDataEditor<ContractDto>()

// 监听快捷操作
onQuickAction(SystemDefaults.QUICK_ACTION_CREATE_CONTRACT, (data) => {
  // 自动打开新建并回填数据
  editor.edit({
    status: ContractStatus.DRAFT.name,
    ...data
  })
})
```

## 工具函数

来自 `@/framework/util/QuickActions.ts`：

| 函数 | 作用 |
|------|------|
| `putQuickActions(key, data, options?)` | 写入快捷操作数据 |
| `onQuickAction(key, callback)` | 监听快捷操作 |
| `hasQuickAction(key)` | 检查是否存在 |
| `getQuickAction(key)` | 获取数据 |

## 参考

- `MaterialPurchaseContractMgr.vue`：接收方示例
- `MaterialPurchaseMgr.vue`：发起方示例
- `InventoryTransferOrderMgr.vue`：带工厂参数示例
