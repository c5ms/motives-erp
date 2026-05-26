# ShipmentBooking 应用层和前端高级模式开发规范

## Why

当前 ShipmentBooking（出运订舱单）已完成领域层和基础 CRUD 应用层，但缺少**高级模式**的前端详情页。用户需要在订舱单详情页中：
1. 查看并管理关联的多个 ShipmentOrder（出运单）
2. 查看每个 ShipmentOrder 下的货物明细（ShipmentOrderGood）
3. 参考采购费结算页面的设计（头信息 + 关联单据 + 单据明细）
4. 订舱单需要有收货方类型和收货方，创建时必须输入，后台自动根据收货方填充收货人信息，用户可修改
5. 添加出货单时需要校验与订舱单的主要信息是否匹配

## What Changes

- **后端增强**: ShipmentBooking 查询详情时返回关联的 ShipmentOrder 列表及其货物明细
- **后端新增**: ShipmentBooking 增加收货方类型和收货方字段，创建时根据收货方自动填充收货人信息
- **后端新增**: 添加出货单时校验与订舱单的主要信息是否匹配
- **前端高级详情页**: 重构 ShipmentBookingEdit.vue 为高级模式（参考 PurchaseSettlementEdit.vue）
- **前端关联出运单组件**: 新增 ShipmentBookingOrders.vue（参考 PurchaseSettlementReceipts.vue）
- **前端货物明细组件**: 新增 ShipmentBookingOrderGoods.vue（展示每个出运单的货物明细）
- **前端列表页增强**: ShipmentBookingMgr.vue 增加"关联出运单数"列
- **BREAKING**: ShipmentBookingDto 新增 shipmentOrders 字段、收货方类型和收货方字段
- **BREAKING**: ShipmentBookingEdit.vue 页面结构重构（增加关联出运单区域、收货方选择）

## Impact

- Affected specs: 出运订舱流程、出运单管理
- Affected code:
  - `ShipmentBooking.java` - 新增收货方类型和收货方字段
  - `ShipmentBookingService.java` - 创建时自动填充收货人信息，增强 getById 返回关联出运单，增加匹配校验
  - `ShipmentBookingConverter.java` - 增加出运单转换、收货方转换
  - `ShipmentOrderConverter.java` - 增加货物明细转换
  - `ShipmentBookingDto.java` / `ShipmentBookingDto.ts` - 新增 shipmentOrders 字段、收货方字段
  - `ShipmentBookingEdit.vue` - 重构为高级模式，增加收货方选择
  - `ShipmentBookingMgr.vue` - 新增列
  - 新增 `ShipmentBookingOrders.vue`
  - 新增 `ShipmentBookingOrderGoods.vue`

## ADDED Requirements

### Requirement: 订舱单收货方信息
系统应支持订舱单的收货方信息管理。

#### Scenario: 创建订舱单时选择收货方
- **WHEN** 用户创建订舱单
- **THEN** 必须选择收货方类型和收货方
- **AND** 系统根据收货方类型自动填充收货人信息
- **AND** 如果收货方为客户，则填充客户的名称和地址
- **AND** 如果收货方为工厂，则填充工厂的名称和地址

#### Scenario: 用户修改收货人信息
- **WHEN** 用户在订舱单详情页编辑收货人信息
- **THEN** 用户可以手动修改收货人、收货人外文、收货地址
- **AND** 修改后不再与收货方自动同步

### Requirement: 订舱单详情展示关联出运单
系统应在 ShipmentBooking 详情页展示关联的所有 ShipmentOrder。

#### Scenario: 查看关联出运单
- **WHEN** 用户打开 ShipmentBooking 详情页
- **THEN** 页面显示头信息（基本信息面板）
- **AND** 显示"关联出运单"面板，列出所有关联的 ShipmentOrder
- **AND** 每个 ShipmentOrder 显示：编号、状态、买方、收货方、发票号、货物类型、货物明细数

#### Scenario: 关联出运单
- **WHEN** 用户在草稿状态点击"添加出运单"
- **THEN** 弹出选择器，显示所有 EFFECTIVE 状态且未关联的 ShipmentOrder
- **AND** 选择器只显示与订舱单主要信息匹配的出运单（客户、货物类型）
- **AND** 用户可选择多个 ShipmentOrder
- **AND** 确认后关联到当前订舱单

