# ShipmentOrder → ExportOrder 重构计划

## 一、影响范围概览

| 层级 | 文件数 | 风险等级 |
|------|--------|----------|
| 后端领域层 | 3 | MEDIUM |
| 后端应用层 | 6 | MEDIUM |
| 后端关联实体 | 19 | HIGH |
| 前端Model层 | 4 | MEDIUM |
| 前端API层 | 1 | MEDIUM |
| 前端View层 | 5 | MEDIUM |
| 前端关联组件 | 6 | HIGH |

**GitNexus 影响分析结果**：
- 直接依赖（d=1）：14 个文件
- 间接依赖（d=2）：13 个文件
- 深层依赖（d=3）：19 个文件
- 总影响：47 个符号

---

## 二、重命名映射表

### 2.1 后端领域层

| 原名称 | 新名称 | 类型 | 文件路径 |
|--------|--------|------|----------|
| ShipmentOrder | ExportOrder | 实体类 | domain/shipment/order/ShipmentOrder.java |
| ShipmentOrderRepository | ExportOrderRepository | Repository | domain/shipment/order/ShipmentOrderRepository.java |
| ShipmentOrderStatus | ExportOrderStatus | 枚举 | domain/shipment/order/ShipmentOrderStatus.java |

### 2.2 后端应用层

| 原名称 | 新名称 | 类型 | 文件路径 |
|--------|--------|------|----------|
| ShipmentOrderService | ExportOrderService | Service | application/service/ShipmentOrderService.java |
| ShipmentOrderController | ExportOrderController | Controller | application/controller/ShipmentOrderController.java |
| ShipmentOrderDto | ExportOrderDto | DTO | application/model/dto/ShipmentOrderDto.java |
| ShipmentOrderVo | ExportOrderVo | VO | application/model/vo/ShipmentOrderVo.java |
| ShipmentOrderQuery | ExportOrderQuery | Query | application/model/query/ShipmentOrderQuery.java |
| ShipmentOrderConverter | ExportOrderConverter | Converter | application/converter/ShipmentOrderConverter.java |

### 2.3 前端Model层

| 原名称 | 新名称 | 类型 | 文件路径 |
|--------|--------|------|----------|
| ShipmentOrderDto | ExportOrderDto | TypeScript接口 | application/model/dto/ShipmentOrderDto.ts |
| ShipmentOrderQuery | ExportOrderQuery | TypeScript接口 | application/model/query/ShipmentOrderQuery.ts |
| ShipmentOrderStatus | ExportOrderStatus | 枚举 | application/model/enums/ShipmentOrderStatus.ts |
| shipmentOrderApi | exportOrderApi | API封装 | application/api/shipmentOrderApi.ts |

### 2.4 前端View层

| 原名称 | 新名称 | 类型 | 文件路径 |
|--------|--------|------|----------|
| ShipmentOrderMgr | ExportOrderMgr | 页面组件 | application/view/manager/ShipmentOrderMgr.vue |
| ShipmentOrderEdit | ExportOrderEdit | 详情组件 | application/view/domain/delivery/ShipmentOrderEdit.vue |
| ShipmentOrderBulks | ExportOrderBulks | 子组件 | application/view/domain/delivery/ShipmentOrderBulks.vue |
| ShipmentOrderMaterials | ExportOrderMaterials | 子组件 | application/view/domain/delivery/ShipmentOrderMaterials.vue |
| ShipmentOrderPrintContent | ExportOrderPrintContent | 打印组件 | application/view/domain/delivery/ShipmentOrderPrintContent.vue |
| ShipmentOrderService | ExportOrderService | 服务类 | application/service/ShipmentOrderService.ts |

---

## 三、字段映射表

### 3.1 外键字段映射

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| shipmentOrderId | exportOrderId | Long | BulkShipment, MaterialShipment, Repository方法 |
| shipment_order_id | export_order_id | 列名 | 数据库表 |

### 3.2 Props字段映射（前端）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| orderId | orderId | number | 子组件Props（保持不变） |
| order | order | ShipmentOrderDto | 子组件Props（类型名需更新） |

---

