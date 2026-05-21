# CustomsDeclaration → CustomsAcceptance（关务受理单）重构计划

## 一、重命名映射表

| 原名称 | 新名称 | 类型 | 影响范围 |
|--------|--------|------|----------|
| CustomsDeclaration | CustomsAcceptance | 实体类 | 领域层 |
| CustomsDeclarationFile | CustomsAcceptanceFile | 实体类 | 领域层 |
| CustomsDeclarationRepository | CustomsAcceptanceRepository | Repository | 领域层 |
| CustomsDeclarationFileRepository | CustomsAcceptanceFileRepository | Repository | 领域层 |
| CustomsDeclarationStatus | CustomsAcceptanceStatus | 枚举 | 领域层 |
| CustomsDeclarationService | CustomsAcceptanceService | Service | 应用层 |
| CustomsDeclarationController | CustomsAcceptanceController | Controller | 应用层 |
| CustomsDeclarationConverter | CustomsAcceptanceConverter | Converter | 应用层 |
| CustomsDeclarationFileConverter | CustomsAcceptanceFileConverter | Converter | 应用层 |
| CustomsDeclarationDto | CustomsAcceptanceDto | DTO | 应用层/前端 |
| CustomsDeclarationFileDto | CustomsAcceptanceFileDto | DTO | 应用层/前端 |
| CustomsDeclarationPreviewDto | CustomsAcceptancePreviewDto | DTO | 应用层/前端 |
| CustomsDeclarationQuery | CustomsAcceptanceQuery | Query | 应用层/前端 |
| CustomsDeclarationDocumentBuilder | CustomsAcceptanceDocumentBuilder | Support类 | 应用层 |
| CustomsDeclarationExportAggregator | CustomsAcceptanceExportAggregator | Support类 | 应用层 |
| CustomsDeclarationExcelFiller | CustomsAcceptanceExcelFiller | Support类 | 应用层 |
| CustomsDeclarationExportContext | CustomsAcceptanceExportContext | Support类 | 应用层 |
| customsDeclarationApi | customsAcceptanceApi | API | 前端 |
| CustomsDeclarationMgr.vue | CustomsAcceptanceMgr.vue | Vue组件 | 前端 |
| CustomsDeclarationEdit.vue | CustomsAcceptanceEdit.vue | Vue组件 | 前端 |
| CustomsDeclarationRequests.vue | CustomsAcceptanceRequests.vue | Vue组件 | 前端 |
| CustomsDeclarationShipments.vue | CustomsAcceptanceShipments.vue | Vue组件 | 前端 |
| CustomsDeclarationDocuments.vue | CustomsAcceptanceDocuments.vue | Vue组件 | 前端 |
| CustomsDeclarationElements.vue | CustomsAcceptanceElements.vue | Vue组件 | 前端 |

## 二、文件操作清单

### 后端文件（17个文件需重命名）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| mv重命名 | domain/customs/declaration/CustomsDeclaration.java → CustomsAcceptance.java | 实体类 |
| mv重命名 | domain/customs/declaration/CustomsDeclarationFile.java → CustomsAcceptanceFile.java | 关联实体 |
| mv重命名 | domain/customs/declaration/CustomsDeclarationRepository.java → CustomsAcceptanceRepository.java | Repository |
| mv重命名 | domain/customs/declaration/CustomsDeclarationFileRepository.java → CustomsAcceptanceFileRepository.java | Repository |
| mv重命名 | domain/customs/declaration/CustomsDeclarationStatus.java → CustomsAcceptanceStatus.java | 状态枚举 |
| mv重命名 | application/service/CustomsDeclarationService.java → CustomsAcceptanceService.java | Service |
| mv重命名 | application/controller/CustomsDeclarationController.java → CustomsAcceptanceController.java | Controller |
| mv重命名 | application/converter/CustomsDeclarationConverter.java → CustomsAcceptanceConverter.java | Converter |
| mv重命名 | application/converter/CustomsDeclarationFileConverter.java → CustomsAcceptanceFileConverter.java | Converter |
| mv重命名 | application/model/dto/CustomsDeclarationDto.java → CustomsAcceptanceDto.java | DTO |
| mv重命名 | application/model/dto/CustomsDeclarationFileDto.java → CustomsAcceptanceFileDto.java | DTO |
| mv重命名 | application/model/dto/CustomsDeclarationPreviewDto.java → CustomsAcceptancePreviewDto.java | DTO |
| mv重命名 | application/model/query/CustomsDeclarationQuery.java → CustomsAcceptanceQuery.java | Query |
| mv重命名 | application/service/support/CustomsDeclarationDocumentBuilder.java → CustomsAcceptanceDocumentBuilder.java | Support类 |
| mv重命名 | application/service/support/CustomsDeclarationExportAggregator.java → CustomsAcceptanceExportAggregator.java | Support类 |
| mv重命名 | application/service/support/CustomsDeclarationExcelFiller.java → CustomsAcceptanceExcelFiller.java | Support类 |
| mv重命名 | application/service/support/CustomsDeclarationExportContext.java → CustomsAcceptanceExportContext.java | Support类 |

