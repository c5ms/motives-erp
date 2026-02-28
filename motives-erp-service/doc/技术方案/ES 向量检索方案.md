# 合同 ES 向量检索方案

## 一、需求背景

利用 ES 向量检索分析相似合同，提供审核人员的审核效率。

---

## 二、核心问题分析

### 你的迷茫点

1. **ES 中的合同数据应该是 DTO 吗？** 需要将业务字典翻译过来吗？
2. **如何优雅地不创建新实体？**
3. **如果必须新建实体，应该放在哪一层？**
4. **不想新建工程，但愿意采纳合理思路**

---

## 三、方案选择

### 方案一：使用 DTO + MapStruct（推荐）

**设计思路：**
- ES 文档模型 = 应用层 DTO（不是领域实体）
- 字典翻译在 Converter 层完成
- 新增 `XxxContractEsDto` 作为 ES 文档模型

**目录结构：**
```
application/
├── model/
│   ├── es/                    # 新增：ES 文档模型
│   │   ├── MaterialPurchaseContractEsDoc.java
│   │   └── ProductionContractEsDoc.java
│   └── dto/                   # 现有 DTO
├── converter/
│   ├── MaterialPurchaseContractEsConverter.java  # 新增
│   └── MaterialPurchaseContractConverter.java    # 现有
└── service/
    └── MaterialPurchaseContractEsService.java    # 新增：ES 检索服务
```

**ES 文档模型示例：**
```java
@Data
@Schema(description = "采购合同 ES 文档")
@Document(indexName = "material_purchase_contract")
public class MaterialPurchaseContractEsDoc {
    @Id
    private Long id;
    
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String fullText;  // 合同全文（条款内容 + 条目描述）
    
    @Field(type = FieldType.Keyword)
    private String no;  // 合同编号
    
    @Field(type = FieldType.Keyword)
    private String supplierName;  // 供应商名称（已翻译）
    
    @Field(type = FieldType.Keyword)
    private String customerName;  // 客户名称（已翻译）
    
    @Field(type = FieldType.Keyword)
    private String materialCategoryName;  // 物料类别（已翻译）
    
    @Field(type = FieldType.Keyword)
    private String purposeName;  // 采购目的（已翻译）
    
    @Field(type = FieldType.Double)
    private BigDecimal totalAmountWithTax;  // 含税总金额
    
    @Field(type = FieldType.Date)
    private LocalDateTime createdAt;  // 创建时间
    
    @Field(type = FieldType.Keyword)
    private String status;  // 状态（已翻译）
    
    @Field(type = FieldType.Dense_Vector, dims = 768)
    private float[] clauseVector;  // 条款向量
}
```

**Converter 示例：**
```java
@Component
public class MaterialPurchaseContractEsConverter {
    
    private final ModelMapper modelMapper;
    
    // DTO → ES Doc（带字典翻译）
    public MaterialPurchaseContractEsDoc toEsDoc(MaterialPurchaseContractDto dto) {
        var doc = new MaterialPurchaseContractEsDoc();
        doc.setId(dto.getId());
        doc.setNo(dto.getNo().toString());
        doc.setSupplierName(dto.getSupplier() != null ? dto.getSupplier().getName() : null);
        doc.setCustomerName(dto.getCustomer() != null ? dto.getCustomer().getName() : null);
        doc.setMaterialCategoryName(dictService.getLabel("material_category", dto.getMaterialCategory()));
        doc.setPurposeName(dictService.getLabel("purpose", dto.getPurpose()));
        doc.setTotalAmountWithTax(dto.getTotalAmountWithTax());
        doc.setCreatedAt(dto.getCreateAt());
        doc.setStatusName(dictService.getLabel("contract_status", dto.getStatus()));
        doc.setFullText(buildFullText(dto));
        doc.setClauseVector(generateVector(dto.getClauseContent()));
        return doc;
    }
    
    private String buildFullText(MaterialPurchaseContractDto dto) {
        return String.join(" ",
            dto.getClauseContent(),
            dto.getPaymentMethod(),
            dto.getPaymentTerm(),
            dto.getIncoterms()
        );
    }
}
```

**优点：**
1. ✅ 不污染领域模型
2. ✅ 字典翻译在应用层完成，符合分层
3. ✅ ES 文档模型独立，便于调整
4. ✅ 无需新建工程

**缺点：**
1. ⚠️ 需要维护额外的 ES Doc 类

---

### 方案二：直接复用 DTO（不推荐）

**设计思路：**
- 直接用 `MaterialPurchaseContractDto` 作为 ES 文档模型
- 字典翻译由读取方处理

**问题：**
1. ❌ DTO 字段过多，ES 索引冗余
2. ❌ 字典未翻译，搜索效果差
3. ❌ 向量字段污染业务 DTO
4. ❌ ES 变更影响业务接口

---

### 方案三：新建独立工程（过度设计）

**设计思路：**
- 新建 `motives-erp-es` 工程
- 独立的 ES 文档模型和服务

