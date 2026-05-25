# 物料台账去税金额改造计划

## 一、背景

财务部要求台账存储去税后的金额，并冗存税率以便一步读取。

## 二、改造目标

| 台账 | 改造内容 |
|------|---------|
| **MaterialInboundLedger** | 新增 taxRate 字段，入账金额改为去税 |
| **MaterialIntercompanyLedger** | 已正确使用清关单价（去税），无需修改 |

## 三、实施步骤

### 步骤1：MaterialInboundLedger 实体修改

**文件**：`domain/financial/material/MaterialInboundLedger.java`

**修改内容**：
1. 新增 `taxRate` 字段
2. 更新注释：入账金额改为去税金额

```java
/**
 * 税率，来源：采购合同，用途：去税计算、一步读取
 */
@Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal taxRate = BigDecimal.ZERO;

/**
 * 入账金额（去税），公式：入账数量 × 开票单价 ÷ (1 + taxRate)，用途：采购成本入账金额
 */
@Column(name = "in_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
private BigDecimal inAmount = BigDecimal.ZERO;
```

### 步骤2：MaterialInboundLedger.syncFromMaterialBatch 修改

**文件**：`domain/financial/material/MaterialInboundLedger.java`

**修改内容**：
- 同步税率字段

```java
public void syncFromMaterialBatch(MaterialBatch batch) {
    // ... 现有同步逻辑 ...
    
    // 新增：同步税率
    if (batch.getPurchaseOrderEntry() != null && batch.getPurchaseOrderEntry().getPurchaseOrder() != null) {
        this.taxRate = batch.getPurchaseOrderEntry().getPurchaseOrder().getTaxRate();
    }
}
```

### 步骤3：LedgerManager.createLedgersForSettlement 修改

**文件**：`application/manager/LedgerManager.java`

**修改内容**：
- 入账金额改为去税计算

```java
// 1. 同步税率
inboundLedger.syncFromMaterialBatch(item);

// 2. 计算去税金额
// 公式：入账金额（去税）= 结算数量 × 开票单价 ÷ (1 + taxRate)
var taxRate = NumberUtil.nullToZero(inboundLedger.getTaxRate());
var unitPriceExcludingTax = taxRate.compareTo(BigDecimal.ZERO) > 0 
    ? NumberUtil.div(item.getInvoiceUnitPrice(), BigDecimal.ONE.add(taxRate))
    : item.getInvoiceUnitPrice();
var inAmount = NumberUtil.mul(item.getSettledQty(), unitPriceExcludingTax);

inboundLedger.ledgerIn(MaterialInboundBizType.SETTLEMENT, item.getSettledQty(), inAmount, settlement.getSettlementDate(), item);
```

### 步骤4：MaterialInboundLedger.ledgerOut 修改

**文件**：`domain/financial/material/MaterialInboundLedger.java`

**修改内容**：
- 出账金额使用去税单价

```java
public void ledgerOut(MaterialInboundBizType bizType, BigDecimal qty, LocalDate businessDate, Long bulkMaterialCostId, Long materialShipmentId) {
    // 公式：去税单价 = 开票单价 ÷ (1 + taxRate)
    var taxRate = NumberUtil.nullToZero(this.taxRate);
    var unitPriceExcludingTax = taxRate.compareTo(BigDecimal.ZERO) > 0 
        ? NumberUtil.div(this.invoiceUnitPrice, BigDecimal.ONE.add(taxRate))
        : this.invoiceUnitPrice;
    
    var amount = NumberUtil.mul(qty, unitPriceExcludingTax);
    // ... 后续逻辑不变 ...
}
```

### 步骤5：DTO 和 Converter 修改

**文件**：
- `application/model/dto/MaterialInboundLedgerDto.java`
- `application/converter/MaterialInboundLedgerConverter.java`

**修改内容**：
- DTO 新增 taxRate 字段
- Converter 映射 taxRate 字段

### 步骤6：数据库表修改

**SQL**：
```sql
ALTER TABLE material_inbound_ledger 
ADD COLUMN tax_rate DECIMAL(19,4) DEFAULT 0;
```

### 步骤7：编译验证

**命令**：
```bash
cd motives-erp-service && ./mvnw compile -q
```

## 四、影响范围

| 文件 | 修改类型 |
|------|---------|
| MaterialInboundLedger.java | 新增字段 + 修改计算逻辑 |
| LedgerManager.java | 修改入账计算 |
| MaterialInboundLedgerDto.java | 新增字段 |
| MaterialInboundLedgerConverter.java | 新增映射 |
| 数据库表 | 新增列 |

## 五、验证清单

- [ ] 编译成功
- [ ] 入账金额 = 数量 × 开票单价 ÷ (1 + taxRate)
- [ ] 出账金额 = 数量 × 去税单价
- [ ] taxRate 可一步读取
- [ ] 前端展示税率列