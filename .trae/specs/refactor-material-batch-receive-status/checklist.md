# Checklist

## 枚举修改验证

- [x] ShipmentProgress 枚举已删除 PENDING 状态，保留 NA、NONE、ONGOING、COMPLETED
- [x] CustomsProgress 枚举已删除 PENDING 状态，保留 NA、NONE、ONGOING、COMPLETED

## 实体修改验证

- [x] MaterialBatch.shipmentProgress 默认值已改为 NONE
- [x] MaterialBatch.customsProgress 默认值已改为 NONE
- [x] MaterialReceipt 已删除 shipmentResponsibility 字段
- [x] MaterialReceipt 已删除 customsResponsibility 字段

## DTO/Converter 修改验证

- [x] MaterialReceiptDto 已删除 shipmentResponsibility 字段
- [x] MaterialReceiptDto 已删除 customsResponsibility 字段
- [x] MaterialReceiptConverter 已删除责任方映射
- [x] MaterialReceiptSaveCommand 已删除责任方字段
- [x] MaterialBatchDto 已删除责任方字段（如有）

## Service 逻辑修改验证

- [x] MaterialReceiptService.submit() 已删除责任方初始化逻辑
- [x] MaterialReceiptService.submit() 已修改批次状态初始化为 NONE
- [x] MaterialReceiptService.receive() 已修改入库校验逻辑（基于 shipmentProgress/customsProgress）
- [x] MaterialReceiptService.receive() 已确认批次 receiveStatus 同步逻辑
- [x] MaterialReceiptService.revoke() 已确认批次 receiveStatus 回退逻辑
- [x] ShipmentOrderService.addMaterials() 已新增 shipmentProgress = NONE 校验
- [x] ShipmentOrderService.addMaterials() 已新增 shipmentProgress = ONGOING 设置
- [x] ShipmentOrderService.removeMaterial() 已修改回退逻辑为 NONE
- [x] LogisticsAcceptanceService 已修改 shipmentProgress 流转逻辑
- [x] CustomsAcceptanceService 已修改 customsProgress 流转逻辑

## 前端修改验证

- [x] ShipmentProgress.ts 已删除 PENDING，保留 NONE
- [x] CustomsProgress.ts 已删除 PENDING，保留 NONE
- [x] MaterialReceiptDto.ts 已删除责任方字段
- [x] MaterialBatchDto.ts 已删除责任方字段
- [x] MaterialReceiptSaveCommand.ts 已删除责任方字段
- [x] MaterialReceiptEdit.vue 已删除责任方选择组件
- [x] MaterialReceiptMgr.vue 已删除责任方查询条件和表格列
- [x] MaterialReceiptService.ts 已删除责任方判断逻辑

## 数据库迁移验证

- [x] Flyway 迁移脚本已创建
- [x] material_receipt.shipment_responsibility 列已删除
- [x] material_receipt.customs_responsibility 列已删除
- [x] material_batch.shipment_progress 默认值已改为 NONE
- [x] material_batch.customs_progress 默认值已改为 NONE
- [x] 历史数据 shipment_progress = PENDING 已迁移
- [x] 历史数据 customs_progress = PENDING 已迁移

## 测试验证

- [x] 后端测试 `./mvnw test` 通过
- [x] 前端类型检查 `npm run typecheck` 通过

## 业务规则验证

- [x] 提交收料单时批次状态初始化为 NONE
- [x] 入库确认时批次 receiveStatus 同步为 RECEIVED
- [x] 撤销入库时批次 receiveStatus 回退为 PENDING
- [x] shipmentProgress = NONE 才能添加到出运委托
- [x] 添加到出运委托后 shipmentProgress = ONGOING
- [x] 移除出运委托后 shipmentProgress = NONE
- [x] shipmentProgress = ONGOING 时禁止入库
- [x] customsProgress = ONGOING 时禁止入库