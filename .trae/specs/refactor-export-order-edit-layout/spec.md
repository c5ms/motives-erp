# 出口单编辑页面重构 Spec

## Why

当前 ExportOrderEdit 页面使用 el-tabs 布局，与关务受理页面设计不一致，用户体验不统一。需要重构为自上而下的面板布局，与关务受理页面保持一致。

## What Changes

- 移除 el-tabs 布局
- 改为自上而下的面板布局
- 页面结构调整为：单据主信息 → 出口物料/成衣信息 → 申报要素补充 → 报关单据

## Impact

- Affected specs: 出口单管理
- Affected code:
  - `ExportOrderEdit.vue` - 页面布局重构

## ADDED Requirements

### Requirement: 页面布局结构

出口单编辑页面 SHALL 采用自上而下的面板布局，不使用 Tab 页：

1. **单据主信息**（app-panel）
   - 出货单信息（el-descriptions 展示）
   - 出口单信息（可编辑表单）

2. **出口物料/成衣信息**（app-panel）
   - 根据 deliveryType 显示 ExportOrderBulks 或 ExportOrderMaterials 组件

3. **申报要素补充**（app-panel）
   - 根据 deliveryType 显示 ExportOrderMaterialElements 或 ExportOrderBulkCustomsInfo 组件

4. **报关单据**（app-panel）
   - 显示 ExportOrderDocuments 组件

#### Scenario: 查看出口单页面
- **GIVEN** 用户打开出口单编辑页面
- **WHEN** 页面加载完成
- **THEN** 页面自上而下依次显示：单据主信息、出口物料/成衣信息、申报要素补充、报关单据
- **AND** 所有内容在一个页面内可见，无需切换 Tab

#### Scenario: 编辑出口单信息
- **GIVEN** 用户在出口单编辑页面
- **WHEN** 用户点击"编辑"按钮
- **THEN** 单据主信息面板中的出口单信息表单变为可编辑状态
- **AND** 其他面板保持不变

## MODIFIED Requirements

无

## REMOVED Requirements

### Requirement: Tab 页布局

**Reason**: 与关务受理页面设计不一致，改为自上而下的面板布局
**Migration**: 移除 el-tabs 组件，将各 Tab 内容改为独立的面板
