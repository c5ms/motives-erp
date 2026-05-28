# 物料出口报关单据生成 - 实体建模计划（完整版）

## 一、业务理解

### 1.1 业务场景
物料出口报关单据生成，用于国内报关及出口结汇。

### 1.2 数据源
- **主数据**：ShipmentOrder（出货单）- 包含收发货人、贸易条款、运输方式等
- **明细数据**：MaterialShipment（物料出运明细）- 包含物料信息、包装情况、价格等

### 1.3 输出单据（基于Excel模板）
根据现有Excel模板 `MaterialExport.tpl.xlsx`，包含5类单据：
1. **发票（Invoice）**：商业发票，用于出口结汇
2. **箱单（Packing List）**：装箱单，用于物流和清关
3. **合同（Contract）**：销售合同，用于贸易证明
4. **报关单（Declaration）**：出口报关单，用于海关申报
5. **申报要素（Declaration Elements）**：报关申报要素，用于海关审核

### 1.4 核心规则
- **1:1模式**：1个出货单 -> 1套出口单据
- **发票聚合**：相同发票号的明细合并（基于ShipmentOrder.invoiceNo）
- **快照机制**：生成的单据必须持久化，作为历史记录

## 二、模板字段分析

### 2.1 发票（Invoice）模板字段

#### 主表字段：
- **卖方信息**：公司名称、地址
- **买方信息**：Importer Name、Importer's TIN、Importer's Full address
- **发票信息**：Invoice No and Date、Invoice Currency、Terms of Sale (INCOTERN)、Terms of payment
- **其他信息**：
  - Bank Permit Date and No
  - Trader (Buyer and Seller) Relationship
  - Proforma Invoice No and Date
  - Buyer
  - Place of Consignment
  - Final Destination
  - Mode of Shipment
- **费用信息**：
  - Freight
  - Insurance
  - Handling, Loading, Unloading Costs
  - Other Payments Or Charges
  - Discounts Amount
  - Total Invoice Value Amount
- **银行信息**：Export's Banker Name and address Details

#### 明细字段：
- No（项号）
- Description of Goods（英文品名）
- WIDTH（幅宽）
- CONTENT（成分）
- HS CODE（海关编码）
- Country of Origin（采购方式/原产国）
- QTY（报关数量）
- Unit of Mesurment（英文单位）
- Unit Price（出口单价）
- Total Price Amount（出口总值）
- 报关品名（中文品名）
- 单位（中文单位）
- 境内货源地

### 2.2 箱单（Packing List）模板字段

#### 主表字段：
- **卖方信息**：公司名称、地址
- **买方信息**：Importer Name、Importer's TIN、Importer's Full address
- **发票信息**：Invoice No and Date、Invoice Currency、Terms of Sale (INCOTERN)、Terms of payment
- **其他信息**：
  - Bank Permit Date and No
  - Trader (Buyer and Seller) Relationship
  - Proforma Invoice No and Date
  - Buyer
- **汇总信息**：
  - Project Name
  - Consignee
  - Shipping Address
  - Net Weight (KGS)
  - Gross Weight (KGS)
  - Total Package (PKGS)
  - Total Measurement
  - Dimension (L*W*H mm)

#### 明细字段：
- No（项号）
- Description of Goods（英文品名）
- WIDTH（幅宽）
- CONTENT（成分）
- QUANTITY（报关数量）
- Unit of Mesurment（英文单位）
- N.W. (KGS)（净重）
- G.W. (KGS)（毛重）
- MEASUREMENT (CBM)（体积）
- TTL:PKGS（箱数）

### 2.3 合同（Contract）模板字段

#### 主表字段：
- CONTRACT NO.（合同号）
- Date（签署日期）
- SELLERS（卖方）
- BUYER（买方）
- Sales Confirmation Number（销售确认号）
- Terms（条款）：
  - Delivery Date
  - Loading Port
  - Destination
  - Payment Terms

#### 明细字段：
- NO.（项号）
- ITEM（英文品名）
- QUANTITY（报关数量）
- UNIT（英文单位）
- UNIT PRICE（USD）（出口单价）
- TOTAL（USD）（出口总值）

### 2.5 申报要素（Declaration Elements）模板字段

申报要素sheet只有表头字段，无主表信息：

#### 明细字段：
- 项号（No）
- HS编码（商品编号）
- 报关品名（与开票相同）
- 单位
- 境内货源地

