# Edit 子组件 props 与刷新规范（聚合根 DTO 优先）

## 目标

- **优先传递聚合根 DTO**：Edit 页的子组件（Items/Fees/Receipts/Schedules…）props 首选只接收“主数据 DTO”（聚合根 DTO）。避免拆成一堆零散 props，导致字段缺失、重复传参、刷新不一致。
- **子组件必须可刷新**：子组件一旦存在本地缓存/编辑态（如 `useArrayEditor`、本地 `rows`、本地索引 map），就必须在聚合根 DTO 更新时同步刷新本地状态。

---

## 1) Props 设计：聚合根 DTO 优先

### ✅ 推荐

- 子组件 props：
  - **必选**：`dto`/`order`/`sampleOrder` 等聚合根 DTO（命名与领域一致）
  - **可选**：少量纯 UI 配置（例如 `readonly`、`height`、`maxHeight`、`class`、`dense`）
  - **事件**：`@saved` / `@changed` 通知父组件决定是否 reload

父组件：

```vue
<sample-order-items :sample-order="detail.data!" @saved="load"/>
```

子组件：

```ts
const props = defineProps<{ sampleOrder: SampleOrderDto }>();
```

### ❌ 不推荐（需要强理由才能这么做）

- 为了“方便子组件写起来”，把聚合根 DTO 拆成一堆 props：
  - `:contract-id="dto.id" :contract-status="dto.status" :payment-currency="dto.paymentCurrency" :items="items" ...`
- 典型问题：
  - **字段重复/缺失**：子组件需要更多字段时继续加 props，变成“散装 DTO”
  - **刷新复杂**：父组件 reload 后，子组件需要同时 watch 多个 props 才能一致刷新
  - **语义漂移**：子组件变得像“半个页面”，边界不清晰

---

## 2) 刷新策略（你选择：watch items deep）

当子组件内部使用 `useArrayEditor`（或任意本地缓存）时，**必须**在上游 DTO 更新后重置/刷新本地状态。

### 场景 A：子组件只关心某个数组（推荐写法）

```ts
import {watch} from 'vue'
import {useArrayEditor} from '@/framework/util/useArrayEditor'

const props = defineProps<{ order: MaterialPurchaseOrderDto }>()

const {initial, /* ... */} = useArrayEditor(props.order.items || [])

watch(
  () => props.order.items,
  (newItems) => {
    initial(newItems || [])
  },
  {deep: true}
)
```

- **为什么不是** `useArrayEditor(() => props.order.items ?? [])`：
  - `useArrayEditor` 的 `initial()` 只会在创建时执行一次；传 getter 并不会“自动跟随 props 变化”。

### 场景 B：父组件 reload 但数组引用不稳定/需要更强同步

- 也可以 watch 聚合根的 `version`，并在变化时 `initial(dto.items)` 或触发子组件重新加载。
- 两种常用方式：
  - `watch(() => dto.version, ...)`
  - 父组件对“需要重建状态的子组件”使用 `:key="dto.version"`

---

## 3) 与 `@saved/@changed` 的分工

- **`@saved/@changed` 是“业务完成信号”**：子组件完成保存/删除等动作后，通知父组件决定是否 reload。
- **watch 是“数据同步兜底”**：父组件 reload/merge 后，子组件必须能把本地缓存同步到最新 DTO，避免显示旧数据/旧编辑态。

---

## 4) 交互边界（必须写清楚）

当子组件本地存在未保存更改（例如 `isAnyChange === true`），同时上游 DTO 触发刷新（items/version 变化）：

- **推荐策略**（二选一，按页面需要取舍）：
  - **提示确认后丢弃**：先确认再 `initial()`/reset
  - **由父组件避免 reload**：例如保存成功后再 reload，或在父层判断后再触发 reload

---

## 5) PR / Review Checklist（强制）

- **Props**
  - 子组件是否**优先只接收聚合根 DTO**（而不是散装 props）？
  - 额外 props 是否仅为 UI 配置？是否可被删除而不影响业务语义？
- **刷新**
  - 子组件是否存在本地缓存/编辑态（`useArrayEditor`/本地 rows/索引）？
  - 若存在，是否有明确 watch（items deep / version / key）保证父组件 reload 后子组件同步？
- **父子分工**
  - 子组件保存后是否通过 `@saved/@changed` 通知父组件？
  - 父组件是否统一负责 reload（避免多个子组件各自乱 reload）？

