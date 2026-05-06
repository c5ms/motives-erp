# VO嵌套违规重构计划

## 📋 任务概述

**目标**：解决13个VO的嵌套违规问题，将所有嵌套VO扁平化为ID+名称字段  
**影响范围**：13个VO类、对应的Converter、前端API调用  
**预计工作量**：2-3天

## 🎯 重构原则

1. **保持向后兼容**：保留现有ID字段，只添加名称字段
2. **最小化影响**：优先修改VO和Converter，前端按需适配
3. **统一命名规范**：`xxxId` + `xxxName` 或 `xxxCode`

## 📊 重构清单

### 🔴 P0 - 重度违规（3个）

#### 1. ProductionMaterialRequestVo（7个嵌套）

**当前嵌套字段**：
- `FactoryVo factory` → 删除
- `BulkOrderVo bulkOrder` → 删除
- `MaterialVo material` → 删除
- `SupplierVo supplier` → 删除
- `CustomerVo customer` → 删除
- `StyleVo style` → 删除
- `BulkMaterialVo bulkMaterial` → 删除

**需要添加字段**：
```java
// 已有ID字段：factoryId, bulkOrderId, materialId, supplierId, customerId, styleId
// 需要添加名称字段：
private String factoryName;
private String materialCode;
private String materialName;
private String supplierName;
private String customerName;
private String styleNo;
private String styleName;
private String bulkMaterialCode;
```

**修改文件**：
- `ProductionMaterialRequestVo.java` - 删除嵌套字段，添加名称字段
- `ProductionMaterialRequestConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 2. MaterialRequestVo（6个嵌套）

**当前嵌套字段**：
- `MaterialVo material` → 删除
- `SupplierVo supplier` → 删除
- `CustomerVo customer` → 删除
- `StyleVo style` → 删除
- `BulkOrderVo bulkOrder` → 删除
- `PurchaseRequestVo purchaseRequest` → 删除

**需要添加字段**：
```java
// 已有ID字段：materialId, supplierId, customerId, styleId, bulkOrderId, purchaseRequestId
// 需要添加名称字段：
private String materialCode;
private String materialName;
private String supplierName;
private String customerName;
private String styleNo;
private String styleName;
// bulkOrderNo和purchaseRequestNo已存在
```

**修改文件**：
- `MaterialRequestVo.java` - 删除嵌套字段，添加名称字段
- `MaterialRequestConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 3. ProductionContractVo（3个嵌套）

**当前嵌套字段**：
- `FactoryVo factory` → 删除
- `CustomerVo customer` → 删除
- `FactoryVo paymentFactory` → 删除

**需要添加字段**：
```java
// 已有ID字段：productionFactoryId, customerId, paymentFactoryId
// 需要添加名称字段：
private String productionFactoryName;
private String customerName;
private String paymentFactoryName;
```

**修改文件**：
- `ProductionContractVo.java` - 删除嵌套字段，添加名称字段
- `ProductionContractConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

### 🟡 P1 - 中度违规（3个）

#### 4. StockTransferOrderVo（2个嵌套）

**当前嵌套字段**：
- `FactoryVo originalFactory` → 删除
- `FactoryVo receiveFactory` → 删除

**需要添加字段**：
```java
// 没有ID字段，需要添加：
private Long originalFactoryId;
private String originalFactoryName;
private Long receiveFactoryId;
private String receiveFactoryName;
```

**修改文件**：
- `StockTransferOrderVo.java` - 删除嵌套字段，添加ID和名称字段
- `StockTransferOrderConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 5. MaterialBatchVo（2个嵌套）

**当前嵌套字段**：
- `MaterialVo material` → 删除
- `SupplierVo supplier` → 删除

**需要添加字段**：
```java
// 已有ID字段：materialId, supplierId
// 需要添加名称字段：
private String materialCode;
private String materialName;
private String supplierName;
```

**修改文件**：
- `MaterialBatchVo.java` - 删除嵌套字段，添加名称字段
- `MaterialBatchConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 6. DeliveryBookingVo（2个嵌套）

**当前嵌套字段**：
- `CompanyVo buyer` → 删除
- `CompanyVo seller` → 删除

**需要添加字段**：
```java
// 已有ID字段：buyerId, sellerId
// 需要添加名称字段：
private String buyerName;
private String sellerName;
```

**修改文件**：
- `DeliveryBookingVo.java` - 删除嵌套字段，添加名称字段
- `DeliveryBookingConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