## 四、API路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| shipmentOrder.getById | exportOrder.getById | 根据ID获取 |
| shipmentOrder.query | exportOrder.query | 分页查询 |
| shipmentOrder.save | exportOrder.save | 保存 |
| shipmentOrder.submit | exportOrder.submit | 提交 |
| shipmentOrder.delete | exportOrder.delete | 删除 |
| shipmentOrder.revoke | exportOrder.revoke | 撤销 |
| shipmentOrder.addBulks | exportOrder.addBulks | 添加走货计划 |
| shipmentOrder.removeBulk | exportOrder.removeBulk | 移除走货计划 |
| shipmentOrder.listBulks | exportOrder.listBulks | 获取走货计划列表 |
| shipmentOrder.listAvailableBulkShipments | exportOrder.listAvailableBulkShipments | 可添加的走货计划 |
| shipmentOrder.addMaterials | exportOrder.addMaterials | 添加物料 |
| shipmentOrder.removeMaterial | exportOrder.removeMaterial | 移除物料 |
| shipmentOrder.listMaterials | exportOrder.listMaterials | 物料列表 |
| shipmentOrder.listAvailableReceiptItems | exportOrder.listAvailableReceiptItems | 可添加的收料条目 |
| shipmentOrder.updateActualPackingNo | exportOrder.updateActualPackingNo | 更新实际箱号 |
| shipmentOrder.recalculatePrices | exportOrder.recalculatePrices | 重新计算价格 |

---

## 五、数据库变更

### 5.1 表重命名

| 原表名 | 新表名 | SQL |
|--------|--------|-----|
| shipment_order | export_order | `ALTER TABLE shipment_order RENAME TO export_order;` |

### 5.2 外键列重命名

| 原列名 | 新列名 | 所在表 | SQL |
|--------|--------|--------|-----|
| shipment_order_id | export_order_id | bulk_shipment | `ALTER TABLE bulk_shipment CHANGE shipment_order_id export_order_id BIGINT;` |
| shipment_order_id | export_order_id | material_shipment | `ALTER TABLE material_shipment CHANGE shipment_order_id export_order_id BIGINT;` |

### 5.3 索引更新

```sql
-- 删除旧索引
ALTER TABLE bulk_shipment DROP INDEX IF EXISTS idx_shipment_order_id;
ALTER TABLE material_shipment DROP INDEX IF EXISTS idx_shipment_order_id;

-- 创建新索引
ALTER TABLE bulk_shipment ADD INDEX idx_export_order_id (export_order_id);
ALTER TABLE material_shipment ADD INDEX idx_export_order_id (export_order_id);
```

---

## 六、文件操作清单

### 6.1 后端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | domain/shipment/order/ShipmentOrder.java → ExportOrder.java | 实体类 |
| 重命名 | domain/shipment/order/ShipmentOrderRepository.java → ExportOrderRepository.java | Repository |
| 重命名 | domain/shipment/order/ShipmentOrderStatus.java → ExportOrderStatus.java | 枚举 |
| 重命名 | application/service/ShipmentOrderService.java → ExportOrderService.java | Service |
| 重命名 | application/controller/ShipmentOrderController.java → ExportOrderController.java | Controller |
| 重命名 | application/model/dto/ShipmentOrderDto.java → ExportOrderDto.java | DTO |
| 重命名 | application/model/vo/ShipmentOrderVo.java → ExportOrderVo.java | VO |
| 重命名 | application/model/query/ShipmentOrderQuery.java → ExportOrderQuery.java | Query |
| 重命名 | application/converter/ShipmentOrderConverter.java → ExportOrderConverter.java | Converter |
| 修改 | domain/bulk/shipment/BulkShipment.java | 更新 shipmentOrderId 字段名 |
| 修改 | domain/material/shipment/MaterialShipment.java | 更新 shipmentOrderId 字段名 |
| 修改 | domain/bulk/shipment/BulkShipmentRepository.java | 更新方法名 |
| 修改 | domain/material/shipment/MaterialShipmentRepository.java | 更新方法名 |
| 修改 | application/service/BulkShipmentService.java | 更新引用 |
| 修改 | application/service/CustomsAcceptanceService.java | 更新引用 |
| 修改 | application/service/LogisticsAcceptanceService.java | 更新引用 |
| 修改 | application/converter/BulkCostConverter.java | 更新引用 |
| 修改 | application/converter/BulkShipmentConverter.java | 更新引用 |
| 修改 | application/converter/LogisticsAcceptanceConverter.java | 更新引用 |
| 修改 | application/converter/MaterialShipmentConverter.java | 更新引用 |
| 修改 | application/manager/LedgerManager.java | 更新引用 |
| 修改 | application/manager/PriceCalculator.java | 更新引用 |
| 修改 | application/manager/ProfitManager.java | 更新引用 |

