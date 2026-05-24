# Tasks

- [x] Task 1: 数据库迁移脚本
  - [x] SubTask 1.1: 创建迁移脚本，将 expected_qty 数据复制到 ship_quantity
  - [x] SubTask 1.2: 删除 expected_qty 列

- [x] Task 2: 后端实体修改
  - [x] SubTask 2.1: 删除 MaterialExport.expectedQty 字段
  - [x] SubTask 2.2: 修改 ExportOrderService.addMaterials，设置 shipQuantity 而非 expectedQty

- [x] Task 3: 后端 DTO 修改
  - [x] SubTask 3.1: 删除 MaterialExportDto.expectedQty 字段
  - [x] SubTask 3.2: 更新 MaterialExportDto.shipQuantity 的描述为"出口数量"

- [x] Task 4: 前端修改
  - [x] SubTask 4.1: 删除 MaterialExportDto.ts 中的 expectedQty 字段
  - [x] SubTask 4.2: 修改 ExportOrderMaterials.vue，删除"计划数量"列，将"出运数量"改为"出口数量"

- [x] Task 5: 验证
  - [x] SubTask 5.1: 运行后端编译验证
  - [x] SubTask 5.2: 运行前端类型检查

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 2]
- [Task 4] depends on [Task 3]
- [Task 5] depends on [Task 4]
