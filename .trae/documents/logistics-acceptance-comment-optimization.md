# LogisticsAcceptance 注释与文案优化计划

## 一、问题分析

### 1. 命名不一致问题

| 位置 | 当前文案 | 文件 |
|------|---------|------|
| 领域实体类注释 | `物流受理` | [LogisticsAcceptance.java:27](file:///d:/codes/motives-erp/motives-erp-service/src/main/java/com/motiveschina/erp/domain/shipment/logistics/LogisticsAcceptance.java#L27) |
| DomainConstants | `物流受理单` | DomainConstants.java:34-35 |
| Controller | `物流受理单` | LogisticsAcceptanceController.java |
| DTO Schema | `订舱` ❌ | LogisticsAcceptanceDto.java:19 |
| 前端菜单 | `物流受理` ✅ | AppDescriptor.ts:173 |
| 前端页面文案 | `订舱` ❌ | LogisticsAcceptanceMgr.vue, LogisticsAcceptanceEdit.vue |

### 2. 业务含义分析

根据代码分析，`LogisticsAcceptance` 的业务定位是：
- 船务部门对物流处理的单据
- 关联出运委托，管理运输成本分摊
- 与 `CustomsAcceptance`（关务受理）形成对比，分别处理物流和关务两个环节

**命名对比**：
| 模块 | 前端菜单 | 后端注释 | DTO Schema | 前端页面 |
|------|---------|---------|-----------|---------|
| CustomsAcceptance | 关务受理 | 关务受理 | 关务受理 | 关务受理 |
| LogisticsAcceptance | 物流受理 | 物流受理 | 订舱 ❌ | 订舱 ❌ |

### 3. 结论

应统一使用 **"物流受理"**，因为：
1. 与菜单命名一致
2. 与关务受理形成对称命名（物流受理 vs 关务受理）
3. 更准确描述业务范围（物流处理，包括运输成本分摊等）

---

## 二、优化任务

### 任务1：修改后端 DTO Schema 描述

**文件**: `motives-erp-service/src/main/java/com/motiveschina/erp/application/model/dto/LogisticsAcceptanceDto.java`

**修改内容**:
```java
// 修改前
@Schema(description = "订舱")
public class LogisticsAcceptanceDto {

// 修改后
@Schema(description = "物流受理")
public class LogisticsAcceptanceDto {
```

同时修改字段描述：
```java
// 修改前
@Schema(description = "订舱编号", accessMode = Schema.AccessMode.READ_ONLY)
private OrderNo no;

// 修改后
@Schema(description = "物流受理编号", accessMode = Schema.AccessMode.READ_ONLY)
private OrderNo no;
```

### 任务2：修改前端页面文案

**文件**: `motives-erp-ui/src/application/view/manager/LogisticsAcceptanceMgr.vue`

**修改内容**:
- "新建订舱" → "新建物流受理"
- "订舱编号" → "物流受理编号"
- "创建订舱" → "创建物流受理"
- "订舱已创建" → "物流受理已创建"
- "删除该订舱吗" → "删除该物流受理吗"

**文件**: `motives-erp-ui/src/application/view/domain/delivery/LogisticsAcceptanceEdit.vue`

**修改内容**:
- "订舱" → "物流受理"
- "订舱基本信息" → "物流受理基本信息"
- "提交后订舱将生效" → "提交后物流受理将生效"
- "撤销该订舱吗" → "撤销该物流受理吗"
- "删除该订舱吗" → "删除该物流受理吗"

---

## 三、影响范围

### 需要修改的文件

| 文件 | 修改内容 |
|------|---------|
| LogisticsAcceptanceDto.java | Schema 描述从"订舱"改为"物流受理" |
| LogisticsAcceptanceMgr.vue | 所有"订舱"文案改为"物流受理" |
| LogisticsAcceptanceEdit.vue | 所有"订舱"文案改为"物流受理" |

### 无需修改的文件

以下文件已正确使用"物流受理"或"物流受理单"：
- LogisticsAcceptance.java ✅（物流受理）
- LogisticsAcceptanceController.java ✅（物流受理单）
- DomainConstants.java ✅（物流受理单）
- AppDescriptor.ts ✅（物流受理）

---

## 四、验证步骤

1. 执行 `./mvnw compile` 确保后台编译通过
2. 执行 `npm run typecheck` 确保前端类型正确