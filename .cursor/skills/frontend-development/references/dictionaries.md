# 字典与状态

## 系统字典（SysDictionary）

与后端枚举一一对应，用于状态、类型等固定选项的展示与筛选。

### 定义

在 `application/model/enums/` 下新增枚举文件：

```typescript
// application/model/enums/BulkOrderStatus.ts
export default {
  DRAFT: { name: "DRAFT", label: "草稿中", type: "warning" },
  PROCESSING: { name: "PROCESSING", label: "进行中", type: "primary" },
  COMPLETED: { name: "COMPLETED", label: "已完成", type: "success" },
  CANCELED: { name: "CANCELED", label: "已取消", type: "danger" }
}
```

### 注册

在 `application/dictionary/SysDictionary.ts` 中：

```typescript
import BulkOrderStatus from '@/application/model/enums/BulkOrderStatus'

export default {
  BulkOrderStatus: Dictionary.fromObject(BulkOrderStatus),
  // ...
}
```

### 使用

```vue
<!-- 表格列 -->
<el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkOrderStatus)"/>

<!-- 标签渲染 -->
<app-dict-render :dictionary="SysDictionary.BulkOrderStatus" :value="row.status"/>

<!-- 下拉选择 -->
<app-dict-select :dictionary="SysDictionary.BulkOrderStatus" v-model="form.status"/>
```

---

## 业务字典（BizDictionary）

来自后端字典表或配置，用于币种、支付方式、国家、单位等可配置选项。

### 定义

在 `application/dictionary/BizDictionary.ts` 中：

```typescript
export default {
  Currency: Dictionary.fromSchema({
    code: 'CURRENCY',
    label: '币种',
    extension: []
  }),
  PaymentMethod: Dictionary.fromSchema({
    code: 'PAYMENT_METHOD',
    label: '支付方式',
    extension: []
  })
}
```

### 使用

```vue
<app-dict-select :dictionary="bizDictionary.Currency" v-model="form.currency"/>
<el-table-column :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
```

---

## 状态颜色规范

定义字典时必须遵守以下颜色规则：

| 状态类型 | 颜色 | 说明 | 典型值 |
|----------|------|------|--------|
| **待处理/需关注** | `warning` | 需要用户处理或待办 | 草稿中、待办、待生产、待结算 |
| **进行中/中性** | `primary` | 正常进行中的状态 | 进行中、开发中、执行中、审批中 |
| **已完成/成功** | `success` | 已完成或生效 | 已完成、已生效、已启用、正常 |
| **终止/重要** | `danger` | 已取消/撤销/禁用/作废/拒绝 | 已取消、已撤销、已禁用、已作废 |

### 示例

```typescript
// ✅ 正确
DRAFT: { name: "DRAFT", label: "草稿中", type: "warning" }
PENDING: { name: "PENDING", label: "待办", type: "warning" }
COMPLETED: { name: "COMPLETED", label: "已完成", type: "success" }
CANCELED: { name: "CANCELED", label: "已取消", type: "danger" }
DISABLED: { name: "DISABLED", label: "已禁用", type: "danger" }

// ❌ 错误：已禁用不应该是 primary
DISABLED: { name: "DISABLED", label: "已禁用", type: "primary" }
```
