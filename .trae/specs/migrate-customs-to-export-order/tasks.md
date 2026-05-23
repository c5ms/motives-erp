# Tasks

## 后端任务

- [ ] Task 1: 在ExportOrder实体新增报关单关联字段
  - [ ] 1.1: 新增 `customsFileId` 字段关联报关单文件
  - [ ] 1.2: 新增 `customsGeneratedAt` 字段记录报关单生成时间
  - [ ] 1.3: 创建数据库迁移脚本
  - **参考**: `ExportOrder.java` 现有字段定义方式

- [ ] Task 2: 在ExportOrderService新增申报信息更新方法
  - [ ] 2.1: 实现 `listMaterials(exportOrderId)` 获取物料列表
    - **参考**: `CustomsAcceptanceService.listMaterials()` 方法
  - [ ] 2.2: 实现 `updateMaterialCustomsInfo(exportOrderId, commands)` 更新物料申报要素
    - **参考**: `CustomsAcceptanceService.updateMaterialCustomsInfo()` 方法
  - [ ] 2.3: 实现 `listBulkShipments(exportOrderId)` 获取大货出货列表
    - **参考**: `CustomsAcceptanceService.listBulkShipments()` 方法
  - [ ] 2.4: 实现 `updateCustomsInfo(command)` 更新出货申报信息
    - **参考**: `CustomsAcceptanceService.updateCustomsInfo()` 方法

- [ ] Task 3: 在ExportOrderService新增报关单生成方法
  - [ ] 3.1: 实现 `previewDocuments(exportOrderId)` 预览报关单
    - **参考**: `CustomsAcceptanceService.previewDocuments()` 方法
    - **参考**: `CustomsAcceptanceDocumentBuilder.java` 报关单构建逻辑
  - [ ] 3.2: 实现 `generateDocuments(exportOrderId)` 生成报关单
    - **参考**: `CustomsAcceptanceService.generateDocuments()` 方法
  - [ ] 3.3: 实现 `listDocuments(exportOrderId)` 获取报关单列表
    - **参考**: `CustomsAcceptanceService.listDocuments()` 方法
  - [ ] 3.4: 实现 `exportDocument(fileId)` 导出Excel
    - **参考**: `CustomsAcceptanceService.exportDocument()` 方法
    - **参考**: `CustomsAcceptanceExcelFiller.java` Excel填充逻辑

- [ ] Task 4: 在ExportOrderService新增完成报关方法
  - [ ] 4.1: 实现 `completeCustoms(exportOrderId)` 完成报关
    - **参考**: `CustomsAcceptanceService.submit()` 方法中状态流转逻辑
    - **参考**: `CustomsAcceptanceService.generateLedger()` 台账生成逻辑

- [ ] Task 5: 在ExportOrderController新增API端点
  - **参考**: `CustomsAcceptanceController.java` API设计模式
  - **参考**: `doc/backend/controller.md` Controller开发规范
  - [ ] 5.1: `GET exportOrder.listMaterials?orderId=` 获取物料列表
  - [ ] 5.2: `POST exportOrder.updateMaterialCustomsInfo?orderId=` 更新物料申报要素
  - [ ] 5.3: `GET exportOrder.listBulkShipments?orderId=` 获取大货出货列表
  - [ ] 5.4: `POST exportOrder.updateCustomsInfo` 更新出货申报信息
  - [ ] 5.5: `GET exportOrder.previewDocuments?orderId=` 预览报关单
  - [ ] 5.6: `POST exportOrder.generateDocuments?orderId=` 生成报关单
  - [ ] 5.7: `GET exportOrder.listDocuments?orderId=` 获取报关单列表
  - [ ] 5.8: `GET exportOrder.exportDocument?fileId=` 导出Excel
  - [ ] 5.9: `POST exportOrder.completeCustoms?orderId=` 完成报关

- [ ] Task 6: 创建DTO类
  - **参考**: `CustomsAcceptancePreviewDto.java`
  - **参考**: `CustomsAcceptanceFileDto.java`
  - [ ] 6.1: 创建 `ExportOrderPreviewDto` 报关单预览DTO（可复用CustomsAcceptancePreviewDto）
  - [ ] 6.2: 创建 `ExportOrderFileDto` 报关单文件DTO（可复用CustomsAcceptanceFileDto）

## 前端任务

- [ ] Task 7: 创建出口单申报信息组件
  - **参考**: `CustomsAcceptanceMaterialElements.vue` 物料申报要素组件
  - **参考**: `CustomsAcceptanceBulkShipments.vue` 大货出货组件
  - **参考**: `doc/frontend/component-development.md` 组件开发规范
  - [ ] 7.1: 创建 `ExportOrderMaterialElements.vue` 物料申报要素组件
  - [ ] 7.2: 创建 `ExportOrderBulkCustomsInfo.vue` 大货申报信息组件
  - [ ] 7.3: 实现行编辑功能（HS编码、申报要素、报关单位等）
  - [ ] 7.4: 实现保存功能

- [ ] Task 8: 创建出口单报关单组件
  - **参考**: `CustomsAcceptanceDocuments.vue` 报关单组件
  - **参考**: `doc/frontend/component-development.md` 组件开发规范
  - [ ] 8.1: 创建 `ExportOrderDocuments.vue` 报关单组件
  - [ ] 8.2: 实现报关单预览功能
  - [ ] 8.3: 实现生成报关单功能
  - [ ] 8.4: 实现导出Excel功能

- [ ] Task 9: 修改ExportOrderEdit.vue页面
  - **参考**: `CustomsAcceptanceEdit.vue` 页面结构
  - **参考**: `doc/frontend/page-advanced.md` 高级页面开发规范
  - [ ] 9.1: 新增"申报信息"Tab页
  - [ ] 9.2: 新增"报关单"Tab页
  - [ ] 9.3: 新增"完成报关"按钮（已生效状态可见）
  - [ ] 9.4: 调整状态显示逻辑

- [ ] Task 10: 创建前端API方法
  - **参考**: `customsAcceptanceApi.ts` API设计模式
  - **参考**: `doc/frontend/data-layer.md` 数据层开发规范
  - [ ] 10.1: 在 `exportOrderApi.ts` 新增报关相关API方法
  - [ ] 10.2: 创建相关DTO类型定义

## 验证任务

- [ ] Task 11: 验证功能完整性
  - [ ] 11.1: 验证物料出口单可补充申报要素
  - [ ] 11.2: 验证大货出口单可补充申报信息
  - [ ] 11.3: 验证报关单预览功能正常
  - [ ] 11.4: 验证报关单生成功能正常
  - [ ] 11.5: 验证Excel导出功能正常
  - [ ] 11.6: 验证完成报关后状态流转正确

# Task Dependencies

- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 3]
- [Task 5] depends on [Task 2, Task 3, Task 4]
- [Task 7] depends on [Task 5]
- [Task 8] depends on [Task 5]
- [Task 9] depends on [Task 7, Task 8]
- [Task 10] depends on [Task 5]
- [Task 11] depends on [Task 9, Task 10]
