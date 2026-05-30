# CreateBookingFromShipmentOrderCommand 扩展计划

## 优化目标
在从出货单创建订舱委托时，允许用户填入以下信息（默认从出货单收货方信息自动填充，用户可覆盖）：
1. 目的港 (portOfDestination)
2. 通知方 (notifier)
3. 收货方 (consignee)
4. 收货方英文 (consigneeEn)
5. 收货方地址 (consigneeAddress)

## 实施步骤

### 1. 修改 Command - CreateBookingFromShipmentOrderCommand.java
新增字段：
- `portOfDestination` - 目的港（用户填入）
- `notifier` - 通知方（用户填入）
- `consignee` - 收货方（用户填入，覆盖默认值）
- `consigneeEn` - 收货方英文（用户填入，覆盖默认值）
- `consigneeAddress` - 收货方地址（用户填入，覆盖默认值）

### 2. 修改 Service - ShipmentBookingService.java
在 `createFromShipmentOrder` 方法中：
1. 先调用 `fillConsigneeInfo` 自动填充收货方信息（默认值）
2. 然后用用户填入的值覆盖（如果用户有填入）
3. 设置目的港和通知方（用户填入）

逻辑：
```java
// 2. 根据收货方类型自动填充收货人信息（默认值）
fillConsigneeInfo(booking, order);

// 3. 用户填入的值覆盖默认值
if (StringUtils.isNotBlank(command.getPortOfDestination())) {
    booking.setPortOfDestination(command.getPortOfDestination());
}
if (StringUtils.isNotBlank(command.getNotifier())) {
    booking.setNotifier(command.getNotifier());
}
if (StringUtils.isNotBlank(command.getConsignee())) {
    booking.setConsignee(command.getConsignee());
}
if (StringUtils.isNotBlank(command.getConsigneeEn())) {
    booking.setConsigneeEn(command.getConsigneeEn());
}
if (StringUtils.isNotBlank(command.getConsigneeAddress())) {
    booking.setConsigneeAddress(command.getConsigneeAddress());
}
```

### 3. 前端调整（如有相关页面）
如果前端有创建订舱委托的页面，需要新增对应的输入字段。

## 修改文件清单
| 文件 | 修改内容 |
|------|---------|
| `CreateBookingFromShipmentOrderCommand.java` | 新增5个字段 |
| `ShipmentBookingService.java` | 新增用户填入值覆盖逻辑 |

## 验证
- 后端：`./mvnw test`