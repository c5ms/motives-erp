# ExportGenerator 开发计划

## 1. 目标

开发 `com.motiveschina.erp.application.service.support.ExportGenerator` 类，用于将 `ShipmentOrder` 转换为报关单据DTO。

## 2. 设计原则

- **入口参数**: `ShipmentOrder`（领域实体）
- **输出**: 一套报关单据DTO数据
- **方法设计**: 每个单据类型一个专门的转换方法
- **数据来源**: ShipmentOrder + MaterialShipment明细 + 关联实体

## 3. 类结构设计

### 3.1 ExportGenerator 类

```java
@Component
@RequiredArgsConstructor
public class ExportGenerator {

    private final MaterialShipmentRepository materialShipmentRepository;

    /**
     * 生成出口商业发票
     */
    public ExportInvoice generateExportInvoice(ShipmentOrder shipmentOrder);

    /**
     * 生成出口装箱单
     */
    public ExportPackingList generateExportPackingList(ShipmentOrder shipmentOrder);

    /**
     * 生成出口销售合同
     */
    public ExportContract generateExportContract(ShipmentOrder shipmentOrder);

    /**
     * 生成出口报关单
     */
    public ExportDeclaration generateExportDeclaration(ShipmentOrder shipmentOrder);

    /**
     * 生成发票明细项
     */
    private List<ExportInvoiceItem> generateInvoiceItems(List<MaterialShipment> shipments);

    /**
     * 生成装箱单明细项
     */
    private List<ExportPackingListItem> generatePackingListItems(List<MaterialShipment> shipments);

    /**
     * 生成合同明细项
     */
    private List<ExportContractItem> generateContractItems(List<MaterialShipment> shipments);

    /**
     * 生成报关单明细项
     */
    private List<ExportDeclarationItem> generateDeclarationItems(List<MaterialShipment> shipments);

    /**
     * 获取买方名称（根据买方类型）
     */
    private String getBuyerName(ShipmentOrder shipmentOrder);

    /**
     * 获取买方地址（根据买方类型）
     */
    private String getBuyerAddress(ShipmentOrder shipmentOrder);

    /**
     * 获取收货方名称（根据收货方类型）
     */
    private String getConsigneeName(ShipmentOrder shipmentOrder);
}
```

## 4. 数据映射关系

### 4.1 ShipmentOrder → ExportInvoice 主表映射

| ExportInvoice 字段 | 数据来源 | 说明 |
|-------------------|---------|------|
| invoiceNo | shipmentOrder.invoiceNo | 发票号 |
| shipmentOrderId | shipmentOrder.id | 关联ID |
| invoiceDate | shipmentOrder.deliveryDate 或当前日期 | 发票日期 |
| sellerName | shipmentOrder.company.name | 卖方名称 |
| sellerAddress | shipmentOrder.company.address | 卖方地址 |
| importerName | getBuyerName() | 买方名称 |
| importerAddress | getBuyerAddress() | 买方地址 |
| incoterms | shipmentOrder.incoterms.name() | 贸易条款 |
| paymentTerms | shipmentOrder.paymentMethod | 付款方式 |
| currency | "USD" | 币制（默认美元） |
| remark | shipmentOrder.remark | 备注 |

### 4.2 MaterialShipment → ExportInvoiceItem 明细映射

| ExportInvoiceItem 字段 | 数据来源 | 说明 |
|----------------------|---------|------|
| itemNo | materialShipment.itemNo | 项号 |
| descriptionEn | material.invoiceNameEn 或 style.styleName | 英文品名 |
| hsCode | materialShipment.hsCode 或 material.hsCode | HS编码 |
| quantity | materialShipment.exportQuantity | 数量 |
| unitEn | material.baseUnit | 英文单位 |
| unitPrice | materialShipment.customsUnitPrice | 单价 |
| totalPrice | materialShipment.totalAmount | 总价 |
| goodsNameCn | material.invoiceName | 中文品名 |
| unitCn | material.customsUnit | 中文单位 |
| domesticSource | materialShipment.inlandOrigin 或 material.domesticSource | 境内货源地 |
| materialShipmentId | materialShipment.id | 关联ID |

### 4.3 ShipmentOrder → ExportPackingList 主表映射

