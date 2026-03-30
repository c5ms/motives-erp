# ModelMapper 替换为 Hutool BeanUtil 技术方案

## 1. 现状分析

### 1.1 依赖情况

**当前依赖 (pom.xml)：**
```xml
<dependency>
    <groupId>org.modelmapper</groupId>
    <artifactId>modelmapper</artifactId>
</dependency>
<dependency>
    <groupId>org.modelmapper.extensions</groupId>
    <artifactId>modelmapper-spring</artifactId>
</dependency>
<dependency>
    <groupId>cn.hutool</groupId>
    <artifactId>hutool-all</artifactId>
</dependency>
```

**使用统计：**
- ModelMapper 使用处：约 123 处
- 主要使用位置：`application/converter/` 目录下 56 个 Converter 类
- 其他使用位置：Service 层、配置类

### 1.2 ModelMapper 配置

**当前配置 (MotivesConfigure.java:70-80)：**
```java
@Bean
ModelMapper modelMapper() {
    ModelMapper modelMapper = new ModelMapper();
    modelMapper.getConfiguration()
        .setAmbiguityIgnored(true)                    // 忽略歧义
        .setFieldMatchingEnabled(false)               // 禁用字段匹配
        .setImplicitMappingEnabled(true)              // 启用隐式映射
        .setMethodAccessLevel(AccessLevel.PRIVATE)    // 方法访问级别
        .setFieldAccessLevel(AccessLevel.PRIVATE)     // 字段访问级别
        .setMatchingStrategy(MatchingStrategies.STANDARD);
    return modelMapper;
}
```

### 1.3 当前使用模式分析

通过分析 converter 目录，发现 4 种主要使用模式：

**模式 1：简单对象转换 (约 60%)**
```java
// CustomerConverter.java
customerDto = modelMapper.map(customer, CustomerDto.class);
```

**模式 2：链式设置转换 (约 25%)**
```java
// MaterialPurchaseOrderConverter.java
return modelMapper.map(order, MaterialPurchaseOrderDto.class)
    .setCustomerId(...)
    .setCustomer(...)
    .setItems(...);
```

**模式 3：List 子项转换 (约 10%)**
```java
// MaterialDevOrderConverter.java
private List<MaterialDevRequirementDto> toRequirementDtos(List<MaterialDevRequirement> requirements) {
    return requirements.stream().map(this::toRequirementDto).toList();
}
```

**模式 4：混合模式 (约 5%)**
```java
// BulkOrderConverter.java - 已部分迁移到 BeanUtil
var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class, BulkOrder.Fields.items);
dto.setTakingFactory(Optional.ofNullable(...).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
```

### 1.4 已有 Hutool BeanUtil 使用示例

**MaterialPurchaseReceiptConverter.java** 已完全使用 BeanUtil：
```java
var dto = BeanUtil.copyProperties(receipt, MaterialPurchaseReceiptDto.class,
    MaterialPurchaseReceipt.Fields.items, MaterialPurchaseReceipt.Fields.contract);
dto.setSupplier(Optional.ofNullable(receipt.getSupplier())
    .map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
dto.setItems(CollectionUtil.emptyIfNull(receipt.getItems())
    .stream().map(itemConverter::toDto).toList());
```

**BulkOrderConverter.java** 已部分迁移：
```java
var dto = BeanUtil.copyProperties(bulkOrder, BulkOrderDto.class, BulkOrder.Fields.items);
// 但仍有：modelMapper.map(f, FactoryVo.class)
```

## 2. 技术差异对比

### 2.1 API 对比

| 场景 | ModelMapper | Hutool BeanUtil | 备注 |
|------|-------------|-----------------|------|
| 简单转换 | `modelMapper.map(src, Target.class)` | `BeanUtil.copyProperties(src, Target.class)` | 等效 |
| 带忽略字段 | 需配置或 TypeMap | `BeanUtil.copyProperties(src, Target.class, "ignore1", "ignore2")` | Hutool 更简洁 |
| List 转换 | `modelMapper.map(list, TypeToken)` | `BeanUtil.copyToList(list, Target.class)` | Hutool 更直观 |
| 链式调用 | 支持 (返回对象) | 不支持 (返回新对象需重新赋值) | 需调整写法 |

