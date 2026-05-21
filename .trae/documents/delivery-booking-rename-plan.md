# DeliveryBooking → LogisticsAcceptance（物流受理单） 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| DeliveryBooking | LogisticsAcceptance | 领域实体 | 后端领域层 |
| DeliveryBookingStatus | LogisticsAcceptanceStatus | 状态枚举 | 后端领域层 |
| DeliveryBookingFee | LogisticsAcceptanceFee | 费用实体 | 后端领域层 |
| DeliveryBookingFeeAllocation | LogisticsAcceptanceFeeAllocation | 费用分摊实体 | 后端领域层 |
| DeliveryBookingRepository | LogisticsAcceptanceRepository | Repository | 后端领域层 |
| DeliveryBookingFeeRepository | LogisticsAcceptanceFeeRepository | Repository | 后端领域层 |
| DeliveryBookingFeeAllocationRepository | LogisticsAcceptanceFeeAllocationRepository | Repository | 后端领域层 |
| DeliveryBookingService | LogisticsAcceptanceService | Service | 后端应用层 |
| DeliveryBookingController | LogisticsAcceptanceController | Controller | 后端应用层 |
| DeliveryBookingConverter | LogisticsAcceptanceConverter | Converter | 后端应用层 |
| DeliveryBookingFeeAllocator | LogisticsAcceptanceFeeAllocator | 支持类 | 后端应用层 |
| DeliveryBookingDto | LogisticsAcceptanceDto | DTO | 后端/前端 |
| DeliveryBookingVo | LogisticsAcceptanceVo | VO | 后端 |
| DeliveryBookingQuery | LogisticsAcceptanceQuery | Query | 后端/前端 |
| DeliveryBookingCreateCommand | LogisticsAcceptanceCreateCommand | Command | 后端/前端 |
| DeliveryBookingFeeDto | LogisticsAcceptanceFeeDto | DTO | 后端/前端 |
| DeliveryBookingFeeAllocationDto | LogisticsAcceptanceFeeAllocationDto | DTO | 后端/前端 |
| DeliveryBookingSettlement | LogisticsAcceptanceSettlement | 结算实体 | 后端领域层 |
| DeliveryBookingSettlementFee | LogisticsAcceptanceSettlementFee | 结算费用实体 | 后端领域层 |
| DeliveryBookingSettlementStatus | LogisticsAcceptanceSettlementStatus | 结算状态枚举 | 后端领域层 |
| DeliveryBookingSettlementRepository | LogisticsAcceptanceSettlementRepository | Repository | 后端领域层 |
| DeliveryBookingSettlementFeeRepository | LogisticsAcceptanceSettlementFeeRepository | Repository | 后端领域层 |
| DeliveryBookingSettlementService | LogisticsAcceptanceSettlementService | Service | 后端应用层 |
| DeliveryBookingSettlementController | LogisticsAcceptanceSettlementController | Controller | 后端应用层 |
| DeliveryBookingSettlementConverter | LogisticsAcceptanceSettlementConverter | Converter | 后端应用层 |
| DeliveryBookingSettlementFeeConverter | LogisticsAcceptanceSettlementFeeConverter | Converter | 后端应用层 |
| DeliveryBookingFeeAllocationConverter | LogisticsAcceptanceFeeAllocationConverter | Converter | 后端应用层 |
| DeliveryBookingSettlementDto | LogisticsAcceptanceSettlementDto | DTO | 后端/前端 |
| DeliveryBookingSettlementFeeDto | LogisticsAcceptanceSettlementFeeDto | DTO | 后端/前端 |
| DeliveryBookingSettlementQuery | LogisticsAcceptanceSettlementQuery | Query | 后端/前端 |
| DeliveryBookingSettlementAction | LogisticsAcceptanceSettlementAction | Action | 后端应用层 |
| DeliveryBookingSettlementActionChecker | LogisticsAcceptanceSettlementActionChecker | ActionChecker | 后端应用层 |
| deliveryBookingApi | logisticsAcceptanceApi | API | 前端 |
| DeliveryBookingService | LogisticsAcceptanceService | 前端Service | 前端 |
| DeliveryBookingMgr.vue | LogisticsAcceptanceMgr.vue | 页面组件 | 前端 |
| DeliveryBookingEdit.vue | LogisticsAcceptanceEdit.vue | 页面组件 | 前端 |
| DeliveryBookingRequests.vue | LogisticsAcceptanceRequests.vue | 业务组件 | 前端 |
| DeliveryBookingShipments.vue | LogisticsAcceptanceShipments.vue | 业务组件 | 前端 |
| DeliveryBookingFees.vue | LogisticsAcceptanceFees.vue | 业务组件 | 前端 |
| DeliveryBookingPrintContent.vue | LogisticsAcceptancePrintContent.vue | 业务组件 | 前端 |
| DeliveryBookingSelectWindow.vue | LogisticsAcceptanceSelectWindow.vue | 选择器组件 | 前端 |
| DeliveryBookingSettlementMgr.vue | LogisticsAcceptanceSettlementMgr.vue | 页面组件 | 前端 |
| DeliveryBookingSettlementEdit.vue | LogisticsAcceptanceSettlementEdit.vue | 页面组件 | 前端 |
| DeliveryBookingSettlementSelectWindowForPayment.vue | LogisticsAcceptanceSettlementSelectWindowForPayment.vue | 选择器组件 | 前端 |
| DeliveryBookingFeeSelectWindow.vue | LogisticsAcceptanceFeeSelectWindow.vue | 选择器组件 | 前端 |
| DeliveryBookingStatus.ts | LogisticsAcceptanceStatus.ts | 枚举 | 前端 |
| DeliveryBookingSettlementStatus.ts | LogisticsAcceptanceSettlementStatus.ts | 枚举 | 前端 |
| DeliveryBookingFileDto.ts | LogisticsAcceptanceFileDto.ts | DTO | 前端 |

