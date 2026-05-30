# EasyPOI模板改造计划 - MaterialExport.tpl.xlsx

## 一、EasyPOI模板语法说明

### 1.1 基本语法

| 语法 | 说明 | 示例 |
|------|------|------|
| `{{变量名}}` | 单值变量 | `{{invoiceNo}}` |
| `{{entity.属性名}}` | 对象属性 | `{{invoice.invoiceNo}}` |
| `{{$fe: list t.属性名}}` | 列表循环开始 | `{{$fe: items t.itemNo}}` |
| `{{t.属性名}}` | 循环内变量 | `{{t.descriptionEn}}` |
| `{{t.属性名!空值}}` | 空值处理 | `{{t.remark!N/A}}` |
| `{{#merge}}` | 合并单元格 | 用于合并相同值的单元格 |

### 1.2 循环语法详解

```
{{$fe: items t.itemNo}}  ← 循环开始，遍历items列表
{{t.descriptionEn}}       ← 循环内变量
{{t.quantity}}            ← 循环内变量
{{$fe:}}                  ← 循环结束标记
```

## 二、模板结构分析

### 2.1 发票（Invoice）Sheet

**主表字段位置**：
| 行号 | 字段 | 当前值 | EasyPOI锚点 |
|------|------|--------|-------------|
| 1 | sellerName | DALIAN JINGTAILAN GARMENT CO.,LTD | `{{sellerName}}` |
| 2 | sellerAddress | RM2108,Yifang Financial Plaza... | `{{sellerAddress}}` |
| 4 | importerName | Importer Name : | `{{importerName}}` |
| 5 | importerTin | Importer's TIN : | `{{importerTin}}` |
| 6 | importerAddress | Importer's Full address: | `{{importerAddress}}` |
| 4 | invoiceDate | Date : | `{{invoiceDate}}` |
| 5 | incoterms | Terms of Sale (INCOTERN) : | `{{incoterms}}` |
| 6 | bankPermitDateNo | Bank Permit Date and No : | `{{bankPermitDateNo}}` |
| 7 | traderRelation | Trader Relationship : | `{{traderRelation}}` |
| 7 | paymentTerms | Terms of payment : | `{{paymentTerms}}` |
| 8 | invoiceNo | Invoice No and Date : | `{{invoiceNo}}` |
| 8 | currency | Invoice Currency : | `{{currency}}` |
| 9 | proformaInvoiceNo | Proforma Invoice No and Date : | `{{proformaInvoiceNo}}` |
| 9 | buyer | Buyer : | `{{buyer}}` |
| 11 | consignmentPlace | Place of Consignment : | `{{consignmentPlace}}` |
| 11 | finalDestination | Final Destination: | `{{finalDestination}}` |
| 11 | shipmentMode | Mode of Shipment: | `{{shipmentMode}}` |

**费用字段位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 50 | freight | `{{freight}}` |
| 51 | insurance | `{{insurance}}` |
| 52 | handlingCost | `{{handlingCost}}` |
| 53 | otherCharges | `{{otherCharges}}` |
| 54 | discountAmount | `{{discountAmount}}` |
| 55 | totalAmount | `{{totalAmount}}` |

**明细字段位置（行13-15为表头，行16开始为数据）**：
| 列号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| A | itemNo | `{{t.itemNo}}` |
| B | descriptionEn | `{{t.descriptionEn}}` |
| C | width | `{{t.width}}` |
| D | composition | `{{t.composition}}` |
| E | hsCode | `{{t.hsCode}}` |
| F | originCountry | `{{t.originCountry}}` |
| G | quantity | `{{t.quantity}}` |
| H | unitEn | `{{t.unitEn}}` |
| I | unitPrice | `{{t.unitPrice}}` |
| J | totalPrice | `{{t.totalPrice}}` |
| K | goodsNameCn | `{{t.goodsNameCn}}` |
| L | unitCn | `{{t.unitCn}}` |
| M | domesticSource | `{{t.domesticSource}}` |

**银行信息位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 56 | bankerName | `{{bankerName}}` |
| 57 | bankerAddress | `{{bankerAddress}}` |

### 2.2 箱单（Packing List）Sheet

**主表字段位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 1 | sellerName | `{{sellerName}}` |
| 2 | sellerAddress | `{{sellerAddress}}` |
| 4 | importerName | `{{importerName}}` |
| 5 | importerTin | `{{importerTin}}` |
| 6 | importerAddress | `{{importerAddress}}` |
| 5 | incoterms | `{{incoterms}}` |
| 6 | bankPermitDateNo | `{{bankPermitDateNo}}` |
| 7 | traderRelation | `{{traderRelation}}` |
| 7 | paymentTerms | `{{paymentTerms}}` |
| 8 | invoiceNo | `{{invoiceNo}}` |
| 8 | invoiceCurrency | `{{invoiceCurrency}}` |
| 9 | proformaInvoiceNo | `{{proformaInvoiceNo}}` |
| 9 | buyer | `{{buyer}}` |