### 2.2 配置差异

**ModelMapper：**
- 需要配置 Bean
- 支持复杂映射策略
- 支持全局 TypeMap

**Hutool BeanUtil：**
- 无配置类
- 支持编辑器 (ConverterRegistry)
- 支持自定义 CopyOptions

## 3. 深度分析：BeanUtil 实际能力

### 3.1 关键发现

经过重新分析代码，发现 **Hutool BeanUtil 可以无缝处理大部分嵌套对象转换场景**：

**ModelMapper 写法：**
```java
.setCustomer(Optional.ofNullable(order.getCustomer())
    .map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
```

**等效 BeanUtil 写法（保持原逻辑）：**
```java
.setCustomer(Optional.ofNullable(order.getCustomer())
    .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null))
```

**结论：**
- ✅ **嵌套 Vo 对象转换**：`BeanUtil.copyProperties(entity, Vo.class)` 完全等效于 `modelMapper.map(entity, Vo.class)`
- ⚠️ **xxxId 字段仍需手动处理**：Entity 中有 `customer` 对象，DTO 需要 `customerId`，这需要显式设置
- ✅ **子列表转换**：保持 `stream().map(...).toList()` 模式，只需替换内部转换方法

### 3.2 真正需要手动处理的只有

1. **xxxId 字段赋值**（Entity 对象 → DTO ID）
   ```java
   dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
   ```

2. **链式调用改分步**（如果原代码使用链式）
   ```java
   // Before
   return modelMapper.map(order, Dto.class).setXxx(...).setYyy(...);
   
   // After
   var dto = BeanUtil.copyProperties(order, Dto.class);
   dto.setXxx(...);
   dto.setYyy(...);
   return dto;
   ```

3. **添加 Hutool import**
   ```java
   import cn.hutool.core.bean.BeanUtil;
   ```

### 3.3 迁移简化公式

**绝大多数 Converter 遵循此模式：**

```java
public XxxDto toDto(XxxEntity entity) {
    if (entity == null) return null;
    
    // 1. 基础属性复制（BeanUtil 替代 ModelMapper）
    var dto = BeanUtil.copyProperties(entity, XxxDto.class, XxxEntity.Fields.items);
    
    // 2. 设置 xxxId 字段（仍需手动）
    dto.setCustomerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null);
    dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
    
    // 3. 设置嵌套 Vo（BeanUtil 替代 ModelMapper）
    dto.setCustomer(Optional.ofNullable(entity.getCustomer())
        .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
    dto.setSupplier(Optional.ofNullable(entity.getSupplier())
        .map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
    
    // 4. 子列表（stream 模式不变，内部替换）
    dto.setItems(CollectionUtil.emptyIfNull(entity.getItems())
        .stream().map(this::toItemDto).toList());
    
    return dto;
}
```

## 4. Converter 依赖规则

### 4.1 规则定义

| 规则 | 说明 | 示例 |
|------|------|------|
| ✅ 允许 | 聚合根 → 子实体（单向） | `MaterialPurchaseReceiptConverter` → `MaterialPurchaseReceiptItemConverter` |
| ❌ 禁止 | 子实体 → 父实体 | 禁止 `ItemConverter` 依赖 `ReceiptConverter` |
| ❌ 禁止 | 跨聚合根直接依赖 | 禁止 `SettlementConverter` 直接依赖 `ReceiptItemConverter` |
| ✅ 允许 | 通过 ID 查询跨聚合根 | `StockCollateOrderConverter` 通过 `stockRepository.findById()` 查询后调用 `StockConverter` |

### 4.2 迁移前依赖检查

迁移前需检查：
1. 是否存在跨聚合根直接依赖 → 内联转换逻辑
2. 是否存在无用依赖 → 删除
3. 是否存在子→父依赖 → 重构

### 4.3 已知合规依赖

以下依赖符合规则：
- `MaterialPurchaseReceiptConverter` → `MaterialPurchaseReceiptItemConverter`
- `MaterialPurchaseReceiptItemConverter` → `MaterialPurchaseReceiptDistributionConverter`
- `StockCollateOrderConverter` → `StockConverter`（通过 ID 查询）

