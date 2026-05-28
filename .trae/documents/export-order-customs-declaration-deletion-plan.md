# 出口单报关单生成功能删除计划

## 一、功能分析

### 1.1 功能概述
出口单报关单生成功能用于为出口单生成报关单据，支持成衣（BULK）和物料（MATERIAL）两种类型的报关单生成。

### 1.2 核心功能点
- **生成报关单据**：根据出口单的走货计划或物料出运信息，生成报关单文件
- **预览报关单据**：预览报关单表头和表体信息
- **列表查询**：查询已生成的报关单据列表
- **导出Excel**：将报关单导出为Excel文件

### 1.3 业务流程
```
出口单 → 生成报关单据 → 预览/导出
         ↓
    ExportDeclare（报关单文件）
         ↓
    CusDeclareHead（报关单表头）
         ↓
    CusDeclareGood（报关单表体项）
```

## 二、删除范围

### 2.1 后端删除范围

#### 2.1.1 Service层方法（ExportOrderService.java）
- [ ] `generateDocuments(Long orderId)` - 生成报关单据
- [ ] `previewDocuments(Long orderId)` - 预览报关单据
- [ ] `listDocuments(Long orderId)` - 获取已生成的报关单据列表
- [ ] `exportDocument(Long fileId)` - 导出报关单据
- [ ] `buildMaterialPreviewDto(ExportOrder order)` - 构建物料预览DTO（私有方法）
- [ ] `buildBulkPreviewDto(ExportOrder order, List<BulkShipment> shipments)` - 构建成衣预览DTO（私有方法）
- [ ] `toCusDeclareGoodDto(MaterialShipment shipment, ExportOrder order)` - 转换物料出运为报关商品DTO（私有方法）
- [ ] `toCusDeclareGoodDto(BulkShipment shipment, ExportOrder order)` - 转换走货计划为报关商品DTO（私有方法）
- [ ] `getTemplatePath(GoodType goodType)` - 获取模板路径（私有方法）
- [ ] `groupBulkByInvoiceNo(List<BulkShipment> shipments)` - 按发票号分组（私有方法）
- [ ] `toExportDeclareDto(ExportDeclare file)` - 转换为DTO（私有方法）

#### 2.1.2 Controller层接口（ExportOrderController.java）
- [ ] `previewDocuments(Long orderId)` - 预览报关单据接口
- [ ] `generateDocuments(Long orderId)` - 生成报关单据接口
- [ ] `listDocuments(Long orderId)` - 获取报关单据列表接口
- [ ] `exportDocument(Long fileId)` - 导出报关单据接口

#### 2.1.3 实体类（需要删除）
- [ ] `ExportDeclare.java` - 报关单文件实体
- [ ] `ExportDeclareRepository.java` - 报关单文件Repository

#### 2.1.4 DTO类（需要删除）
- [ ] `ExportDeclareDto.java` - 报关单文件DTO
- [ ] `ExportOrderPreviewDto.java` - 报关单预览DTO
- [ ] `CusDeclareHeadDto.java` - 报关单表头DTO
- [ ] `CusDeclareGoodDto.java` - 报关单表体项DTO

#### 2.1.5 Converter类（需要删除）
- [ ] `CusDeclareHeadConverter.java` - 报关单表头转换器
- [ ] `CusDeclareGoodConverter.java` - 报关单表体项转换器

#### 2.1.6 Repository类（需要删除）
- [ ] `CusDeclareHeadRepository.java` - 报关单表头Repository
- [ ] `CusDeclareGoodRepository.java` - 报关单表体项Repository

#### 2.1.7 ExportOrderService依赖注入（需要删除）
- [ ] 删除 `ExportDeclareRepository exportDeclareRepository` 依赖
- [ ] 删除 `CusDeclareHeadRepository cusDeclareHeadRepository` 依赖
- [ ] 删除 `CusDeclareGoodRepository cusDeclareGoodRepository` 依赖
- [ ] 删除 `CusDeclareHeadConverter cusDeclareHeadConverter` 依赖

### 2.2 前端删除范围

#### 2.2.1 Vue组件（需要删除）
- [ ] `ExportOrderDocuments.vue` - 报关单据展示组件

#### 2.2.2 API方法（exportOrderApi.ts）
- [ ] `previewDocuments(orderId: number)` - 预览报关单据
- [ ] `generateDocuments(orderId: number)` - 生成报关单据
- [ ] `listDocuments(orderId: number)` - 获取报关单据列表
- [ ] `exportDocument(fileId: number)` - 导出报关单据

#### 2.2.3 TypeScript类型定义（exportOrderApi.ts）
- [ ] `ExportOrderDocumentDto` 接口
- [ ] `ExportOrderPreviewDto` 接口

#### 2.2.4 引用删除
- [ ] 删除 `ExportOrderEdit.vue` 中对 `ExportOrderDocuments.vue` 的引用

### 2.3 数据库影响
- ⚠️ 需要删除 `customs_acceptance_file` 表数据（ExportDeclare实体对应表）
- ⚠️ 需要删除 `cus_declare_head` 表数据（CusDeclareHead实体对应表）
- ⚠️ 需要删除 `cus_declare_good` 表数据（CusDeclareGood实体对应表）
- ⚠️ 需要删除其他报关单相关表数据（CusDeclareContainer、CusDeclareLicenseDocus等）

## 三、保留内容

### 3.1 Excel模板文件（保留）
- ✅ `/templates/customs/LogisticsAcceptanceBulkExport.xlsx` - 成衣出口报关单模板
- ✅ `/templates/customs/LogisticsAcceptanceMaterialExport.xlsx` - 物料出口报关单模板