**分析结论**：申报要素字段已完全包含在 `ExportDeclarationItem` 中，无需独立实体设计。

### 2.4 报关单（Declaration）模板字段

#### 主表字段：
- **基本信息**：
  - 预录入编号
  - 海关编号
  - 出境关别
  - 出口日期
  - 申报日期
  - 备案号
- **发货人信息**：
  - 境内发货人
  - 海关注册号
- **收货人信息**：
  - 境外收货人
- **生产单位信息**：
  - 生产销售单位
- **运输信息**：
  - 运输方式
  - 运输工具名称及航次号
  - 提运单号
- **贸易信息**：
  - 监管方式
  - 征免性质
  - 许可证号
  - 合同协议号
  - 贸易国(地区)
  - 运抵国(地区)
  - 指运港
  - 离境口岸
- **包装信息**：
  - 包装种类
  - 件数
  - 毛重(千克)
  - 净重(千克)
- **费用信息**：
  - 成交方式
  - 运费
  - 保费
  - 杂费
- **其他信息**：
  - 随附单证及编号
  - 标记唛码及备注
- **确认信息**：
  - 特殊关系确认
  - 价格影响确认
  - 支付特许权使用费确认
- **申报信息**：
  - 报关人员
  - 报关人员证号
  - 电话
  - 申报单位

#### 明细字段：
- 项号（No）
- 商品编号（HSCODE）
- 商品名称及规格型号（报关品名及型号）
- 数量及单位（数量、单位）
- 单价/总价/币制（出口单价、出口总值、币种）
- 原产国(地区)
- 最终目的国(地区)
- 境内货源地
- 征免
- 中文成分

## 三、建模步骤

### Step 1：列出所有业务概念与属性

#### 3.1.1 出口报关单（ExportDeclaration）

**主实体属性**：
- 单据编号（身份域-本体）
- 关联出货单ID（身份域-去向）
- 预录入编号（身份域-本体）
- 海关编号（身份域-本体）
- 境内发货人信息（身份域-归属）
  - 发货人名称
  - 海关注册号
- 境外收货人信息（身份域-去向）
  - 收货人名称
  - 收货人编码
- 生产销售单位信息（身份域-归属）
  - 单位名称
  - 单位编码
- 运输信息（执行域）
  - 运输方式
  - 运输工具名称及航次号
  - 提运单号
- 海关信息（执行域）
  - 出境关别
  - 监管方式
  - 征免性质
  - 许可证号
- 贸易信息（执行域）
  - 合同协议号
  - 贸易国(地区)
  - 运抵国(地区)
  - 指运港
  - 离境口岸
- 包装信息（结果域-最终值）
  - 包装种类
  - 件数
  - 毛重
  - 净重
- 费用信息（结果域-最终值）
  - 成交方式
  - 运费
  - 保费
  - 杂费
- 日期信息（结果域-时间点）
  - 出口日期
  - 申报日期
- 其他信息（身份域）
  - 备案号
  - 随附单证及编号
  - 标记唛码及备注
- 确认信息（约束域-规则）
  - 特殊关系确认
  - 价格影响确认
  - 支付特许权使用费确认
- 申报信息（执行域）
  - 报关人员
  - 报关人员证号
  - 电话
  - 申报单位
- 生成状态（结果域-最终状态）

**子实体属性**（ExportDeclarationItem）：
- 关联报关单ID（身份域-归属）
- 商品项号（身份域-本体）
- 商品编码HS Code（身份域-本体）
- 商品名称及规格型号（身份域-本体）
  - 报关品名（中文）
  - 规格型号
- 数量及单位（计划域-目标值）
  - 数量
  - 单位
- 价格信息（计划域-目标值 + 结果域-最终值）
  - 单价
  - 总价
  - 币制
- 原产国（身份域-去向）
- 最终目的国（身份域-去向）
- 境内货源地（身份域-归属）
- 征免方式（约束域-规则）
- 中文成分（身份域-本体）
- 关联物料出运ID（身份域-来源）

#### 3.1.2 出口商业发票（ExportInvoice）

**主实体属性**：
- 发票号（身份域-本体）
- 关联出货单ID（身份域-去向）
- 卖方信息（身份域-归属）
  - 公司名称
  - 地址
- 买方信息（身份域-去向）
  - Importer Name
  - Importer's TIN
  - Importer's Full address
