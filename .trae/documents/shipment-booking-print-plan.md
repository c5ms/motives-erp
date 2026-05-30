# 订舱委托打印功能计划

## 需求分析

为订舱委托（ShipmentBooking）增加打印功能，供物流人员打印后快速记录跟踪使用。

### 设计原则

1. **只打印头信息**：不包含货物明细，只打印订舱单基本信息
2. **数据完整**：包含所有关键字段，便于物流人员跟踪
3. **参考现有实现**：参考 `LogisticsAcceptancePrintContent.vue` 和 `ExportOrderPrintContent.vue` 的实现模式

## 打印内容设计

### 打印模板布局（A4 纵向）

```
┌─────────────────────────────────────────────────────────────┐
│                     订舱委托书                               │
├─────────────────────────────────────────────────────────────┤
│ 编号: {no}          │ 打印日期: {printDate}    │ 创建日期: {createAt} │
├─────────────────────────────────────────────────────────────┤
│ 出货账户: {company}          │ 出货类型: {businessMode}      │ 货物类型: {goodType} │
├─────────────────────────────────────────────────────────────┤
│ 起运港: {portOfLoading}       │ 目的港: {portOfDestination}   │
├─────────────────────────────────────────────────────────────┤
│ 计划入仓日期: {warehouseDate}  │ 计划交货日期: {deliveryDate}  │
├─────────────────────────────────────────────────────────────┤
│ 柜型: {containerType}         │ 柜量: {containerQuantity}     │ 运输方式: {transportType} │
├─────────────────────────────────────────────────────────────┤
│ 发票号: {invoiceNos}                                         │
├─────────────────────────────────────────────────────────────┤
│ 收货方类型: {consigneeType}   │ 收货客户/工厂: {consigneeName} │
├─────────────────────────────────────────────────────────────┤
│ 收货人: {consignee}           │ 收货人英文: {consigneeEn}     │
├─────────────────────────────────────────────────────────────┤
│ 收货人地址: {consigneeAddress}                               │
├─────────────────────────────────────────────────────────────┤
│ 通知方: {notifier}                                           │
├─────────────────────────────────────────────────────────────┤
│ 装运联系人: {loadingContact}  │ 实际装箱日期: {packingDate}   │
├─────────────────────────────────────────────────────────────┤
│ 预估数量: {totalEstimatedQty} │ 预估重量: {totalEstimatedWeight} │ 预估体积: {totalEstimatedVolume} │
├─────────────────────────────────────────────────────────────┤
│ 实际数量: {totalActualQty}    │ 实际重量: {totalActualWeight}  │ 实际体积: {totalActualVolume} │
├─────────────────────────────────────────────────────────────┤
│ 费用分摊方式: {feeAllocationMethod}                          │
├─────────────────────────────────────────────────────────────┤
│ 备注: {remark}                                               │
├─────────────────────────────────────────────────────────────┤
│ 状态: {status}              │ 关联出运单数: {shipmentOrderCount} │
└─────────────────────────────────────────────────────────────┘
```

## 实现步骤

### Task 1: 创建打印组件 ✅

**文件**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentBookingPrintContent.vue`

**内容**:
1. 接收 `ShipmentBookingDto` 作为 prop
2. 使用表格布局展示打印内容
3. 实现 `handlePrint` 方法，使用 `HtmlPrintUtil.printHtml` 打印
4. 定义打印样式 `PRINT_STYLES`

### Task 2: 在 ShipmentBookingEdit.vue 集成打印功能 ✅

**文件**: `/Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentBookingEdit.vue`

**修改内容**:
1. 引入 `ShipmentBookingPrintContent` 组件
2. 在按钮组中添加"打印"按钮
3. 实现 `handlePrint` 方法调用打印组件

### Task 3: 验证 ✅

1. 运行 `npm run typecheck` 确保类型正确

## 验证清单

- [x] ShipmentBookingPrintContent.vue 组件已创建
- [x] 打印按钮已添加到 ShipmentBookingEdit.vue
- [x] 打印内容包含所有关键字段
- [x] 字典值正确转换为中文标签
- [x] 前端类型检查通过
