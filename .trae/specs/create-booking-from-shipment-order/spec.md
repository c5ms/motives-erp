# 从出货单创建订舱委托功能 Spec

## Why

当前用户需要从出货单详情界面一键触发创建订舱委托，减少手动创建订舱单并逐个关联出运单的操作步骤，提升业务操作效率。

## What Changes

- **后端新增**: ShipmentOrderService 新增 `createBooking` 方法，根据出货单信息自动创建订舱委托
- **后端新增**: ShipmentOrderController 新增 `createBooking` REST 接口
- **后端新增**: CreateBookingFromShipmentOrderCommand 命令对象，接收备注参数
- **前端新增**: ShipmentOrderEdit.vue 新增"提交订舱委托"按钮
- **前端新增**: CreateBookingDialog.vue 创建订舱委托对话框组件
- **前端新增**: shipmentOrderApi.ts 新增 `createBooking` API 方法

## Impact

- Affected specs: 出运单管理、订舱单管理
- Affected code:
  - `ShipmentOrderService.java` - 新增 createBooking 方法
  - `ShipmentOrderController.java` - 新增 createBooking 接口
  - `ShipmentOrderEdit.vue` - 新增按钮和对话框
  - `shipmentOrderApi.ts` - 新增 API 方法
  - 新增 `CreateBookingFromShipmentOrderCommand.java`
  - 新增 `CreateBookingDialog.vue`

## ADDED Requirements

### Requirement: 从出货单创建订舱委托

系统应支持从出货单详情界面一键创建订舱委托。

#### Scenario: 创建订舱委托按钮显示条件
- **WHEN** 用户打开出货单详情页
- **AND** 出货单状态为 EFFECTIVE（生效）
- **AND** 出货单未关联订舱单（bookingId 为空）
- **THEN** 显示"提交订舱委托"按钮

#### Scenario: 点击创建订舱委托按钮
- **WHEN** 用户点击"提交订舱委托"按钮
- **THEN** 弹出创建订舱委托对话框
- **AND** 对话框显示备注输入框（必填）

#### Scenario: 确认创建订舱委托
- **WHEN** 用户在对话框中输入备注并点击确认
- **THEN** 系统根据出货单信息自动创建订舱委托
- **AND** 订舱委托的出货账户与出货单的卖方一致
- **AND** 订舱委托的出货线路与出货单的出货线路一致
- **AND** 订舱委托的货物类型与出货单的货物类型一致
- **AND** 订舱委托的收货方类型与出货单的收货方类型一致
- **AND** 订舱委托的收货方与出货单的收货方一致
- **AND** 订舱委托的收货人根据收货方自动填充
- **AND** 订舱委托的收货人英文根据收货方自动填充
- **AND** 订舱委托的收货人地址根据收货方自动填充
- **AND** 出货单自动关联到新创建的订舱委托
- **AND** 页面刷新显示关联的订舱单信息

#### Scenario: 收货方为客户时自动填充收货人信息
- **WHEN** 收货方类型为 CUSTOMER
- **THEN** 订舱委托的收货人填充为客户名称（name）
- **AND** 订舱委托的收货人英文填充为客户英文名称（nameEn）
- **AND** 订舱委托的收货人地址填充为客户英文地址（addressEn）

#### Scenario: 收货方为工厂时自动填充收货人信息
- **WHEN** 收货方类型为 FACTORY
- **THEN** 订舱委托的收货人填充为工厂名称（name）
- **AND** 订舱委托的收货人英文填充为工厂英文名称（nameEn）
- **AND** 订舱委托的收货人地址填充为工厂英文地址（addressEn）

#### Scenario: 创建成功后跳转
- **WHEN** 订舱委托创建成功
- **THEN** 显示成功提示
- **AND** 用户可选择跳转到订舱单详情页或留在当前页面

## MODIFIED Requirements

### Requirement: ShipmentOrderAction 权限定义

系统应扩展 ShipmentOrderAction 权限定义。

#### Scenario: 新增 createBooking 权限
- **WHEN** 计算 ShipmentOrder 的操作权限
- **THEN** 新增 createBooking 权限判断
- **AND** createBooking 权限条件：状态为 EFFECTIVE 且未关联订舱单

## 技术约束

### 约束1: 后端实现位置
- createBooking 方法放在 ShipmentOrderService 中（符合业务用例定位）
- 调用 ShipmentBookingService.save 创建订舱单
- 调用 ShipmentBookingService.linkShipmentOrders 关联出货单

### 约束2: 前端对话框设计
- 使用 el-dialog 组件
- 只包含备注输入框（必填）
- 确认和取消按钮

### 约束3: 自动填充规则
- 收货人信息使用英文版本（nameEn、addressEn），符合国际贸易惯例
- 如果英文信息为空，则使用中文信息

## 参考既有功能

### 后端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| ShipmentBookingService.save | [ShipmentBookingService.java](file:///d:/codes/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentBookingService.java#L103-L147) | 创建订舱单逻辑 |
| ShipmentBookingService.linkShipmentOrders | [ShipmentBookingService.java](file:///d:/codes/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentBookingService.java#L230-L257) | 关联出货单逻辑 |
| ShipmentOrderService.save | [ShipmentOrderService.java](file:///d:/codes/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentOrderService.java#L112-L168) | 收货方处理逻辑 |

### 前端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| ShipmentOrderEdit.vue | [ShipmentOrderEdit.vue](file:///d:/codes/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderEdit.vue) | 页面结构、按钮布局 |
| 对话框组件模式 | 其他对话框组件 | el-dialog 使用方式 |

## 开发规范参考

### 开发思考流程（必读）

根据 AGENTS.md 中的开发思考流程：

#### 后端开发思考流程
1. **建模前置** → 确认不需要新增实体，使用现有 ShipmentBooking
2. **职责划分** → ShipmentOrderService（业务用例），ShipmentBookingService（创建订舱单）
3. **思考代码结构** → Service（系统执行视角）
4. **提取函数** → 独立理解？职责单一？有复用价值？
5. **具体编码** → 阅读后端开发场景相关文档

#### 前端开发思考流程
1. **组件设计** → 业务组件（对话框）
2. **Props设计** → 数据Props（出货单ID）、事件Props（成功回调）
3. **状态管理** → 本地状态（对话框显示、备注输入）
4. **API封装** → 新增 createBooking API
5. **具体编码** → 阅读前端开发场景相关文档

### 核心原则（必读）

| 规则 | 定义 | 正确示例 |
|------|------|----------|
| 禁止硬编码值 | 不使用未定义的字符串/数值作为业务判断条件 | `ShipmentOrderStatus.EFFECTIVE.name` |
| 公式锚点 | 计算公式标记，中文含义而非技术变量 | `// 公式：入账金额 = 结算数量 × 开票单价` |
| 规则锚点 | 业务规则标记，表达"能不能做"而非"怎么做" | `// 规则：只有生效且未关联订舱单可创建订舱委托` |
| 语义化命名 | 业务变量名语义清晰，避免无意义缩写 | `consigneeName` |
| 主入口清晰展示步骤 | 使用 `// 1. xxx` 标记区分各步骤 | `// 1. 创建订舱单` |