| ExportPackingList 字段 | 数据来源 | 说明 |
|----------------------|---------|------|
| packingListNo | shipmentOrder.invoiceNo | 装箱单号（与发票号相同） |
| shipmentOrderId | shipmentOrder.id | 关联ID |
| invoiceNo | shipmentOrder.invoiceNo | 发票号 |
| invoiceDate | shipmentOrder.deliveryDate | 发票日期 |
| sellerName | shipmentOrder.company.name | 卖方名称 |
| importerName | getBuyerName() | 买方名称 |
| incoterms | shipmentOrder.incoterms.name() | 贸易条款 |
| paymentTerms | shipmentOrder.paymentMethod | 付款方式 |
| totalNetWeight | Σ materialShipment.totalNetWeight | 总净重 |
| totalGrossWeight | Σ materialShipment.totalGrossWeight | 总毛重 |
| totalPackages | Σ materialShipment.totalPackages | 总件数 |
| totalMeasurement | Σ materialShipment.totalVolume | 总体积 |
| remark | shipmentOrder.remark | 备注 |

### 4.4 MaterialShipment → ExportPackingListItem 明细映射

| ExportPackingListItem 字段 | 数据来源 | 说明 |
|-------------------------|---------|------|
| itemNo | materialShipment.itemNo | 项号 |
| descriptionEn | material.invoiceNameEn | 英文品名 |
| quantity | materialShipment.exportQuantity | 数量 |
| unitEn | material.baseUnit | 英文单位 |
| netWeight | materialShipment.totalNetWeight | 净重 |
| grossWeight | materialShipment.totalGrossWeight | 毛重 |
| measurement | materialShipment.totalVolume | 体积 |
| packageCount | materialShipment.totalPackages | 箱数 |
| materialShipmentId | materialShipment.id | 关联ID |

### 4.5 ShipmentOrder → ExportContract 主表映射

| ExportContract 字段 | 数据来源 | 说明 |
|-------------------|---------|------|
| contractNo | shipmentOrder.invoiceNo | 合同号 |
| shipmentOrderId | shipmentOrder.id | 关联ID |
| contractDate | shipmentOrder.deliveryDate | 签署日期 |
| seller | shipmentOrder.company.name | 卖方 |
| buyer | getBuyerName() | 买方 |
| deliveryDate | shipmentOrder.deliveryDate | 交货日期 |
| paymentTerms | shipmentOrder.paymentMethod | 付款条款 |
| totalAmount | Σ materialShipment.totalAmount | 总金额 |
| remark | shipmentOrder.remark | 备注 |

### 4.6 MaterialShipment → ExportContractItem 明细映射

| ExportContractItem 字段 | 数据来源 | 说明 |
|----------------------|---------|------|
| itemNo | materialShipment.itemNo | 项号 |
| itemDescription | material.invoiceNameEn | 货号（英文品名） |
| quantity | materialShipment.exportQuantity | 数量 |
| unit | material.customsUnit | 单位 |
| unitPrice | materialShipment.customsUnitPrice | 单价 |
| totalPrice | materialShipment.totalAmount | 总价 |
| materialShipmentId | materialShipment.id | 关联ID |

### 4.7 ShipmentOrder → ExportDeclaration 主表映射

| ExportDeclaration 字段 | 数据来源 | 说明 |
|----------------------|---------|------|
| no | shipmentOrder.no.toString() | 报关单编号 |
| shipmentOrderId | shipmentOrder.id | 关联ID |
| domesticSender | shipmentOrder.company.name | 境内发货人 |
| domesticSenderCode | shipmentOrder.company.unifiedCode | 发货人海关注册号 |
| overseasReceiver | getConsigneeName() | 境外收货人 |
| exportDate | shipmentOrder.deliveryDate | 出口日期 |
| contractNo | shipmentOrder.invoiceNo | 合同协议号 |
| transportMode | shipmentOrder.transportType | 运输方式 |
| grossWeight | Σ materialShipment.totalGrossWeight | 毛重 |
| netWeight | Σ materialShipment.totalNetWeight | 净重 |
| packageCount | Σ materialShipment.totalPackages | 件数 |
| dealMode | shipmentOrder.incoterms.name() | 成交方式 |
| remark | shipmentOrder.remark | 备注 |

### 4.8 MaterialShipment → ExportDeclarationItem 明细映射