### 🟢 P2 - 轻度违规（7个）

#### 7. StyleVo（1个嵌套）

**当前嵌套字段**：
- `SysFileVo styleImageFile` → 删除

**需要添加字段**：
```java
// 已有ID字段：styleImageFileId
// 添加URL字段（可选，根据前端需求）：
private String styleImageUrl;
```

**修改文件**：
- `StyleVo.java` - 删除嵌套字段
- `StyleConverter.java` - 修改转换逻辑（如需要）
- 前端文件 - 修改字段访问路径（如需要）

---

#### 8-10. BulkTechnicVo、BulkQuotationVo、BulkBudgetVo（各1个嵌套）

**当前嵌套字段**：
- `StyleVo style` → 删除

**需要添加字段**：
```java
// 已有ID字段：styleId
// 需要添加名称字段：
private String styleNo;
private String styleName;
```

**修改文件**：
- `BulkTechnicVo.java` - 删除嵌套字段，添加名称字段
- `BulkTechnicConverter.java` - 修改转换逻辑
- `BulkQuotationVo.java` - 删除嵌套字段，添加名称字段
- `BulkQuotationConverter.java` - 修改转换逻辑
- `BulkBudgetVo.java` - 删除嵌套字段，添加名称字段
- `BulkBudgetConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 11. ProductionScheduleVo（1个嵌套）

**当前嵌套字段**：
- `FactoryVo factory` → 删除

**需要添加字段**：
```java
// 已有ID字段：factoryId
// 需要添加名称字段：
private String factoryName;
```

**修改文件**：
- `ProductionScheduleVo.java` - 删除嵌套字段，添加名称字段
- `ProductionScheduleConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 12. PurchaseOrderVo（1个嵌套）

**当前嵌套字段**：
- `CompanyVo company` → 删除

**需要添加字段**：
```java
// 已有ID字段：companyId
// 需要添加名称字段：
private String companyName;
```

**修改文件**：
- `PurchaseOrderVo.java` - 删除嵌套字段，添加名称字段
- `PurchaseOrderConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

#### 13. BulkOrderScheduleVo（1个嵌套）

**当前嵌套字段**：
- `FactoryVo factory` → 删除

**需要添加字段**：
```java
// 已有ID字段：factoryId
// 需要添加名称字段：
private String factoryName;
```

**修改文件**：
- `BulkOrderScheduleVo.java` - 删除嵌套字段，添加名称字段
- `BulkOrderConverter.java` - 修改转换逻辑
- 前端文件 - 修改字段访问路径（如需要）

---

## 🔧 实施步骤

### 阶段1：P0重度违规（第1天）

1. **ProductionMaterialRequestVo**
   - [ ] 修改VO类：删除嵌套字段，添加名称字段
   - [ ] 修改Converter：添加名称字段映射逻辑
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

2. **MaterialRequestVo**
   - [ ] 修改VO类：删除嵌套字段，添加名称字段
   - [ ] 修改Converter：添加名称字段映射逻辑
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

3. **ProductionContractVo**
   - [ ] 修改VO类：删除嵌套字段，添加名称字段
   - [ ] 修改Converter：添加名称字段映射逻辑
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

### 阶段2：P1中度违规（第2天上午）

4. **StockTransferOrderVo**
   - [ ] 修改VO类：删除嵌套字段，添加ID和名称字段
   - [ ] 修改Converter：添加ID和名称字段映射逻辑
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

5. **MaterialBatchVo**
   - [ ] 修改VO类：删除嵌套字段，添加名称字段
   - [ ] 修改Converter：添加名称字段映射逻辑
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

6. **DeliveryBookingVo**
   - [ ] 修改VO类：删除嵌套字段，添加名称字段
   - [ ] 修改Converter：添加名称字段映射逻辑
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

### 阶段3：P2轻度违规（第2天下午）

7-13. **轻度违规VO**
   - [ ] StyleVo：删除嵌套字段
   - [ ] BulkTechnicVo：删除嵌套字段，添加名称字段
   - [ ] BulkQuotationVo：删除嵌套字段，添加名称字段
   - [ ] BulkBudgetVo：删除嵌套字段，添加名称字段
   - [ ] ProductionScheduleVo：删除嵌套字段，添加名称字段
   - [ ] PurchaseOrderVo：删除嵌套字段，添加名称字段
   - [ ] BulkOrderScheduleVo：删除嵌套字段，添加名称字段
   - [ ] 修改对应的Converter
   - [ ] 编译测试：确保后端编译通过
   - [ ] 前端适配：修改字段访问路径

### 阶段4：验证和清理（第3天）

1. **全面测试**
   - [ ] 后端单元测试：确保所有测试通过
   - [ ] 后端集成测试：确保API正常工作
   - [ ] 前端功能测试：确保页面显示正常

2. **代码清理**
   - [ ] 删除不再使用的嵌套VO字段
   - [ ] 清理Converter中的冗余代码
   - [ ] 更新API文档（如有需要）

3. **文档更新**
   - [ ] 删除待办文档：`/Users/wangzc/codes_motives/motives-erp/dev/待办/VO嵌套违规统计.md`
   - [ ] 更新相关技术文档（如有需要）

---

## 📝 Converter修改示例

### 示例：ProductionMaterialRequestConverter

**修改前**：
```java
// 使用ModelMapper自动映射嵌套对象
var dto = modelMapper.map(request, ProductionMaterialRequestDto.class);
```

**修改后**：
```java
var dto = modelMapper.map(request, ProductionMaterialRequestDto.class);