### 4.4 待修复依赖

| 文件 | 问题 | 修复方案 |
|------|------|----------|
| `ProductionScheduleConverter.java` | 无用依赖 `ProductionContractConverter` | 删除依赖 |
| `MaterialPurchaseSettlementConverter.java` | 跨聚合根依赖 `MaterialPurchaseReceiptItemConverter` | 内联 items 转换逻辑 |
| `MaterialPurchaseSettlementConverter.java` | 跨聚合根依赖 `MaterialPurchaseContractFeeConverter` | 内联 contractFees 转换逻辑 |

## 5. 迁移方案

### 5.1 迁移策略

**分阶段进行：**
1. **第1阶段**：Converter 类迁移 (低风险，高价值)
2. **第2阶段**：Service 层迁移
3. **第3阶段**：移除 ModelMapper 依赖

### 5.2 Converter 迁移规则

#### 规则 1：简单对象转换

**Before:**
```java
return modelMapper.map(customer, CustomerDto.class);
```

**After:**
```java
return BeanUtil.copyProperties(customer, CustomerDto.class);
```

#### 规则 2：链式设置转换

**Before:**
```java
return modelMapper.map(order, MaterialPurchaseOrderDto.class)
    .setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null)
    .setCustomer(Optional.ofNullable(order.getCustomer())
        .map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null));
```

**After:**
```java
var dto = BeanUtil.copyProperties(order, MaterialPurchaseOrderDto.class);
dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
dto.setCustomer(Optional.ofNullable(order.getCustomer())
    .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
return dto;
```

#### 规则 3：带忽略字段

**Before:**
```java
// ModelMapper 需提前配置 TypeMap 或全局设置
dto = modelMapper.map(entity, Dto.class);
```

**After:**
```java
// Hutool 直接在调用时指定
dto = BeanUtil.copyProperties(entity, Dto.class, "items", "entries");
```

#### 规则 4：List 批量转换

**Before:**
```java
List<Target> targets = modelMapper.map(sources, new TypeToken<List<Target>>(){}.getType());
```

**After:**
```java
List<Target> targets = BeanUtil.copyToList(sources, Target.class);
```

### 5.3 迁移示例

**完整迁移示例 - CustomerConverter：**

```java
@Component
@RequiredArgsConstructor
public class CustomerConverter {

    // 删除: private final ModelMapper modelMapper;

    public CustomerDto toDto(Customer customer) {
        if (customer == null) return null;
        // 修改: modelMapper.map(customer, CustomerDto.class)
        return BeanUtil.copyProperties(customer, CustomerDto.class);
    }

}
```

**完整迁移示例 - MaterialPurchaseOrderConverter：**

