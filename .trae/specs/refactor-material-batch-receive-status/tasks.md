# Tasks

## Phase 1: 枚举修改

- [x] Task 1: 修改 ShipmentProgress 枚举
  - [x] SubTask 1.1: 删除 PENDING 状态，保留 NA、NONE、ONGOING、COMPLETED
  - [x] SubTask 1.2: 编译验证

- [x] Task 2: 修改 CustomsProgress 枚举
  - [x] SubTask 2.1: 删除 PENDING 状态，保留 NA、NONE、ONGOING、COMPLETED
  - [x] SubTask 2.2: 编译验证

## Phase 2: 实体修改

- [x] Task 3: 修改 MaterialBatch 实体
  - [x] SubTask 3.1: 修改 shipmentProgress 默认值为 NONE（当前是 NA）
  - [x] SubTask 3.2: 修改 customsProgress 默认值为 NONE（当前是 NA）
  - [x] SubTask 3.3: 编译验证

- [x] Task 4: 修改 MaterialReceipt 实体
  - [x] SubTask 4.1: 删除 shipmentResponsibility 字段
  - [x] SubTask 4.2: 删除 customsResponsibility 字段
  - [x] SubTask 4.3: 编译验证

## Phase 3: DTO/Converter 修改

- [x] Task 5: 修改 MaterialReceiptDto
  - [x] SubTask 5.1: 删除 shipmentResponsibility 字段
  - [x] SubTask 5.2: 删除 customsResponsibility 字段
  - [x] SubTask 5.3: 编译验证

- [x] Task 6: 修改 MaterialReceiptConverter
  - [x] SubTask 6.1: 删除 shipmentResponsibility 映射
  - [x] SubTask 6.2: 删除 customsResponsibility 映射
  - [x] SubTask 6.3: 编译验证

- [x] Task 7: 修改 MaterialReceiptSaveCommand
  - [x] SubTask 7.1: 删除 shipmentResponsibility 字段
  - [x] SubTask 7.2: 删除 customsResponsibility 字段
  - [x] SubTask 7.3: 编译验证

- [x] Task 8: 修改 MaterialReceiptQuery
  - [x] SubTask 8.1: 删除 shipmentResponsibility 查询参数（如有）
  - [x] SubTask 8.2: 删除 customsResponsibility 查询参数（如有）
  - [x] SubTask 8.3: 编译验证

- [x] Task 9: 修改 MaterialBatchDto
  - [x] SubTask 9.1: 删除 shipmentResponsibility 字段（如有）
  - [x] SubTask 9.2: 删除 customsResponsibility 字段（如有）
  - [x] SubTask 9.3: 编译验证

## Phase 4: Service 逻辑修改

- [x] Task 10: 修改 MaterialReceiptService.submit()
  - [x] SubTask 10.1: 删除责任方初始化逻辑（第129-130行）
  - [x] SubTask 10.2: 修改批次状态初始化逻辑（第173-177行）：改为 shipmentProgress = NONE, customsProgress = NONE
  - [x] SubTask 10.3: 编译验证

- [x] Task 11: 修改 MaterialReceiptService.receive()
  - [x] SubTask 11.1: 修改入库校验逻辑（第194-200行）：基于 shipmentProgress/customsProgress 状态判断
  - [x] SubTask 11.2: 确认批次 receiveStatus 同步逻辑（第203行）已存在
  - [x] SubTask 11.3: 编译验证

- [x] Task 12: 修改 MaterialReceiptService.revoke()
  - [x] SubTask 12.1: 确认批次 receiveStatus 回退逻辑（第234行）已存在
  - [x] SubTask 12.2: 编译验证

- [x] Task 13: 修改 ShipmentOrderService.addMaterials()
  - [x] SubTask 13.1: 新增校验：shipmentProgress = NONE 才能添加
  - [x] SubTask 13.2: 新增逻辑：添加成功后设置 shipmentProgress = ONGOING
  - [x] SubTask 13.3: 编译验证