## 二、文件操作清单

### 后端文件（55个文件需修改）

#### 领域层 - 需重命名文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/delivery/booking/DeliveryBooking.java → LogisticsAcceptance.java | 主实体 |
| 重命名 | domain/delivery/booking/DeliveryBookingStatus.java → LogisticsAcceptanceStatus.java | 状态枚举 |
| 重命名 | domain/delivery/booking/DeliveryBookingFee.java → LogisticsAcceptanceFee.java | 费用实体 |
| 重命名 | domain/delivery/booking/DeliveryBookingFeeAllocation.java → LogisticsAcceptanceFeeAllocation.java | 费用分摊实体 |
| 重命名 | domain/delivery/booking/DeliveryBookingRepository.java → LogisticsAcceptanceRepository.java | Repository |
| 重命名 | domain/delivery/booking/DeliveryBookingFeeRepository.java → LogisticsAcceptanceFeeRepository.java | Repository |
| 重命名 | domain/delivery/booking/DeliveryBookingFeeAllocationRepository.java → LogisticsAcceptanceFeeAllocationRepository.java | Repository |
| 重命名 | domain/financial/settlement/DeliveryBookingSettlement.java → LogisticsAcceptanceSettlement.java | 结算实体 |
| 重命名 | domain/financial/settlement/DeliveryBookingSettlementFee.java → LogisticsAcceptanceSettlementFee.java | 结算费用实体 |
| 重命名 | domain/financial/settlement/DeliveryBookingSettlementStatus.java → LogisticsAcceptanceSettlementStatus.java | 结算状态枚举 |
| 重命名 | domain/financial/settlement/DeliveryBookingSettlementRepository.java → LogisticsAcceptanceSettlementRepository.java | Repository |
| 重命名 | domain/financial/settlement/DeliveryBookingSettlementFeeRepository.java → LogisticsAcceptanceSettlementFeeRepository.java | Repository |

