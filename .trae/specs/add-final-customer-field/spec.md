# 三单增加最终客户字段 Spec

## Why
出货单、订舱单、出口单三个单据缺少最终客户字段，导致非物料外销场景无法记录真正的最终客户，且出口单锁定利润率时无法根据明确的客户信息确定利润率。

## What Changes
- **ShipmentOrder** 增加 `finalCustomer` 字段（@ManyToOne Customer）
- **ShipmentBooking** 增加 `finalCustomer` 字段（@ManyToOne Customer）
- **ExportOrder** 增加 `finalCustomer` 字段（@ManyToOne Customer）
- 相关 DTO 增加 `finalCustomerId` + `finalCustomerVo` 字段（遵循现有命名规范）
- 相关 Vo 增加 `finalCustomerId` + `finalCustomerShortName` 字段
- 相关 Query 增加 `finalCustomerId` 查询条件
- Converter 增加 finalCustomer 转换逻辑（遵循现有转换模式）
- 前端 Model 层增加对应字段
- 前端页面增加"最终客户"列和选择器
- 数据库三张表增加 `final_customer_id` 列

## Impact
- Affected specs: 无
- Affected code:
  - 领域层：ShipmentOrder.java, ShipmentBooking.java, ExportOrder.java
  - Model层：ShipmentOrderDto/Vo/Query, ShipmentBookingDto/Vo/Query, ExportOrderDto/Vo/Query
  - Converter层：ShipmentOrderConverter, ShipmentBookingConverter, ExportOrderConverter
  - 前端Model层：对应的 TypeScript DTO/Query 文件
  - 前端页面：ShipmentOrderMgr/Edit, ShipmentBookingMgr/Edit, ExportOrderMgr/Edit
  - 数据库：shipment_order, shipment_booking, export_order

## ADDED Requirements

### Requirement: 最终客户字段存储
系统应当在出货单、订舱单、出口单三个单据中提供 `finalCustomer` 字段，用于记录非物料外销场景的最终客户。

#### Scenario: 物料外销场景
- **WHEN** 业务模式为 `MATERIAL_EXPORT_FOR_SALE`
- **THEN** `finalCustomer` 字段应为空，校验通过

#### Scenario: 非物料外销场景
- **WHEN** 业务模式为 `MATERIAL_EXPORT_FOR_PRODUCTION`、`OVERSEAS_BULK_DELIVERY` 或 `DOMESTIC_BULK_EXPORT`
- **THEN** `finalCustomer` 字段必填

### Requirement: 最终客户查询支持
系统应当支持按 `finalCustomerId` 查询出货单、订舱单、出口单。

#### Scenario: 按最终客户查询
- **WHEN** 用户在查询条件中指定 `finalCustomerId`
- **THEN** 系统返回匹配的单据列表

### Requirement: 前端最终客户显示
系统应当在前端页面显示最终客户信息。

#### Scenario: 列表显示
- **WHEN** 用户查看出货单/订舱单/出口单列表
- **THEN** 显示"最终客户"列，内容为 `finalCustomerVo.shortName`

#### Scenario: 创建表单显示
- **WHEN** 用户创建出货单且业务模式非物料外销
- **THEN** 显示"最终客户"选择器且必填

#### Scenario: 详情页编辑
- **WHEN** 用户编辑出货单/订舱单/出口单详情
- **THEN** 显示"最终客户"字段，根据业务模式控制禁用/启用

### Requirement: 出口单利润率锁定
系统应当在出口单锁定利润率时，根据 `finalCustomer` 确定利润率。

#### Scenario: 利润率锁定
- **WHEN** 出口单锁定利润率
- **THEN** 系统根据 `exportOrder.finalCustomer` 确定利润率

## 技术实现规范

### 实体层实现

遵循现有实体设计规范：
- 使用 `@ManyToOne(fetch = FetchType.LAZY)` 关联
- 使用 `@JoinColumn(name = "final_customer_id")` 指定列名
- 参考 `buyerCustomer` 字段的实现方式

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "final_customer_id")
private Customer finalCustomer;
```

### DTO 层实现

遵循现有 DTO 命名规范（双字段模式）：
- `finalCustomerId`: 用于前端提交（可写）
- `finalCustomerVo`: 用于前端展示（READ_ONLY）

```java
@Schema(description = "最终客户ID")
private Long finalCustomerId;

@Schema(description = "最终客户信息", accessMode = Schema.AccessMode.READ_ONLY)
private CustomerVo finalCustomerVo;
```

### Vo 层实现

遵循现有 Vo 命名规范（简化模式）：
- `finalCustomerId`: ID 字段
- `finalCustomerShortName`: 简称字段（用于列表展示）

```java
private Long finalCustomerId;
private String finalCustomerShortName;
```

### Converter 层实现

遵循现有 Converter 转换模式：
- 使用 `Optional.ofNullable().map().orElse(null)` 安全转换
- 参考 `buyerCustomer` 字段的转换方式

```java
dto.setFinalCustomerId(Optional.ofNullable(entity.getFinalCustomer())
    .map(DomainRoot::getId).orElse(null));
dto.setFinalCustomerVo(Optional.ofNullable(entity.getFinalCustomer())
    .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
```

### 校验规则实现

在 Domain 层实现校验（遵循三层职责划分）：
- 只操作自己的属性 → Domain
- 使用 `AssertionUtils.must()` 进行校验

```java
public void validateFinalCustomer() {
    if (this.businessMode == BusinessMode.MATERIAL_EXPORT_FOR_SALE) {
        AssertionUtils.must(this.finalCustomer == null, "物料外销：最终客户应为空");
    } else {
        AssertionUtils.must(this.finalCustomer != null, "最终客户必填");
    }
}
```