### 后端文件（需修改引用，约12个文件）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| 修改引用 | domain/delivery/request/ShipmentOrder.java | customsDeclarationId 字段 |
| 修改引用 | domain/delivery/request/ShipmentOrderRepository.java | 方法名引用 |
| 修改引用 | domain/bulk/shipment/BulkShipmentRepository.java | 方法名引用 |
| 修改引用 | domain/material/shipment/MaterialShipmentRepository.java | 方法名引用 |
| 修改引用 | application/manager/LedgerManager.java | 方法名引用 |
| 修改引用 | application/manager/ProfitManager.java | 方法名引用 |
| 修改引用 | application/manager/CostManager.java | 方法名引用 |
| 修改引用 | application/service/ShipmentOrderService.java | 方法名引用 |
| 修改引用 | application/service/BulkCostService.java | 方法名引用 |
| 修改引用 | application/converter/ShipmentOrderConverter.java | 方法名引用 |
| 修改引用 | application/converter/BulkCostConverter.java | 方法名引用 |
| 修改引用 | domain/core/constants/DomainConstants.java | BIZ_CUSTOMS_DECLARATION 常量 |

### 前端文件（12个文件需重命名/修改）

| 操作 | 文件路径 | 说明 |
|------|----------|------|
| mv重命名 | api/customsDeclarationApi.ts → customsAcceptanceApi.ts | API封装 |
| mv重命名 | model/dto/CustomsDeclarationDto.ts → CustomsAcceptanceDto.ts | DTO |
| mv重命名 | model/dto/CustomsDeclarationFileDto.ts → CustomsAcceptanceFileDto.ts | DTO |
| mv重命名 | model/dto/CustomsDeclarationPreviewDto.ts → CustomsAcceptancePreviewDto.ts | DTO |
| mv重命名 | model/query/CustomsDeclarationQuery.ts → CustomsAcceptanceQuery.ts | Query |
| mv重命名 | view/manager/CustomsDeclarationMgr.vue → CustomsAcceptanceMgr.vue | 管理页面 |
| mv重命名 | view/domain/customs/CustomsDeclarationEdit.vue → CustomsAcceptanceEdit.vue | 编辑页面 |
| mv重命名 | view/domain/customs/CustomsDeclarationRequests.vue → CustomsAcceptanceRequests.vue | 子组件 |
| mv重命名 | view/domain/customs/CustomsDeclarationShipments.vue → CustomsAcceptanceShipments.vue | 子组件 |
| mv重命名 | view/domain/customs/CustomsDeclarationDocuments.vue → CustomsAcceptanceDocuments.vue | 子组件 |
| mv重命名 | view/domain/customs/CustomsDeclarationElements.vue → CustomsAcceptanceElements.vue | 子组件 |
| 修改引用 | AppDescriptor.ts | 路由配置 |
| 修改引用 | dictionary/SysDictionary.ts | 字典引用 |
| mv重命名 | model/enums/CustomsDeclarationStatus.ts → CustomsAcceptanceStatus.ts | 枚举文件名 |

## 三、字段映射表（关键）

| 原字段 | 新字段 | 类型 | 出现位置 |
|--------|--------|------|----------|
| customsDeclarationId | customsAcceptanceId | 外键 | ShipmentOrder/BulkShipment/MaterialShipment |
| customsDeclaration | customsAcceptance | 关联对象 | CustomsAcceptanceFile |
| customsDeclarationRepository | customsAcceptanceRepository | 依赖注入 | Service层 |
| CustomsDeclarationStatus | CustomsAcceptanceStatus | 枚举引用 | DTO/Entity |

## 四、API 路径变更