#### 应用层 - 需重命名文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | application/service/DeliveryBookingService.java → LogisticsAcceptanceService.java | Service |
| 重命名 | application/service/DeliveryBookingSettlementService.java → LogisticsAcceptanceSettlementService.java | Service |
| 重命名 | application/service/support/DeliveryBookingFeeAllocator.java → LogisticsAcceptanceFeeAllocator.java | 支持类 |
| 重命名 | application/controller/DeliveryBookingController.java → LogisticsAcceptanceController.java | Controller |
| 重命名 | application/controller/DeliveryBookingSettlementController.java → LogisticsAcceptanceSettlementController.java | Controller |
| 重命名 | application/converter/DeliveryBookingConverter.java → LogisticsAcceptanceConverter.java | Converter |
| 重命名 | application/converter/DeliveryBookingSettlementConverter.java → LogisticsAcceptanceSettlementConverter.java | Converter |
| 重命名 | application/converter/DeliveryBookingSettlementFeeConverter.java → LogisticsAcceptanceSettlementFeeConverter.java | Converter |
| 重命名 | application/converter/DeliveryBookingFeeAllocationConverter.java → LogisticsAcceptanceFeeAllocationConverter.java | Converter |
| 重命名 | application/model/dto/DeliveryBookingDto.java → LogisticsAcceptanceDto.java | DTO |
| 重命名 | application/model/dto/DeliveryBookingFeeDto.java → LogisticsAcceptanceFeeDto.java | DTO |
| 重命名 | application/model/dto/DeliveryBookingFeeAllocationDto.java → LogisticsAcceptanceFeeAllocationDto.java | DTO |
| 重命名 | application/model/dto/DeliveryBookingSettlementDto.java → LogisticsAcceptanceSettlementDto.java | DTO |
| 重命名 | application/model/dto/DeliveryBookingSettlementFeeDto.java → LogisticsAcceptanceSettlementFeeDto.java | DTO |
| 重命名 | application/model/vo/DeliveryBookingVo.java → LogisticsAcceptanceVo.java | VO |
| 重命名 | application/model/query/DeliveryBookingQuery.java → LogisticsAcceptanceQuery.java | Query |
| 重命名 | application/model/query/DeliveryBookingSettlementQuery.java → LogisticsAcceptanceSettlementQuery.java | Query |
| 重命名 | application/model/command/DeliveryBookingCreateCommand.java → LogisticsAcceptanceCreateCommand.java | Command |
| 重命名 | application/actions/DeliveryBookingSettlementAction.java → LogisticsAcceptanceSettlementAction.java | Action |
| 重命名 | application/actions/DeliveryBookingSettlementActionChecker.java → LogisticsAcceptanceSettlementActionChecker.java | ActionChecker |

#### 应用层 - 需修改引用的文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | application/manager/ProductionManager.java | 引用DeliveryBooking |
| 修改 | application/manager/PaymentManager.java | 引用DeliveryBookingSettlement |
| 修改 | application/manager/PriceCalculator.java | 引用DeliveryBooking |
| 修改 | application/service/ShipmentOrderService.java | 引用DeliveryBooking |
| 修改 | application/service/PaymentRequestService.java | 引用DeliveryBookingSettlement |
| 修改 | application/service/CustomsDeclarationService.java | 引用DeliveryBooking |
| 修改 | application/service/BulkCostService.java | 引用DeliveryBooking |
| 修改 | application/converter/ShipmentOrderConverter.java | 引用DeliveryBooking |
| 修改 | application/converter/BulkMaterialCostFreightConverter.java | 引用DeliveryBooking |
| 修改 | application/converter/BulkCostConverter.java | 引用DeliveryBooking |
| 修改 | application/converter/BulkShipmentConverter.java | 引用DeliveryBooking |
| 修改 | application/converter/PaymentRequestConverter.java | 引用DeliveryBookingSettlement |
| 修改 | application/converter/ProductionSettlementConverter.java | 引用DeliveryBookingSettlement |
| 修改 | application/controller/PaymentRequestController.java | 引用DeliveryBookingSettlement |
| 修改 | application/model/dto/BulkShipmentDto.java | 引用deliveryBookingId |
| 修改 | application/model/dto/ShipmentOrderDto.java | 引用deliveryBookingId |
| 修改 | application/model/dto/PaymentRequestDto.java | 引用DeliveryBookingSettlement |

#### 领域层 - 需修改引用的文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | domain/bulk/shipment/BulkShipmentRepository.java | 引用DeliveryBooking |
| 0000000000000000000000000000000000000000000000000000000000000000 | domain/delivery/request/ShipmentOrderRepository.java | 引用DeliveryBooking |
| 修改 | domain/financial/payment/PaymentRequest.java | 引用DeliveryBookingSettlement |

### 前端文件（37个文件需修改）

#### Model层 - 需重命名文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | model/dto/DeliveryBookingDto.ts → LogisticsAcceptanceDto.ts | DTO |
| 重命名 | model/dto/DeliveryBookingFeeDto.ts → LogisticsAcceptanceFeeDto.ts | DTO |
| 重命名 | model/dto/DeliveryBookingFeeAllocationDto.ts → LogisticsAcceptanceFeeAllocationDto.ts | DTO |
| 重命名 | model/dto/DeliveryBookingSettlementDto.ts → LogisticsAcceptanceSettlementDto.ts | DTO |
| 重命名 | model/dto/DeliveryBookingSettlementFeeDto.ts → LogisticsAcceptanceSettlementFeeDto.ts | DTO |
| 重命名 | model/dto/DeliveryBookingFileDto.ts → LogisticsAcceptanceFileDto.ts | DTO |
| 重命名 | model/query/DeliveryBookingQuery.ts → LogisticsAcceptanceQuery.ts | Query |
| 重命名 | model/query/DeliveryBookingSettlementQuery.ts → LogisticsAcceptanceSettlementQuery.ts | Query |
| 重命名 | model/command/DeliveryBookingCreateCommand.ts → LogisticsAcceptanceCreateCommand.ts | Command |
| 重命名 | model/enums/DeliveryBookingStatus.ts → LogisticsAcceptanceStatus.ts | 枚举 |
| 重命名 | model/enums/DeliveryBookingSettlementStatus.ts → LogisticsAcceptanceSettlementStatus.ts | 枚举 |

