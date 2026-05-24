# 出货单订舱费用录入 Spec

## Why

物流受理单即将下线，需要在出货单上直接录入订舱费用，让物流人员在安排进舱时可以录入费用预计。为避免与旧物流受理逻辑耦合，创建独立的 ShipmentFee 实体。

## What Changes

- 创建 ShipmentFee 实体，专门用于出货单费用管理
- 创建 ShipmentFeeRepository、ShipmentFeeDto、ShipmentFeeConverter
- ShipmentOrderService 增加费用管理方法
- ShipmentOrderController 增加费用管理接口
- 前端 ShipmentOrderEdit.vue 增加费用录入组件

## Impact

- Affected specs: 出货单管理
- Affected code:
  - `ShipmentFee.java` - 新建实体
  - `ShipmentFeeRepository.java` - 新建仓库
  - `ShipmentFeeDto.java` - 新建 DTO
  - `ShipmentFeeConverter.java` - 新建转换器
  - `ShipmentOrderService.java` - 增加费用管理方法
  - `ShipmentOrderController.java` - 增加费用管理接口
  - `ShipmentOrderFees.vue` - 新建费用录入组件
  - `ShipmentOrderEdit.vue` - 集成费用组件

## ADDED Requirements

### Requirement: ShipmentFee 实体定义

系统 SHALL 创建 ShipmentFee 实体，用于出货单费用管理：

```java
@Table(name = "shipment_fee")
@Entity
public class ShipmentFee extends AbstractDomainRoot {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_order_id", nullable = false)
    private ShipmentOrder shipmentOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", length = 20)
    private FeeType feeType;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "expected_amount", precision = 18, scale = 2)
    private BigDecimal expectedAmount;

    @Column(name = "actual_amount", precision = 18, scale = 2)
    private BigDecimal actualAmount;

    @Column(name = "remark", length = 500)
    private String remark;
}
```

### Requirement: 出货单费用录入

系统 SHALL 支持在出货单上录入订舱费用。

#### Scenario: 录入费用
- **GIVEN** 出货单已提交（PENDING_BOOKING 或 BOOKED 状态）
- **WHEN** 物流人员点击"新增费用"
- **THEN** 系统新增一行费用记录，可编辑字段：往来账户、货代公司、费用类型、币种、预计金额、备注

#### Scenario: 保存费用
- **GIVEN** 用户已录入费用信息
- **WHEN** 用户点击"保存"
- **THEN** 系统校验往来账户和预计金额必填
- **AND** 保存费用记录到数据库

#### Scenario: 删除费用
- **GIVEN** 出货单存在费用记录
- **WHEN** 用户点击"删除"
- **THEN** 系统删除该费用记录

### Requirement: 费用字段定义

费用记录 SHALL 包含以下字段：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| 往来账户 | 关联 Company | 是 | 费用承担方 |
| 货代公司 | 关联 Forwarder | 否 | 货代公司 |
| 费用类型 | 枚举 FeeType | 否 | 海运费、港杂费等 |
| 币种 | 枚举 Currency | 否 | CNY、USD 等 |
| 预计金额 | BigDecimal | 是 | 预计费用金额 |
| 实际金额 | BigDecimal | 否 | 实际费用金额（结算后填写） |
| 备注 | String | 否 | 备注信息 |

### Requirement: 费用编辑权限

系统 SHALL 根据出货单状态控制费用编辑权限：

| 状态 | 可新增/编辑/删除 |
|------|-----------------|
| DRAFT | 否 |
| PENDING_BOOKING | 是（提交后可录入） |
| BOOKED | 是 |
| SHIPPED | 否 |

## MODIFIED Requirements

无

## REMOVED Requirements

无