**汇总字段位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 48 | projectName | `{{projectName}}` |
| 49 | consignee | `{{consignee}}` |
| 50 | shippingAddress | `{{shippingAddress}}` |
| 51 | totalNetWeight | `{{totalNetWeight}}` |
| 52 | totalGrossWeight | `{{totalGrossWeight}}` |
| 53 | totalPackages | `{{totalPackages}}` |
| 54 | totalMeasurement | `{{totalMeasurement}}` |
| 55 | dimension | `{{dimension}}` |

**明细字段位置（行13-14为表头，行15开始为数据）**：
| 列号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| A | itemNo | `{{t.itemNo}}` |
| B | descriptionEn | `{{t.descriptionEn}}` |
| C | width | `{{t.width}}` |
| D | composition | `{{t.composition}}` |
| E | quantity | `{{t.quantity}}` |
| F | unitEn | `{{t.unitEn}}` |
| G | netWeight | `{{t.netWeight}}` |
| H | grossWeight | `{{t.grossWeight}}` |
| I | measurement | `{{t.measurement}}` |
| J | packageCount | `{{t.packageCount}}` |

### 2.3 合同（Contract）Sheet

**主表字段位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 3 | contractNo | `{{contractNo}}` |
| 3 | contractDate | `{{contractDate}}` |
| 4 | seller | `{{seller}}` |
| 5 | buyer | `{{buyer}}` |
| 8 | salesConfirmationNo | `{{salesConfirmationNo}}` |
| 45 | totalAmount | `{{totalAmount}}` |

**条款字段位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 48 | deliveryDate | `{{deliveryDate}}` |
| 49 | loadingPort | `{{loadingPort}}` |
| 50 | destination | `{{destination}}` |
| 51 | paymentTerms | `{{paymentTerms}}` |

**明细字段位置（行9-11为表头，行12开始为数据）**：
| 列号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| A | itemNo | `{{t.itemNo}}` |
| B | itemDescription | `{{t.itemDescription}}` |
| C | quantity | `{{t.quantity}}` |
| D | unit | `{{t.unit}}` |
| E | unitPrice | `{{t.unitPrice}}` |
| F | totalPrice | `{{t.totalPrice}}` |

### 2.4 报关单（Declaration）Sheet

**主表字段位置**：
| 行号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| 2 | preEntryNo | `{{preEntryNo}}` |
| 2 | customsNo | `{{customsNo}}` |
| 3-4 | domesticSender | `{{domesticSender}}` |
| 3 | domesticSenderCode | `{{domesticSenderCode}}` |
| 3 | exitCustoms | `{{exitCustoms}}` |
| 3 | exportDate | `{{exportDate}}` |
| 3 | declareDate | `{{declareDate}}` |
| 3 | recordNo | `{{recordNo}}` |
| 5-6 | overseasReceiver | `{{overseasReceiver}}` |
| 5 | transportMode | `{{transportMode}}` |
| 5 | transportTool | `{{transportTool}}` |
| 5 | billNo | `{{billNo}}` |
| 7-8 | productionUnit | `{{productionUnit}}` |
| 7 | superviseMode | `{{superviseMode}}` |
| 7 | exemptionNature | `{{exemptionNature}}` |
| 7 | licenseNo | `{{licenseNo}}` |
| 9-10 | contractNo | `{{contractNo}}` |
| 9 | tradeCountry | `{{tradeCountry}}` |
| 9 | arrivalCountry | `{{arrivalCountry}}` |
| 9 | destinationPort | `{{destinationPort}}` |
| 9 | exitPort | `{{exitPort}}` |
| 11-12 | packageType | `{{packageType}}` |
| 11 | packageCount | `{{packageCount}}` |
| 11 | grossWeight | `{{grossWeight}}` |
| 11 | netWeight | `{{netWeight}}` |
| 11 | dealMode | `{{dealMode}}` |
| 11 | freight | `{{freight}}` |
| 11 | insurance | `{{insurance}}` |
| 11 | otherFee | `{{otherFee}}` |
| 13 | attachedDocs | `{{attachedDocs}}` |
| 15 | marksRemarks | `{{marksRemarks}}` |
| 51 | specialRelationConfirm | `{{specialRelationConfirm}}` |
| 51 | priceInfluenceConfirm | `{{priceInfluenceConfirm}}` |
| 51 | royaltyPaymentConfirm | `{{royaltyPaymentConfirm}}` |
| 52 | customsStaff | `{{customsStaff}}` |
| 52 | customsStaffId | `{{customsStaffId}}` |
| 52 | customsStaffPhone | `{{customsStaffPhone}}` |
| 54 | declareUnit | `{{declareUnit}}` |