```java
@Component
@RequiredArgsConstructor
public class MaterialPurchaseOrderConverter {

    // 删除: private final ModelMapper modelMapper;

    public MaterialPurchaseOrderDto toDto(MaterialPurchaseOrder order) {
        if (order == null) return null;

        // 提取变量，链式改为分步设置
        SasNptsEmlHeadVo planEmlHeadVo = null;
        Long planEmlHeadId = null;
        if (order.getPlanEmlHead() != null) {
            planEmlHeadId = order.getPlanEmlHead().getId();
            var vo = new SasNptsEmlHeadVo();
            vo.setId(order.getPlanEmlHead().getId());
            vo.setEmlNo(order.getPlanEmlHead().getEmlNo());
            vo.setEmlType(order.getPlanEmlHead().getEmlType());
            vo.setBizopEtpsNm(order.getPlanEmlHead().getBizopEtpsNm());
            planEmlHeadVo = vo;
        }

        // 修改: modelMapper.map(order, MaterialPurchaseOrderDto.class)
        var dto = BeanUtil.copyProperties(order, MaterialPurchaseOrderDto.class);
        
        // 链式改为分步设置
        dto.setCustomerId(order.getCustomer() != null ? order.getCustomer().getId() : null);
        dto.setCustomer(Optional.ofNullable(order.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));
        dto.setStyleId(order.getStyle() != null ? order.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(order.getStyle())
            .map(s -> BeanUtil.copyProperties(s, StyleVo.class)).orElse(null));
        dto.setPlanFactoryId(order.getPlanFactory() != null ? order.getPlanFactory().getId() : null);
        dto.setPlanFactory(Optional.ofNullable(order.getPlanFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));
        dto.setPlanEmlHeadId(planEmlHeadId);
        dto.setPlanEmlHead(planEmlHeadVo);
        dto.setItems(toItemDtos(order.getItems()));
        
        return dto;
    }

    private List<MaterialPurchaseOrderItemDto> toItemDtos(List<MaterialPurchaseOrderItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public MaterialPurchaseOrderItemDto toItemDto(MaterialPurchaseOrderItem item) {
        if (item == null) return null;
        // 修改: modelMapper.map(item, MaterialPurchaseOrderItemDto.class)
        var dto = BeanUtil.copyProperties(item, MaterialPurchaseOrderItemDto.class);
        dto.setMaterialId(item.getMaterial() != null ? item.getMaterial().getId() : null);
        dto.setMaterial(Optional.ofNullable(item.getMaterial())
            .map(m -> BeanUtil.copyProperties(m, MaterialVo.class)).orElse(null));
        dto.setSupplierId(item.getSupplier() != null ? item.getSupplier().getId() : null);
        dto.setSupplier(Optional.ofNullable(item.getSupplier())
            .map(s -> BeanUtil.copyProperties(s, SupplierVo.class)).orElse(null));
        return dto;
    }

}
```

## 6. 迁移步骤

### 步骤 1：准备阶段

1. 确认 Hutool 版本支持 BeanUtil (当前已依赖 hutool-all)
2. 创建迁移检查清单
3. 准备自动化替换脚本

### 步骤 2：批量迁移 Converter

**自动化替换脚本 (供参考)：**

```bash
# 1. 替换简单对象转换
find . -name "*.java" -exec sed -i 's/modelMapper\.map(\([^,]*\), \([^)]*\)\.class)/BeanUtil.copyProperties(\1, \2.class)/g' {} +

# 2. 删除 ModelMapper 注入
find . -name "*.java" -exec sed -i '/private final ModelMapper modelMapper;/d' {} +
find . -name "*.java" -exec sed -i 's/, ModelMapper modelMapper//g' {} +
find . -name "*.java" -exec sed -i '/import org.modelmapper.ModelMapper;/d' {} +

# 3. 添加 Hutool 导入 (如不存在)
find . -name "*.java" -exec sed -i '/^package /a\\nimport cn.hutool.core.bean.BeanUtil;' {} +
```

**注意：** 自动化脚本只能处理简单情况，复杂链式调用需手动调整。

### 步骤 3：手动修复复杂场景

需要手动处理的场景：
1. 链式调用转换为分步设置
2. 带忽略字段的转换
3. List 转换（stream().map() 已普遍使用，无需特别处理）

### 步骤 4：Service 层迁移

检查并迁移 Service 层中的 ModelMapper 使用：
- SampleUsageService.java
- StyleService.java

### 步骤 5：移除配置和依赖

1. 删除 MotivesConfigure.java 中的 modelMapper() Bean
2. 从 pom.xml 移除 modelmapper 和 modelmapper-spring 依赖
3. 清理 imports

## 7. 风险与注意事项

### 7.1 潜在风险

| 风险点 | 说明 | 应对措施 |
|--------|------|----------|
| 字段映射差异 | ModelMapper 和 BeanUtil 字段映射策略略有不同 | 迁移后全面测试 |
| 空值处理 | BeanUtil 默认复制 null 值 | 检查是否需要忽略 null |
| 类型转换 | 复杂类型自动转换可能有差异 | 重点测试 BigDecimal、Date 等 |
| 循环依赖 | 实体间循环引用可能导致问题 | 使用 ignore 字段排除 |

### 7.2 测试策略

1. **单元测试**：为每个 Converter 编写单元测试
2. **集成测试**：重点测试列表查询和详情查询
3. **边界测试**：测试 null、空列表、嵌套对象等边界情况

### 7.3 回滚方案

