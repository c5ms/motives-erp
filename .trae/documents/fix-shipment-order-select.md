# 修复出货单选择器控件

## 问题分析

1. **ShipmentOrderSelect.vue 缺少选择窗口**：当前只有输入框，没有搜索按钮和选择窗口
2. **传入魔法值查询条件**：在 `ExportOrderMgr.vue` 中传入 `{ status: 'EFFECTIVE', shipmentProgress: 'ONGOING' }`，不符合前端规范
3. **设计模式不一致**：其他选择器（如 `PurchaseOrderSelect`）使用 `effectiveOnly` prop 控制过滤

## 实施步骤

### Step 1: 创建 ShipmentOrderSelectWindow.vue

创建出货单选择窗口组件，参考 `BulkOrderSelectWindow.vue` 实现：
- 弹窗表格选择
- 支持按编号、客户查询
- 支持双击选择
- 默认只显示已生效的出货单

### Step 2: 修改 ShipmentOrderSelect.vue

参考 `PurchaseOrderSelect.vue` 设计模式：
- 添加搜索按钮（suffix）
- 添加选择窗口
- 添加 `effectiveOnly` prop（默认 true）
- 在组件内部过滤已生效的出货单，而不是通过外部传入查询条件
- 移除 `query` prop

### Step 3: 修改 ExportOrderMgr.vue

- 移除魔法值查询条件 `:query="{ status: 'EFFECTIVE', shipmentProgress: 'ONGOING' }"`
- 使用默认的 `effectiveOnly` 即可（默认为 true）

## 参考文件

- `BulkOrderSelect.vue` - 选择器实现模式
- `PurchaseOrderSelect.vue` - effectiveOnly 设计模式
- `BulkOrderSelectWindow.vue` - 选择窗口实现模式

## 验证

- 运行 `npm run typecheck` 确保类型检查通过
- 验证选择器可以正常搜索和选择出货单