**明细字段位置（行17-18为表头，行19开始为数据）**：
| 列号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| A | itemNo | `{{t.itemNo}}` |
| B-C | hsCode | `{{t.hsCode}}` |
| D-F | goodsName | `{{t.goodsName}}` |
| G-H | declareQty | `{{t.declareQty}}` |
| H | declareUnit | `{{t.declareUnit}}` |
| I | declarePrice | `{{t.declarePrice}}` |
| J | declareTotalPrice | `{{t.declareTotalPrice}}` |
| K | currency | `{{t.currency}}` |
| L | originCountry | `{{t.originCountry}}` |
| M-N | finalCountry | `{{t.finalCountry}}` |
| O-Q | domesticSource | `{{t.domesticSource}}` |
| R | exemptionMode | `{{t.exemptionMode}}` |
| S | composition | `{{t.composition}}` |

### 2.5 申报要素（Declaration Elements）Sheet

**明细字段位置（行3为表头，行4开始为数据）**：
| 列号 | 字段 | EasyPOI锚点 |
|------|------|-------------|
| A | itemNo | `{{t.itemNo}}` |
| B | hsCode | `{{t.hsCode}}` |
| C-D | goodsName | `{{t.goodsName}}` |
| E | declareUnit | `{{t.declareUnit}}` |
| F | domesticSource | `{{t.domesticSource}}` |

## 三、改造步骤

### Step 1：修改发票Sheet

1. **主表字段**：在对应单元格添加EasyPOI锚点
   - 行1：`{{sellerName}}`
   - 行2：`{{sellerAddress}}`
   - 行4：`{{importerName}}`、`{{invoiceDate}}`
   - 等等...

2. **明细循环**：在行16添加循环标记
   - A16：`{{$fe: items t.itemNo}}`
   - B16-M16：各列添加`{{t.xxx}}`
   - 在循环结束行添加`{{$fe:}}`

3. **费用字段**：在对应单元格添加锚点

### Step 2：修改箱单Sheet

1. **主表字段**：添加锚点
2. **明细循环**：在行15添加循环标记
3. **汇总字段**：添加锚点

### Step 3：修改合同Sheet

1. **主表字段**：添加锚点
2. **明细循环**：在行12添加循环标记
3. **条款字段**：添加锚点

### Step 4：修改报关单Sheet

1. **主表字段**：添加锚点（注意合并单元格）
2. **明细循环**：在行19添加循环标记
3. **确认字段**：添加锚点

### Step 5：修改申报要素Sheet

1. **明细循环**：在行4添加循环标记

## 四、数据模型映射

### 4.1 发票数据结构

```java
ExportInvoice invoice = new ExportInvoice();
invoice.setSellerName("DALIAN JINGTAILAN GARMENT CO.,LTD");
invoice.setInvoiceNo("INV-2024-001");
invoice.setItems(List<ExportInvoiceItem> items);
```

### 4.2 EasyPOI导出代码示例

```java
// 加载模板
TemplateExportParams params = new TemplateExportParams(
    "templates/shipment/MaterialExport.tpl.xlsx");

// 准备数据
Map<String, Object> data = new HashMap<>();
data.put("invoice", invoice);

// 导出
Workbook workbook = ExcelExportUtil.exportExcel(params, data);
```

## 五、注意事项

1. **合并单元格**：报关单有大量合并单元格，需要在模板中保留合并结构
2. **循环区域**：明细循环区域需要预留足够的行数
3. **空值处理**：使用`{{t.xxx!N/A}}`处理空值
4. **格式保留**：模板中的字体、边框、对齐方式需要保留

## 六、执行计划

| 步骤 | 任务 | 说明 |
|------|------|------|
| 1 | 复制原模板 | 备份原始模板 |
| 2 | 修改发票Sheet | 添加所有锚点 |
| 3 | 修改箱单Sheet | 添加所有锚点 |
| 4 | 修改合同Sheet | 添加所有锚点 |
| 5 | 修改报关单Sheet | 添加所有锚点（注意合并单元格） |
| 6 | 修改申报要素Sheet | 添加循环锚点 |
| 7 | 测试验证 | 使用EasyPOI导出测试 |