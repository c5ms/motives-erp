# VO 平层化重构方案

## 1. 背景与问题

### 1.1 问题发现

在代码审查中发现，`/application/model/vo/` 目录下存在大量 VO 嵌套其他 VO 的现象，违反了 `dev-backend/SKILL.md` 中的核心禁止规则：

> **禁止 VO 嵌套**：VO 必须是平层结构，不能嵌套其他 VO 对象

### 1.2 问题影响

VO 嵌套带来的问题：

1. **性能问题**：可能导致循环引用、序列化性能下降
2. **维护成本高**：修改嵌套 VO 需要同步修改所有引用它的 VO
3. **职责不清**：VO 应该是简单的值对象，嵌套使得职责复杂化
4. **序列化风险**：Jackson 序列化嵌套对象可能出现栈溢出或无限递归

### 1.3 违规统计

共发现 **11 个 VO 类**存在嵌套违规，涉及 **28 处嵌套字段**。

## 2. 影响范围分析

### 2.1 违规 VO 清单

#### 重度违规（嵌套 ≥3 个 VO）

| VO 类 | 文件路径 | 嵌套字段数 |
|-------|---------|----------|
| **ProductionMaterialRequestVo** | `ProductionMaterialRequestVo.java:19-73` | 8 个 |
| **MaterialRequestVo** | `MaterialRequestVo.java:21-57` | 6 个 |
| **MaterialPurchaseContractVo** | `MaterialPurchaseContractVo.java:31-43` | 3 个 |

#### 中度违规（嵌套 2 个 VO）

| VO 类 | 文件路径 | 嵌套字段数 |
|-------|---------|----------|
| ProductionScheduleVo | `ProductionScheduleVo.java:26-32` | 2 个 |
| MaterialPurchaseReceiptItemVo | `MaterialPurchaseReceiptItemVo.java:25-31` | 2 个 |
| DeliveryBookingVo | `DeliveryBookingVo.java:29-35` | 2 个 |

#### 轻度违规（嵌套 1 个 VO）

| VO 类 | 文件路径 | 嵌套字段数 |
|-------|---------|----------|
| StyleVo | `StyleVo.java:39` | 1 个 |
| BulkOrderScheduleVo | `BulkOrderScheduleVo.java:23` | 1 个 |
| BulkBudgetVo | `BulkBudgetVo.java:22` | 1 个 |
| BulkTechnicVo | `BulkTechnicVo.java:22` | 1 个 |
| BulkQuotationVo | `BulkQuotationVo.java:23` | 1 个 |

### 2.2 嵌套关系图谱

```
ProductionMaterialRequestVo (8 层嵌套)
├── ProductionScheduleVo (又嵌套 BulkOrderVo, FactoryVo)
├── FactoryVo
├── BulkOrderVo
├── MaterialVo
├── SupplierVo
├── CustomerVo
├── StyleVo (又嵌套 SysFileVo)
└── BulkMaterialVo

MaterialRequestVo (6 层嵌套)
├── MaterialVo
├── SupplierVo
├── CustomerVo
├── StyleVo (又嵌套 SysFileVo)
├── BulkOrderVo
└── MaterialPurchaseOrderVo
```

## 3. 重构原则

### 3.1 核心原则

1. **平层化**：VO 只包含基本类型和简单对象，不嵌套其他 VO
2. **最小变更**：优先保留现有字段名，避免破坏前端接口
3. **业务语义**：字段命名体现业务含义，避免技术术语
4. **渐进重构**：优先处理重度违规，分批次实施

### 3.2 重构策略

| 原嵌套类型 | 重构策略 | 示例 |
|----------|---------|------|
| **实体基本信息** | 扁平化为 ID + 名称字段 | `SupplierVo supplier` → `Long supplierId` + `String supplierName` |
| **枚举/字典** | 扁平化为 ID + 名称 | `MaterialTypeVo type` → `Long materialTypeId` + `String materialTypeName` |
| **文件对象** | 扁平化为 URL 或 ID | `SysFileVo styleImageFile` → `String styleImageUrl` 或 `Long styleImageFileId` |

## 4. 重构方案

### 4.1 重度违规重构方案

#### 4.1.1 ProductionMaterialRequestVo