**问题：**
1. ❌ 增加运维成本
2. ❌ 数据同步复杂
3. ❌ 不符合你"不新建工程"的意愿

---

## 四、推荐实施方案

### 4.1 目录结构

```
motives-erp-service/
├── src/main/java/com/motiveschina/erp/
│   ├── application/
│   │   ├── model/
│   │   │   ├── es/                    # 新增
│   │   │   │   ├── contract/
│   │   │   │   │   ├── MaterialPurchaseContractEsDoc.java
│   │   │   │   │   └── ProductionContractEsDoc.java
│   │   │   │   └── order/
│   │   │   │       └── BulkOrderEsDoc.java
│   │   │   ├── dto/                   # 现有
│   │   │   └── vo/                    # 现有
│   │   ├── converter/
│   │   │   ├── es/                    # 新增
│   │   │   │   ├── MaterialPurchaseContractEsConverter.java
│   │   │   │   └── ProductionContractEsConverter.java
│   │   │   └── ...                    # 现有
│   │   ├── service/
│   │   │   ├── es/                    # 新增
│   │   │   │   ├── ContractEsSearchService.java  # ES 检索服务
│   │   │   │   └── ContractEsSyncService.java    # ES 同步服务
│   │   │   └── ...                    # 现有
│   │   └── controller/
│   │       └── es/                    # 新增（可选）
│   │           └── ContractEsSearchController.java
│   ├── domain/                        # 现有，不改动
│   └── infrastructure/                # 新增（如果需要）
│       └── es/
│           └── EsClientConfig.java
```

### 4.2 核心代码

#### ES 文档模型（应用层）
```java
package com.motiveschina.erp.application.model.es.contract;

@Data
@Document(indexName = "material_purchase_contract")
public class MaterialPurchaseContractEsDoc {
    @Id
    private Long id;
    
    // 全文检索字段
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String fullText;
    
    // 条款向量
    @Field(type = FieldType.Dense_Vector, dims = 768)
    private float[] clauseVector;
    
    // 业务字段（已翻译字典）
    @Field(type = FieldType.Keyword)
    private String supplierName;
    
    @Field(type = FieldType.Keyword)
    private String customerName;
    
    @Field(type = FieldType.Keyword)
    private String materialCategory;
    
    @Field(type = FieldType.Double)
    private BigDecimal totalAmountWithTax;
    
    @Field(type = FieldType.Date)
    private LocalDateTime createdAt;
    
    // 用于高亮
    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String clauseContent;
}
```

#### ES Converter（应用层）
```java
package com.motiveschina.erp.application.converter.es;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractEsConverter {
    
    private final ModelMapper modelMapper;
    private final BizDictService dictService;  // 字典服务
    
    public MaterialPurchaseContractEsDoc toEsDoc(MaterialPurchaseContractDto dto) {
        var doc = new MaterialPurchaseContractEsDoc();
        doc.setId(dto.getId());
        doc.setFullText(buildFullText(dto));
        doc.setClauseVector(generateVector(dto.getClauseContent()));
        doc.setSupplierName(Optional.ofNullable(dto.getSupplier()).map(SupplierVo::getName).orElse(null));
        doc.setCustomerName(Optional.ofNullable(dto.getCustomer()).map(CustomerVo::getName).orElse(null));
        doc.setMaterialCategory(dictService.getLabel("material_category", dto.getMaterialCategory()));
        doc.setTotalAmountWithTax(dto.getTotalAmountWithTax());
        doc.setCreatedAt(dto.getCreateAt());
        return doc;
    }
    
    private String buildFullText(MaterialPurchaseContractDto dto) {
        return String.join(" ",
            dto.getClauseContent(),
            dto.getPaymentMethod(),
            dto.getPaymentTerm(),
            dto.getIncoterms(),
            Optional.ofNullable(dto.getSupplier()).map(SupplierVo::getName).orElse(""),
            Optional.ofNullable(dto.getCustomer()).map(CustomerVo::getName).orElse("")
        );
    }
    
    // 调用向量化服务（可以是本地模型或远程 API）
    private float[] generateVector(String text) {
        // TODO: 集成向量化服务
        return new float[768];
    }
}
```

#### ES 同步服务（应用层）
```java
package com.motiveschina.erp.application.service.es;

@Service
@RequiredArgsConstructor
public class ContractEsSyncService {
    
    private final MaterialPurchaseContractEsConverter esConverter;
    private final ElasticsearchOperations elasticsearchTemplate;
    
    // 合同保存后同步到 ES
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleContractSaved(ContractSavedEvent event) {
        var contract = event.getContract();
        var dto = contractConverter.toDto(contract);  // 先转 DTO（含字典翻译）
        var esDoc = esConverter.toEsDoc(dto);         // 再转 ES Doc
        elasticsearchTemplate.save(esDoc);
    }
    
    // 批量同步（用于历史数据）
    public void syncAll() {
        var contracts = contractRepository.findAll();
        var esDocs = contracts.stream()
            .map(contractConverter::toDto)
            .map(esConverter::toEsDoc)
            .toList();
        elasticsearchTemplate.save(esDocs);
    }
}
```