#### Scenario: 取消关联出运单
- **WHEN** 用户在草稿状态点击"移除"
- **THEN** 该 ShipmentOrder 与订舱单解除关联
- **AND** 订舱单信息重新汇总

### Requirement: 展示出运单货物明细
系统应在订舱单详情页展示每个关联出运单的货物明细。

#### Scenario: 查看货物明细
- **WHEN** 用户在关联出运单面板中查看
- **THEN** 每个出运单下方可展开显示其货物明细（ShipmentOrderGood）
- **AND** 显示：供应商、类型、包装单位、预计/实际件数、重量、体积、到仓状态

### Requirement: 列表页展示关联出运单数
系统应在订舱单列表页显示每个订舱单关联的出运单数量。

#### Scenario: 列表页查看
- **WHEN** 用户在订舱单列表页
- **THEN** 每行显示关联出运单数量
- **AND** 点击数量可跳转到详情页

### Requirement: 出运单与订舱单信息匹配校验
系统应在添加出运单到订舱单时校验主要信息是否匹配。

#### Scenario: 校验匹配条件
- **WHEN** 用户尝试添加出运单到订舱单
- **THEN** 系统校验以下信息是否匹配：
  - 订舱单的客户与出运单的买方客户一致（当买方类型为客户时）
  - 订舱单的货物类型与出运单的货物类型一致
- **AND** 如果不匹配，显示错误提示并阻止添加

## MODIFIED Requirements

### Requirement: ShipmentBooking 详情查询
系统应调整 ShipmentBooking 详情查询逻辑。

#### Scenario: 获取订舱单详情
- **WHEN** 调用 getById
- **THEN** 返回基本信息 + 费用列表 + **关联出运单列表（含货物明细）**

### Requirement: ShipmentBooking 实体字段
系统应扩展 ShipmentBooking 实体的收货方信息字段。

#### Scenario: 收货方信息字段
- **WHEN** 保存 ShipmentBooking
- **THEN** 支持以下收货方字段：
  - consigneeType: 收货方类型（CUSTOMER/FACTORY）
  - consigneeCustomer: 收货方客户
  - consigneeFactory: 收货方工厂
- **AND** 保留现有收货人字段：
  - consignee: 收货人名称
  - consigneeEn: 收货人名称外文
  - consigneeAddress: 收货人地址

## 技术约束

### 约束1: 单向关联
- ShipmentOrder → ShipmentBooking（单向）
- ShipmentBooking 不反向持有 ShipmentOrder 列表（通过 Repository 查询）

### 约束2: 仅草稿可关联/取消关联
- 只有 DRAFT 状态的 ShipmentBooking 可以关联或取消关联 ShipmentOrder
- 关联/取消关联后自动触发信息汇总

### 约束3: 前端高级模式结构
参考 PurchaseSettlementEdit.vue 的结构：
```
HeroHeader（标题 + 统计信息）
  └─ 操作按钮组

基本信息面板（可编辑）
  └─ 收货方选择（必填）
  └─ 收货人信息（自动填充，可修改）
关联出运单面板（可添加/移除）
  └─ 每个出运单可展开显示货物明细
订舱费用面板（已有）
```

### 约束4: 出运单匹配校验规则
- 客户匹配：订舱单.customer.id == 出运单.buyerCustomer.id（当买方类型为客户时）
- 货物类型匹配：订舱单.goodType == 出运单.goodType

### 约束5: 收货方类型枚举
- 使用已有的 ConsigneeType 枚举（CUSTOMER/FACTORY）
- 与 ShipmentOrder 的收货方类型保持一致

## 参考既有功能

