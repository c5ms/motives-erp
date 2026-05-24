# Checklist

- [x] ExportOrderStatus 枚举包含 DRAFT、SUBMITTED、COMPLETED
- [x] ExportOrder 实体删除 exportProgress 字段
- [x] ExportOrder 实体删除 allocateCustoms、completeCustoms、reopenCustoms 方法
- [x] ExportOrder 实体增加 submit、revoke、complete 方法
- [x] ExportOrderService.submit() 实现 DRAFT → SUBMITTED
- [x] ExportOrderService.revoke() 实现 SUBMITTED → DRAFT
- [x] ExportOrderService.complete() 实现 SUBMITTED → COMPLETED
- [x] ExportOrderQuery 删除 exportProgress 字段
- [x] ExportOrderRepository 删除 exportProgress 相关查询
- [x] ExportOrderDto 删除 exportProgress 字段
- [x] 前端 ExportOrderStatus.ts 包含 SUBMITTED、COMPLETED（已删除 EFFECTIVE）
- [x] 前端 ExportOrderDto.ts 删除 exportProgress 字段
- [x] ExportOrderMgr.vue 删除报关状态列
- [x] ExportOrderEdit.vue 删除报关状态显示
- [x] ExportOrderEdit.vue 按钮权限正确（DRAFT:编辑/删除/提交, SUBMITTED:撤销/完成报关, COMPLETED:无）
- [x] MaterialBatch 保留使用 ExportProgress（语义不同，不应替换）
- [x] 数据库迁移脚本正确迁移数据
- [x] ExportProgress.java 保留（MaterialBatch 需要）
- [x] 后端编译测试通过
- [x] 前端类型检查通过

# 额外修复的文件

- [x] CustomsAcceptanceService.java - 修复 EFFECTIVE、assignToCustomsAcceptance 等引用
- [x] LogisticsAcceptanceService.java - 修复 EFFECTIVE 引用
- [x] ExportOrderController.java - completeCustoms 改为 complete