#### API层 - 需重命名文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | api/deliveryBookingApi.ts → logisticsAcceptanceApi.ts | API |
| 重命名 | api/deliveryBookingSettlementApi.ts → logisticsAcceptanceSettlementApi.ts | API |

#### Service层 - 需重命名文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | service/DeliveryBookingService.ts → LogisticsAcceptanceService.ts | 前端Service |

#### View层 - 需重命名文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | view/manager/DeliveryBookingMgr.vue → LogisticsAcceptanceMgr.vue | 列表管理页 |
| 重命名 | view/domain/delivery/DeliveryBookingEdit.vue → LogisticsAcceptanceEdit.vue | 编辑页 |
| 重命名 | view/domain/delivery/DeliveryBookingRequests.vue → LogisticsAcceptanceRequests.vue | 出运委托列表 |
| 重命名 | view/domain/delivery/DeliveryBookingShipments.vue → LogisticsAcceptanceShipments.vue | 出运列表 |
| 重命名 | view/domain/delivery/DeliveryBookingFees.vue → LogisticsAcceptanceFees.vue | 费用管理 |
| 重命名 | view/domain/delivery/DeliveryBookingPrintContent.vue → LogisticsAcceptancePrintContent.vue | 打印内容 |
| 重命名 | view/support/select/DeliveryBookingSelectWindow.vue → LogisticsAcceptanceSelectWindow.vue | 选择器 |
| 重命名 | view/manager/DeliveryBookingSettlementMgr.vue → LogisticsAcceptanceSettlementMgr.vue | 结算列表页 |
| 重命名 | view/domain/settlement/DeliveryBookingSettlementEdit.vue → LogisticsAcceptanceSettlementEdit.vue | 结算编辑页 |
| 重命名 | view/support/select/DeliveryBookingSettlementSelectWindowForPayment.vue → LogisticsAcceptanceSettlementSelectWindowForPayment.vue | 结算选择器 |
| 重命名 | view/support/select/DeliveryBookingFeeSelectWindow.vue → LogisticsAcceptanceFeeSelectWindow.vue | 费用选择器 |

#### View层 - 需修改引用的文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | view/domain/settlement/DeliveryShipmentItems.vue | 引用DeliveryBooking相关组件 |
| 修改 | view/domain/payment/PaymentRequestEdit.vue | 引用DeliveryBookingSettlement |
| 修改 | dictionary/SysDictionary.ts | 引用DeliveryBookingStatus枚举 |
| 修改 | AppDescriptor.ts | 引用DeliveryBooking相关配置 |

#### Model层 - 需修改引用的文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改 | model/dto/ShipmentOrderDto.ts | 引用deliveryBookingId |
| 修改 | model/dto/BulkShipmentDto.ts | 引用deliveryBookingId |
| 修改 | model/dto/PaymentRequestDto.ts | 引用DeliveryBookingSettlement |