| ExportDeclarationItem 字段 | 数据来源 | 说明 |
|-------------------------|---------|------|
| itemNo | materialShipment.itemNo | 商品项号 |
| hsCode | materialShipment.hsCode 或 material.hsCode | HS编码 |
| goodsName | material.invoiceName | 商品名称（中文） |
| goodsNameEn | material.invoiceNameEn | 商品名称（英文） |
| goodsSpec | material.gdsModelDesc 或 material.specification | 规格型号 |
| declareQty | materialShipment.exportQuantity | 申报数量 |
| declareUnit | material.customsUnit | 申报单位 |
| declarePrice | materialShipment.customsUnitPrice | 申报单价 |
| declareTotalPrice | materialShipment.totalAmount | 申报总价 |
| currency | "USD" | 币制 |
| originCountry | "CHINA" | 原产国 |
| domesticSource | materialShipment.inlandOrigin 或 material.domesticSource | 境内货源地 |
| composition | material.composition | 中文成分 |
| materialShipmentId | materialShipment.id | 关联ID |

## 5. 辅助方法设计

### 5.1 getBuyerName()

根据 `BuyerType` 获取买方名称：
- `CUSTOMER` → `shipmentOrder.buyerCustomer.name`
- `COMPANY` → `shipmentOrder.buyerCompany.name`
- `FACTORY` → `shipmentOrder.buyerFactory.name`

### 5.2 getBuyerAddress()

根据 `BuyerType` 获取买方地址：
- `CUSTOMER` → `shipmentOrder.buyerCustomer.address`
- `COMPANY` → `shipmentOrder.buyerCompany.address`
- `FACTORY` → `shipmentOrder.buyerFactory.address`

### 5.3 getConsigneeName()

根据 `ConsigneeType` 获取收货方名称：
- `CUSTOMER` → `shipmentOrder.consigneeCustomer.name`
- `FACTORY` → `shipmentOrder.consigneeFactory.name`

### 5.4 汇总计算方法

- `calculateTotalNetWeight(List<MaterialShipment>)` - 计算总净重
- `calculateTotalGrossWeight(List<MaterialShipment>)` - 计算总毛重
- `calculateTotalPackages(List<MaterialShipment>)` - 计算总件数
- `calculateTotalVolume(List<MaterialShipment>)` - 计算总体积
- `calculateTotalAmount(List<MaterialShipment>)` - 计算总金额

## 6. 实现步骤

### Step 1: 创建 ExportGenerator 类框架
- 创建类文件
- 添加依赖注入（MaterialShipmentRepository）
- 定义方法签名

### Step 2: 实现辅助方法
- 实现 getBuyerName()
- 实现 getBuyerAddress()
- 实现 getConsigneeName()
- 实现汇总计算方法

### Step 3: 实现 generateExportInvoice()
- 查询 MaterialShipment 明细
- 映射主表字段
- 调用 generateInvoiceItems() 生成明细

### Step 4: 实现 generateInvoiceItems()
- 遍历 MaterialShipment 列表
- 映射每个明细字段
- 返回明细列表

### Step 5: 实现 generateExportPackingList()
- 查询 MaterialShipment 明细
- 映射主表字段（含汇总计算）
- 调用 generatePackingListItems() 生成明细

### Step 6: 实现 generatePackingListItems()
- 遍历 MaterialShipment 列表
- 映射每个明细字段
- 返回明细列表

### Step 7: 实现 generateExportContract()
- 查询 MaterialShipment 明细
- 映射主表字段（含汇总计算）
- 调用 generateContractItems() 生成明细

### Step 8: 实现 generateContractItems()
- 遍历 MaterialShipment 列表
- 映射每个明细字段
- 返回明细列表

### Step 9: 实现 generateExportDeclaration()
- 查询 MaterialShipment 明细
- 映射主表字段（含汇总计算）
- 调用 generateDeclarationItems() 生成明细

### Step 10: 实现 generateDeclarationItems()
- 遍历 MaterialShipment 列表
- 映射每个明细字段
- 返回明细列表

## 7. 注意事项

1. **空值处理**: 所有字段映射需要处理 null 值
2. **类型转换**: 枚举类型需要转换为字符串（如 Incoterms）
3. **关联实体**: MaterialShipment 关联的 Material、Style 等实体可能为 null
4. **明细排序**: 按 itemNo 排序明细列表
5. **汇总精度**: BigDecimal 计算需要指定精度和舍入模式
6. **币制默认值**: 默认使用 USD（美元）
7. **日期处理**: 如果 deliveryDate 为 null，使用当前日期作为发票日期

## 8. 文件位置

```
motives-erp-service/src/main/java/com/motiveschina/erp/application/service/support/ExportGenerator.java
```