| 原 API | 新 API | 说明 |
|--------|--------|------|
| customsDeclaration.create | customsAcceptance.create | 创建 |
| customsDeclaration.save | customsAcceptance.save | 保存 |
| customsDeclaration.getById | customsAcceptance.getById | 获取 |
| customsDeclaration.query | customsAcceptance.query | 查询 |
| customsDeclaration.submit | customsAcceptance.submit | 提交 |
| customsDeclaration.revoke | customsAcceptance.revoke | 撤销 |
| customsDeclaration.delete | customsAcceptance.delete | 删除 |
| customsDeclaration.addShipmentOrders | customsAcceptance.addShipmentOrders | 添加委托 |
| customsDeclaration.removeShipmentOrder | customsAcceptance.removeShipmentOrder | 移除委托 |
| customsDeclaration.listBoundShipmentOrders | customsAcceptance.listBoundShipmentOrders | 已关联委托 |
| customsDeclaration.listAvailableShipmentOrders | customsAcceptance.listAvailableShipmentOrders | 可添加委托 |
| customsDeclaration.listBulkShipments | customsAcceptance.listBulkShipments | 大货出运 |
| customsDeclaration.listMaterialShipments | customsAcceptance.listMaterialShipments | 物料出运 |
| customsDeclaration.previewDocuments | customsAcceptance.previewDocuments | 预览单据 |
| customsDeclaration.generateDocuments | customsAcceptance.generateDocuments | 生成单据 |
| customsDeclaration.listDocuments | customsAcceptance.listDocuments | 单据列表 |
| customsDeclaration.exportDocument | customsAcceptance.exportDocument | 导出单据 |
| customsDeclaration.listDeclarationGoods | customsAcceptance.listDeclarationGoods | 报关商品 |
| customsDeclaration.updateDeclarationElements | customsAcceptance.updateDeclarationElements | 更新申报要素 |
| customsDeclaration.getLatestDeclarationElementTemplate | customsAcceptance.getLatestDeclarationElementTemplate | 申报要素模板 |
| customsDeclaration.updateCustomsInfo | customsAcceptance.updateCustomsInfo | 更新报关信息 |
| customsDeclaration.getMissingElements | customsAcceptance.getMissingElements | 缺失报关信息 |
| customsDeclaration.getDeclarationElements | customsAcceptance.getDeclarationElements | 报关要素列表 |
| customsDeclaration.updateElements | customsAcceptance.updateElements | 更新报关要素 |

## 五、数据库变更

| 原表名/列名 | 新表名/列名 | SQL |
|-------------|-------------|-----|
| customs_declaration | customs_acceptance | ALTER TABLE customs_declaration RENAME TO customs_acceptance; |
| customs_declaration_file | customs_acceptance_file | ALTER TABLE customs_acceptance_file RENAME TO customs_acceptance_file; |
| customs_declaration_id (shipment_order) | customs_acceptance_id | ALTER TABLE shipment_order CHANGE customs_declaration_id customs_acceptance_id BIGINT; |
| customs_declaration_id (bulk_shipment) | customs_acceptance_id | ALTER TABLE bulk_shipment CHANGE customs_declaration_id customs_acceptance_id BIGINT; |
| customs_declaration_id (material_shipment) | customs_acceptance_id | ALTER TABLE material_shipment CHANGE customs_declaration_id customs_acceptance_id BIGINT; |
| customs_declaration_id (customs_declaration_file) | customs_acceptance_id | ALTER TABLE customs_acceptance_file CHANGE customs_declaration_id customs_acceptance_id BIGINT NOT NULL; |

---

## 六、优化执行策略（使用 mv 重命名）

### 执行原则
1. **文件重命名使用 `git mv`**：保留 git 历史，避免重写文件
2. **先重命名文件，再修改内容**：减少冲突
3. **按依赖顺序执行**：从底层到上层
4. **批量替换引用**：使用 sed/IDE 批量替换

### 阶段一：后端领域层重构

```bash
# 1. 重命名枚举文件
git mv CustomsDeclarationStatus.java CustomsAcceptanceStatus.java

# 2. 重命名实体文件
git mv CustomsDeclaration.java CustomsAcceptance.java
git mv CustomsDeclarationFile.java CustomsAcceptanceFile.java

# 3. 重命名 Repository 文件
git mv CustomsDeclarationRepository.java CustomsAcceptanceRepository.java
git mv CustomsDeclarationFileRepository.java CustomsAcceptanceFileRepository.java

# 4. 修改文件内容（类名、引用）
# 使用 sed 或 IDE 批量替换
```