- 发票日期（结果域-时间点）
- 贸易条款（约束域-规则）
  - Terms of Sale (INCOTERN)
  - Terms of payment
- 币制（身份域-本体）
- 其他信息（身份域）
  - Bank Permit Date and No
  - Trader Relationship
  - Proforma Invoice No and Date
  - Buyer
  - Place of Consignment
  - Final Destination
  - Mode of Shipment
- 费用信息（结果域-最终值）
  - Freight
  - Insurance
  - Handling, Loading, Unloading Costs
  - Other Payments Or Charges
  - Discounts Amount
  - Total Invoice Value Amount
- 银行信息（身份域-归属）
  - Export's Banker Name
  - Export's Banker address
- 生成状态（结果域-最终状态）

**子实体属性**（ExportInvoiceItem）：
- 关联发票ID（身份域-归属）
- 项号（身份域-本体）
- 货物描述（身份域-本体）
  - 英文品名
  - 幅宽（WIDTH）
  - 成分（CONTENT）
- HS编码（身份域-本体）
- 原产国（身份域-去向）
  - Country of Origin
  - 采购方式
- 数量信息（计划域-目标值）
  - 数量（QTY）
  - 英文单位
- 价格信息（计划域-目标值 + 结果域-最终值）
  - 单价（Unit Price）
  - 总价（Total Price Amount）
- 中文信息（身份域-本体）
  - 报关品名
  - 单位
  - 境内货源地
- 关联物料出运ID（身份域-来源）

#### 3.1.3 出口装箱单（ExportPackingList）

**主实体属性**：
- 装箱单号（身份域-本体）
- 关联出货单ID（身份域-去向）
- 卖方信息（身份域-归属）
  - 公司名称
  - 地址
- 买方信息（身份域-去向）
  - Importer Name
  - Importer's TIN
  - Importer's Full address
- 发票信息（身份域-本体）
  - Invoice No and Date
  - Invoice Currency
- 贸易条款（约束域-规则）
  - Terms of Sale (INCOTERN)
  - Terms of payment
- 其他信息（身份域）
  - Bank Permit Date and No
  - Trader Relationship
  - Proforma Invoice No and Date
  - Buyer
- 项目信息（身份域-本体）
  - Project Name
  - Consignee
  - Shipping Address
- 汇总信息（结果域-最终值）
  - 总净重（Net Weight）
  - 总毛重（Gross Weight）
  - 总件数（Total Package）
  - 总体积（Total Measurement）
  - 尺寸（Dimension）
- 生成状态（结果域-最终状态）

**子实体属性**（ExportPackingListItem）：
- 关联装箱单ID（身份域-归属）
- 项号（身份域-本体）
- 货物描述（身份域-本体）
  - 英文品名
  - 幅宽（WIDTH）
  - 成分（CONTENT）
- 数量信息（计划域-目标值）
  - 数量（QUANTITY）
  - 英文单位
- 重量信息（结果域-最终值）
  - 净重（N.W.）
  - 毛重（G.W.）
- 体积信息（结果域-最终值）
  - 体积（MEASUREMENT）
  - 箱数（TTL:PKGS）
- 关联物料出运ID（身份域-来源）

#### 3.1.4 出口销售合同（ExportContract）

**主实体属性**：
- 合同号（身份域-本体）
- 关联出货单ID（身份域-去向）
- 卖方信息（身份域-归属）
  - SELLERS
- 买方信息（身份域-去向）
  - BUYER
- 签署日期（结果域-时间点）
- 销售确认号（身份域-本体）
  - Sales Confirmation Number
- 合同条款（约束域-规则）
  - Delivery Date
  - Loading Port
  - Destination
  - Payment Terms
- 总金额（结果域-最终值）
- 生成状态（结果域-最终状态）

**子实体属性**（ExportContractItem）：
- 关联合同ID（身份域-归属）
- 项号（身份域-本体）
- 货号（身份域-本体）
  - ITEM（英文品名）
- 数量（计划域-目标值）
  - QUANTITY
- 单位（身份域-本体）
  - UNIT
- 单价（计划域-目标值）
  - UNIT PRICE
- 总价（结果域-最终值）
  - TOTAL
- 关联物料出运ID（身份域-来源）

### Step 2：按六域对属性分组

所有属性已按六域分类完成，详见上文。

### Step 3：推导状态与流转

#### 3.3.1 单据生成状态（DocumentStatus）

