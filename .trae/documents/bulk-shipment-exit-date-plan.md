# 成衣走货计划增加"成衣出场日"字段计划

## 一、需求分析

### 业务含义

* **成衣出场日**：成衣完成生产离开工厂的日期

* 与现有 `shipDate`（走货日期/船期）不同：

  * `shipDate` = 实际走货船期（货物装船发运的日期）

  * `exitDate` = 成衣出场日（成衣从工厂出厂的日期）

* **必填**：提交时必须填写

### 影响范围

| 层级        | 文件                     | 修改内容                |
| --------- | ---------------------- | ------------------- |
| **数据库**   | `bulk_shipment` 表      | 新增 `exit_date` 列    |
| **后端实体**  | `BulkShipment.java`    | 新增 `exitDate` 字段    |
| **后端DTO** | `BulkShipmentDto.java` | 新增 `exitDate` 字段    |
| **前端DTO** | `BulkShipmentDto.ts`   | 新增 `exitDate` 字段    |
| **前端列表页** | `BulkShipmentMgr.vue`  | 列表展示成衣出场日           |
| **前端编辑页** | `BulkShipmentEdit.vue` | 表单增加成衣出场日输入，必填校验    |
| **业务校验**  | `BulkShipment.java`    | `submit()` 方法增加必填校验 |

***

## 二、实施步骤

### 步骤1：后端实体层修改

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/exp/BulkShipment.java`

1. 在"出运信息"区块添加字段：

```java
// 成衣出场日
@Column(name = "exit_date")
private LocalDate exitDate;
```

1. 在 `submit()` 方法中添加必填校验：

```java
AssertionUtils.must(this.exitDate != null, "成衣出场日不能为空");
```

### 步骤2：后端DTO修改

**文件**：`motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/BulkShipmentDto.java`

添加字段：

```java
@Schema(description = "成衣出场日")
private LocalDate exitDate;
```

### 步骤3：前端DTO修改

**文件**：`motives-erp-ui/src/application/model/dto/BulkShipmentDto.ts`

添加字段：

```typescript
exitDate?: string;
```

### 步骤4：前端列表页修改

**文件**：`motives-erp-ui/src/application/view/manager/BulkShipmentMgr.vue`

在表格列中添加成衣出场日展示（建议放在出货日期列之前）：

```vue
<el-table-column label="成衣出场日" prop="exitDate" width="100" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
```

### 步骤5：前端编辑页修改

**文件**：`motives-erp-ui/src/application/view/domain/shipment/BulkShipmentEdit.vue`

1. 在"基本信息"表单中添加成衣出场日输入框（建议放在发票号之后、出货日期之前）
2. 添加必填校验规则

```vue
<el-form-item :rules="[{ required: true, message: '请选择成衣出场日' }]" label="成衣出场日" prop="exitDate">
  <el-date-picker v-model="detail.data!.exitDate" type="date" value-format="YYYY-MM-DD" clearable />
</el-form-item>
```

### 步骤6：数据库迁移

需要执行数据库DDL添加字段：

```sql
ALTER TABLE bulk_shipment ADD COLUMN exit_date DATE;
```

***

## 三、验证清单

| 检查项  | 验证方式                |
| ---- | ------------------- |
| 后端编译 | `./mvnw test`       |
| 前端类型 | `npm run typecheck` |
| 列表展示 | 列表页显示成衣出场日列         |
| 编辑保存 | 编辑页可输入并保存           |
| 必填校验 | 提交时未填写提示错误          |

***

## 四、注意事项

1. **Converter无需修改**：`BulkShipmentConverter` 使用 `BeanUtil.copyProperties`，同名属性会自动复制
2. **字段位置**：建议放在"出运信息"区块，与 `shipDate` 相邻
3. **历史数据**：新增字段允许为空，历史数据该字段为null，不影响现有功能