#### ES 检索服务（应用层）
```java
package com.motiveschina.erp.application.service.es;

@Service
@RequiredArgsConstructor
public class ContractEsSearchService {
    
    private final ElasticsearchOperations elasticsearchTemplate;
    
    // 向量相似度搜索
    public List<MaterialPurchaseContractEsDoc> searchSimilarContracts(
        String clauseText, 
        int topN
    ) {
        float[] queryVector = generateVector(clauseText);
        
        var query = new NativeQueryBuilder()
            .withQuery(new ScriptScoreQuery(
                QueryBuilders.matchAllQuery(),
                new Script("cosineSimilarity(params.queryVector, 'clauseVector') + 1.0",
                    Map.of("queryVector", queryVector))
            ))
            .withPageable(PageRequest.of(0, topN))
            .build();
        
        return elasticsearchTemplate.search(query, MaterialPurchaseContractEsDoc.class)
            .getSearchHits()
            .stream()
            .map(SearchHit::getContent)
            .toList();
    }
    
    // 全文检索 + 向量检索混合
    public List<MaterialPurchaseContractEsDoc> hybridSearch(
        String keyword,
        String clauseText,
        int topN
    ) {
        // TODO: 实现混合检索
        return List.of();
    }
}
```

### 4.3 数据同步策略

| 场景 | 方案 | 说明 |
|------|------|------|
| **实时同步** | 领域事件 + `@TransactionalEventListener` | 合同保存/更新后异步同步到 ES |
| **历史数据** | 定时任务/手动触发 | 一次性全量同步 |
| **数据一致性** | 失败重试 + 告警 | ES 写入失败时重试，多次失败告警 |

### 4.4 字典翻译策略

**在 Converter 层完成翻译：**
```java
// 错误做法 ❌：ES Doc 中存储字典 code
doc.setMaterialCategory(dto.getMaterialCategory());  // "MAT_FABRIC"

// 正确做法 ✅：ES Doc 中存储字典 label
doc.setMaterialCategory(dictService.getLabel("material_category", dto.getMaterialCategory()));  // "面料"
```

**原因：**
1. 用户搜索"面料"而不是"MAT_FABRIC"
2. 向量检索基于语义，需要自然语言
3. 字典翻译是应用层职责，不是领域层

---

## 五、长期规划

### 阶段一：基础建设（1-2 周）
- [ ] 设计 ES 文档模型（`application/model/es/`）
- [ ] 实现 ES Converter（字典翻译）
- [ ] 实现 ES 同步服务（领域事件）
- [ ] 实现向量生成服务（可先用 Mock）

### 阶段二：检索能力（2-3 周）
- [ ] 实现向量相似度搜索
- [ ] 实现全文检索
- [ ] 实现混合检索（全文 + 向量）
- [ ] 实现搜索结果高亮

### 阶段三：业务集成（1-2 周）
- [ ] 合同审核页面集成相似合同推荐
- [ ] 用户反馈机制（有用/无用）
- [ ] 搜索效果监控

### 阶段四：优化迭代（持续）
- [ ] 向量模型优化（微调）
- [ ] 检索性能优化（缓存）
- [ ] 搜索结果排序优化

---

## 六、总结

### 你的迷茫解答

| 问题 | 解答 |
|------|------|
| **ES 中的合同是 DTO 吗？** | 是，但是**专门的 ES Doc DTO**，不是业务 DTO |
| **需要字典翻译吗？** | 需要，在 **ES Converter** 层完成 |
| **如何优雅不创建新实体？** | 不现实，**必须创建 ES Doc 类**，但放在应用层 |
| **新建实体放在哪一层？** | **应用层**（`application/model/es/`），不是领域层 |
| **需要新建工程吗？** | 不需要，**在当前工程中新增 `application/model/es/` 包** |

### 核心设计原则

1. **ES 文档模型独立**：`XxxEsDoc` 类，独立于业务 DTO
2. **字典翻译在应用层**：Converter 负责翻译
3. **领域模型不污染**：领域层不依赖 ES
4. **数据同步异步化**：领域事件驱动

### 推荐方案

✅ **方案一：DTO + MapStruct**
- 新增 `application/model/es/` 包
- 新增 `XxxEsDoc` 类（ES 文档模型）
- 新增 `XxxEsConverter` 类（字典翻译）
- 新增 `ContractEsSearchService` 类（检索服务）

这个方案**务实、可落地、不污染现有架构**。

---

## 七、下一步行动

1. 确认 ES 文档模型字段（需要搜索哪些内容）
2. 确认向量化服务（自建 or 第三方 API）
3. 实现第一个 ES Doc 模型（如 `MaterialPurchaseContractEsDoc`）
4. 实现同步和检索服务
5. 在审核页面集成相似合同推荐
