# DeliveryRequest → ShipmentOrder 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| DeliveryRequest | ShipmentOrder | 领域实体 | 后端领域层 |
| DeliveryRequestRepository | ShipmentOrderRepository | Repository | 后端领域层 |
| DeliveryRequestStatus | ShipmentOrderStatus | 枚举 | 后端领域层/前端 |
| DeliveryRequestService | ShipmentOrderService | Service | 后端应用层 |
| DeliveryRequestController | ShipmentOrderController | Controller | 后端应用层 |
| DeliveryRequestDto | ShipmentOrderDto | DTO | 后端/前端 |
| DeliveryRequestVo | ShipmentOrderVo | VO | 后端 |
| DeliveryRequestQuery | ShipmentOrderQuery | Query | 后端/前端 |
| DeliveryRequestConverter | ShipmentOrderConverter | Converter | 后端应用层 |
| deliveryRequestApi | shipmentOrderApi | API | 前端 |
| deliveryRequestId | shipmentOrderId | 字段 | 全链路 |

## 二、文件操作清单

### 后端文件（需要重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/delivery/request/DeliveryRequest.java | 领域实体 |
| 重命名 | domain/delivery/request/DeliveryRequestRepository.java | Repository |
| 重命名 | domain/delivery/request/DeliveryRequestStatus.java | 状态枚举 |
| 重命名 | application/service/DeliveryRequestService.java | Service |
| 重命名 | application/controller/DeliveryRequestController.java | Controller |
| 重命名 | application/model/dto/DeliveryRequestDto.java | DTO |
| 重命名 | application/model/vo/DeliveryRequestVo.java | VO |
| 重命名 | application/model/query/DeliveryRequestQuery.java | Query |
| 重命名 | application/converter/DeliveryRequestConverter.java | Converter |

### 前端文件（需要重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | api/deliveryRequestApi.ts | API 封装 |
| 重命名 | model/dto/DeliveryRequestDto.ts | DTO 接口 |
| 重命名 | model/query/DeliveryRequestQuery.ts | Query 接口 |
| 重命名 | model/enums/DeliveryRequestStatus.ts | 枚举定义 |
| 重命名 | service/DeliveryRequestService.ts | 前端服务 |
| 重命名 | view/manager/DeliveryRequestMgr.vue | 列表管理页 |
| 重命名 | view/domain/delivery/DeliveryRequestEdit.vue | 编辑页面 |
| 重命名 | view/domain/delivery/DeliveryRequestBulks.vue | 大货组件 |
| 重命名 | view/domain/delivery/DeliveryRequestElements.vue | 要素组件 |
| 重命名 | view/domain/delivery/DeliveryRequestMaterials.vue | 物料组件 |
| 重命名 | view/domain/delivery/DeliveryRequestPrintContent.vue | 打印内容 |

### 需要修改引用的文件

| 文件路径 | 修改内容 |
|----------|----------|
| domain/delivery/booking/DeliveryBooking.java | deliveryRequestId → shipmentOrderId |
| domain/bulk/shipment/BulkShipment.java | deliveryRequestId → shipmentOrderId |
| domain/material/shipment/MaterialShipment.java | deliveryRequestId → shipmentOrderId |
| domain/customs/declaration/CustomsDeclaration.java | DeliveryRequest 引用 |
| application/service/DeliveryBookingService.java | DeliveryRequest 引用 |
| application/service/BulkShipmentService.java | DeliveryRequest 引用 |
| application/service/CustomsDeclarationService.java | DeliveryRequest 引用 |
| application/manager/ProfitManager.java | DeliveryRequest 引用 |
| application/manager/LedgerManager.java | DeliveryRequest 引用 |
| application/converter/BulkShipmentConverter.java | DeliveryRequest 引用 |
| application/converter/BulkCostConverter.java | DeliveryRequest 引用 |
| view/domain/delivery/DeliveryBookingRequests.vue | delivery-request 组件引用 |
| view/domain/customs/CustomsDeclarationRequests.vue | delivery-request 组件引用 |

## 三、字段映射表

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| deliveryRequestId | shipmentOrderId | 外键 | BulkShipment/MaterialShipment/CustomsDeclaration |
| deliveryRequestNo | shipmentOrderNo | 编号 | DTO/VO |
| deliveryRequestStatus | shipmentOrderStatus | 状态 | DTO/VO |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| deliveryRequest.list | shipmentOrder.list | 列表查询 |
| deliveryRequest.add | shipmentOrder.add | 新增 |
| deliveryRequest.update | shipmentOrder.update | 更新 |
| deliveryRequest.delete | shipmentOrder.delete | 删除 |
| deliveryRequest.submit | shipmentOrder.submit | 提交 |
| deliveryRequest.getById | shipmentOrder.getById | 详情 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| delivery_request | shipment_order | ALTER TABLE delivery_request RENAME TO shipment_order; |
| delivery_request_id | shipment_order_id | ALTER TABLE bulk_shipment CHANGE delivery_request_id shipment_order_id BIGINT; |
| delivery_request_id | shipment_order_id | ALTER TABLE material_shipment CHANGE delivery_request_id shipment_order_id BIGINT; |

## 六、执行步骤

1. 使用 GitNexus rename 工具重命名后端领域层符号
2. 使用 GitNexus rename 工具重命名后端应用层符号
3. 使用 GitNexus rename 工具重命名前端符号
4. 手动处理文件重命名
5. 更新路由配置和组件引用
6. 验证编译和类型检查

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
