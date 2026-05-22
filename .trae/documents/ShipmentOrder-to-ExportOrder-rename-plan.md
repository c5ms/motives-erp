# ShipmentOrder → ExportOrder 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| ShipmentOrder | ExportOrder | 领域实体 | 后端领域层 |
| ShipmentOrderRepository | ExportOrderRepository | Repository | 后端领域层 |
| ShipmentOrderStatus | ExportOrderStatus | 枚举 | 后端领域层 |
| ShipmentOrderService | ExportOrderService | Service | 后端应用层 |
| ShipmentOrderController | ExportOrderController | Controller | 后端应用层 |
| ShipmentOrderConverter | ExportOrderConverter | Converter | 后端应用层 |
| ShipmentOrderDto | ExportOrderDto | DTO | 后端应用层/前端Model层 |
| ShipmentOrderVo | ExportOrderVo | VO | 后端应用层 |
| ShipmentOrderQuery | ExportOrderQuery | Query | 后端应用层/前端Model层 |
| shipmentOrderApi | exportOrderApi | API | 前端API层 |

## 二、文件操作清单

### 后端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/shipment/order/ShipmentOrder.java → ExportOrder.java | 领域实体 |
| 重命名 | domain/shipment/order/ShipmentOrderRepository.java → ExportOrderRepository.java | Repository |
| 重命名 | domain/shipment/order/ShipmentOrderStatus.java → ExportOrderStatus.java | 状态枚举 |
| 重命名 | application/service/ShipmentOrderService.java → ExportOrderService.java | Service |
| 重命名 | application/controller/ShipmentOrderController.java → ExportOrderController.java | Controller |
| 重命名 | application/converter/ShipmentOrderConverter.java → ExportOrderConverter.java | Converter |
| 重命名 | application/model/dto/ShipmentOrderDto.java → ExportOrderDto.java | DTO |
| 重命名 | application/model/vo/ShipmentOrderVo.java → ExportOrderVo.java | VO |
| 重命名 | application/model/query/ShipmentOrderQuery.java → ExportOrderQuery.java | Query |
| 修改 | domain/shipment/logistics/LogisticsAcceptance.java | 引用更新 |
| 修改 | domain/shipment/customs/CustomsAcceptance.java | 引用更新 |
| 修改 | domain/material/shipment/MaterialShipmentRepository.java | 引用更新 |
| 修改 | domain/financial/profit/ShipmentProfitLedger.java | 引用更新 |
| 修改 | domain/financial/material/MaterialIntercompanyLedger.java | 引用更新 |
| 修改 | domain/bulk/shipment/BulkShipmentRepository.java | 引用更新 |
| 修改 | application/service/support/*.java | 引用更新 |
| 修改 | application/service/LogisticsAcceptanceService.java | 引用更新 |
| 修改 | application/service/CustomsAcceptanceService.java | 引用更新 |
| 修改 | application/service/BulkShipmentService.java | 引用更新 |
| 修改 | application/manager/*.java | 引用更新 |
| 修改 | application/converter/*.java | 引用更新 |

### 前端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | model/dto/ShipmentOrderDto.ts → ExportOrderDto.ts | DTO |
| 重命名 | model/query/ShipmentOrderQuery.ts → ExportOrderQuery.ts | Query |
| 重命名 | model/enums/ShipmentOrderStatus.ts → ExportOrderStatus.ts | 枚举 |
| 重命名 | api/shipmentOrderApi.ts → exportOrderApi.ts | API |
| 重命名 | service/ShipmentOrderService.ts → ExportOrderService.ts | Service |
| 重命名 | view/manager/ShipmentOrderMgr.vue → ExportOrderMgr.vue | 管理页面 |
| 重命名 | view/domain/delivery/ShipmentOrderEdit.vue → ExportOrderEdit.vue | 编辑页面 |
| 重命名 | view/domain/delivery/ShipmentOrderBulks.vue → ExportOrderBulks.vue | 大货列表 |
| 重命名 | view/domain/delivery/ShipmentOrderMaterials.vue → ExportOrderMaterials.vue | 物料列表 |
| 重命名 | view/domain/delivery/ShipmentOrderPrintContent.vue → ExportOrderPrintContent.vue | 打印内容 |
| 修改 | view/manager/LogisticsAcceptanceMgr.vue | 引用更新 |
| 修改 | view/manager/BulkShipmentMgr.vue | 引用更新 |
| 修改 | view/domain/delivery/LogisticsAcceptanceShipments.vue | 引用更新 |
| 修改 | view/domain/delivery/LogisticsAcceptanceRequests.vue | 引用更新 |
| 修改 | view/domain/delivery/LogisticsAcceptancePrintContent.vue | 引用更新 |
| 修改 | view/domain/customs/CustomsAcceptanceRequests.vue | 引用更新 |
| 修改 | dictionary/SysDictionary.ts | 引用更新 |
| 修改 | AppDescriptor.ts | 引用更新 |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| shipmentOrderId | exportOrderId | 外键 | Props/Params |
| shipmentOrderNo | exportOrderNo | 编号 | Props/Display |
| shipmentOrderStatus | exportOrderStatus | 状态 | Props/Condition |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| shipmentOrder.getById | exportOrder.getById | 根据ID获取 |
| shipmentOrder.query | exportOrder.query | 分页查询 |
| shipmentOrder.save | exportOrder.save | 保存 |
| shipmentOrder.submit | exportOrder.submit | 提交 |
| shipmentOrder.delete | exportOrder.delete | 删除 |
| shipmentOrder.revoke | exportOrder.revoke | 撤销 |
| shipmentOrder.addBulks | exportOrder.addBulks | 添加大货 |
| shipmentOrder.removeBulk | exportOrder.removeBulk | 移除大货 |
| shipmentOrder.listBulks | exportOrder.listBulks | 大货列表 |
| shipmentOrder.listAvailableBulkShipments | exportOrder.listAvailableBulkShipments | 可用大货 |
| shipmentOrder.addMaterials | exportOrder.addMaterials | 添加物料 |
| shipmentOrder.removeMaterial | exportOrder.removeMaterial | 移除物料 |
| shipmentOrder.listMaterials | exportOrder.listMaterials | 物料列表 |
| shipmentOrder.listAvailableReceiptItems | exportOrder.listAvailableReceiptItems | 可用物料 |
| shipmentOrder.updateActualPackingNo | exportOrder.updateActualPackingNo | 更新箱号 |
| shipmentOrder.recalculatePrices | exportOrder.recalculatePrices | 重算价格 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| shipment_order | export_order | ALTER TABLE shipment_order RENAME TO export_order; |
| shipment_order_id | export_order_id | ALTER TABLE related_table CHANGE shipment_order_id export_order_id BIGINT; |

## 六、执行步骤

1. 后端领域层重构（实体、Repository、枚举）
2. 后端应用层重构（Service、Controller、Converter、Model）
3. 前端Model层重构（DTO、Query、Enum）
4. 前端API层重构
5. 前端View层重构（组件、页面）
6. 后端编译验证
7. 前端类型检查验证

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
- [ ] API路径正确
- [ ] 数据库迁移脚本准备就绪

## 八、注释更新

### 实体类注释
- 原：出运单，表达了一次出货的单据，有业务人员发起，船务部门处理
- 新：出口单，负责公司出口业务的单据

### Controller注释
- 原：出运委托
- 新：出口单

### 所有相关注释
- 所有出现"出运委托"、"出运单"的地方统一改为"出口单"