1. 迁移按文件提交，便于回滚
2. 保留 ModelMapper 配置类直到全部验证完成
3. 使用 Git 分支进行迁移开发

## 8. 收益分析

### 8.1 技术优势

1. **减少依赖**：移除 2 个外部依赖 (modelmapper + modelmapper-spring)
2. **统一工具**：Hutool 已成为项目标准工具类
3. **性能提升**：BeanUtil 在简单场景下性能更优
4. **维护简化**：统一使用 Hutool，降低学习成本

### 8.2 代码风格统一

```java
// 迁移前 - 两种风格并存
modelMapper.map(entity, Dto.class)  // ModelMapper
BeanUtil.copyProperties(entity, Dto.class)  // Hutool

// 迁移后 - 统一风格
BeanUtil.copyProperties(entity, Dto.class)
BeanUtil.copyToList(entities, Dto.class)
```

## 9. 时间安排

| 阶段 | 任务 | 预计时间 |
|------|------|----------|
| 第1周 | Converter 类迁移 (56个) | 3-4 天 |
| 第2周 | Service 层迁移 + 测试修复 | 3-4 天 |
| 第3周 | 移除依赖 + 全面测试 | 2-3 天 |

**总计：2-3 周**

## 10. AI 自主执行 TODO 方案（分批次迁移）

### 10.1 批次划分策略

为提高效率和便于验证，将 56 个 Converter 按业务模块划分为 8 个批次，每批次 6-8 个文件。

### 10.2 通用迁移指令模板

**每个批次的执行指令：**

```
请执行 ModelMapper 到 Hutool BeanUtil 迁移第 {批次号} 批次：

**目标文件：**
{文件列表}

**迁移步骤：**
1. 读取每个文件的完整内容
2. 执行以下替换：
   - 删除 `import org.modelmapper.ModelMapper;`
   - 添加 `import cn.hutool.core.bean.BeanUtil;`（如果不存在）
   - 删除 `private final ModelMapper modelMapper;` 字段
   - 删除构造参数中的 `ModelMapper modelMapper`
   - 将 `modelMapper.map(source, Target.class)` 替换为 `BeanUtil.copyProperties(source, Target.class)`
   - 链式调用 `.setXxx(...)` 改为分步：`var dto = BeanUtil.copyProperties(...); dto.setXxx(...); return dto;`

3. 保留以下代码不变：
   - xxxId 字段的设置逻辑（如 `dto.setCustomerId(...)`）
   - stream().map() 的列表转换逻辑（只替换内部的 modelMapper.map）
   - 其他业务逻辑

4. 完成后对每个文件进行语法检查
5. 输出每个文件的修改摘要

**验证清单：**
- [ ] 文件能编译通过
- [ ] ModelMapper 引用已完全移除
- [ ] Hutool BeanUtil 正确导入和使用
```

### 10.3 批次详细清单

#### 批次 1：基础数据模块（7个文件）
**优先级：** 高（简单，用于验证方案）
**文件：**
- [ ] CustomerConverter.java
- [ ] SupplierConverter.java
- [ ] FactoryConverter.java
- [ ] WarehouseConverter.java
- [ ] ThirdCompanyConverter.java
- [ ] CompanyConverter.java
- [ ] ForwarderConverter.java

**预期工作量：** 20-30 分钟
**验证点：** 简单 Converter 迁移模式确认

---

#### 批次 2：物料基础模块（7个文件）
**优先级：** 高
**文件：**
- [ ] MaterialConverter.java
- [ ] MaterialTypeConverter.java
- [ ] BulkMaterialConverter.java
- [ ] BulkBomConverter.java
- [ ] StyleConverter.java
- [ ] SysFileConverter.java
- [ ] ClauseConverter.java

**预期工作量：** 30-40 分钟

---

#### 批次 3：采购订单模块（7个文件）
**优先级：** 高
**文件：**
- [ ] MaterialPurchaseOrderConverter.java
- [ ] MaterialPurchaseContractConverter.java
- [ ] MaterialPurchaseScheduleConverter.java
- [ ] MaterialDevOrderConverter.java
- [ ] MaterialSampleOrderConverter.java
- [ ] MaterialRegisterOrderConverter.java
- [ ] MaterialRequestConverter.java

