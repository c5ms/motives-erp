# Checklist

## 后端检查项

- [x] ExportDocumentsDto 类已创建，包含 invoice、packingList、contract、declaration 四个字段
- [x] ExportOrderController 已增加 generateDocuments 接口，返回 ExportDocumentsDto
- [x] ExportOrderService 已增加 generateDocuments 方法，调用 ExportGenerator 生成数据
- [x] ExportOrderController 已增加 exportDocuments 接口，返回 Download 对象
- [x] ExportOrderService 已增加 exportDocuments 方法，调用 ExportGenerator.generateExportExcel()
- [x] 后端代码遵循分层规范：Controller 调用 Service，Service 调用 Manager/Generator
- [x] 后端代码包含必要的注释：公式锚点、规则锚点、步骤标记

## 前端检查项

- [x] ExportOrderDocuments.vue 组件已创建，使用 el-tabs 展示四个标签页
- [x] 报关单标签页设计参考海关单一窗口风格，字段对齐清晰
- [x] 发票标签页展示发票表头和商品明细
- [x] 箱单标签页展示箱单表头和包装明细
- [x] 合同标签页展示合同表头和商品明细
- [x] ExportOrderEdit.vue 已增加报关单据面板，包含刷新和导出按钮
- [x] exportOrderApi.ts 已增加 generateDocuments 和 exportDocuments 方法
- [x] ExportDocumentsDto.ts 类型定义已创建
- [x] 刷新按钮点击能重新加载单据数据
- [x] 导出按钮点击能下载 Excel 文件
- [x] 前端代码遵循组件设计规范：Props 清晰、事件命名语义化
- [ ] 前端代码包含必要的注释

## 功能验证项

- [ ] 打开出口委托详情页面，能看到报关单据面板
- [ ] 点击报关单标签页，能看到报关单表头和商品明细
- [ ] 点击发票标签页，能看到发票表头和商品明细
- [ ] 点击箱单标签页，能看到箱单表头和包装明细
- [ ] 点击合同标签页，能看到合同表头和商品明细
- [ ] 点击刷新按钮，单据数据重新加载并更新展示
- [ ] 点击导出按钮，能下载包含所有单据的 Excel 文件
- [ ] 页面展示风格专业，字段对齐清晰，符合海关单一窗口风格

## 代码质量检查项

- [x] 后端执行 `./mvnw test` 测试通过
- [ ] 前端执行 `npm run typecheck` 类型检查通过（项目中已存在10个错误，与本次修改无关）
- [x] 代码无硬编码值，使用枚举或字典
- [x] 代码无无意义换行
- [x] 代码主入口步骤清晰，使用 `// 1. xxx` 标记
- [x] 代码封装动机正确，有独立业务目的