**当前结构（违规）：**
```java
public class ProductionMaterialRequestVo {
    private ProductionScheduleVo schedule;      // 违规
    private FactoryVo factory;                  // 违规
    private BulkOrderVo bulkOrder;              // 违规
    private MaterialVo material;                // 违规
    private SupplierVo supplier;                // 违规
    private CustomerVo customer;                // 违规
    private StyleVo style;                      // 违规
    private BulkMaterialVo bulkMaterial;        // 违规
}
```

**重构后（平层化）：**
```java
public class ProductionMaterialRequestVo {
    // 生产计划信息
    private Long scheduleId;
    private String scheduleNo;
    
    // 工厂信息
    private Long factoryId;
    private String factoryName;
    
    // 大货订单信息
    private Long bulkOrderId;
    private String bulkOrderNo;
    
    // 物料信息
    private Long materialId;
    private String materialCode;
    private String materialName;
    
    // 供应商信息
    private Long supplierId;
    private String supplierName;
    
    // 客户信息
    private Long customerId;
    private String customerName;
    
    // 款式信息
    private Long styleId;
    private String styleNo;
    private String styleName;
    
    // 大货物料信息
    private Long bulkMaterialId;
    private String bulkMaterialCode;
}
```

#### 4.1.2 MaterialRequestVo

**当前结构（违规）：**
```java
public class MaterialRequestVo {
    private MaterialVo material;                    // 违规
    private SupplierVo supplier;                    // 违规
    private CustomerVo customer;                     // 违规
    private StyleVo style;                          // 违规
    private BulkOrderVo bulkOrder;                  // 违规
    private MaterialPurchaseOrderVo purchaseOrder;  // 违规
}
```

**重构后（平层化）：**
```java
public class MaterialRequestVo {
    // 物料信息
    private Long materialId;
    private String materialCode;
    private String materialName;
    
    // 供应商信息
    private Long supplierId;
    private String supplierName;
    
    // 客户信息
    private Long customerId;
    private String customerName;
    
    // 款式信息
    private Long styleId;
    private String styleNo;
    private String styleName;
    
    // 大货订单信息
    private Long bulkOrderId;
    private String bulkOrderNo;
    
    // 采购订单信息
    private Long purchaseOrderId;
    private String purchaseOrderNo;
}
```

#### 4.1.3 MaterialPurchaseContractVo

**当前结构（违规）：**
```java
public class MaterialPurchaseContractVo {
    private SupplierVo supplier;     // 违规
    private CustomerVo customer;     // 违规
    private CompanyVo company;        // 违规
}
```

**重构后（平层化）：**
```java
public class MaterialPurchaseContractVo {
    // 供应商信息
    private Long supplierId;
    private String supplierName;
    
    // 客户信息
    private Long customerId;
    private String customerName;
    
    // 公司信息
    private Long companyId;
    private String companyName;
}
```

### 4.2 中度违规重构方案

#### 4.2.1 ProductionScheduleVo

**当前结构（违规）：**
```java
public class ProductionScheduleVo {
    private BulkOrderVo bulkOrder;   // 违规
    private FactoryVo factory;        // 违规
}
```

**重构后（平层化）：**
```java
public class ProductionScheduleVo {
    // 大货订单信息
    private Long bulkOrderId;
    private String bulkOrderNo;
    
    // 工厂信息
    private Long factoryId;
    private String factoryName;
}
```

#### 4.2.2 MaterialPurchaseReceiptItemVo

**当前结构（违规）：**
```java
public class MaterialPurchaseReceiptItemVo {
    private MaterialVo material;     // 违规
    private SupplierVo supplier;     // 违规
}
```

**重构后（平层化）：**
```java
public class MaterialPurchaseReceiptItemVo {
    // 物料信息
    private Long materialId;
    private String materialCode;
    private String materialName;
    
    // 供应商信息
    private Long supplierId;
    private String supplierName;
}
```

#### 4.2.3 DeliveryBookingVo

**当前结构（违规）：**
```java
public class DeliveryBookingVo {
    private CompanyVo buyer;   // 违规
    private CompanyVo seller;  // 违规
}
```

**重构后（平层化）：**
```java
public class DeliveryBookingVo {
    // 买方信息
    private Long buyerId;
    private String buyerName;
    
    // 卖方信息
    private Long sellerId;
    private String sellerName;
}
```

### 4.3 轻度违规重构方案

#### 4.3.1 StyleVo

**当前结构（违规）：**
```java
public class StyleVo {
    private SysFileVo styleImageFile;  // 违规
}
```

