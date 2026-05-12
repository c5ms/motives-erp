# Tasks

- [x] Task 1: 移除后端 DeliveryBookingController 中的关务接口
  - [x] SubTask 1.1: 移除 generateDocuments 接口
  - [x] SubTask 1.2: 移除 listDocuments 接口
  - [x] SubTask 1.3: 移除 exportDocument 接口
  - [x] SubTask 1.4: 移除 listDeclarationGoods 接口
  - [x] SubTask 1.5: 移除 updateDeclarationElement 接口
  - [x] SubTask 1.6: 移除 updateDeclarationElements 接口
  - [x] SubTask 1.7: 移除 getLatestDeclarationElementTemplate 接口
  - [x] SubTask 1.8: 移除 updateBulkShipmentEmlItemNo 接口
  - [x] SubTask 1.9: 移除 updateMaterialShipmentEmlItemNo 接口

- [x] Task 2: 移除后端 DeliveryBookingService 中的关务方法
  - [x] SubTask 2.1: 移除 generateDocuments 方法及相关逻辑
  - [x] SubTask 2.2: 移除 listDocuments 方法
  - [x] SubTask 2.3: 移除 exportDocument 方法及相关导出逻辑
  - [x] SubTask 2.4: 移除 listDeclarationGoods 方法
  - [x] SubTask 2.5: 移除 updateDeclarationElement 方法
  - [x] SubTask 2.6: 移除 updateDeclarationElements 方法
  - [x] SubTask 2.7: 移除 getLatestDeclarationElementTemplate 方法
  - [x] SubTask 2.8: 移除 updateBulkShipmentEmlItemNo 方法
  - [x] SubTask 2.9: 移除 updateMaterialShipmentEmlItemNo 方法
  - [x] SubTask 2.10: 移除 getBookingFiles、getInvoiceForExport、buildInvoiceExcelBytes、getInvoiceExportContext 等导出相关方法
  - [x] SubTask 2.11: 清理 Service 中不再需要的 Repository/Converter 注入

- [x] Task 3: 移除后端关务支持类
  - [x] SubTask 3.1: 删除 DeliveryBookingDocumentBuilder.java
  - [x] SubTask 3.2: 删除 DeliveryBookingExcelFiller.java
  - [x] SubTask 3.3: 删除 DeliveryBookingExportAggregator.java
  - [x] SubTask 3.4: 删除 DeliveryBookingExportContext.java

- [x] Task 4: 移除后端 DeliveryBookingFile 相关实体和基础设施
  - [x] SubTask 4.1: 删除 DeliveryBookingFile.java 实体
  - [x] SubTask 4.2: 删除 DeliveryBookingFileRepository.java
  - [x] SubTask 4.3: 删除 DeliveryBookingFileConverter.java
  - [x] SubTask 4.4: 删除 DeliveryBookingFileDto.java
  - [x] SubTask 4.5: 清理 DeliveryBooking 实体中的 files 关联字段

- [x] Task 5: 移除前端关务组件
  - [x] SubTask 5.1: 删除 DeliveryBookingDocuments.vue
  - [x] SubTask 5.2: 删除 DeliveryBookingDeclarationElementsDialog.vue
  - [x] SubTask 5.3: 从 DeliveryBookingEdit.vue 中移除对 DeliveryBookingDocuments 的引用

- [x] Task 6: 移除前端 deliveryBookingApi.ts 中的关务接口
  - [x] SubTask 6.1: 移除 listDocuments 接口
  - [x] SubTask 6.2: 移除 generateDocuments 接口
  - [x] SubTask 6.3: 移除 exportDocument 接口
  - [x] SubTask 6.4: 移除 listDeclarationGoods 接口
  - [x] SubTask 6.5: 移除 updateDeclarationElements 接口
  - [x] SubTask 6.6: 移除 getLatestDeclarationElementTemplate 接口
  - [x] SubTask 6.7: 移除 updateBulkShipmentEmlItemNo 接口
  - [x] SubTask 6.8: 移除 updateMaterialShipmentEmlItemNo 接口
  - [x] SubTask 6.9: 移除 DeliveryBookingFileDto 类型定义

- [x] Task 7: 清理 DeliveryBookingShipments.vue 中的关务相关功能
  - [x] SubTask 7.1: 移除加贸手册编辑功能（emlHeadId、emlItemNo 编辑）
  - [x] SubTask 7.2: 移除 updateBulkShipmentEmlItemNo、updateMaterialShipmentEmlItemNo 调用
  - [x] SubTask 7.3: 移除 SasNptsEmlSelector 引用

- [x] Task 8: 验证清理结果
  - [x] SubTask 8.1: 运行后端测试 ./mvnw test
  - [x] SubTask 8.2: 运行前端类型检查 npm run typecheck

# Task Dependencies
- Task 2 depends on Task 1
- Task 3 depends on Task 2
- Task 4 depends on Task 3
- Task 5 可与 Task 1-4 并行执行
- Task 6 可与 Task 1-4 并行执行
- Task 7 depends on Task 6
- Task 8 depends on Task 1-7 全部完成