### 阶段二：后端应用层重构

```bash
# 1. 重命名 DTO/Query 文件
git mv CustomsDeclarationDto.java CustomsAcceptanceDto.java
git mv CustomsDeclarationFileDto.java CustomsAcceptanceFileDto.java
git mv CustomsDeclarationPreviewDto.java CustomsAcceptancePreviewDto.java
git mv CustomsDeclarationQuery.java CustomsAcceptanceQuery.java

# 2. 重命名 Converter 文件
git mv CustomsDeclarationConverter.java CustomsAcceptanceConverter.java
git mv CustomsDeclarationFileConverter.java CustomsAcceptanceFileConverter.java

# 3. 重命名 Support 文件
git mv CustomsDeclarationDocumentBuilder.java CustomsAcceptanceDocumentBuilder.java
git mv CustomsDeclarationExportAggregator.java CustomsAcceptanceExportAggregator.java
git mv CustomsDeclarationExcelFiller.java CustomsAcceptanceExcelFiller.java
git mv CustomsDeclarationExportContext.java CustomsAcceptanceExportContext.java

# 4. 重命名 Service 和 Controller
git mv CustomsDeclarationService.java CustomsAcceptanceService.java
git mv CustomsDeclarationController.java CustomsAcceptanceController.java

# 5. 修改文件内容（类名、引用）
```

### 阶段三：前端重构

```bash
# 1. 重命名枚举文件
git mv CustomsDeclarationStatus.ts CustomsAcceptanceStatus.ts

# 2. 重命名 DTO/Query 文件
git mv CustomsDeclarationDto.ts CustomsAcceptanceDto.ts
git mv CustomsDeclarationFileDto.ts CustomsAcceptanceFileDto.ts
git mv CustomsDeclarationPreviewDto.ts CustomsAcceptancePreviewDto.ts
git mv CustomsDeclarationQuery.ts CustomsAcceptanceQuery.ts

# 3. 重命名 API 文件
git mv customsDeclarationApi.ts customsAcceptanceApi.ts

# 4. 重命名 Vue 组件
git mv CustomsDeclarationMgr.vue CustomsAcceptanceMgr.vue
git mv CustomsDeclarationEdit.vue CustomsAcceptanceEdit.vue
git mv CustomsDeclarationRequests.vue CustomsAcceptanceRequests.vue
git mv CustomsDeclarationShipments.vue CustomsAcceptanceShipments.vue
git mv CustomsDeclarationDocuments.vue CustomsAcceptanceDocuments.vue
git mv CustomsDeclarationElements.vue CustomsAcceptanceElements.vue

# 5. 修改文件内容（引用、API路径）
```

### 阶段四：批量替换引用

后端替换命令：
```bash
# 在 motives-erp-service 目录下执行
find . -name "*.java" -exec sed -i '' 's/CustomsDeclaration/CustomsAcceptance/g' {} \;
find . -name "*.java" -exec sed -i '' 's/customsDeclaration/customsAcceptance/g' {} \;
find . -name "*.java" -exec sed -i '' 's/CUSTOMS_DECLARATION/CUSTOMS_ACCEPTANCE/g' {} \;
find . -name "*.java" -exec sed -i '' 's/customs_declaration/customs_acceptance/g' {} \;
```

前端替换命令：
```bash
# 在 motives-erp-ui 目录下执行
find . -name "*.ts" -o -name "*.vue" | xargs sed -i '' 's/CustomsDeclaration/CustomsAcceptance/g'
find . -name "*.ts" -o -name "*.vue" | xargs sed -i '' 's/customsDeclaration/customsAcceptance/g'
find . -name "*.ts" -o -name "*.vue" | xargs sed -i '' 's/customs-declaration/customs-acceptance/g'
```

---

## 七、验证清单

- [ ] 后端编译通过：`./mvnw compile`
- [ ] 后端测试通过：`./mvnw test`
- [ ] 前端类型检查通过：`npm run typecheck`
- [ ] 页面功能正常
- [ ] API 路径正确
- [ ] 数据库迁移脚本准备就绪

## 八、风险提示

1. **数据库迁移**：生产环境需 DBA 审核，大表重命名需考虑锁表时间
2. **API 兼容性**：如有外部系统调用，需协调升级
3. **缓存清理**：如有 Redis 缓存，需清理相关 key
4. **Git 历史**：使用 `git mv` 保留文件历史，便于追溯
