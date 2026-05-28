# 订舱委托创建流程优化计划

## 优化目标

1. 取消 ShipmentBookingMgr 页面上的新建入口以及对应的后台接口
2. 在出货单详情界面创建订舱委托时：

   * 增加启运港和目的港的输入（不必填）

   * 增加收货方、收货方英文、收货方地址、通知方的信息输入框

   * 默认前端通过收货方自动填充，用户可改

   * 后台直接根据用户输入的信息保存，而不是根据收货方填充

## 实施步骤

### 1. 取消 ShipmentBookingMgr 新建入口

**前端修改 - ShipmentBookingMgr.vue：**

* 移除"新建"按钮（第5行）

* 移除新建编辑器窗口（第81-119行）

* 移除相关的 handleCreate、save、handleBusinessModeChange 等方法

* 移除 creator、currentStep、invoiceNosInput 等状态变量

**后端修改：**

* ShipmentBookingService.save 方法保持不变（用于编辑现有订舱单）

* 不需要移除接口，因为编辑功能仍需要

### 2. 扩展 CreateBookingDialog

**前端修改 - CreateBookingDialog.vue：**
新增字段：

* 启运港 (portOfLoading) - 选择器，不必填

* 目的港 (portOfDestination) - 选择器，不必填

* 收货方 (consignee) - 输入框，默认自动填充

* 收货方英文 (consigneeEn) - 输入框，默认自动填充

* 收货方地址 (consigneeAddress) - 输入框，默认自动填充

* 通知方 (notifier) - textarea，默认自动填充

自动填充逻辑：

* 根据 shipmentOrder 的 consigneeType 和 consigneeCustomerVo/consigneeFactoryVo 自动填充

* consignee: 使用 nameEn（英文为空则使用 name）

* consigneeEn: 使用 nameEn

* consigneeAddress: 使用 addressEn（英文为空则使用 address）

* notifier: 默认为空

需要新增 props：

* shipmentOrder: ShipmentOrderDto（用于获取收货方信息）

### 3. 扩展 Command

**后端修改 - CreateBookingFromShipmentOrderCommand.java：**
新增字段：

* portOfLoading - 启运港

已有字段（无需修改）：

* portOfDestination - 目的港

* notifier - 通知方

* consignee - 收货方

* consigneeEn - 收货方英文

* consigneeAddress - 收货方地址

### 4. 修改后端 Service 逻辑

**后端修改 - ShipmentBookingService.java：**
修改 createFromShipmentOrder 方法：

* 移除 fillConsigneeInfo 自动填充逻辑

* 直接使用用户输入的值设置收货方信息

* 设置启运港和目的港

逻辑变更：

```java
// 移除：fillConsigneeInfo(booking, order);

// 直接使用用户输入的值
booking.setPortOfLoading(command.getPortOfLoading());
booking.setPortOfDestination(command.getPortOfDestination());
booking.setNotifier(command.getNotifier());
booking.setConsignee(command.getConsignee());
booking.setConsigneeEn(command.getConsigneeEn());
booking.setConsigneeAddress(command.getConsigneeAddress());
```

### 5. 修改 ShipmentOrderEdit 传参

**前端修改 - ShipmentOrderEdit.vue：**

* 将 shipmentOrder 数据传递给 CreateBookingDialog

## 修改文件清单

| 文件                                           | 修改内容                                     |
| -------------------------------------------- | ---------------------------------------- |
| `ShipmentBookingMgr.vue`                     | 移除新建入口和相关代码                              |
| `CreateBookingDialog.vue`                    | 新增启运港、目的港、收货方信息输入框，实现自动填充                |
| `CreateBookingFromShipmentOrderCommand.java` | 新增 portOfLoading 字段                      |
| `ShipmentBookingService.java`                | 移除自动填充逻辑，直接使用用户输入值                       |
| `ShipmentOrderEdit.vue`                      | 传递 shipmentOrder 数据给 CreateBookingDialog |

## 验证

* 后端：`./mvnw test`

* 前端：`npm run typecheck`