| 状态值 | 业务含义 | 可流转至 |
|--------|----------|----------|
| DRAFT | 草稿（已生成但未确认） | CONFIRMED |
| CONFIRMED | 已确认（不可修改） | - |

**状态矩阵**：

| 生成状态 | 可编辑 | 可导出 | 可删除 |
|----------|:------:|:------:|:------:|
| DRAFT | ✓ | ✓ | ✓ |
| CONFIRMED | - | ✓ | - |

### Step 4：过十条铁律

#### 检查清单：

1. ✅ **一个属性只属于一个域**：所有属性已按六域分类，无跨域属性
2. ✅ **不同业务的状态要分开**：单据生成状态独立，不与其他业务状态混合
3. ✅ **多个状态用组合**：目前只有单据生成状态，无需组合
4. ✅ **状态要完整、不重叠**：DRAFT和CONFIRMED互斥且完整
5. ✅ **结果只追加，不覆盖**：生成的单据数据持久化，不覆盖
6. ✅ **计划和实际要分开**：申报数量/单价（计划）与实际执行分开
7. ✅ **规则要写成属性**：征免方式、贸易条款等规则已显式化为属性
8. ✅ **用基础类型，不要JSON**：所有属性使用基础类型
9. ✅ **状态要有始有终**：DRAFT为起始态，CONFIRMED为终态
10. ✅ **同名不同域要隔离**：无同名跨域属性

### Step 5：命名维度

- 状态用`_status`：`status`（单据生成状态）
- 类型用`_type`：无
- 标记用`is_`：无

### Step 6：枚举状态矩阵

| 单据状态 | 可编辑 | 可导出 | 可删除 | 业务含义 |
|----------|:------:|:------:|:------:|----------|
| DRAFT | ✓ | ✓ | ✓ | 草稿状态，可修改删除 |
| CONFIRMED | - | ✓ | - | 已确认，不可修改删除 |

### Step 7：决定字段拆不拆

#### 拆分依据：
1. ✅ **说的是不同的事**：报关单、发票、装箱单、合同是4类不同单据
2. ✅ **流转规则不一样**：每类单据有独立的生成逻辑
3. ✅ **不同人看不同的**：报关单给海关，发票给客户，装箱单给物流
4. ✅ **进行中和已结束混一起**：草稿态和确认态分开
5. ✅ **加新值会影响其他逻辑**：单据状态独立控制
6. ✅ **数据来源不同**：报关单来自海关要求，发票来自客户要求
7. ✅ **更新频率差异大**：生成后基本不变

**结论**：需要拆分为4类独立实体，每类实体包含主表和明细表。

## 四、实体设计方案（完整版）

### 4.1 实体结构

```
com.motiveschina.erp.domain.shipment.generate/
├── ExportDeclaration.java          # 出口报关单主表
├── ExportDeclarationItem.java      # 出口报关单明细表
├── ExportInvoice.java              # 出口商业发票主表
├── ExportInvoiceItem.java          # 出口商业发票明细表
├── ExportPackingList.java          # 出口装箱单主表
├── ExportPackingListItem.java      # 出口装箱单明细表
├── ExportContract.java             # 出口销售合同主表
├── ExportContractItem.java         # 出口销售合同明细表
└── DocumentStatus.java             # 单据生成状态枚举
```

### 4.2 实体关系

```
ShipmentOrder (出货单)
    ├── 1:1 → ExportDeclaration (出口报关单)
    │         └── 1:N → ExportDeclarationItem (报关单明细)
    ├── 1:1 → ExportInvoice (出口商业发票)
    │         └── 1:N → ExportInvoiceItem (发票明细)
    ├── 1:1 → ExportPackingList (出口装箱单)
    │         └── 1:N → ExportPackingListItem (装箱单明细)
    └── 1:1 → ExportContract (出口销售合同)
              └── 1:N → ExportContractItem (合同明细)
```

### 4.3 核心属性设计（完整版）

