# ShipmentOrder 字段整改计划

## 任务概述

根据用户需求，对 ShipmentOrder 进行以下整改：
1. 删除包装描述字段（前后台及实体）
2. 箱型、箱量、备注做成一行，都是多行文本
3. 发货人字段统一改成 company（往来账户），删除分散的字段

---

## 一、删除 packingDescription 字段

### 后端修改

| 文件 | 状态 | 操作 |
|------|------|------|
| `ShipmentOrder.java` | 已删除 | 无需操作 |
| `ShipmentOrderDto.java` | 无此字段 | 无需操作 |
| `ShipmentOrderVo.java` | 存在 | 删除第68-69行 |

### 前端修改

| 文件 | 状态 | 操作 |
|------|------|------|
| `ShipmentOrderDto.ts` | 已删除 | 无需操作 |
| `ShipmentOrderEdit.vue` | 存在 | 删除第112-114行 |

---

## 二、箱型、箱量、备注布局调整

### 前端修改

**文件**: `ShipmentOrderEdit.vue`

**当前布局** (第103-117行):
```vue
<el-form-item label="箱型" prop="containerType">
  <el-input v-model="detail.data!.containerType" />
</el-form-item>
<el-form-item label="箱量" prop="containerQuantity">
  <el-input-number v-model="detail.data!.containerQuantity" :min="0" controls-position="right" />
</el-form-item>
<el-form-item label="费用分摊方式" prop="feeAllocationMethod">
  ...
</el-form-item>
<el-form-item label="包装描述" prop="packingDescription" class="col-span-4">
  <el-input v-model="detail.data!.packingDescription" type="textarea" />
</el-form-item>
<el-form-item label="备注" prop="remark" class="col-span-4">
  <el-input v-model="detail.data!.remark" type="textarea" />
</el-form-item>
```

**目标布局**:
- 箱型、箱量、备注放在一行
- 都使用 textarea（多行文本）
- 删除包装描述

```vue
<el-form-item label="费用分摊方式" prop="feeAllocationMethod">
  <app-dict-select v-model="detail.data!.feeAllocationMethod" :dictionary="SysDictionary.FeeAllocationMethod" clearable />
</el-form-item>
<el-form-item label="箱型" prop="containerType" class="col-span-1">
  <el-input v-model="detail.data!.containerType" type="textarea" :rows="2" />
</el-form-item>
<el-form-item label="箱量" prop="containerQuantity" class="col-span-1">
  <el-input v-model="detail.data!.containerQuantity" type="textarea" :rows="2" />
</el-form-item>
<el-form-item label="备注" prop="remark" class="col-span-2">
  <el-input v-model="detail.data!.remark" type="textarea" :rows="2" />
</el-form-item>
```

---

## 三、发货人字段统一改成 company（往来账户）

### 业务含义说明

- **字段名**: company
- **前端显示**: 往来账户
- **业务含义**: 我们公司用哪一个名头发货（选择公司抬头/经营主体）
- **关联实体**: Company（公司抬头）

### 后端修改

#### 1. ShipmentOrder.java 实体

**删除字段**:
```java
@Column(name = "shipper", length = 100)
private String shipper;

@Column(name = "shipper_address", length = 500)
private String shipperAddress;
```

**添加字段**:
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "company_id")
private Company company;  // 往来账户（发货人公司抬头）
```

#### 2. ShipmentOrderDto.java

**删除字段**:
```java
@Schema(description = "发货人")
private String shipper;

@Schema(description = "发货人地址")
private String shipperAddress;
```

**添加字段**:
```java
@Schema(description = "往来账户ID")
private Long companyId;

@Schema(description = "往来账户信息", accessMode = Schema.AccessMode.READ_ONLY)
private CompanyVo company;
```

#### 3. ShipmentOrderVo.java

**删除字段**:
```java
@Schema(description = "发货人")
private String shipper;
```

**添加字段**:
```java
@Schema(description = "往来账户ID")
private Long companyId;

@Schema(description = "往来账户名称")
private String companyName;
```

#### 4. ShipmentOrderConverter.java

**修改 toQueryResult 方法**:
```java
dto.setCompanyId(Optional.ofNullable(entity.getCompany())
    .map(DomainRoot::getId).orElse(null));
dto.setCompany(Optional.ofNullable(entity.getCompany())
    .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));
```

### 前端修改

#### 1. ShipmentOrderDto.ts

**删除字段**:
```typescript
shipper?: string;
shipperAddress?: string;
```

**添加字段**:
```typescript
companyId?: number;
companyVo?: Partial<CompanyDto>;
```

#### 2. ShipmentOrderEdit.vue

**删除表单项** (第70-75行):
```vue
<el-form-item label="发货人" prop="shipper">
  <el-input v-model="detail.data!.shipper" />
</el-form-item>
<el-form-item label="发货人地址" prop="shipperAddress" class="col-span-2">
  <el-input v-model="detail.data!.shipperAddress" type="textarea" :rows="2" />
</el-form-item>
```

**添加表单项**:
```vue
<el-form-item label="往来账户" prop="companyId">
  <company-select v-model="detail.data!.companyId" />
</el-form-item>
```

**添加导入**:
```typescript
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
```

#### 3. ShipmentOrderMgr.vue

**删除列** (第61行):
```vue
<el-table-column label="发货人" prop="shipper" width="120" />
```

**添加列**:
```vue
<el-table-column label="往来账户" prop="companyVo.shortName" width="120" />
```

---

## 四、数据库迁移

需要执行数据库变更：
1. 删除 `packing_description` 列（如果存在）
2. 删除 `shipper` 列
3. 删除 `shipper_address` 列
4. 添加 `company_id` 列

---

## 五、实施步骤

### 步骤 1: 后端实体修改
1. 修改 `ShipmentOrder.java` - 删除 shipper/shipperAddress，添加 company 关联

### 步骤 2: 后端 DTO/VO 修改
1. 修改 `ShipmentOrderDto.java` - 删除 shipper/shipperAddress，添加 companyId/companyVo
2. 修改 `ShipmentOrderVo.java` - 删除 shipper/packingDescription，添加 companyId/companyName

### 步骤 3: 后端 Converter 修改
1. 修改 `ShipmentOrderConverter.java` - 添加 company 映射逻辑

### 步骤 4: 前端 DTO 修改
1. 修改 `ShipmentOrderDto.ts` - 删除 shipper/shipperAddress，添加 companyId/companyVo

### 步骤 5: 前端页面修改
1. 修改 `ShipmentOrderEdit.vue` - 删除发货人表单项，添加往来账户选择，调整箱型/箱量/备注布局
2. 修改 `ShipmentOrderMgr.vue` - 删除发货人列，添加往来账户列

### 步骤 6: 编译验证
1. 运行后端编译
2. 运行前端类型检查

---

## 六、涉及文件清单

| 文件路径 | 修改类型 |
|----------|----------|
| `motives-erp-service/.../ShipmentOrder.java` | 删除字段 + 添加关联 |
| `motives-erp-service/.../ShipmentOrderDto.java` | 删除字段 + 添加字段 |
| `motives-erp-service/.../ShipmentOrderVo.java` | 删除字段 + 添加字段 |
| `motives-erp-service/.../ShipmentOrderConverter.java` | 添加映射逻辑 |
| `motives-erp-ui/.../ShipmentOrderDto.ts` | 删除字段 + 添加字段 |
| `motives-erp-ui/.../ShipmentOrderEdit.vue` | 删除表单项 + 添加选择器 + 调整布局 |
| `motives-erp-ui/.../ShipmentOrderMgr.vue` | 删除列 + 添加列 |