- [x] Task 14: 修改 ShipmentOrderService.removeMaterial()
  - [x] SubTask 14.1: 修改回退逻辑（第494行）：shipmentProgress 回退到 NONE（当前是 PENDING）
  - [x] SubTask 14.2: 编译验证

- [x] Task 15: 修改 DeliveryBookingService（出运订舱服务）
  - [x] SubTask 15.1: 查找并修改批次 shipmentProgress 流转逻辑（NONE → ONGOING → COMPLETED）
  - [x] SubTask 15.2: 编译验证

- [x] Task 16: 修改 CustomsDeclarationService（报关服务）
  - [x] SubTask 16.1: 查找并修改批次 customsProgress 流转逻辑（NONE → ONGOING → COMPLETED）
  - [x] SubTask 16.2: 编译验证

## Phase 5: 前端修改

- [x] Task 17: 修改前端枚举定义
  - [x] SubTask 17.1: 修改 ShipmentProgress.ts：删除 PENDING，保留 NONE
  - [x] SubTask 17.2: 修改 CustomsProgress.ts：删除 PENDING，保留 NONE
  - [x] SubTask 17.3: 运行 `npm run typecheck` 验证

- [x] Task 18: 修改前端 DTO
  - [x] SubTask 18.1: 修改 MaterialReceiptDto.ts：删除 shipmentResponsibility、customsResponsibility 字段
  - [x] SubTask 18.2: 修改 MaterialBatchDto.ts：删除 shipmentResponsibility、customsResponsibility 字段（如有）
  - [x] SubTask 18.3: 运行 `npm run typecheck` 验证

- [x] Task 19: 修改前端 Command
  - [x] SubTask 19.1: 修改 MaterialReceiptSaveCommand.ts：删除责任方字段
  - [x] SubTask 19.2: 运行 `npm run typecheck` 验证

- [x] Task 20: 修改前端页面组件
  - [x] SubTask 20.1: 修改 MaterialReceiptEdit.vue：删除责任方选择组件
  - [x] SubTask 20.2: 修改 MaterialReceiptMgr.vue：删除责任方查询条件和表格列
  - [x] SubTask 20.3: 运行 `npm run typecheck` 验证

- [x] Task 21: 修改前端服务
  - [x] SubTask 21.1: 修改 MaterialReceiptService.ts：删除责任方判断逻辑
  - [x] SubTask 21.2: 运行 `npm run typecheck` 验证

## Phase 6: 数据库迁移

- [x] Task 22: 创建 Flyway 迁移脚本
  - [x] SubTask 22.1: 删除 material_receipt.shipment_responsibility 列
  - [x] SubTask 22.2: 删除 material_receipt.customs_responsibility 列
  - [x] SubTask 22.3: 修改 material_batch.shipment_progress 默认值为 NONE（NA → NONE）
  - [x] SubTask 22.4: 修改 material_batch.customs_progress 默认值为 NONE（NA → NONE）
  - [x] SubTask 22.5: 迁移历史数据：shipment_progress = PENDING → ONGOING 或 NONE
  - [x] SubTask 22.6: 迁移历史数据：customs_progress = PENDING → ONGOING 或 NONE

## Phase 7: 测试验证

- [x] Task 23: 后端测试
  - [x] SubTask 23.1: 运行 `./mvnw test` 确保测试通过

- [x] Task 24: 前端测试
  - [x] SubTask 24.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies

- Task 2 依赖 Task 1（枚举先修改）
- Task 3-4 可并行（实体修改）
- Task 5-9 依赖 Task 3-4（DTO 依赖实体）
- Task 10-16 依赖 Task 1-4（Service 依赖枚举和实体）
- Task 17-21 可与 Task 5-16 并行（前端修改）
- Task 22 依赖 Task 1-16（数据库迁移在代码修改后）
- Task 23-24 依赖 Task 1-22（测试在所有修改后）