### 3.2 Java实体类（保留）
- ✅ `CusDeclareHead.java` - 报关单表头实体
- ✅ `CusDeclareGood.java` - 报关单表体项实体
- ✅ `CusDeclareContainer.java` - 报关单集装箱实体
- ✅ `CusDeclareLicenseDocus.java` - 报关单随附单证实体
- ✅ `CusDeclareCopLimit.java` - 报关单企业资质实体
- ✅ `CusDeclareGoodLimit.java` - 报关单商品许可证实体
- ✅ `CusDeclareUser.java` - 报关单使用单位实体

**保留原因**：这些实体类是报关单的核心数据结构，重新开发时仍需要使用。

## 四、删除步骤

### 4.1 后端删除步骤

#### 步骤1：删除Controller接口
1. 打开 `ExportOrderController.java`
2. 删除以下接口方法：
   - `previewDocuments`
   - `generateDocuments`
   - `listDocuments`
   - `exportDocument`

#### 步骤2：删除Service方法
1. 打开 `ExportOrderService.java`
2. 删除依赖注入：
   ```java
   private final ExportDeclareRepository exportDeclareRepository;
   private final CusDeclareHeadRepository cusDeclareHeadRepository;
   private final CusDeclareGoodRepository cusDeclareGoodRepository;
   private final CusDeclareHeadConverter cusDeclareHeadConverter;
   ```
3. 删除所有报关单相关方法（见2.1.1列表）

#### 步骤3：删除实体类和Repository
1. 删除 `ExportDeclare.java`
2. 删除 `ExportDeclareRepository.java`

#### 步骤4：删除DTO类
1. 删除 `ExportDeclareDto.java`
2. 删除 `ExportOrderPreviewDto.java`
3. 删除 `CusDeclareHeadDto.java`
4. 删除 `CusDeclareGoodDto.java`

#### 步骤5：删除Converter类
1. 删除 `CusDeclareHeadConverter.java`
2. 删除 `CusDeclareGoodConverter.java`

#### 步骤6：删除Repository类
1. 删除 `CusDeclareHeadRepository.java`
2. 删除 `CusDeclareGoodRepository.java`

### 4.2 前端删除步骤

#### 步骤1：删除Vue组件
1. 删除 `ExportOrderDocuments.vue`

#### 步骤2：删除API方法
1. 打开 `exportOrderApi.ts`
2. 删除以下方法：
   - `previewDocuments`
   - `generateDocuments`
   - `listDocuments`
   - `exportDocument`
3. 删除类型定义：
   - `ExportOrderDocumentDto`
   - `ExportOrderPreviewDto`

#### 步骤3：删除组件引用
1. 打开 `ExportOrderEdit.vue`
2. 删除对 `ExportOrderDocuments.vue` 的引用和使用

### 4.3 数据库清理步骤
1. 备份相关表数据（可选）
2. 删除 `customs_acceptance_file` 表数据
3. 删除 `cus_declare_head` 表数据
4. 删除 `cus_declare_good` 表数据
5. 删除其他报关单相关表数据

## 五、验证步骤

### 5.1 后端验证
- [ ] 运行 `./mvnw test` 确保所有测试通过
- [ ] 检查是否有编译错误
- [ ] 确认没有未删除的引用

### 5.2 前端验证
- [ ] 运行 `npm run typecheck` 确保类型检查通过
- [ ] 检查是否有编译错误
- [ ] 确认没有未删除的引用

### 5.3 功能验证
- [ ] 确认出口单其他功能正常
- [ ] 确认没有遗留的报关单生成入口

## 六、风险评估

### 6.1 低风险
- 删除的代码相对独立，不影响出口单的核心功能
- Excel模板和实体类保留，便于重新开发

### 6.2 中风险
- 数据库数据删除不可逆，建议先备份
- 需要确认没有其他模块依赖报关单功能

### 6.3 建议
1. 在删除前创建Git分支，便于回滚
2. 先删除代码，再清理数据库
3. 删除后进行全面测试

## 七、预计工作量
- 后端删除：约1-2小时
- 前端删除：约0.5-1小时
- 测试验证：约0.5-1小时
- **总计：约2-4小时**

## 八、附录

### 8.1 相关文件清单

#### 后端文件（待删除）
```
motives-erp-service/src/main/java/com/motiveschina/erp/
├── application/controller/ExportOrderController.java（部分方法）
├── application/service/ExportOrderService.java（部分方法和依赖）
├── application/model/dto/ExportDeclareDto.java
├── application/model/dto/ExportOrderPreviewDto.java
├── application/model/dto/CusDeclareHeadDto.java
├── application/model/dto/CusDeclareGoodDto.java
├── application/converter/CusDeclareHeadConverter.java
├── application/converter/CusDeclareGoodConverter.java
├── domain/shipment/exp/ExportDeclare.java
├── domain/shipment/exp/ExportDeclareRepository.java
├── domain/shipment/singwindow/CusDeclareHeadRepository.java
└── domain/shipment/singwindow/CusDeclareGoodRepository.java
```

#### 前端文件（待删除）
```
motives-erp-ui/src/application/
├── view/domain/delivery/ExportOrderDocuments.vue
├── api/exportOrderApi.ts（部分方法和类型）
└── view/domain/delivery/ExportOrderEdit.vue（部分引用）
```

#### 保留文件
```
motives-erp-service/src/main/resources/templates/customs/
├── LogisticsAcceptanceBulkExport.xlsx
└── LogisticsAcceptanceMaterialExport.xlsx

motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/singwindow/
├── CusDeclareHead.java
├── CusDeclareGood.java
├── CusDeclareContainer.java
├── CusDeclareLicenseDocus.java
├── CusDeclareCopLimit.java
├── CusDeclareGoodLimit.java
└── CusDeclareUser.java
```
