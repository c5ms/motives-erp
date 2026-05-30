# ShipmentOrderGood → MaterialPacking 重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| ShipmentOrderGood | MaterialPacking | 领域实体 | 后端领域层 |
| ShipmentOrderGoodRepository | MaterialPackingRepository | Repository | 后端领域层 |
| ShipmentOrderGoodDto | MaterialPackingDto | DTO | 后端应用层/前端 |
| shipmentOrderGood | materialPacking | 变量名 | 后端/前端 |
| shipment_order_good | material_packing | 表名 | 数据库 |

## 二、文件操作清单

### 后端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `domain/shipment/logistics/ShipmentOrderGood.java` → `MaterialPacking.java` | 实体类 |
| 重命名 | `domain/shipment/logistics/ShipmentOrderGoodRepository.java` → `MaterialPackingRepository.java` | Repository |
| 重命名 | `application/model/dto/ShipmentOrderGoodDto.java` → `MaterialPackingDto.java` | DTO |
| 修改 | `application/converter/ShipmentOrderConverter.java` | 更新引用和方法名 |
| 修改 | `application/service/ShipmentOrderService.java` | 更新引用 |
| 修改 | `application/controller/ShipmentOrderController.java` | 更新引用 |

### 前端文件

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 重命名 | `model/dto/ShipmentOrderGoodDto.ts` → `MaterialPackingDto.ts` | TypeScript 接口 |
| 修改 | `view/domain/delivery/ShipmentOrderGoods.vue` | 组件名和引用 |
| 修改 | `view/domain/delivery/ShipmentOrderEdit.vue` | 更新组件引用 |
| 修改 | `model/dto/ShipmentOrderDto.ts` | 更新 goods 字段类型 |
| 修改 | `api/shipmentOrderApi.ts` | 更新类型引用 |

## 三、字段映射表

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| shipmentOrderId | shipmentOrderId | 外键 | 保持不变（属于 ShipmentOrder） |
| goodType | goodType | 货物类型 | 保持不变 |
| packingUnit | packingUnit | 包装单位 | 保持不变 |
| estimatedQty | estimatedQty | 预计数量 | 保持不变 |
| estimatedWeight | estimatedWeight | 预计重量 | 保持不变 |
| estimatedVolume | estimatedVolume | 预计体积 | 保持不变 |
| actualQty | actualQty | 实际数量 | 保持不变 |
| actualWeight | actualWeight | 实际重量 | 保持不变 |
| actualVolume | actualVolume | 实际体积 | 保持不变 |
| isStocked | isStocked | 是否已到仓 | 保持不变 |
| responsiblePerson | responsiblePerson | 负责人 | 保持不变 |
| supplierId | supplierId | 供应商ID | 保持不变 |
| estimatedArrivalDate | estimatedArrivalDate | 预计到货时间 | 保持不变 |
| isWarehouseFeeOnSite | isWarehouseFeeOnSite | 现场结算 | 保持不变 |
| latestDeliveryDate | latestDeliveryDate | 最晚入货时间 | 保持不变 |

## 四、API 路径变更

API 路径保持不变（属于 ShipmentOrder 的子资源）：

| API | 说明 |
|-----|------|
| `shipmentOrder.saveGoods` | 保存货物明细 |
| `shipmentOrder.deleteGoods` | 删除货物明细 |

## 五、数据库变更

```sql
-- 表重命名
ALTER TABLE shipment_order_good RENAME TO material_packing;

-- 外键约束名称更新（如需要）
-- ALTER TABLE material_packing DROP CONSTRAINT fk_shipment_order_good_shipment_order;
-- ALTER TABLE material_packing ADD CONSTRAINT fk_material_packing_shipment_order 
--   FOREIGN KEY (shipment_order_id) REFERENCES shipment_order(id);
```

## 六、执行步骤

### 阶段一：后端领域层重构

1. 重命名 `ShipmentOrderGood.java` → `MaterialPacking.java`
   - 更新类名、构造函数、@Entity 名称
   - 更新 @TableName
   - 更新字段引用

2. 重命名 `ShipmentOrderGoodRepository.java` → `MaterialPackingRepository.java`
   - 更新接口名
   - 更新方法名 `findByShipmentOrderId`
   - 更新泛型参数

### 阶段二：后端应用层重构

1. 重命名 `ShipmentOrderGoodDto.java` → `MaterialPackingDto.java`
   - 更新类名
   - 更新 Schema 描述

2. 修改 `ShipmentOrderConverter.java`
   - 更新 import
   - 更新方法名 `toGoodDto` → `toMaterialPackingDto`

3. 修改 `ShipmentOrderService.java`
   - 更新 import
   - 更新变量名和方法调用

4. 修改 `ShipmentOrderController.java`
   - 更新 import 和类型引用

### 阶段三：前端重构

1. 重命名 `ShipmentOrderGoodDto.ts` → `MaterialPackingDto.ts`
   - 更新接口名

2. 修改 `ShipmentOrderGoods.vue`
   - 重命名组件为 `MaterialPackingPanel.vue`
   - 更新 import 和类型引用

3. 修改 `ShipmentOrderEdit.vue`
   - 更新组件引用

4. 修改 `ShipmentOrderDto.ts`
   - 更新 goods 字段类型

5. 修改 `shipmentOrderApi.ts`
   - 更新类型引用

### 阶段四：验证

1. 后端编译验证：`./mvnw compile`
2. 前端类型检查：`npm run typecheck`
3. 功能验证：启动服务测试

## 七、验证清单

- [ ] 后端编译通过
- [ ] 后端测试通过
- [ ] 前端类型检查通过
- [ ] 页面功能正常
- [ ] 数据库迁移脚本准备就绪

## 八、风险评估

| 风险项 | 风险等级 | 说明 |
|--------|----------|------|
| 数据库迁移 | 中 | 需要重命名表，生产环境需 DBA 审核 |
| 前端组件引用 | 低 | 组件名变更，需检查所有引用 |
| API 兼容性 | 低 | API 路径不变，仅 DTO 类型变更 |
