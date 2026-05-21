# CustomsAcceptance 重构命名检查计划

## 问题概述

昨天将 `CustomsDeclaration` 重构为 `CustomsAcceptance` 后，存在部分遗留的 `declarationId` 命名未更新为 `acceptanceId`。

---

## 发现的问题

### 一、后端问题

#### 1. CustomsAcceptanceController.java - API 参数名问题

| 行号 | API 方法 | 当前参数名 | 应改为 |
|------|----------|------------|--------|
| 89 | addShipmentOrders | `declarationId` | `acceptanceId` |
| 96 | removeShipmentOrder | `declarationId` | `acceptanceId` |
| 103 | listBoundShipmentOrders | `declarationId` | `acceptanceId` |
| 109 | listAvailableShipmentOrders | `declarationId` | `acceptanceId` |
| 115 | listBulkShipments | `declarationId` | `acceptanceId` |
| 121 | listMaterialShipments | `declarationId` | `acceptanceId` |
| 127 | previewDocuments | `declarationId` | `acceptanceId` |
| 133 | generateDocuments | `declarationId` | `acceptanceId` |
| 139 | listDocuments | `declarationId` | `acceptanceId` |
| 180 | getMissingElements | `declarationId` | `acceptanceId` |
| 186 | getDeclarationElements | `declarationId` | `acceptanceId` |

#### 2. CustomsAcceptanceDocumentBuilder.java - 方法参数名问题

| 行号 | 方法名 | 当前参数名 | 应改为 |
|------|--------|------------|--------|
| 43 | buildMaterialGroupKey | `declarationId` | `acceptanceId` |
| 49 | buildBulkGroupKey | `declarationId` | `acceptanceId` |
| 57 | buildMaterialGroups | `declarationId` | `acceptanceId` |
| 75 | buildBulkGroups | `declarationId` | `acceptanceId` |

#### 3. CustomsAcceptanceFileRepository.java - Repository 方法参数名问题

| 行号 | 方法签名 | 当前参数名 | 应改为 |
|------|----------|------------|--------|
| 9 | `findByCustomsAcceptanceId(Long declarationId)` | `declarationId` | `acceptanceId` |

#### 4. ProfitManager.java - 局部变量名问题

| 行号 | 当前代码 | 应改为 |
|------|----------|--------|
| 247 | `var declarationId = customsAcceptance.getId();` | `var acceptanceId = customsAcceptance.getId();` |

---

### 二、前端问题

#### 1. customsAcceptanceApi.ts - API 参数名问题

| 行号 | 方法名 | 当前参数名 | 应改为 |
|------|--------|------------|--------|
| 58 | addShipmentOrders | `declarationId` | `acceptanceId` |
| 62 | removeShipmentOrder | `declarationId` | `acceptanceId` |
| 66 | listBoundShipmentOrders | `declarationId` | `acceptanceId` |
| 70 | listAvailableShipmentOrders | `declarationId` | `acceptanceId` |
| 74 | listBulkShipments | `declarationId` | `acceptanceId` |
| 78 | listMaterialShipments | `declarationId` | `acceptanceId` |
| 82 | previewDocuments | `declarationId` | `acceptanceId` |
| 86 | generateDocuments | `declarationId` | `acceptanceId` |
| 90 | listDocuments | `declarationId` | `acceptanceId` |
| 157 | getMissingElements | `declarationId` | `acceptanceId` |
| 161 | getDeclarationElements | `declarationId` | `acceptanceId` |
| 165 | updateElements | `declarationId` | `acceptanceId` |

#### 2. CustomsAcceptanceDocuments.vue - Props 名问题

| 行号 | 当前代码 | 应改为 |
|------|----------|--------|
| 154 | `declarationId: number \| undefined` | `acceptanceId: number \| undefined` |
| 178 | `props.declarationId` | `props.acceptanceId` |
| 185 | `props.declarationId` | `props.acceptanceId` |
| 186 | `props.declarationId` | `props.acceptanceId` |
| 188 | `props.declarationId` | `props.acceptanceId` |
| 198 | `props.declarationId` | `props.acceptanceId` |
| 201 | `props.declarationId` | `props.acceptanceId` |
| 205 | `props.declarationId` | `props.acceptanceId` |
| 221 | `props.declarationId` | `props.acceptanceId` |

#### 3. CustomsAcceptanceElements.vue - Props 名问题