// 手动设置名称字段
if (request.getFactory() != null) {
    dto.setFactoryName(request.getFactory().getName());
}
if (request.getMaterial() != null) {
    dto.setMaterialCode(request.getMaterial().getCode());
    dto.setMaterialName(request.getMaterial().getName());
}
if (request.getSupplier() != null) {
    dto.setSupplierName(request.getSupplier().getName());
}
if (request.getCustomer() != null) {
    dto.setCustomerName(request.getCustomer().getName());
}
if (request.getStyle() != null) {
    dto.setStyleNo(request.getStyle().getStyleNo());
    dto.setStyleName(request.getStyle().getStyleName());
}
if (request.getBulkMaterial() != null) {
    dto.setBulkMaterialCode(request.getBulkMaterial().getCode());
}
```

---

## ⚠️ 注意事项

1. **前端兼容性**：修改VO字段后，前端需要同步修改字段访问路径
   - 例如：`vo.factory.name` → `vo.factoryName`

2. **批量查询优化**：对于列表查询，需要避免N+1问题
   - 使用`findAllById`批量查询关联实体
   - 使用Map缓存避免重复查询

3. **测试覆盖**：确保修改后的代码有充分的测试覆盖
   - 单元测试：测试Converter的转换逻辑
   - 集成测试：测试API的返回数据

4. **API文档更新**：如果使用Swagger，需要更新字段描述

---

## 📊 进度跟踪

| 序号 | VO类 | 优先级 | 状态 | 完成时间 |
|------|------|--------|------|---------|
| 1 | ProductionMaterialRequestVo | P0 | ⏳ 待开始 | - |
| 2 | MaterialRequestVo | P0 | ⏳ 待开始 | - |
| 3 | ProductionContractVo | P0 | ⏳ 待开始 | - |
| 4 | StockTransferOrderVo | P1 | ⏳ 待开始 | - |
| 5 | MaterialBatchVo | P1 | ⏳ 待开始 | - |
| 6 | DeliveryBookingVo | P1 | ⏳ 待开始 | - |
| 7 | StyleVo | P2 | ⏳ 待开始 | - |
| 8 | BulkTechnicVo | P2 | ⏳ 待开始 | - |
| 9 | BulkQuotationVo | P2 | ⏳ 待开始 | - |
| 10 | BulkBudgetVo | P2 | ⏳ 待开始 | - |
| 11 | ProductionScheduleVo | P2 | ⏳ 待开始 | - |
| 12 | PurchaseOrderVo | P2 | ⏳ 待开始 | - |
| 13 | BulkOrderScheduleVo | P2 | ⏳ 待开始 | - |

---

## ✅ 完成标准

1. 所有13个VO的嵌套字段已删除
2. 所有VO已添加必要的名称字段
3. 所有Converter已更新转换逻辑
4. 后端编译通过，所有测试通过
5. 前端功能正常，无字段访问错误
6. 待办文档已删除

---

**计划创建时间**：2026-05-02  
**预计完成时间**：2026-05-04  
**负责人**：开发团队
