# 简化出货单状态设计方案

## 一、现状分析

### 当前状态设计（双维度）

| 维度                            | 状态值                         | 流转方向                   |
| ----------------------------- | --------------------------- | ---------------------- |
| **ShipmentOrderStatus** (主状态) | DRAFT, EFFECTIVE            | 双向 (DRAFT ↔ EFFECTIVE) |
| **ShipmentProgress** (出运进度)   | PENDING, ONGOING, COMPLETED | 单向                     |

### 问题

1. **功能重叠**：`submit()` 和 `markBooked()` 都可将 DRAFT → EFFECTIVE
2. **状态维度混乱**：两个维度同时变化，增加理解成本
3. **双向流转风险**：`revoke()` 允许回退，已关联出口单时风险不明

## 二、目标设计

### 简化为单一状态（单向流）

```
DRAFT → EFFECTIVE → COMPLETED
  ↓
 删除（仅DRAFT可删）
```

### 状态语义

| 状态        | 语义             | 可执行操作       |
| --------- | -------------- | ----------- |
| DRAFT     | 草稿，业务人员创建并补充信息 | 编辑、删除、标记已订舱 |
| EFFECTIVE | 已订舱，物流人员完成订舱   | 标记已发货、创建出口单 |
| COMPLETED | 已发货，货物已发出      | 无（终态）       |

### 操作按钮映射

| 操作    | 状态变化                  | 执行人  |
| ----- | --------------------- | ---- |
| 标记已订舱 | DRAFT → EFFECTIVE     | 物流人员 |
| 标记已发货 | EFFECTIVE → COMPLETED | 物流人员 |
| 删除    | 仅 DRAFT 可删            | 业务人员 |

## 三、影响范围

### 后端修改

| 文件                            | 修改内容                                       |
| ----------------------------- | ------------------------------------------ |
| `ShipmentOrderStatus.java`    | 新增 COMPLETED 状态                            |
| `ShipmentOrder.java`          | 删除 shipmentProgress 字段                     |
| `ShipmentOrderService.java`   | 修改 markBooked、markShipped、删除 submit/revoke |
| `ExportOrderService.java`     | 检查条件改为 status == EFFECTIVE                 |
| `ShipmentOrderConverter.java` | 移除 shipmentProgress 转换                     |
| `ShipmentOrderDto.java`       | 移除 shipmentProgress 字段                     |
| `ShipmentOrderQuery.java`     | 移除 shipmentProgress 查询条件                   |
| `ShipmentOrderVo.java`        | 移除 shipmentProgress 字段                     |
| 数据库迁移脚本                       | 删除 shipment\_progress 列                    |

### 前端修改

| 文件                              | 修改内容                       |
| ------------------------------- | -------------------------- |
| `ShipmentOrderMgr.vue`          | 移除物流状态查询条件、列显示             |
| `ShipmentOrderEdit.vue`         | 移除物流状态显示、调整按钮逻辑            |
| `ShipmentOrderSelect.vue`       | 过滤条件改为 status == EFFECTIVE |
| `ShipmentOrderSelectWindow.vue` | 过滤条件改为 status == EFFECTIVE |
| `ShipmentOrderDto.ts`           | 移除 shipmentProgress 字段     |
| `ShipmentOrderQuery.ts`         | 移除 shipmentProgress 字段     |
| `SysDictionary.ts`              | 移除 ShipmentProgress 字典     |

### MaterialBatch 保留 shipmentProgress

**原因**：物料批次的出运进度是独立状态，与出货单状态不同步

| MaterialBatch.shipmentProgress | 场景         |
| ------------------------------ | ---------- |
| NONE                           | 新建物料批次     |
| PENDING                        | 添加到出口单     |
| COMPLETED                      | 出货单标记发货后更新 |

## 四、实施步骤

### Step 1: 后端状态枚举修改

* 在 `ShipmentOrderStatus` 新增 COMPLETED

* 删除 `ShipmentOrder.shipmentProgress` 字段

### Step 2: 后端业务逻辑修改

* `markBooked()` → DRAFT → EFFECTIVE

* `markShipped()` → EFFECTIVE → COMPLETED

* 删除 `submit()` 和 `revoke()` 方法

* `ExportOrderService` 检查条件改为 `status == EFFECTIVE`

### Step 3: 后端 DTO/Query/Converter 修改

* 移除所有 shipmentProgress 相关字段

### Step 4: 数据库迁移

* 删除 shipment\_order 表的 shipment\_progress 列

### Step 5: 前端页面修改

* 移除物流状态查询、显示

* 调整按钮权限逻辑

### Step 6: 前端 DTO/Query 修改

* 移除 shipmentProgress 字段

### Step 7: 验证

* 后端编译通过

* 前端类型检查通过

* 功能测试通过

## 五、风险评估

| 风险                 | 影响                                           | 缓解措施                           |
| ------------------ | -------------------------------------------- | ------------------------------ |
| 已有数据迁移             | 现有 EFFECTIVE 状态数据需判断是 EFFECTIVE 还是 COMPLETED | 根据是否有出口单关联判断                   |
| 前端按钮逻辑变化           | 用户习惯变化                                       | 提示用户状态简化说明                     |
| MaterialBatch 状态独立 | 需确保物料批次状态正确更新                                | markShipped 时仍更新 MaterialBatch |

## 六、验收标准

* [ ] 出货单状态为单向流：DRAFT → EFFECTIVE → COMPLETED

* [ ] 标记已订舱按钮：DRAFT → EFFECTIVE

* [ ] 标记已发货按钮：EFFECTIVE → COMPLETED

* [ ] 删除按钮：仅 DRAFT 可见

* [ ] 创建出口单：仅 EFFECTIVE 状态可创建

* [ ] MaterialBatch.shipmentProgress 正常更新

* [ ] 前后端编译通过