#### 4.3.1 ExportDeclaration（出口报关单主表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| no | String | 报关单编号 | 身份域 | 海关编号 |
| shipmentOrderId | Long | 关联出货单ID | 身份域 | - |
| preEntryNo | String | 预录入编号 | 身份域 | 预录入编号 |
| customsNo | String | 海关编号 | 身份域 | 海关编号 |
| domesticSender | String | 境内发货人名称 | 身份域 | 境内发货人 |
| domesticSenderCode | String | 境内发货人海关注册号 | 身份域 | 海关注册号 |
| overseasReceiver | String | 境外收货人名称 | 身份域 | 境外收货人 |
| overseasReceiverCode | String | 境外收货人编码 | 身份域 | - |
| productionUnit | String | 生产销售单位名称 | 身份域 | 生产销售单位 |
| productionUnitCode | String | 生产销售单位编码 | 身份域 | - |
| exitCustoms | String | 出境关别 | 执行域 | 出境关别 |
| exportDate | LocalDate | 出口日期 | 结果域 | 出口日期 |
| declareDate | LocalDate | 申报日期 | 结果域 | 申报日期 |
| recordNo | String | 备案号 | 身份域 | 备案号 |
| transportMode | String | 运输方式 | 执行域 | 运输方式 |
| transportTool | String | 运输工具名称及航次号 | 执行域 | 运输工具名称及航次号 |
| billNo | String | 提运单号 | 执行域 | 提运单号 |
| superviseMode | String | 监管方式 | 执行域 | 监管方式 |
| exemptionNature | String | 征免性质 | 执行域 | 征免性质 |
| licenseNo | String | 许可证号 | 执行域 | 许可证号 |
| contractNo | String | 合同协议号 | 执行域 | 合同协议号 |
| tradeCountry | String | 贸易国(地区) | 执行域 | 贸易国(地区) |
| arrivalCountry | String | 运抵国(地区) | 执行域 | 运抵国(地区) |
| destinationPort | String | 指运港 | 执行域 | 指运港 |
| exitPort | String | 离境口岸 | 执行域 | 离境口岸 |
| packageType | String | 包装种类 | 结果域 | 包装种类 |
| packageCount | Integer | 件数 | 结果域 | 件数 |
| grossWeight | BigDecimal | 毛重(千克) | 结果域 | 毛重(千克) |
| netWeight | BigDecimal | 净重(千克) | 结果域 | 净重(千克) |
| dealMode | String | 成交方式 | 结果域 | 成交方式 |
| freight | BigDecimal | 运费 | 结果域 | 运费 |
| insurance | BigDecimal | 保费 | 结果域 | 保费 |
| otherFee | BigDecimal | 杂费 | 结果域 | 杂费 |
| attachedDocs | String | 随附单证及编号 | 身份域 | 随附单证及编号 |
| marksRemarks | String | 标记唛码及备注 | 身份域 | 标记唛码及备注 |
| specialRelationConfirm | Boolean | 特殊关系确认 | 约束域 | 特殊关系确认 |
| priceInfluenceConfirm | Boolean | 价格影响确认 | 约束域 | 价格影响确认 |
| royaltyPaymentConfirm | Boolean | 支付特许权使用费确认 | 约束域 | 支付特许权使用费确认 |
| customsStaff | String | 报关人员 | 执行域 | 报关人员 |
| customsStaffId | String | 报关人员证号 | 执行域 | 报关人员证号 |
| customsStaffPhone | String | 电话 | 执行域 | 电话 |
| declareUnit | String | 申报单位 | 执行域 | 申报单位 |
| status | DocumentStatus | 生成状态 | 结果域 | - |
| remark | String | 备注 | 身份域 | - |

#### 4.3.2 ExportDeclarationItem（出口报关单明细表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| exportDeclarationId | Long | 关联报关单ID | 身份域 | - |
| itemNo | Integer | 商品项号 | 身份域 | 项号 |
| hsCode | String | 商品HS编码 | 身份域 | 商品编号 |
| goodsName | String | 商品名称（中文） | 身份域 | 商品名称及规格型号 |
| goodsNameEn | String | 商品名称（英文） | 身份域 | - |
| goodsSpec | String | 规格型号 | 身份域 | - |
| declareQty | BigDecimal | 申报数量 | 计划域 | 数量及单位 |
| declareUnit | String | 申报单位 | 身份域 | 单位 |
| declarePrice | BigDecimal | 申报单价 | 计划域 | 单价 |
| declareTotalPrice | BigDecimal | 申报总价 | 结果域 | 总价 |
| currency | String | 币制 | 身份域 | 币制 |
| originCountry | String | 原产国(地区) | 身份域 | 原产国(地区) |
| finalCountry | String | 最终目的国(地区) | 身份域 | 最终目的国(地区) |
| domesticSource | String | 境内货源地 | 身份域 | 境内货源地 |
| exemptionMode | String | 征免方式 | 约束域 | 征免 |
| composition | String | 中文成分 | 身份域 | 中文成分 |
| materialShipmentId | Long | 关联物料出运ID | 身份域 | - |