**预期工作量：** 40-50 分钟
**注意：** 包含较多嵌套对象转换

---

#### 批次 4：采购执行模块（7个文件）
**优先级：** 中
**文件：**
- [x] MaterialPurchaseReceiptConverter.java (已迁移 ✅)
- [x] MaterialPurchaseReceiptItemConverter.java (已迁移 ✅)
- [x] MaterialPurchaseReceiptDistributionConverter.java (已迁移 ✅)
- [ ] MaterialPurchaseShipmentConverter.java
- [ ] MaterialTransferConverter.java
- [ ] BulkShipmentConverter.java
- [ ] InvoiceConverter.java

**预期工作量：** 40-50 分钟

---

#### 批次 5：生产模块（7个文件）
**优先级：** 中
**文件：**
- [ ] ProductionScheduleConverter.java
- [ ] ProductionContractConverter.java
- [ ] ProductionReportConverter.java
- [ ] ProductionTransferConverter.java
- [ ] ProductionMaterialRequestConverter.java
- [ ] ProductionMaterialReturnConverter.java
- [ ] ProductionSettlementRequestConverter.java

**预期工作量：** 40-50 分钟

---

#### 批次 6：销售/样衣模块（7个文件）
**优先级：** 中
**文件：**
- [ ] BulkOrderConverter.java (部分迁移)
- [ ] BulkQuotationConverter.java
- [ ] BulkBudgetConverter.java
- [ ] BulkTechnicConverter.java
- [ ] SampleOrderConverter.java
- [ ] SampleOrderReceiptConverter.java
- [ ] SampleOrderDeliveryConverter.java

**预期工作量：** 40-50 分钟

---

#### 批次 7：样衣生产模块（7个文件）
**优先级：** 中
**文件：**
- [ ] SampleProductionScheduleConverter.java
- [ ] SampleProductionReportConverter.java
- [ ] SampleUsageConverter.java
- [ ] PurchaseApprovalConverter.java
- [ ] StockConverter.java
- [ ] StockTransactionConverter.java
- [ ] StockTransferOrderConverter.java

**预期工作量：** 40-50 分钟

---

#### 批次 8：报关/物流/其他模块（7个文件）
**优先级：** 低
**文件：**
- [ ] CusExpRequestConverter.java
- [ ] CusExpDecConverter.java
- [ ] SasNptsEmlConverter.java
- [ ] SasInvtHeadConverter.java
- [ ] DeliveryRequestConverter.java
- [ ] DeliveryBookingConverter.java
- [ ] DeliveryBookingFileConverter.java
- [ ] DeliverySettlementRequestConverter.java
- [ ] LogisticsBillRequestConverter.java
- [ ] StockCollateOrderConverter.java
- [ ] PurchaseSettlementRequestConverter.java
- [ ] InvoiceMatchRequestConverter.java
- [ ] MaterialPurchaseSettlementConverter.java
- [ ] BillFeeConverter.java
- [ ] DingUserConvertor.java
- [ ] DingDeptConvertor.java
- [ ] BizDictConverter.java
- [ ] RoleConverter.java
- [ ] CommentConverter.java

**预期工作量：** 60-80 分钟
**注意：** 批次 8 包含 19 个文件，建议分成两个子批次执行

---

### 10.4 Service 层迁移（批次 9）
**文件：**
- [ ] SampleUsageService.java
- [ ] StyleService.java

**预期工作量：** 20 分钟

---

### 10.5 配置清理（批次 10）
**文件：**
- [ ] MotivesConfigure.java（移除 modelMapper Bean）
- [ ] pom.xml（移除 modelmapper 依赖）

**预期工作量：** 10 分钟

---

### 10.6 总体时间估算

| 阶段 | 批次 | 文件数 | 预估时间 |
|------|------|--------|----------|
| Converter 迁移 | 1-8 | 56 | 5-6 小时 |
| Service 迁移 | 9 | 2 | 20 分钟 |
| 配置清理 | 10 | 2 | 10 分钟 |
| **总计** | - | **60** | **6-7 小时** |