### 资源文件
| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | templates/customs/DeliveryBookingBulkExport.xlsx → LogisticsAcceptanceBulkExport.xlsx | Excel模板 |
| 重命名 | templates/customs/DeliveryBookingMaterialExport.xlsx → LogisticsAcceptanceMaterialExport.xlsx | Excel模板 |
| 重命名 | templates/customs/DeliveryBookingMaterialImport.xlsx → LogisticsAcceptanceMaterialImport.xlsx | Excel模板 |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| deliveryBookingId | logisticsAcceptanceId | 外键 | Props/Params/DTO |
| deliveryBookingFeeId | logisticsAcceptanceFeeId | 外键 | DTO |
| bookingId | acceptanceId | 参数名 | API参数 |
| DeliveryBooking | LogisticsAcceptance | 类型引用 | 所有层 |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| deliveryBooking.create | logisticsAcceptance.create | 创建 |
| deliveryBooking.save | logisticsAcceptance.save | 保存 |
| deliveryBooking.getById | logisticsAcceptance.getById | 获取详情 |
| deliveryBooking.query | logisticsAcceptance.query | 分页查询 |
| deliveryBooking.submit | logisticsAcceptance.submit | 提交 |
| deliveryBooking.revoke | logisticsAcceptance.revoke | 撤销 |
| deliveryBooking.delete | logisticsAcceptance.delete | 删除 |
| deliveryBooking.addShipmentOrders | logisticsAcceptance.addShipmentOrders | 添加出运委托 |
| deliveryBooking.removeShipmentOrders | logisticsAcceptance.removeShipmentOrders | 移除出运委托 |
| deliveryBooking.listBoundShipmentOrders | logisticsAcceptance.listBoundShipmentOrders | 已关联出运委托 |
| deliveryBooking.listAvailableShipmentOrders | logisticsAcceptance.listAvailableShipmentOrders | 可添加出运委托 |
| deliveryBooking.listBulkShipments | logisticsAcceptance.listBulkShipments | 大货出运列表 |
| deliveryBooking.listMaterialShipments | logisticsAcceptance.listMaterialShipments | 物料出运列表 |
| deliveryBooking.updateFees | logisticsAcceptance.updateFees | 更新费用 |
| deliveryBooking.allocateShippingCost | logisticsAcceptance.allocateShippingCost | 分摊成本 |
| deliveryBooking.listFeeAllocations | logisticsAcceptance.listFeeAllocations | 费用分摊明细 |
| deliveryBooking.recalculateCosts | logisticsAcceptance.recalculateCosts | 成本核算 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| delivery_booking | logistics_acceptance | ALTER TABLE delivery_booking RENAME TO logistics_acceptance; |
| delivery_booking_fee | logistics_acceptance_fee | ALTER TABLE delivery_booking_fee RENAME TO logistics_acceptance_fee; |
| delivery_booking_fee_allocation | logistics_acceptance_fee_allocation | ALTER TABLE delivery_booking_fee_allocation RENAME TO logistics_acceptance_fee_allocation; |
| delivery_booking_settlement | logistics_acceptance_settlement | ALTER TABLE delivery_booking_settlement RENAME TO logistics_acceptance_settlement; |
| delivery_booking_settlement_fee | logistics_acceptance_settlement_fee | ALTER TABLE delivery_booking_settlement_fee RENAME TO logistics_acceptance_settlement_fee; |
| delivery_booking_id | logistics_acceptance_id | ALTER TABLE logistics_acceptance_fee CHANGE delivery_booking_id logistics_acceptance_id BIGINT; |
| delivery_booking_id | logistics_acceptance_id | ALTER TABLE logistics_acceptance_fee_allocation CHANGE delivery_booking_id logistics_acceptance_id BIGINT; |
| delivery_booking_fee_id | logistics_acceptance_fee_id | ALTER TABLE logistics_acceptance_fee_allocation CHANGE delivery_booking_fee_id logistics_acceptance_fee_id BIGINT; |
| delivery_booking_id | logistics_acceptance_id | ALTER TABLE logistics_acceptance_settlement CHANGE delivery_booking_id logistics_acceptance_id BIGINT; |

## 六、执行步骤

### 阶段一：后端领域层重构
1. 重命名 `DeliveryBooking` → `LogisticsAcceptance` 及相关实体
2. 更新 `@Table` 注解中的表名
3. 更新 `@JoinColumn` 中的列名
4. 更新 Repository 接口

### 阶段二：后端应用层重构
1. 重命名 Controller、Service、Converter
2. 更新 API 路径（deliveryBooking → logisticsAcceptance）
3. 重命名 DTO、VO、Query、Command
4. 更新所有引用

### 阶段三：前端重构
1. 重命名 API 文件和方法
2. 重命名 DTO、Query、Command 文件
3. 重命名 Vue 组件文件
4. 更新组件引用和 Props
5. 更新字典配置

### 阶段四：验证
1. 后端编译测试：`./mvnw compile`
2. 后端单元测试：`./mvnw test`
3. 前端类型检查：`npm run typecheck`

### 阶段五：数据库迁移
1. 生成迁移脚本
2. 在测试环境执行
3. 验证数据完整性

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] API 路径正确
- [ ] 数据库迁移成功
- [ ] 页面功能正常

## 八、风险提示

| 风险项 | 影响 | 缓解措施 |
|--------|------|----------|
| API 路径变更 | 前端调用失败 | 全局搜索替换 API 路径 |
| 数据库表重命名 | 外键约束失效 | 先删除外键，重命名后重建 |
| 组件引用丢失 | 页面无法加载 | 检查所有 import 语句 |
| Props 名称不一致 | 数据传递失败 | 检查 defineProps 定义 |