| 行号 | 当前代码 | 应改为 |
|------|----------|--------|
| 51 | `declaration: CustomsAcceptanceDto \| null` | `acceptance: CustomsAcceptanceDto \| null` |
| 76 | `props.declaration?.id` | `props.acceptance?.id` |
| 82 | `props.declaration.id` | `props.acceptance.id` |
| 92 | `props.declaration?.id` | `props.acceptance?.id` |
| 108 | `props.declaration.id` | `props.acceptance.id` |
| 129 | `props.declaration?.id` | `props.acceptance?.id` |

#### 4. CustomsAcceptanceRequests.vue - Props 名问题

| 行号 | 当前代码 | 应改为 |
|------|----------|--------|
| 82 | `declaration: CustomsAcceptanceDto;` | `acceptance: CustomsAcceptanceDto;` |
| 8, 30 | `declaration?.status` | `acceptance?.status` |
| 93 | `props.declaration?.id` | `props.acceptance?.id` |
| 96 | `props.declaration.id` | `props.acceptance.id` |
| 103 | `props.declaration?.id` | `props.acceptance?.id` |
| 106 | `props.declaration.id` | `props.acceptance.id` |
| 118 | `props.declaration.id!` | `props.acceptance.id!` |
| 132 | `props.declaration.id!` | `props.acceptance.id!` |
| 141 | `props.declaration?.id` | `props.acceptance?.id` |

#### 5. CustomsAcceptanceShipments.vue - Props 名问题

| 行号 | 当前代码 | 应改为 |
|------|----------|--------|
| 211 | `declaration: CustomsAcceptanceDto \| null` | `acceptance: CustomsAcceptanceDto \| null` |
| 215 | `props.declaration?.goodType` | `props.acceptance?.goodType` |
| 223 | `props.declaration?.id` | `props.acceptance?.id` |
| 227 | `props.declaration.id` | `props.acceptance.id` |
| 229 | `props.declaration.id` | `props.acceptance.id` |
| 281 | `props.declaration?.id, props.declaration?.version` | `props.acceptance?.id, props.acceptance?.version` |

#### 6. CustomsAcceptanceEdit.vue - 父组件 Props 传递问题

| 行号 | 当前代码 | 应改为 |
|------|----------|--------|
| 76 | `:declaration="detail.data!"` | `:acceptance="detail.data!"` |
| 77 | `:declaration="detail.data"` | `:acceptance="detail.data"` |
| 78 | `:declaration="detail.data"` | `:acceptance="detail.data"` |
| 79 | `:declaration-id="detail.data?.id"` | `:acceptance-id="detail.data?.id"` |

---

### 三、正确的部分 ✅

CustomsAcceptanceService.java 中的方法参数名已正确使用 `acceptanceId`，无需修改。

---

## 修复步骤

### 步骤 1: 修复后端 Controller 层
- 修改 `CustomsAcceptanceController.java` 中所有 `declarationId` 参数名为 `acceptanceId`

### 步骤 2: 修复后端支持类
- 修改 `CustomsAcceptanceDocumentBuilder.java` 中方法参数名
- 修改 `CustomsAcceptanceFileRepository.java` 中方法参数名
- 修改 `ProfitManager.java` 中局部变量名

### 步骤 3: 修复前端 API 层
- 修改 `customsAcceptanceApi.ts` 中所有 `declarationId` 参数名为 `acceptanceId`

### 步骤 4: 修复前端子组件
- 修改 `CustomsAcceptanceDocuments.vue` 中 props 名和引用
- 修改 `CustomsAcceptanceElements.vue` 中 props 名和引用
- 修改 `CustomsAcceptanceRequests.vue` 中 props 名和引用
- 修改 `CustomsAcceptanceShipments.vue` 中 props 名和引用

### 步骤 5: 修复父组件
- 修改 `CustomsAcceptanceEdit.vue` 中的 props 传递

### 步骤 6: 验证
- 执行后端测试: `./mvnw test`
- 执行前端类型检查: `npm run typecheck`

---

## 影响范围

| 层级 | 文件数 | 修改点数 |
|------|--------|----------|
| 后端 Controller | 1 | 11 |
| 后端 Service/Manager/Repository | 3 | 8 |
| 前端 API | 1 | 12 |
| 前端子组件 | 4 | 35+ |
| 前端父组件 | 1 | 4 |
| **合计** | **10** | **70+** |