**重构后（平层化）：**
```java
public class StyleVo {
    // 款式图片
    private Long styleImageFileId;
    private String styleImageUrl;  // 直接存储 URL
}
```

#### 4.3.2 其他轻度违规

统一处理模式：

```java
// BulkOrderScheduleVo
private Long factoryId;
private String factoryName;

// BulkBudgetVo
private Long styleId;
private String styleNo;
private String styleName;

// BulkTechnicVo
private Long styleId;
private String styleNo;
private String styleName;

// BulkQuotationVo
private Long styleId;
private String styleNo;
private String styleName;
```

## 5. 实施步骤

### 5.1 实施优先级

| 优先级 | VO 类 | 理由 |
|-------|-------|------|
| P0 | ProductionMaterialRequestVo | 嵌套最多，影响最大 |
| P0 | MaterialRequestVo | 嵌套较多，影响较大 |
| P1 | MaterialPurchaseContractVo | 3 层嵌套 |
| P1 | ProductionScheduleVo | 中度违规 |
| P1 | MaterialPurchaseReceiptItemVo | 中度违规 |
| P1 | DeliveryBookingVo | 中度违规 |
| P2 | StyleVo 等 5 个 | 轻度违规，影响较小 |

### 5.2 单个 VO 重构流程

1. **创建新 VO**（带 V2 后缀）
   - 创建 `ProductionMaterialRequestVoV2.java`
   - 实现平层结构

2. **修改 Converter**
   - 在 `ProductionMaterialRequestConverter` 中添加新方法
   - `toVoV2()` 方法实现新 VO 的转换逻辑
   - 保留原 `toVo()` 方法，标记 `@Deprecated`

3. **修改 Controller**
   - 新增 API：`/v2/production-material-requests/{id}`
   - 保留原 API，标记 `@Deprecated`
   - 前端逐步迁移到新 API

4. **前端适配**
   - 前端修改字段访问路径
   - 例如：`vo.supplier.name` → `vo.supplierName`

5. **测试验证**
   - 单元测试：Converter 转换逻辑
   - 集成测试：API 返回数据正确性
   - 前端 E2E 测试

6. **清理旧代码**
   - 确认前端已迁移完成
   - 删除旧 VO 和旧 API
   - 删除 `@Deprecated` 标注的方法

### 5.3 实施时间表

| 阶段 | 时间 | 工作内容 |
|------|------|---------|
| 第 1 周 | 3 天 | 重构 P0 级别 VO（2 个） |
| 第 1 周 | 2 天 | 前端适配、测试验证 |
| 第 2 周 | 3 天 | 重构 P1 级别 VO（4 个） |
| 第 2 周 | 2 天 | 前端适配、测试验证 |
| 第 3 周 | 2 天 | 重构 P2 级别 VO（5 个） |
| 第 3 周 | 2 天 | 前端适配、测试验证 |
| 第 3 周 | 1 天 | 清理旧代码、文档更新 |

## 6. Converter 改造方案

### 6.1 Converter 改造示例

**原 Converter：**
```java
@Component
public class ProductionMaterialRequestConverter {
    
    public ProductionMaterialRequestVo toVo(ProductionMaterialRequest entity) {
        var vo = new ProductionMaterialRequestVo();
        vo.setSchedule(scheduleConverter.toVo(entity.getSchedule()));  // 嵌套 VO
        vo.setFactory(factoryConverter.toVo(entity.getFactory()));      // 嵌套 VO
        // ...
        return vo;
    }
}
```

**改造后（新增方法）：**
```java
@Component
public class ProductionMaterialRequestConverter {
    
    @Deprecated
    public ProductionMaterialRequestVo toVo(ProductionMaterialRequest entity) {
        // 保留原方法，供过渡期使用
        var vo = new ProductionMaterialRequestVo();
        vo.setSchedule(scheduleConverter.toVo(entity.getSchedule()));
        vo.setFactory(factoryConverter.toVo(entity.getFactory()));
        // ...
        return vo;
    }
    
    public ProductionMaterialRequestVoV2 toVoV2(ProductionMaterialRequest entity) {
        var vo = new ProductionMaterialRequestVoV2();
        
        // 生产计划信息
        if (entity.getSchedule() != null) {
            vo.setScheduleId(entity.getSchedule().getId());
            vo.setScheduleNo(entity.getSchedule().getScheduleNo());
        }
        
        // 工厂信息
        if (entity.getFactory() != null) {
            vo.setFactoryId(entity.getFactory().getId());
            vo.setFactoryName(entity.getFactory().getName());
        }
        
        // 其他字段...
        return vo;
    }
}
```

