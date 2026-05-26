# 合并物料需求面板计划

## 背景

后端已将 `ProductionMaterialRequest` 合并到 `MaterialRequest`，但前端仍有遗留代码：
- `ProductionMaterialRequestDto.ts` 等文件未删除
- 多个组件使用 `ProductionMaterialRequestDto` 而非 `MaterialRequestDto`
- BulkBomEdit.vue 和 VasBomMaterialRequests.vue 有两个独立面板（采购需求 + 发料需求）

## 目标

1. 删除前端遗留的 `ProductionMaterialRequestDto` 相关文件
2. 统一使用 `MaterialRequestDto`
3. 合并两个面板为一个"物料需求"面板

---

## 实施步骤

### 步骤 1：删除前端遗留文件

| 文件 | 操作 |
|------|------|
| `ProductionMaterialRequestDto.ts` | 删除 |
| `ProductionMaterialRequestItemDto.ts` | 删除 |
| `ProductionMaterialRequestQuery.ts` | 删除 |

### 步骤 2：修改 API 文件

| 文件 | 修改内容 |
|------|---------|
| `bulkBomApi.ts` | 删除 `listProductionMaterialRequests` 方法，删除 `ProductionMaterialRequestDto` import |
| `vasBomApi.ts` | 删除 `listProductionMaterialRequests` 方法，删除 `ProductionMaterialRequestDto` import，删除 `MaterialCalculateResult` 中的 `productionMaterialRequests` 字段 |
| `productionScheduleApi.ts` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |
| `materialReceiptApi.ts` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |
| `materialTransferScheduleApi.ts` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |
| `productionMaterialReturnApi.ts` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |

### 步骤 3：修改 DTO 文件

| 文件 | 修改内容 |
|------|---------|
| `MaterialCalculateResultDto.ts` | 删除 `productionMaterialRequests` 字段，删除 `ProductionMaterialRequestDto` import |
| `MaterialBatchDto.ts` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |
| `MaterialTransferScheduleDto.ts` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |

### 步骤 4：合并 BulkBomEdit.vue 面板

**当前结构：**
- 采购需求面板（第 90-147 行）
- 发料需求面板（第 149-180 行）

**修改方案：**
合并为一个"物料需求"面板，列组划分：
- 基本信息：物料、供应商、订单、用途、客户指定
- 采购进度：需求量、已采购、待获取、采购完成
- 生产进度：工厂、生产需求、已发料、齐料状态

**具体修改：**
1. 删除 `ProductionMaterialRequestDto` import
2. 删除 `state.productionRequests`
3. 删除 `listProductionMaterialRequests` 调用
4. 合并两个 `<el-table>` 为一个

### 步骤 5：合并 VasBomMaterialRequests.vue 面板

**当前结构：**
- 采购需求面板（第 2-55 行）
- 发料需求面板（第 57-88 行）

**修改方案：**
同 BulkBomEdit.vue，合并为一个面板

**具体修改：**
1. 删除 `ProductionMaterialRequestDto` import
2. 删除 `productionRequests` ref
3. 删除 `productionLoading`
4. 删除 `listProductionMaterialRequests` 调用
5. 合并两个 `<el-table>` 为一个

### 步骤 6：修改其他组件

| 文件 | 修改内容 |
|------|---------|
| `MaterialReceiptAddDialog.vue` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |
| `ProductionMaterialReturnEdit.vue` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |
| `StockTransferOrderSchedules.vue` | 将 `ProductionMaterialRequestDto` 改为 `MaterialRequestDto` |

### 步骤 7：验证

运行前端类型检查：`npm run typecheck`

---

## 影响范围

| 类型 | 文件数 |
|------|--------|
| 删除文件 | 3 |
| 修改 API | 6 |
| 修改 DTO | 3 |
| 修改组件 | 5 |

## 风险评估

| 风险项 | 等级 | 说明 |
|--------|------|------|
| 编译错误 | 低 | MaterialRequestDto 已包含所有字段 |
| 运行时错误 | 低 | 后端 API 已统一返回 MaterialRequestDto |
| 功能缺失 | 无 | 合合面板不影响功能 |