#### 4.3.3 ExportInvoice（出口商业发票主表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| invoiceNo | String | 发票号 | 身份域 | Invoice No |
| shipmentOrderId | Long | 关联出货单ID | 身份域 | - |
| invoiceDate | LocalDate | 发票日期 | 结果域 | Date |
| sellerName | String | 卖方名称 | 身份域 | DALIAN JINGTAILAN GARMENT CO.,LTD |
| sellerAddress | String | 卖方地址 | 身份域 | 地址 |
| importerName | String | 买方名称 | 身份域 | Importer Name |
| importerTin | String | 买方TIN | 身份域 | Importer's TIN |
| importerAddress | String | 买方地址 | 身份域 | Importer's Full address |
| incoterms | String | 贸易条款 | 约束域 | Terms of Sale (INCOTERN) |
| paymentTerms | String | 付款方式 | 约束域 | Terms of payment |
| currency | String | 币制 | 身份域 | Invoice Currency |
| bankPermitDateNo | String | 银行许可证日期和编号 | 身份域 | Bank Permit Date and No |
| traderRelation | Boolean | 买卖双方关系 | 身份域 | Trader Relationship |
| proformaInvoiceNo | String | 形式发票号 | 身份域 | Proforma Invoice No and Date |
| buyer | String | 买方 | 身份域 | Buyer |
| consignmentPlace | String | 发货地 | 身份域 | Place of Consignment |
| finalDestination | String | 最终目的地 | 身份域 | Final Destination |
| shipmentMode | String | 运输方式 | 执行域 | Mode of Shipment |
| freight | BigDecimal | 运费 | 结果域 | Freight |
| insurance | BigDecimal | 保险费 | 结果域 | Insurance |
| handlingCost | BigDecimal | 装卸费 | 结果域 | Handling, Loading, Unloading Costs |
| otherCharges | BigDecimal | 其他费用 | 结果域 | Other Payments Or Charges |
| discountAmount | BigDecimal | 折扣金额 | 结果域 | Discounts Amount |
| totalAmount | BigDecimal | 总金额 | 结果域 | Total Invoice Value Amount |
| bankerName | String | 银行名称 | 身份域 | Export's Banker Name |
| bankerAddress | String | 银行地址 | 身份域 | Export's Banker address |
| status | DocumentStatus | 生成状态 | 结果域 | - |
| remark | String | 备注 | 身份域 | - |

#### 4.3.4 ExportInvoiceItem（出口商业发票明细表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| exportInvoiceId | Long | 关联发票ID | 身份域 | - |
| itemNo | Integer | 项号 | 身份域 | No |
| descriptionEn | String | 英文品名 | 身份域 | Description of Goods |
| width | String | 幅宽 | 身份域 | WIDTH |
| composition | String | 成分 | 身份域 | CONTENT |
| hsCode | String | HS编码 | 身份域 | HS CODE |
| originCountry | String | 原产国 | 身份域 | Country of Origin |
| purchaseMode | String | 采购方式 | 身份域 | 采购方式 |
| quantity | BigDecimal | 数量 | 计划域 | QTY |
| unitEn | String | 英文单位 | 身份域 | Unit of Mesurment |
| unitPrice | BigDecimal | 单价 | 计划域 | Unit Price |
| totalPrice | BigDecimal | 总价 | 结果域 | Total Price Amount |
| goodsNameCn | String | 中文品名 | 身份域 | 报关品名 |
| unitCn | String | 中文单位 | 身份域 | 单位 |
| domesticSource | String | 境内货源地 | 身份域 | 境内货源地 |
| materialShipmentId | Long | 关联物料出运ID | 身份域 | - |