**建议执行节奏：**
- 每完成 2 个批次运行一次测试
- 每完成 4 个批次提交一次代码
- 分 2-3 天完成全部迁移

---

## 11. 迁移检查清单（更新版）

### 文件清单

**Converter 目录 (56个文件)：**
- [ ] MaterialPurchaseSettlementConverter.java
- [ ] PurchaseSettlementRequestConverter.java
- [ ] InvoiceMatchRequestConverter.java
- [ ] InvoiceConverter.java
- [ ] MaterialPurchaseShipmentConverter.java
- [ ] BulkShipmentConverter.java
- [x] MaterialPurchaseReceiptConverter.java (已迁移 ✅)
- [ ] MaterialDevOrderConverter.java
- [ ] ProductionMaterialRequestConverter.java
- [x] MaterialPurchaseReceiptItemConverter.java (已迁移 ✅)
- [x] MaterialPurchaseReceiptDistributionConverter.java (已迁移 ✅)
- [ ] MaterialPurchaseContractConverter.java (部分迁移)
- [ ] ProductionScheduleConverter.java
- [ ] MaterialPurchaseScheduleConverter.java
- [ ] MaterialPurchaseOrderConverter.java
- [ ] LogisticsBillRequestConverter.java
- [ ] DeliveryRequestConverter.java
- [ ] DeliveryBookingFileConverter.java
- [ ] DeliveryBookingConverter.java
- [ ] CompanyConverter.java
- [ ] BillFeeConverter.java
- [ ] StockTransactionConverter.java
- [ ] StockConverter.java
- [ ] ProductionTransferConverter.java
- [ ] ProductionSettlementRequestConverter.java
- [ ] ProductionMaterialReturnConverter.java
- [ ] StyleConverter.java
- [ ] StockTransferOrderConverter.java
- [ ] StockCollateOrderConverter.java
- [ ] MaterialTransferConverter.java
- [ ] MaterialRequestConverter.java
- [ ] BulkMaterialConverter.java
- [ ] BulkBomConverter.java
- [ ] ProductionContractConverter.java
- [ ] SasNptsEmlConverter.java
- [ ] SasInvtHeadConverter.java
- [ ] CusExpRequestConverter.java
- [ ] CusExpDecConverter.java
- [ ] ProductionReportConverter.java
- [ ] BulkOrderConverter.java (部分迁移)
- [ ] PurchaseApprovalConverter.java
- [ ] MaterialRegisterOrderConverter.java
- [ ] DeliverySettlementRequestConverter.java
- [ ] MaterialSampleOrderConverter.java
- [ ] BulkTechnicConverter.java
- [ ] BulkQuotationConverter.java
- [ ] BulkBudgetConverter.java
- [ ] CustomerConverter.java
- [ ] WarehouseConverter.java
- [ ] ThirdCompanyConverter.java
- [ ] SysFileConverter.java
- [ ] SupplierConverter.java
- [ ] SampleUsageConverter.java
- [ ] SampleProductionScheduleConverter.java
- [ ] SampleProductionReportConverter.java
- [ ] SampleOrderReceiptConverter.java
- [ ] SampleOrderDeliveryConverter.java
- [ ] SampleOrderConverter.java
- [ ] MaterialTypeConverter.java
- [ ] MaterialConverter.java
- [ ] ForwarderConverter.java
- [ ] FactoryConverter.java
- [ ] DingUserConvertor.java
- [ ] DingDeptConvertor.java
- [ ] ClauseConverter.java
- [ ] BizDictConverter.java
- [ ] RoleConverter.java
- [ ] CommentConverter.java

**Service 层：**
- [ ] SampleUsageService.java
- [ ] StyleService.java

**配置类：**
- [ ] MotivesConfigure.java (移除 modelMapper Bean)

**POM 依赖：**
- [ ] 移除 modelmapper
- [ ] 移除 modelmapper-spring

---

## 附录：参考文档

- [Hutool BeanUtil 文档](https://www.hutool.cn/docs/#/bean/BeanUtil)
- [ModelMapper 文档](http://modelmapper.org/)
- [项目 dto-converter.md](.agents/skills/backend-development/references/dto-converter.md)
