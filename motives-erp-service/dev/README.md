# 测试数据导入功能说明

## 功能概述

本功能用于在开发期间快速导入测试数据，支持批量导入报价单和大货订单数据。

## 使用方法

### 1. 准备测试数据文件

在 `motives-erp-service/dev` 目录下放置 JSON 格式的测试数据文件。

- **报价单文件**：文件名建议以 `quotation_` 开头，如 `quotation_001.json`
- **订单文件**：文件名建议以 `sales_order_` 开头，如 `sales_order_001.json`

### 2. 调用导入接口

调用接口：`POST /dev.importTestData`

接口会自动：
- 扫描 `dev` 目录下的所有 `.json` 文件
- 根据 JSON 内容自动识别是报价单还是订单（通过是否存在 `orderDate` 字段判断）
- 随机分配客户 ID（范围：1-7）
- 批量导入数据

### 3. 查看导入结果

接口会返回导入结果，包括：
- 成功导入的数量
- 失败的数量
- 失败文件的错误详情

## JSON 数据格式

### 报价单格式 (CreateTestQuotationDto)

```json
{
  "styleNo": "款号",
  "season": "季节",
  "productName": "品名",
  "attachment": "附件链接",
  "remark": "备注",
  "quotationRound": 1,
  "items": [
    {
      "color": "颜色",
      "qty": 数量,
      "unitCost": 单件成本,
      "unitPrice": 单件报价,
      "currency": "币种",
      "isReturn": false,
      "incoterms": "价格条款",
      "remark": "备注"
    }
  ]
}
```

**注意**：`customerId` 字段不需要在 JSON 中提供，系统会自动随机分配（1-7）。

### 订单格式 (CreateTestSalesOrderDto)

```json
{
  "orderDate": "2024-01-15",
  "styleNo": "款号",
  "styleDescription": "款描述",
  "orderType": "FOREIGN",
  "customerOrderNo": "客户单号",
  "customerOrderItemNo": "客户子单号",
  "budget": {
    "processingFee": 加工费,
    "materialFee": 物料费,
    "shippingFee": 运输费,
    "managementFee": 管理费,
    "otherFee": 其他费,
    "unitPrice": 预算单价
  },
  "unitPrice": 成衣单价,
  "deliveryDate": "2024-04-30",
  "deliveryAddress": "交货地址",
  "image": "订单样图链接",
  "productName": "品名",
  "currency": "币种",
  "unit": "单位",
  "sizes": ["S", "M", "L"],
  "colors": ["红色", "蓝色"],
  "season": "季节",
  "incoterms": "价格条款",
  "paymentMethod": "结汇方式",
  "remark": "备注",
  "items": [
    {
      "color": "大货颜色",
      "colorEn": "外文颜色",
      "colorCode": "色号",
      "size": "尺码",
      "originalQuantity": 数量,
      "cuttingQuantity": 加裁数量,
      "remark": "备注"
    }
  ]
}
```

**注意**：
- `customerId` 字段不需要在 JSON 中提供，系统会自动随机分配（1-7）
- `orderType` 可选值：`DOMESTIC`（内销）、`FOREIGN`（外贸）
- `orderDate` 和 `deliveryDate` 格式：`YYYY-MM-DD`

## 字段说明

### 报价单必填字段
- `styleNo`：款号（必填，最大50字符）
- `items[].color`：颜色（必填，最大100字符）
- `items[].qty`：数量（必填）
- `items[].unitCost`：单件成本（必填）
- `items[].unitPrice`：单件报价（必填）

### 订单必填字段
- `orderDate`：订单日期（必填）
- `styleNo`：款号（必填，最大50字符）
- `orderType`：订单类型（必填，`DOMESTIC` 或 `FOREIGN`）
- `customerOrderNo`：客户单号（必填，最大50字符）
- `unitPrice`：成衣单价（必填）
- `deliveryDate`：大货交期日期（必填）
- `currency`：币种（必填，最大20字符）
- `items[].color`：大货颜色（必填，最大50字符）
- `items[].size`：尺码（必填，最大50字符）
- `items[].originalQuantity`：数量（必填）

## 示例文件

目录下已包含以下测试数据文件：
- **报价单文件**：`quotation_001.json` 至 `quotation_030.json`（共30个）
- **订单文件**：`sales_order_001.json` 至 `sales_order_020.json`（共20个）

**总计50条测试数据**，包含：
- 15种不同的产品类型（T恤、衬衫、短裤、长裤、牛仔裤、外套、风衣、连衣裙、半身裙、毛衣、羊毛衫、运动服、POLO衫、卫衣、马甲）
- 20种不同的颜色组合
- 多种尺码规格（服装尺码：XS/S/M/L/XL/XXL，裤子尺码：28/30/32/34/36/38）
- 不同的订单类型（内销DOMESTIC、外贸FOREIGN）
- 多种币种（USD、CNY、EUR）
- 不同的价格条款（FOB、CIF、EXW、DDP）
- 不同的结汇方式（T/T、L/C、D/P、D/A、现金、银行转账）
- 不同的季节（2024春夏、2024秋冬、2024春季、2024夏季、2024秋季、2024冬季、2025春夏）

所有数据都经过随机生成，尽量符合真实业务场景。

## 注意事项

1. **客户 ID 分配**：系统会自动从客户 ID 1-7 中随机选择，确保这些客户在系统中存在
2. **文件编码**：JSON 文件必须使用 UTF-8 编码
3. **数据验证**：导入时会进行数据验证，不符合要求的字段会导致导入失败
4. **错误处理**：如果某个文件导入失败，不会影响其他文件的导入
5. **文件命名**：虽然建议使用特定前缀，但系统会导入所有 `.json` 文件

## 常见问题

### Q: 如何知道导入是否成功？
A: 接口会返回详细的导入结果，包括成功和失败的数量，以及失败文件的错误信息。

### Q: 可以导入混合的报价单和订单吗？
A: 可以，系统会自动识别文件类型，可以混合导入。

### Q: 客户 ID 可以指定吗？
A: 当前版本不支持指定客户 ID，系统会自动随机分配。如需指定，可以修改 JSON 文件中的 `customerId` 字段（但需要确保该客户存在）。

### Q: 导入的数据会覆盖现有数据吗？
A: 不会，每次导入都会创建新的数据记录。