#### 4.3.5 ExportPackingList（出口装箱单主表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| packingListNo | String | 装箱单号 | 身份域 | Invoice No |
| shipmentOrderId | Long | 关联出货单ID | 身份域 | - |
| invoiceNo | String | 发票号 | 身份域 | Invoice No and Date |
| invoiceDate | LocalDate | 发票日期 | 结果域 | - |
| invoiceCurrency | String | 发票币制 | 身份域 | Invoice Currency |
| sellerName | String | 卖方名称 | 身份域 | DALIAN JINGTAILAN GARMENT CO.,LTD |
| sellerAddress | String | 卖方地址 | 身份域 | 地址 |
| importerName | String | 买方名称 | 身份域 | Importer Name |
| importerTin | String | 买方TIN | 身份域 | Importer's TIN |
| importerAddress | String | 买方地址 | 身份域 | Importer's Full address |
| incoterms | String | 贸易条款 | 约束域 | Terms of Sale (INCOTERN) |
| paymentTerms | String | 付款方式 | 约束域 | Terms of payment |
| bankPermitDateNo | String | 银行许可证日期和编号 | 身份域 | Bank Permit Date and No |
| traderRelation | Boolean | 买卖双方关系 | 身份域 | Trader Relationship |
| proformaInvoiceNo | String | 形式发票号 | 身份域 | Proforma Invoice No and Date |
| buyer | String | 买方 | 身份域 | Buyer |
| projectName | String | 项目名称 | 身份域 | Project Name |
| consignee | String | 收货人 | 身份域 | Consignee |
| shippingAddress | String | 发货地址 | 身份域 | Shipping Address |
| totalNetWeight | BigDecimal | 总净重(KGS) | 结果域 | Net Weight (KGS) |
| totalGrossWeight | BigDecimal | 总毛重(KGS) | 结果域 | Gross Weight (KGS) |
| totalPackages | Integer | 总件数(PKGS) | 结果域 | Total Package (PKGS) |
| totalMeasurement | BigDecimal | 总体积(CBM) | 结果域 | Total Measurement |
| dimension | String | 尺寸(mm) | 身份域 | Dimension (L*W*H mm) |
| status | DocumentStatus | 生成状态 | 结果域 | - |
| remark | String | 备注 | 身份域 | - |

#### 4.3.6 ExportPackingListItem（出口装箱单明细表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| exportPackingListId | Long | 关联装箱单ID | 身份域 | - |
| itemNo | Integer | 项号 | 身份域 | No |
| descriptionEn | String | 英文品名 | 身份域 | Description of Goods |
| width | String | 幅宽 | 身份域 | WIDTH |
| composition | String | 成分 | 身份域 | CONTENT |
| quantity | BigDecimal | 数量 | 计划域 | QUANTITY |
| unitEn | String | 英文单位 | 身份域 | Unit of Mesurment |
| netWeight | BigDecimal | 净重(KGS) | 结果域 | N.W. (KGS) |
| grossWeight | BigDecimal | 毛重(KGS) | 结果域 | G.W. (KGS) |
| measurement | BigDecimal | 体积(CBM) | 结果域 | MEASUREMENT (CBM) |
| packageCount | Integer | 箱数 | 结果域 | TTL:PKGS |
| materialShipmentId | Long | 关联物料出运ID | 身份域 | - |

#### 4.3.7 ExportContract（出口销售合同主表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| contractNo | String | 合同号 | 身份域 | CONTRACT NO. |
| shipmentOrderId | Long | 关联出货单ID | 身份域 | - |
| contractDate | LocalDate | 签署日期 | 结果域 | Date |
| seller | String | 卖方 | 身份域 | SELLERS |
| buyer | String | 买方 | 身份域 | BUYER |
| salesConfirmationNo | String | 销售确认号 | 身份域 | Sales Confirmation Number |
| deliveryDate | LocalDate | 交货日期 | 约束域 | Delivery Date |
| loadingPort | String | 装货港 | 约束域 | Loading Port |
| destination | String | 目的地 | 约束域 | Destination |
| paymentTerms | String | 付款条款 | 约束域 | Payment Terms |
| totalAmount | BigDecimal | 总金额 | 结果域 | TOTAL |
| status | DocumentStatus | 生成状态 | 结果域 | - |
| remark | String | 备注 | 身份域 | - |

#### 4.3.8 ExportContractItem（出口销售合同明细表）

| 字段名 | 类型 | 说明 | 归属域 | 对应模板字段 |
|--------|------|------|--------|--------------|
| id | Long | 主键 | 身份域 | - |
| exportContractId | Long | 关联合同ID | 身份域 | - |
| itemNo | Integer | 项号 | 身份域 | NO. |
| itemDescription | String | 货号（英文品名） | 身份域 | ITEM |
| quantity | BigDecimal | 数量 | 计划域 | QUANTITY |
| unit | String | 单位 | 身份域 | UNIT |
| unitPrice | BigDecimal | 单价(USD) | 计划域 | UNIT PRICE |
| totalPrice | BigDecimal | 总价(USD) | 结果域 | TOTAL |
| materialShipmentId | Long | 关联物料出运ID | 身份域 | - |

