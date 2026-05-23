# 检查清单

## 后端检查

- [x] ShipmentOrder 实体新增字段正确
  - [x] shipmentProgress 字段存在且默认值为 PENDING
  - [x] containerType、containerQuantity、transportType、packingDescription 字段存在
  - [x] 字段映射正确（@Column 注解）

- [x] ShipmentOrderService 新增方法正确
  - [x] markBooked() 方法存在且逻辑正确
  - [x] markShipped() 方法存在且逻辑正确
  - [x] markShipped() 正确更新 MaterialBatch.shipmentProgress
  - [x] Controller 接口存在且路由正确

- [x] ExportOrder 实体删除字段正确
  - [x] logisticsAcceptanceId 字段已删除
  - [x] shipmentProgress 字段已删除
  - [x] 相关方法已删除（assignTo、unassignDelivery、completeDelivery）

- [x] ExportOrderService 修改正确
  - [x] 删除 LogisticsAcceptance 相关方法
  - [x] save() 方法新增 ShipmentOrder 订舱状态校验
  - [x] 查询逻辑已更新

- [x] LogisticsAcceptance 标记过时正确
  - [x] 类添加 @Deprecated 注解
  - [x] Service 和 Controller 添加 @Deprecated 注解
  - [x] 注释说明清晰

- [x] MaterialBatch 状态流转正确
  - [x] ExportOrderService.addMaterials() 设置 shipmentProgress = PENDING
  - [x] ShipmentOrderService.markShipped() 更新 shipmentProgress = COMPLETED

- [x] 数据库迁移脚本正确
  - [x] 新增字段 SQL 正确
  - [x] 删除字段 SQL 正确
  - [x] 数据迁移逻辑正确
  - [x] 迁移脚本版本号正确

## 前端检查

- [x] ShipmentOrderDto.ts 字段定义正确
  - [x] 新增字段类型正确
  - [x] 字段名称与后端一致

- [x] ShipmentOrderEdit.vue 页面正确
  - [x] "物流状态"显示正确
  - [x] "标记已订舱"按钮显示条件正确
  - [x] "标记已发货"按钮显示条件正确
  - [x] 进舱编号输入框可编辑
  - [x] 新增字段输入框存在

- [x] ShipmentOrderMgr.vue 列表页正确
  - [x] "物流状态"列显示正确
  - [x] 筛选条件正确

- [x] ExportOrderDto.ts 字段删除正确
  - [x] logisticsAcceptanceId 字段已删除
  - [x] shipmentProgress 字段已删除

- [x] ExportOrderEdit.vue 页面修改正确
  - [x] "物流状态"显示已删除
  - [x] 物流相关按钮已删除
  - [x] 创建时校验 ShipmentOrder 订舱状态

- [x] ExportOrderMgr.vue 列表页修改正确
  - [x] "物流状态"列已删除
  - [x] 筛选条件已更新

- [x] MaterialBatchDto.ts 字段语义正确
  - [x] shipmentProgress 字段存在且语义正确

- [x] MaterialBatchMgr.vue 显示正确
  - [x] "出运状态"列显示正确

## 测试检查

- [x] 后端单元测试通过
  - [x] ShipmentOrderService.markBooked() 测试通过
  - [x] ShipmentOrderService.markShipped() 测试通过
  - [x] ExportOrderService.save() 订舱状态校验测试通过

- [x] 集成测试通过
  - [x] 完整业务流程测试通过
  - [x] MaterialBatch 状态流转测试通过

- [x] 编译测试通过
  - [x] 后端 ./mvnw test 通过
  - [x] 前端 npm run typecheck 通过

## 业务流程检查

- [x] 创建出货单流程正确
  - [x] 可以创建出货单
  - [x] shipmentProgress 默认为 PENDING

- [x] 标记订舱流程正确
  - [x] 只有 EFFECTIVE 状态可以标记订舱
  - [x] 标记后 shipmentProgress 变为 ONGOING

- [x] 创建出口单流程正确
  - [x] 只有已订舱的出货单才能创建出口单
  - [x] 校验逻辑正确

- [x] 添加物料批次流程正确
  - [x] MaterialBatch.shipmentProgress 设置为 PENDING
  - [x] MaterialBatch.exportProgress 设置为 PENDING

- [x] 标记发货流程正确
  - [x] 只有 ONGOING 状态可以标记发货
  - [x] 标记后 shipmentProgress 变为 COMPLETED
  - [x] MaterialBatch.shipmentProgress 变为 COMPLETED

- [x] 报关流程正确
  - [x] 创建关务受理单正常
  - [x] 提交后 MaterialBatch.exportProgress 变为 COMPLETED

## 文档检查

- [x] API 文档已更新
  - [x] 新增接口文档完整
  - [x] 修改接口文档完整
  - [x] 废弃接口说明清晰
