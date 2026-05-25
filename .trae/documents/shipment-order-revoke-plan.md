# 出货单撤销功能实现计划

## 一、业务分析

### 状态流转图

```
DRAFT（草稿） → submit() → BOOKING（待订舱） → markBooked() → BOOKED（已订舱） → markShipped() → SHIPPED（已发货）
```

### 撤销逻辑

| 当前状态 | 撤销后状态 | 需要处理的副作用 |
|---------|----------|----------------|
| SHIPPED（已发货） | BOOKED（已订舱） | 恢复物料批次状态：COMPLETED → ONGOING |
| BOOKED（已订舱） | BOOKING（待订舱） | 清除进舱编号 loadingNo |
| BOOKING（待订舱） | DRAFT（草稿） | 无副作用 |

## 二、实现步骤

### 1. 后端 Service 层

**文件**: `ShipmentOrderService.java`

添加 `revoke()` 方法：
- 根据当前状态判断撤销目标状态
- SHIPPED → BOOKED：恢复物料批次状态
- BOOKED → BOOKING：清除进舱编号
- BOOKING → DRAFT：直接状态回退

### 2. 后端 Controller 层

**文件**: `ShipmentOrderController.java`

添加 `revoke` 接口：
- 调用 Service 的 revoke 方法
- 返回更新后的 DTO

### 3. 后端 ActionChecker 层

**文件**: `ShipmentOrderActionChecker.java`

更新 `revoke` 权限检查：
- SHIPPED、BOOKED、BOOKING 状态均可撤销
- DRAFT 状态不可撤销

### 4. 前端页面

**文件**: `ShipmentOrderEdit.vue`

添加撤销按钮：
- 根据 `$action.revoke` 权限显示
- 调用 API 的 revoke 方法

## 三、代码修改清单

| 文件 | 修改内容 |
|-----|---------|
| `ShipmentOrderService.java` | 添加 `revoke(Long id)` 方法 |
| `ShipmentOrderController.java` | 添加 `revoke` 接口 |
| `ShipmentOrderActionChecker.java` | 更新 `revoke` 权限逻辑 |
| `ShipmentOrderEdit.vue` | 添加撤销按钮和处理函数 |

## 四、验证步骤

1. 编译验证：`./mvnw compile`
2. 功能测试：
   - 草稿提交后撤销 → 回到草稿
   - 订舱后撤销 → 回到待订舱，进舱编号清空
   - 发货后撤销 → 回到已订舱，物料批次状态恢复