# 出口委托单据生成功能 Spec

## Why
出口委托业务需要生成报关单据（报关单、发票、箱单、合同）供报关使用，目前用户无法在系统中实时预览和导出这些单据，需要手动整理数据，效率低下且容易出错。

## What Changes
- 在出口委托详情页面增加"报关单据"面板，实时预览生成的报关单据
- 后台增加接口生成报关单据数据，返回打包的 DTO
- 前端使用 el-tabs 展示报关单、发票、箱单、合同四个标签页
- 增加刷新按钮触发重新生成单据数据
- 增加导出按钮导出 Excel 文件
- 页面设计参考中国海关单一窗口的报关单页面风格

## Impact
- Affected specs: ExportOrder 详情页面展示能力
- Affected code:
  - 后端: ExportOrderController, ExportOrderService, ExportGenerator
  - 前端: ExportOrderEdit.vue, 新增报关单据展示组件
  - DTO: 新增 ExportDocumentsDto 打包返回所有单据数据

## ADDED Requirements

### Requirement: 报关单据预览面板
系统 SHALL 在出口委托详情页面提供"报关单据"面板，展示生成的报关单据数据。

#### Scenario: 用户查看报关单据
- **WHEN** 用户打开出口委托详情页面
- **THEN** 系统显示"报关单据"面板，包含报关单、发票、箱单、合同四个标签页
- **AND** 每个标签页展示对应单据的详细数据

#### Scenario: 用户刷新报关单据
- **WHEN** 用户点击"刷新"按钮
- **THEN** 系统重新生成报关单据数据并更新展示
- **AND** 显示刷新成功提示

### Requirement: 报关单据数据生成接口
系统 SHALL 提供接口生成出口委托的报关单据数据。

#### Scenario: 生成报关单据数据
- **WHEN** 前端调用生成接口
- **THEN** 系统使用 ExportGenerator 生成报关单、发票、箱单、合同数据
- **AND** 返回打包的 ExportDocumentsDto 包含所有单据数据

#### Scenario: 导出报关单据 Excel
- **WHEN** 用户点击"导出"按钮
- **THEN** 系统调用 ExportGenerator.generateExportExcel() 生成 Excel 文件
- **AND** 返回文件供用户下载

### Requirement: 报关单据展示页面设计
系统 SHALL 提供专业的报关单据展示页面，参考中国海关单一窗口风格。

#### Scenario: 报关单展示
- **WHEN** 用户查看报关单标签页
- **THEN** 系统展示报关单表头信息（预录入编号、海关编号、境内发货人、境外收货人等）
- **AND** 展示商品明细列表（序号、商品编码、商品名称、规格型号、申报数量、申报单价等）
- **AND** 使用表格对齐展示，字段标签清晰

#### Scenario: 发票展示
- **WHEN** 用户查看发票标签页
- **THEN** 系统展示发票表头信息（发票号、发票日期、卖方、买方、价格条款等）
- **AND** 展示商品明细列表（序号、商品描述、数量、单价、总价等）

#### Scenario: 箱单展示
- **WHEN** 用户查看箱单标签页
- **THEN** 系统展示箱单表头信息（箱单号、发票号、卖方、买方、总毛重、总净重等）
- **AND** 展示包装明细列表（序号、商品描述、数量、净重、毛重、体积等）

#### Scenario: 合同展示
- **WHEN** 用户查看合同标签页
- **THEN** 系统展示合同表头信息（合同号、合同日期、卖方、买方、交付日期等）
- **AND** 展示商品明细列表（序号、商品描述、数量、单价、总价等）

## MODIFIED Requirements
无修改需求

## REMOVED Requirements
无删除需求