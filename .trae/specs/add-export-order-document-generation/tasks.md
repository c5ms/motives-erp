# Tasks

## 后端开发任务

- [x] Task 1: 创建 ExportDocumentsDto 数据传输对象
  - [x] SubTask 1.1: 创建 ExportDocumentsDto 类，包含 invoice、packingList、contract、declaration 四个字段
  - [x] SubTask 1.2: 确保所有字段类型使用现有的 ExportInvoice、ExportPackingList、ExportContract、ExportDeclaration

- [ ] Task 2: 在 ExportOrderController 增加生成报关单据接口
  - [ ] SubTask 2.1: 增加 `exportOrder.generateDocuments` 接口，接收 orderId 参数
  - [ ] SubTask 2.2: 返回 ExportDocumentsDto 包含所有单据数据

- [x] Task 3: 在 ExportOrderService 增加生成报关单据方法
  - [x] SubTask 3.1: 增加 generateDocuments(Long orderId) 方法
  - [x] SubTask 3.2: 获取 ExportOrder 关联的 ShipmentOrder
  - [x] SubTask 3.3: 调用 ExportGenerator 的四个生成方法
  - [x] SubTask 3.4: 打包返回 ExportDocumentsDto

- [x] Task 4: 在 ExportOrderController 增加导出 Excel 接口
  - [x] SubTask 4.1: 增加 `exportOrder.exportDocuments` 接口，接收 orderId 参数
  - [x] SubTask 4.2: 返回 Download 对象供前端下载

- [x] Task 5: 在 ExportOrderService 增加导出 Excel 方法
  - [x] SubTask 5.1: 增加 exportDocuments(Long orderId) 方法
  - [x] SubTask 5.2: 获取 ExportOrder 关联的 ShipmentOrder
  - [x] SubTask 5.3: 调用 ExportGenerator.generateExportExcel() 生成 Excel
  - [x] SubTask 5.4: 返回 Download 对象

## 前端开发任务

- [ ] Task 6: 创建报关单据展示组件 ExportOrderDocuments.vue
  - [ ] SubTask 6.1: 创建组件基础结构，使用 el-tabs 展示四个标签页
  - [ ] SubTask 6.2: 设计报关单标签页，参考海关单一窗口风格
  - [ ] SubTask 6.3: 设计发票标签页
  - [ ] SubTask 6.4: 设计箱单标签页
  - [ ] SubTask 6.5: 设计合同标签页

- [x] Task 7: 在 ExportOrderEdit.vue 增加报关单据面板
  - [x] SubTask 7.1: 在页面底部增加 app-panel，标题为"报关单据"
  - [x] SubTask 7.2: 在面板头部增加刷新按钮和导出按钮
  - [x] SubTask 7.3: 引入 ExportOrderDocuments 组件展示单据数据

- [ ] Task 8: 在 exportOrderApi.ts 增加接口调用方法
  - [ ] SubTask 8.1: 增加 generateDocuments(orderId) 方法调用后台接口
  - [ ] SubTask 8.2: 增加 exportDocuments(orderId) 方法调用后台接口

- [x] Task 9: 创建 ExportDocumentsDto TypeScript 类型定义
  - [x] SubTask 9.1: 在 model/dto 目录创建 ExportDocumentsDto.ts
  - [x] SubTask 9.2: 定义 invoice、packingList、contract、declaration 字段类型

- [x] Task 10: 实现报关单据数据加载和刷新逻辑
  - [x] SubTask 10.1: 在 ExportOrderDocuments 组件增加数据加载逻辑
  - [x] SubTask 10.2: 实现刷新按钮点击重新加载数据
  - [x] SubTask 10.3: 实现导出按钮点击下载 Excel 文件

## Task Dependencies
- Task 2 依赖 Task 1（需要 DTO 定义）
- Task 3 依赖 Task 1（需要 DTO 定义）
- Task 4 依赖 Task 5（需要 Service 方法）
- Task 7 依赖 Task 6（需要展示组件）
- Task 7 依赖 Task 8（需要 API 方法）
- Task 7 依赖 Task 9（需要 TypeScript 类型）
- Task 10 依赖 Task 8（需要 API 方法）
- Task 10 依赖 Task 9（需要 TypeScript 类型）