### 6.2 前端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | application/model/dto/ShipmentOrderDto.ts → ExportOrderDto.ts | DTO接口 |
| 重命名 | application/model/query/ShipmentOrderQuery.ts → ExportOrderQuery.ts | Query接口 |
| 重命名 | application/model/enums/ShipmentOrderStatus.ts → ExportOrderStatus.ts | 枚举 |
| 重命名 | application/api/shipmentOrderApi.ts → exportOrderApi.ts | API封装 |
| 重命名 | application/service/ShipmentOrderService.ts → ExportOrderService.ts | 服务类 |
| 重命名 | application/view/manager/ShipmentOrderMgr.vue → ExportOrderMgr.vue | 管理页面 |
| 重命名 | application/view/domain/delivery/ShipmentOrderEdit.vue → ExportOrderEdit.vue | 编辑页面 |
| 重命名 | application/view/domain/delivery/ShipmentOrderBulks.vue → ExportOrderBulks.vue | 走货计划子组件 |
| 重命名 | application/view/domain/delivery/ShipmentOrderMaterials.vue → ExportOrderMaterials.vue | 物料子组件 |
| 重命名 | application/view/domain/delivery/ShipmentOrderPrintContent.vue → ExportOrderPrintContent.vue | 打印组件 |
| 修改 | application/AppDescriptor.ts | 更新路由配置 |
| 修改 | application/common/SystemPages.ts | 更新页面标识 |
| 修改 | application/dictionary/SysDictionary.ts | 更新枚举引用 |
| 修改 | application/model/dto/BulkShipmentDto.ts | 更新 shipmentOrderId 字段 |
| 修改 | application/model/dto/MaterialShipmentDto.ts | 更新 shipmentOrderId 字段 |
| 修改 | application/api/customsAcceptanceApi.ts | 更新 API 调用 |
| 修改 | application/api/logisticsAcceptanceApi.ts | 更新 API 调用 |
| 修改 | application/view/domain/delivery/LogisticsAcceptanceShipments.vue | 更新组件引用 |
| 修改 | application/view/domain/customs/CustomsAcceptanceRequests.vue | 更新组件引用 |

---

## 七、执行步骤

### 7.1 后端重构（按依赖顺序）

1. **领域层重构**
   - 重命名 ShipmentOrderStatus.java → ExportOrderStatus.java
   - 重命名 ShipmentOrder.java → ExportOrder.java
   - 重命名 ShipmentOrderRepository.java → ExportOrderRepository.java
   - 更新 BulkShipment.java 中的 shipmentOrderId → exportOrderId
   - 更新 MaterialShipment.java 中的 shipmentOrderId → exportOrderId
   - 更新 Repository 方法名

2. **应用层重构**
   - 重命名 Model 层文件（Dto/Vo/Query）
   - 重命名 Converter 层文件
   - 重命名 Service 层文件
   - 重命名 Controller 层文件
   - 更新所有引用文件

3. **关联文件更新**
   - 更新其他 Service/Manager/Converter 中的引用
   - 更新 JPQL 查询中的实体名

### 7.2 前端重构（按依赖顺序）

1. **Model层重构**
   - 重命名 DTO/Query/Enum 文件
   - 更新类型引用

2. **API层重构**
   - 重命名 API 文件
   - 更新 API 路径

3. **View层重构**
   - 重命名 Vue 组件文件
   - 更新组件引用（kebab-case）
   - 更新 Props 类型引用

4. **路由配置更新**
   - 更新 AppDescriptor.ts
   - 更新 SystemPages.ts

### 7.3 验证步骤

1. 后端编译验证：`./mvnw compile`
2. 后端测试验证：`./mvnw test`
3. 前端类型检查：`npm run typecheck`
4. 运行时验证：启动服务并测试功能

---

## 八、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
- [ ] API 调用正常
- [ ] 数据库迁移脚本已审核

---

## 九、风险提示

### 高风险点

1. **BulkShipment/MaterialShipment 外键字段**：影响 19 个文件，需确保所有引用同步更新
2. **前端组件引用**：kebab-case 组件名需全局搜索替换
3. **JPQL 查询**：Repository 中的 JPQL 需手动更新实体名

### 中风险点

1. **API 路径变更**：前后端 API 路径需同步更新
2. **枚举引用**：SysDictionary 中的枚举引用需更新

---

## 十、回滚方案

如重构失败，可通过以下方式回滚：

1. Git 回滚：`git checkout -- .`
2. 数据库回滚：执行反向 SQL 脚本
3. 分阶段提交：每个阶段完成后提交，便于部分回滚