### 后端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| ShipmentBookingService CRUD | [ShipmentBookingService.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentBookingService.java) | Service 层结构、状态流转、关联方法 |
| ShipmentOrderService.save | [ShipmentOrderService.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/service/ShipmentOrderService.java#L94-L150) | 收货方处理逻辑、自动填充模式 |
| ShipmentOrder 收货方字段 | [ShipmentOrder.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/ShipmentOrder.java#L64-L77) | 收货方类型和收货方字段定义 |
| ShipmentBookingConverter | [ShipmentBookingConverter.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/converter/ShipmentBookingConverter.java) | DTO 转换、Action 权限 |
| ShipmentOrderConverter | [ShipmentOrderConverter.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/application/converter/ShipmentOrderConverter.java) | 关联 VO 转换模式 |
| ShipmentOrderRepository | [ShipmentOrderRepository.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/ShipmentOrderRepository.java) | findByBookingId 查询 |
| ShipmentOrderGoodRepository | [ShipmentOrderGoodRepository.java](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/ShipmentOrderGoodRepository.java) | 货物明细查询 |

### 前端参考

| 参考功能 | 文件路径 | 参考点 |
|---------|---------|--------|
| PurchaseSettlementEdit.vue | [PurchaseSettlementEdit.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/settlement/PurchaseSettlementEdit.vue) | 高级模式页面结构、HeroHeader、统计信息 |
| PurchaseSettlementReceipts.vue | [PurchaseSettlementReceipts.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/settlement/PurchaseSettlementReceipts.vue) | 关联单据组件、选择器、添加/移除操作 |
| ShipmentBookingEdit.vue | [ShipmentBookingEdit.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentBookingEdit.vue) | 现有页面结构、状态流转按钮 |
| ShipmentOrderEdit.vue | [ShipmentOrderEdit.vue](file:///Users/wangzc/codes_motives/motives-erp/motives-erp-ui/src/application/view/domain/delivery/ShipmentOrderEdit.vue) | 收货方选择组件、自动填充逻辑 |

## 开发规范参考

### 开发思考流程（必读）

根据 `/Users/wangzc/codes_motives/motives-erp/AGENTS.md` 中的开发思考流程：

#### 后端开发思考流程
1. **建模前置** → 确认 ShipmentBooking 收货方字段是否需要拆分（参考 ShipmentOrder 已有实现）
2. **职责划分** → Domain/Service/Manager 三层判断流程
3. **思考代码结构** → Service（系统执行视角），Manager（业务经理视角）
4. **提取函数** → 独立理解？职责单一？有复用价值？
5. **具体编码** → 阅读后端开发场景相关文档

#### 前端开发思考流程
1. **组件设计** → 页面组件/业务组件/支持组件/单元格组件四层判断
2. **Props设计** → 数据Props/事件Props/配置Props
3. **状态管理** → 本地状态/全局状态/异步状态
4. **API封装** → 查询/搜索/保存/删除/提交标准方法
5. **具体编码** → 阅读前端开发场景相关文档

### 场景索引（按开发任务导航）

#### 前端开发场景

| 场景 | 文档 | 说明 |
|------|------|------|
| 当开发复杂页面 | `doc/frontend/page-advanced.md` | 列表+详情/详情页/卡片列表 |
| 当开发子组件 | `doc/frontend/component-development.md` | 行编辑模式/Props规范/单元格组件 |
| 当开发支持组件 | `doc/frontend/support-components.md` | 选择器/跨页面操作 |
| 当开发数据层 | `doc/frontend/data-layer.md` | API封装/DTO定义/列格式化/字典规范 |
| 当实现操作模式 | `doc/frontend/operations.md` | 复制操作/多状态流转/按钮权限控制 |

#### 后端开发场景

| 场景 | 文档 | 说明 |
|------|------|------|
| 当创建实体 | `doc/backend/entity.md` | 定义领域实体/字段映射/枚举定义 |
| 当开发REST API | `doc/backend/controller.md` | Controller层开发/参数校验/响应封装 |
| 当定义Model | `doc/backend/model.md` | DTO/VO/Query/Command/Action定义 |
| 当做DTO转换 | `doc/backend/converter.md` | 实体↔DTO转换/MapStruct使用 |
| 当写注释 | `doc/backend/comment-conventions.md` | 分层注释规范和检查清单 |

### 核心原则（必读）

| 规则 | 定义 | 正确示例 |
|------|------|----------|
| 禁止硬编码值 | 不使用未定义的字符串/数值作为业务判断条件 | `ShipmentBookingStatus.DRAFT.name` |
| 公式锚点 | 计算公式标记，中文含义而非技术变量 | `// 公式：入账金额 = 结算数量 × 开票单价` |
| 规则锚点 | 业务规则标记，表达"能不能做"而非"怎么做" | `// 规则：只有草稿可提交` |
| 语义化命名 | 业务变量名语义清晰，避免无意义缩写 | `consigneeName` |
| 主入口清晰展示步骤 | 使用 `// 1. xxx` 标记区分各步骤 | `// 1. 更新出运单的状态` |
