# ShipmentOrderSelect.vue 选择器组件修复计划

## 一、问题分析

### 发现的问题

| 问题 | 位置 | 说明 |
|------|------|------|
| **状态过滤错误** | ShipmentOrderSelect.vue 第 88 行 | 使用了不存在的状态 `'EFFECTIVE'`，导致搜索结果被全部过滤掉 |
| **API 返回格式不一致** | shipmentOrderApi.ts 第 10 行 | 返回 `ShipmentOrderDto[]` 而不是 `{items: []}` 格式 |

### 根因分析

1. **ShipmentOrderStatus 枚举**：`DRAFT`, `BOOKING`, `BOOKED`, `SHIPPED` — 没有 `EFFECTIVE` 状态
2. **过滤条件**：`list.filter(item => item.status === 'EFFECTIVE')` 永远返回空数组
3. **结果**：自动完成功能输入后无任何选项显示

### 参考正确实现（SupplierSelectV2.vue）

```typescript
const search = async (queryString: string, cb: (list: SupplierDto[]) => void) => {
  const res = await supplierApi.search(queryString.trim());
  const list = res?.items ?? [];  // 使用 items 属性
  cb(list);
};
```

## 二、修复方案

### 方案 A：修改前端组件（推荐）

修改 `ShipmentOrderSelect.vue`：
- 移除错误的 `EFFECTIVE` 状态过滤
- 使用正确的状态过滤逻辑（参考 ShipmentOrderSelectWindow.vue 的做法）

### 方案 B：统一 API 返回格式

修改 `shipmentOrderApi.ts`：
- 将 search 返回格式改为 `{items: []}` 以符合规范

## 三、具体修改

### 1. ShipmentOrderSelect.vue

**修改 search 方法**：

```typescript
// 原代码（错误）
const res = await shipmentOrderApi.search(queryString.trim());
let list = res ?? [];
if (props.effectiveOnly) {
  list = list.filter(item => item.status === 'EFFECTIVE');  // 错误！
}

// 修改后（正确）
const res = await shipmentOrderApi.search(queryString.trim());
let list = res ?? [];
if (props.effectiveOnly) {
  list = list.filter(item => item.status === 'BOOKING' || item.status === 'BOOKED');
}
```

### 2. shipmentOrderApi.ts（可选）

如果需要统一格式，修改 search 方法返回类型：

```typescript
// 原代码
search(keyword: string) {
  return client.get<ShipmentOrderDto[]>(`shipmentOrder.search?keyword=${encodeURIComponent(keyword)}`);
}

// 修改后（符合规范）
search(keyword: string) {
  return client.get<{ items: ShipmentOrderDto[] }>(`shipmentOrder.search?keyword=${encodeURIComponent(keyword)}`);
}
```

## 四、验证步骤

1. 编译验证：`npm run typecheck`
2. 功能测试：
   - 输入关键字后显示搜索结果
   - 选择后正确绑定 ID
   - 清空后正确触发 clear 事件