### 6.2 批量查询优化

为避免 N+1 查询问题，批量转换时使用一次性加载：

```java
public List<ProductionMaterialRequestVoV2> toVoV2List(List<ProductionMaterialRequest> entities) {
    // 一次性查询所有关联实体
    Set<Long> factoryIds = entities.stream()
        .map(e -> e.getFactory().getId())
        .collect(toSet());
    Map<Long, Factory> factoryMap = factoryRepository.findAllById(factoryIds)
        .stream()
        .collect(toMap(Factory::getId, Function.identity()));
    
    // 批量转换
    return entities.stream()
        .map(entity -> toVoV2WithCache(entity, factoryMap))
        .toList();
}

private ProductionMaterialRequestVoV2 toVoV2WithCache(
    ProductionMaterialRequest entity, 
    Map<Long, Factory> factoryMap
) {
    var vo = new ProductionMaterialRequestVoV2();
    var factory = factoryMap.get(entity.getFactory().getId());
    if (factory != null) {
        vo.setFactoryId(factory.getId());
        vo.setFactoryName(factory.getName());
    }
    // ...
    return vo;
}
```

## 7. 测试要点

### 7.1 单元测试

```java
@Test
void testToVoV2_shouldFlattenNestedObjects() {
    // Given
    var entity = new ProductionMaterialRequest();
    entity.setSchedule(new ProductionSchedule(1L, "SCH-001"));
    entity.setFactory(new Factory(2L, "Factory A"));
    
    // When
    var vo = converter.toVoV2(entity);
    
    // Then
    assertThat(vo.getScheduleId()).isEqualTo(1L);
    assertThat(vo.getScheduleNo()).isEqualTo("SCH-001");
    assertThat(vo.getFactoryId()).isEqualTo(2L);
    assertThat(vo.getFactoryName()).isEqualTo("Factory A");
}
```

### 7.2 集成测试

```java
@Test
void testGetProductionMaterialRequestV2_shouldReturnFlatStructure() {
    // When
    var response = given()
        .pathParam("id", 1L)
        .when()
        .get("/api/v2/production-material-requests/{id}")
        .then()
        .statusCode(200)
        .extract()
        .as(ProductionMaterialRequestVoV2.class);
    
    // Then
    assertThat(response.getSupplierId()).isNotNull();
    assertThat(response.getSupplierName()).isNotBlank();
    assertThat(response).hasNoNullFieldsOrPropertiesExcept("nestedVoFields");
}
```

### 7.3 前端测试要点

- 验证所有字段访问路径已修改
- 验证表单提交数据结构正确
- 验证列表页面数据显示正确
- 验证详情页面数据显示正确

## 8. 风险评估

### 8.1 主要风险

| 风险 | 影响 | 应对措施 |
|------|------|---------|
| **前端字段访问路径变更** | 高 | 使用 V2 API 版本控制，渐进式迁移 |
| **N+1 查询性能问题** | 中 | 批量查询优化，使用 `findAllById` + Map 缓存 |
| **数据不一致** | 中 | 充分的单元测试和集成测试 |
| **过渡期维护成本** | 低 | 保留 `@Deprecated` 方法，设置清理时间表 |

### 8.2 回滚方案

如果新 API 出现问题，可快速回滚：

1. 前端切换回旧 API
2. 后端保留旧 API 和旧 VO
3. 修复问题后重新上线

## 9. 附录

### 9.1 所有违规 VO 详细清单

详见第 2 节"影响范围分析"。

### 9.2 字段命名规范

| 业务对象 | ID 字段 | 名称字段 | 代码字段 |
|---------|---------|---------|---------|
| 供应商 | supplierId | supplierName | supplierCode |
| 客户 | customerId | customerName | customerCode |
| 物料 | materialId | materialName | materialCode |
| 工厂 | factoryId | factoryName | - |
| 款式 | styleId | styleName | styleNo |
| 大货订单 | bulkOrderId | - | bulkOrderNo |
| 公司 | companyId | companyName | - |

### 9.3 参考资料

- `dev-backend/SKILL.md` - 核心禁止规则
- `references/model.md` - Model 设计规范
- `references/converter.md` - Converter 设计规范

---

**文档版本**：v1.0  
**创建日期**：2026-04-06  
**负责人**：开发团队  
**状态**：待实施