### 4.4 状态枚举设计

```java
public enum DocumentStatus {
    DRAFT,      // 草稿
    CONFIRMED   // 已确认
}
```

## 五、数据库表设计

### 5.1 表命名规范

- 主表：`export_` + 业务名称（如 `export_declaration`）
- 明细表：主表名 + `_item`（如 `export_declaration_item`）

### 5.2 索引设计

- 主表：`shipment_order_id`（关联查询）
- 明细表：主表ID（外键）、`material_shipment_id`（追溯来源）

## 六、验证清单

### 6.1 六域验证
- ✅ 所有属性已按六域分类
- ✅ 无跨域属性
- ✅ 身份域属性作为其他域的锚点

### 6.2 十条铁律验证
- ✅ 属性归属明确
- ✅ 状态独立且完整
- ✅ 计划与实际分离
- ✅ 规则显式化
- ✅ 结果追加不覆盖

### 6.3 业务规则验证
- ✅ 支持1:1模式（1个出货单 -> 1套单据）
- ✅ 支持快照机制（数据持久化）
- ✅ 支持状态流转（草稿 -> 确认）
- ✅ 支持追溯（关联物料出运ID）
- ✅ **模板字段完整性**：所有Excel模板字段均已覆盖

### 6.4 模板字段覆盖验证
- ✅ 发票模板：所有字段已覆盖
- ✅ 箱单模板：所有字段已覆盖
- ✅ 合同模板：所有字段已覆盖
- ✅ 报关单模板：所有字段已覆盖
- ✅ 申报要素模板：所有字段已覆盖（通过ExportDeclarationItem）

## 七、后续工作

### 7.1 实体类实现
- 创建8个实体类
- 创建1个状态枚举
- 创建对应的Repository

### 7.2 业务逻辑实现
- 实现策略模式（生成策略）
- 实现适配器模式（数据转换）
- 实现快照机制（数据持久化）

### 7.3 前端界面实现
- 单据预览界面
- 单据导出功能
- 单据状态管理

## 八、风险与约束

### 8.1 技术约束
- 必须使用FastExcel进行Excel导出
- 必须使用策略模式
- 必须使用适配器模式

### 8.2 业务约束
- 生成的单据数据不可修改（只能重新生成）
- 必须支持历史追溯
- 必须支持多币制

### 8.3 数据约束
- 所有金额字段使用BigDecimal
- 所有数量字段使用BigDecimal
- 所有状态字段使用枚举

## 九、与单一窗口实体对比

### 9.1 保留的单一窗口实体（参考）
- ✅ `CusDeclareHead.java` - 报关单表头实体（参考，不完全照搬）
- ✅ `CusDeclareGood.java` - 报关单表体项实体（参考，不完全照搬）
- ✅ `CusDeclareContainer.java` - 报关单集装箱实体（参考）
- ✅ `CusDeclareLicenseDocus.java` - 报关单随附单证实体（参考）
- ✅ `CusDeclareCopLimit.java` - 报关单企业资质实体（参考）
- ✅ `CusDeclareGoodLimit.java` - 报关单商品许可证实体（参考）
- ✅ `CusDeclareUser.java` - 报关单使用单位实体（参考）

### 9.2 新设计的实体（独立）
- ✅ `ExportDeclaration.java` - 独立设计，不完全参考单一窗口
- ✅ `ExportDeclarationItem.java` - 独立设计，不完全参考单一窗口
- ✅ `ExportInvoice.java` - 新增，发票实体
- ✅ `ExportInvoiceItem.java` - 新增，发票明细实体
- ✅ `ExportPackingList.java` - 新增，装箱单实体
- ✅ `ExportPackingListItem.java` - 新增，装箱单明细实体
- ✅ `ExportContract.java` - 新增，合同实体
- ✅ `ExportContractItem.java` - 新增，合同明细实体

**设计原则**：
- 参考单一窗口实体，但不完全照搬
- 根据实际业务需求和Excel模板设计
- 保持实体独立性和完整性