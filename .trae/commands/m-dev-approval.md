---
description: 钉钉审批流开发入口。用法：/m-dev-approval <审批流名称或聚合根名称>
---

为 $1 开发审批流程，钉钉审批的表单配置如下： 
$2

严格按四步工作流（确认单据→状态流转→概要设计→决策确认）引导开发，基于现有标准文档和案例进行填充式设计。

---

## 输入

用户需要提供：
- **目标聚合根**（系统现有实体）：如 MaterialPurchaseContract、PaymentRequest
- **钉钉审批流程的表单**： 可能是json，或者html的页面文本复制等。
- 钉钉表单信息（可选）：JSON 或文本描述


如果用户没有提供明确输入，使用 **question** 工具询问。

---

## 前置核心规则

**核心定位**：
- 用户输入：系统的聚合根（单据）
- 核心流程：点击提交 → 对接钉钉审批流 → 审批通过 → 更新聚合根状态

**状态流转核心思路**（非固定规则，需根据业务确认）：

| 操作 | 单据状态 | 说明 |
|------|----------|------|
| 用户保存 | DRAFT（草稿） | 用户编辑保存，未提交审批 |
| 点击提交 | REVIEW（审批中） | 进入钉钉审批流程 |
| 审批通过 | EFFECTIVE（已生效） | 审批完成，业务生效（目前基本都是 EFFECTIVE） |
| 审批驳回 | REFUSE（已驳回） | 审批人驳回至发起人 |
| 审批撤回 | REFUSE（已撤回） | 发起人主动撤回（状态同驳回） |

> **注意**：审批通过状态目前基本都是 EFFECTIVE，但需根据业务场景确认。

---

## 步骤

### 1. 如果用户没有提供明确输入，询问审批流信息

使用 **question** 工具询问：
> "你要开发什么审批流？请提供：审批流名称、目标聚合根（系统实体名称）、钉钉表单信息（如有）。"

### 2. 步骤1：确认单据对接审批

#### 2.1 信息收集

使用 **question** 工具确认关键信息：

**必问项**：
- 审批流名称（中文）
- 目标聚合根（系统现有实体名称）
- 钉钉表单信息（主表字段 + 明细表字段，如有）
- 提交审批的按钮名称（如"提交"、"提交审批"）
- 用户是否可以撤销审批

**调研工具**：
- 使用 `gitnexus_query({query: "实体名 review"})` 查找现有审批流案例
- 使用 `gitnexus_context({name: "实体名"})` 查实体现有状态和方法
- 使用 `glob({pattern: "**/*ReviewHandler.java"})` 查找现有案例

#### 2.2 钉钉表单字段结构对齐

**输出格式**：

#### 主表字段映射

| 钉钉表单字段 | 字段类型 | 业务含义 | 必填 | 对应实体属性 | 说明 |
|-------------|---------|---------|------|-------------|------|
| 标题 | Text | 审批标题 | ✓ | buildTitle() | 组合生成 |
| 单据编号 | Text | 单号 | ✓ | no | 实体属性 |
| 金额 | Text | 总金额 | ✓ | amount.totalAmountWithTax | 精度处理 |
| 明细 | Text | 明细描述 | ✓ | buildDetailText() | 组合生成 |

#### 明细表字段映射（如有）

| 钉钉表单字段 | 字段类型 | 业务含义 | 必填 | 对应实体属性 | 说明 |
|-------------|---------|---------|------|-------------|------|

#### 字段组织逻辑说明

- 主表与明细表关联方式（OneToMany + ManyToOne）
- 钉钉表单生成规则（buildFormValues 方法）
- 特殊字段处理逻辑（金额精度、日期格式等）

**等待用户确认后进入步骤3。**

---

### 3. 步骤2：确认状态流转设计

#### 3.1 状态枚举定义（核心思路）

**状态枚举模板**（参考现有案例 MaterialPurchaseContractStatus）：

```java
@Getter
@AllArgsConstructor
public enum XxxStatus implements DomainEnum {
    DRAFT,      // 草稿中
    REVIEW,     // 审批中
    REFUSE,     // 已驳回（驳回/撤销共用）
    EFFECTIVE;  // 已生效（审批通过）
}
```

> **注意**：
> - 审批通过状态目前基本都是 `EFFECTIVE`
> - 驳回和撤销共用 `REFUSE` 状态（根据现有案例）
> - 如有业务需要可新增 `REVOKED` 状态

#### 3.2 状态流转规则表

| 当前状态 | 触发操作 | 目标状态 | 说明 |
|---------|---------|---------|------|
| DRAFT | 保存 | DRAFT | 草稿保存，状态不变 |
| DRAFT | 提交审批 | REVIEW | 发起钉钉审批 |
| DRAFT | 删除 | - | 草稿可删除 |
| REVIEW | 审批通过 | EFFECTIVE | 业务生效 |
| REVIEW | 审批驳回 | REFUSE | 审批人驳回 |
| REVIEW | 发起人撤回 | REFUSE | 状态同驳回 |
| REFUSE | 重新提交 | REVIEW | 修改后重新提交 |

#### 3.3 状态流转图

```
                    ┌─────────────────────────────────────────┐
                    │                                         │
                    ▼                                         │
              ┌─────────┐      保存       ┌─────────┐         │
              │  DRAFT  │ ───────────────▶│  DRAFT  │         │
              │ (草稿)  │◀───────────────│ (草稿)  │         │
              └────┬────┘                 └─────────┘         │
                   │                                           │
                   │ 提交审批                                  │ 删除
                   ▼                                           │
              ┌─────────┐                                     │
              │ REVIEW  │                                     │
              │(审批中) │                                     │
              └────┬────┘                                     │
                   │                                           │
         ┌─────────┼─────────┐                               │
         │                   │                               │
         │ 审批通过          │ 审批驳回/撤回                  │
         ▼                   ▼                               │
    ┌───────────┐       ┌─────────┐                          │
    │ EFFECTIVE │       │ REFUSE  │                          │
    │ (已生效)  │       │(已驳回) │                          │
    └───────────┘       └────┬────┘                          │
                              │                               │
                              │ 重新提交                      │
                              ▼                               │
                         ┌─────────┐                          │
                         │ REVIEW  │──────────────────────────┘
                         │(审批中) │
                         └─────────┘
```

#### 3.4 实体状态方法（参考现有案例）

```java
/**
 * 提交审批
 * 职责：状态流转
 * 规则：仅草稿、已驳回可提交
 */
public void review() {
    AssertionUtils.must(
        this.status == DRAFT || this.status == REFUSE,
        "只有草稿、已驳回可提交"
    );
    this.status = REVIEW;
}

/**
 * 审批通过（生效）
 * 职责：状态流转 + 业务生效
 * 规则：仅审批中可通过
 */
public void effective() {
    AssertionUtils.must(this.status == REVIEW, "只有审批中可生效");
    this.status = EFFECTIVE;
}

/**
 * 审批驳回/撤销
 * 职责：状态流转
 * 规则：仅审批中可驳回
 */
public void refuse() {
    AssertionUtils.must(this.status == REVIEW, "只有审批中可驳回");
    this.status = REFUSE;
}
```

**询问用户**：
- 状态流转设计是否符合业务需求？
- 审批通过后的业务生效操作（如有特殊逻辑）
- 用户是否可以撤销审批？

**等待用户确认后进入步骤4。**

---

### 4. 步骤3：概要设计

#### 4.1 核心架构图

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              应用层 (Application)                            │
│  ┌──────────────┐   ┌───────────────────┐   ┌────────────────────────────┐ │
│  │ XxxService   │   │ XxxController     │   │ XxxReviewHandler           │ │
│  │              │   │                   │   │                            │ │
│  │ review()     │   │ REST API 入口     │   │ supports(domain)           │ │
│  │ revoke()     │   │                   │   │ supports(approval)         │ │
│  └──────┬───────┘   └───────────────────┘   │ startReview()              │ │
│         │                                   │ handleResult()             │ │
│         │                                   │ revokeReview()  ← 新增      │ │
│         │                                   └─────────────┬──────────────┘ │
│         │                                                 │                │
│         ▼                                                 │                │
│  ┌──────────────────┐                                    │                │
│  │ ReviewManager    │◀───────────────────────────────────┘                │
│  │                  │                                                     │
│  │ startReview()    │                                                     │
│  │ revokeReview()   │← 新增                                                │
│  │ refreshReview()  │                                                     │
│  └────────┬─────────┘                                                     │
└───────────┼─────────────────────────────────────────────────────────────────┘
            │
            │ startProcessInstance() / revokeProcessInstance()
            ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              钉钉平台 (DingTalk)                             │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                      钉钉审批流程                                      │  │
│  │                                                                      │  │
│  │   发起审批 ──▶ 审批人1 ──▶ 审批人2 ──▶ ... ──▶ 审批结果               │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘
            │
            │ 回调通知
            ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              领域层 (Domain)                                 │
│  ┌────────────────────┐   ┌────────────────────┐   ┌────────────────────┐ │
│  │ 业务实体            │   │ DingApproval       │   │ DingApproval       │ │
│  │ (含status字段)      │   │ (审批实例)          │   │ BasicInfo           │ │
│  │                    │   │                    │   │                    │ │
│  │ review()           │   │ processInstanceId  │   │ name               │ │
│  │ effective()        │   │ status             │   │ no                 │ │
│  │ refuse()           │   │ result             │   │                    │ │
│  │ revoke()           │   │                    │   │                    │ │
│  └────────────────────┘   └────────────────────┘   └────────────────────┘ │
│           ▲                        │                        ▲             │
│           │                        │                        │             │
│           └────────────────────────┴────────────────────────┘             │
│                        审批关联关系                                          │
└─────────────────────────────────────────────────────────────────────────────┘

调用链路：
  
  【发起审批】
  Service.review() ──▶ ReviewManager.startReview() ──▶ Handler.startReview() ──▶ DingClient.startProcessInstance()
                                                                                                    │
                                                                                                    ▼
                                                                                               钉钉审批流程
                                                                                                    │
                                                                                                    ▼
  【审批通过回调】
  BusinessEntity.effective() ◀── XxxManager.effectiveContract() ◀── Handler.handleResult() ◀── ReviewManager.refreshReview()
  
  【撤回/撤销】
  Service.revoke() ──▶ ReviewManager.revokeReview() ──▶ Handler.revokeReview() ──▶ if(REVIEW) entity.refuse()
                                                          └─────────────────────────└─▶ if(EFFECTIVE) XxxManager.revokeContract()
```

#### 4.2 架构规则（必读）

| 层级 | 职责 | 可调用 | 禁止调用 |
|------|------|--------|---------|
| **Service** | 委托、事务控制 | Repository、Manager、ReviewManager | DingClient、DingApprovalRepository |
| **ReviewManager** | 统一调度审批操作 | DingClient、DingApprovalRepository、Handler | Service、Manager |
| **ReviewHandler** | 状态判断 + 业务分发 | Manager、Repository | DingClient |
| **Manager** | 业务逻辑核心 | Repository、Domain | Service、Handler |

**核心原则**：
1. 所有审批操作必须通过 ReviewManager
2. Handler 负责 状态判断，Service 只负责委托
3. Manager 负责 业务处理（effectiveContract、revokeContract）

#### 4.3 接口清单

| 接口类型 | 接口命名 | 路由 | 作用 | 参考文档 |
|---------|---------|------|------|---------|
| 保存 | xxx.save | POST | 创建/更新草稿 | controller.md |
| 查询 | xxx.query | GET | 分页查询 | controller.md |
| 详情 | xxx.getById | GET | 单条详情 | controller.md |
| 删除 | xxx.delete | POST | 删除草稿 | controller.md |
| 提交 | xxx.submit | POST | 提交审批 | controller.md |
| 撤回 | xxx.revoke | POST | 撤回审批 | controller.md |

#### 4.3 ReviewHandler 实现要点（三个核心方法）

| 方法 | 职责 | 触发场景 | 实现要点 |
|------|------|---------|---------|
| `supports(domain)` | 判断能否发起审批 | Service.review() | `return domain instanceof Xxx;` |
| `supports(approval)` | 判断能否处理回调 | 钉钉回调 | `return BUSINESS_TYPE.equals(approval.getBasicInfo().getName());` |
| `startReview()` | 发起审批 | Service.review() | 构建 FormValues + 调用 DingClient |
| `handleResult()` | 处理审批回调 | 钉钉回调 | 调用 Manager.effectiveContract() |
| `revokeReview()` | 撤回审批 | Service.revoke() | **状态判断** + REVIEW→refuse / EFFECTIVE→Manager.revokeContract |

**revokeReview 方法示例**（状态判断在 Handler 中）：

```java
@Override
public void revokeReview(Xxx entity, DingApproval approval) {
    if (entity.getStatus() == XxxStatus.REVIEW) {
        entity.refuse();
        repository.save(entity);
    } else if (entity.getStatus() == XxxStatus.EFFECTIVE) {
        xxxManager.revokeContract(entity);
    } else {
        throw BusinessException.of("只有审批中或已生效可撤销");
    }
}
```

#### 4.4 Manager 业务方法（新增）

| 方法 | 职责 | 触发场景 |
|------|------|---------|
| `effectiveContract()` | 审批通过生效 | Handler.handleResult() |
| `revokeContract()` | 撤销合同 | Handler.revokeReview() |

**Manager 方法示例**：

```java
public void effectiveContract(Xxx entity) {
    entity.effective();
    repository.save(entity);
    // 业务生效操作
    generateContractFile(entity);
    syncRelatedData(entity);
}

public void revokeContract(Xxx entity) {
    entity.revoke();
    repository.save(entity);
    // 业务回退操作
    syncRelatedData(entity);
}
```

#### 4.5 Service 方法（只负责委托）

**重要**：Service 不做状态判断，只负责委托

```java
public XxxDto review(Long id) {
    var entity = repository.require(id);
    reviewManager.startReview(entity);  // ✓ 委托给 ReviewManager
    repository.save(entity);
    return converter.toDto(entity);
}

public XxxDto revoke(Long id) {
    var entity = repository.require(id);
    reviewManager.revokeReview(entity);  // ✓ 委托给 ReviewManager
    return converter.toDto(entity);
}
```

#### 4.6 代码结构要素清单

| 层级 | 文件 | 操作类型 | 说明 | 参考文档 |
|------|------|---------|------|---------|
| Domain | Xxx.java | 新增/修改 | 主实体定义（状态方法：review/effective/refuse/revoke） | entity.md |
| Domain | XxxStatus.java | 新增/修改 | 状态枚举：DRAFT/REVIEW/EFFECTIVE/REFUSE/REVOKED | entity.md |
| Domain | XxxEntry.java | 新增（如有明细） | 明细实体 | entity.md |
| Application | XxxDto.java | 新增/修改 | DTO | model.md |
| Application | XxxQuery.java | 新增/修改 | 查询对象 | model.md |
| Application | XxxAction.java | 新增 | Action 权限 | model.md |
| Application | XxxActionChecker.java | 新增 | 权限检查（按状态判断） | model.md |
| Application | XxxService.java | 新增/修改 | Service（review、revoke 方法，只委托） | service.md |
| Application | XxxController.java | 新增/修改 | Controller（xxx.review/revoke） | controller.md |
| Application | XxxConverter.java | 新增/修改 | 转换器 | converter.md |
| Application | XxxRepository.java | 新增/修改 | Repository | query.md |
| Application | XxxManager.java | 新增/修改 | Manager（effectiveContract、revokeContract 方法） | service.md |
| Application | XxxReviewHandler.java | 新增 | 审批处理器（startReview + handleResult + revokeReview） | approval-flow.md |

**等待用户确认后进入步骤5。**

---

### 5. 步骤4：决策确认

#### 5.1 完整业务流程图

```
                              ┌───────────────────┐
                              │   用户创建单据     │
                              └─────────┬─────────┘
                                        │
                                        ▼
                              ┌───────────────────┐
                              │   填写表单数据     │
                              └─────────┬─────────┘
                                        │
                                        ▼
                              ┌───────────────────┐
                              │    操作选择        │
                              └─────────┬─────────┘
                                        │
                    ┌───────────────────┼───────────────────┐
                    │                                       │
                    │ 保存                                  │ 提交
                    ▼                                       ▼
          ┌─────────────────┐                     ┌─────────────────┐
          │ 保存为草稿       │                     │   提交审批       │
          │    DRAFT        │                     │    REVIEW       │
          └────────┬────────┘                     └────────┬────────┘
                   │                                       │
                   │                                       ▼
                   │                             ┌─────────────────┐
                   │                             │  钉钉审批流程    │
                   │                             └────────┬────────┘
                   │                                      │
                   │                       ┌──────────────┼──────────────┐
                   │                       │              │              │
                   │                       │ 通过         │ 驳回         │ 撤回
                   │                       ▼              ▼              ▼
                   │             ┌───────────────┐ ┌───────────┐ ┌───────────┐
                   │             │  审批通过      │ │ 审批驳回   │ │  已撤回   │
                   │             │  EFFECTIVE    │ │  REFUSE   │ │  REFUSE   │
                   │             └───────┬───────┘ └─────┬─────┘ └─────┬─────┘
                   │                     │               │             │
                   │                     │               └──────┬──────┘
                   │                     │                      │
                   │                     │               修改后重新提交
                   │                     │                      │
                   │                     │                      ▼
                   │                     │             ┌─────────────────┐
                   │                     │             │   提交审批       │
                   │                     │             │    REVIEW       │
                   │                     │             └─────────────────┘
                   │                     │
                   ▼                     ▼
          ┌─────────────────┐   ┌─────────────────┐
          │  返回编辑        │   │   业务生效       │
          └─────────────────┘   └─────────────────┘
```

#### 5.2 数据关系图

```
┌─────────────────────────────────┐         ┌─────────────────────────────────┐
│              Xxx                 │         │         DingApproval            │
│         (业务实体)                │         │         (审批实例)               │
├─────────────────────────────────┤         ├─────────────────────────────────┤
│ id: Long (PK)                    │         │ id: Long (PK)                    │
│ status: String                   │◀────────│ processInstanceId: String       │
│ no: OrderNo                      │  1..*   │ status: String                   │
│ createAt: LocalDate              │         │ result: String                   │
│                                  │         │                                  │
│ review()                         │         │                                  │
│ effective()                      │         │                                  │
│ refuse()                         │         │                                  │
└─────────────────────────────────┘         └───────────────┬─────────────────┘
                                                            │
                                                            │ 1
                                                            │
                                                            ▼
                                            ┌─────────────────────────────────┐
                                            │    DingApprovalBasicInfo        │
                                            │        (审批基础信息)            │
                                            ├─────────────────────────────────┤
                                            │ id: Long                         │
                                            │ no: OrderNo                      │
                                            │ name: String                     │
                                            │                                  │
                                            └─────────────────────────────────┘

关系说明：
  Xxx 1 ──* DingApproval     一个业务实体可关联多个审批实例
  DingApproval * ──1 DingApprovalBasicInfo    多个审批实例共享一个基础信息
```

#### 5.3 业务用例摘要

| 用例名称 | 前置条件 | 触发操作 | 业务结果 |
|---------|---------|---------|---------|
| 保存草稿 | 无 | 点击保存 | 状态保持 DRAFT |
| 提交审批 | DRAFT/REFUSE | 点击提交 | 状态变 REVIEW，发起钉钉审批 |
| 审批通过 | REVIEW | 钉钉回调 | 状态变 EFFECTIVE，业务生效 |
| 审批驳回 | REVIEW | 钉钉回调 | 状态变 REFUSE，可重新提交 |
| 撤回审批 | REVIEW | 点击撤回 | 状态变 REFUSE |
| 重新提交 | REFUSE | 点击提交 | 状态变 REVIEW |

#### 5.4 开发任务清单

**后端任务**：

```
- [ ] 1.1 新增/修改 XxxStatus.java（domain）—— 状态枚举：DRAFT/REVIEW/EFFECTIVE/REFUSE/REVOKED
- [ ] 1.2 新增/修改 Xxx.java（domain）—— 实体状态方法：review/effective/refuse/revoke
- [ ] 1.3 新增/修改 XxxRepository.java —— Repository，参考 query.md
- [ ] 1.4 新增/修改 XxxManager.java —— Manager（effectiveContract、revokeContract 方法）
- [ ] 1.5 新增/修改 XxxService.java —— Service（review、revoke 方法，只委托）
- [ ] 1.6 新增 XxxReviewHandler.java —— 审批处理器（startReview + handleResult + revokeReview）
- [ ] 1.7 新增 XxxAction.java + XxxActionChecker.java —— 权限控制
- [ ] 1.8 新增/修改 XxxController.java —— Controller（xxx.review/revoke）
- [ ] 1.9 配置钉钉模板代码 —— DingProperties
```

**前端任务**：

```
- [ ] 2.1 新增/修改 Xxx.ts（model）—— DTO 定义
- [ ] 2.2 新增/修改 xxx.ts（api）—— API 封装（submit、revoke）
- [ ] 2.3 新增/修改 XxxEdit.vue —— 详情页（含提交/撤回按钮，按 Action 权限控制）
```

**验证任务**：

```
- [ ] 3.1 后端编译验证
- [ ] 3.2 前端类型验证
- [ ] 3.3 功能验证：保存→提交→审批通过→生效
- [ ] 3.4 功能验证：保存→提交→驳回→重新提交
```

#### 5.5 决策选项

使用 **question** 工具询问用户下一步：

| 选项 | 说明 |
|------|------|
| **立即进入代码开发** | 参考 AGENTS.md + doc/backend/approval-flow.md + 现有案例开始实现 |
| **仅存档方案暂不开发** | 将方案保存至 `dev/开发中/<审批流名称>-方案.md` |

---

### 6. 如果用户选择"立即进入代码开发"

引导用户参考：
- `AGENTS.md` 场景索引
- `doc/backend/approval-flow.md` 审批流开发规范
- 现有案例：
  - `MaterialPurchaseContractReviewHandler.java`（采购合同审批）
  - `ProductionContractReviewHandler.java`（加工合同审批）

提示："运行 `/m-dev <审批流名称>` 开始实施开发。"

---

### 7. 如果用户选择"仅存档方案暂不开发"

将方案保存至 `dev/开发中/<审批流名称>-方案.md`。

输出方案文件路径，并提示后续可运行 `/m-dev <审批流名称>` 开始开发。

---

## 输出

完成后输出：
- 完整设计方案（Mermaid 流程图 + 数据关系图 + 任务清单）
- 或方案文件路径（`dev/开发中/<审批流名称>-方案.md`）

---

## 约束

- **严格按四步执行**：禁止擅自增删步骤、禁止简化逻辑
- **必须等待确认**：每一步完成并得到用户确认后，再进入下一步
- **主动提问**：对信息有疑问、缺失或存在歧义时，必须主动提问
- **禁止脑补**：缺乏上下文支撑时必须停止并索要文档，禁止自行猜测
- **基于标准文档**：所有设计必须引用现有标准文档，不得脱离标准创造新架构
- **参考现有案例**：优先参考现有代码案例（MaterialPurchaseContractReviewHandler），而非文档示例
- **状态流转为核心思路**：需根据业务确认，不是固定规则

---

## 经验教训（必读）

### 常见错误与正确做法

| # | 错误做法 | 正确做法 | 根本原因 |
|---|---------|---------|---------|
| 1 | Service 直接调用 DingClient | Service 调用 ReviewManager | 绕过架构一致性 |
| 2 | 状态判断在 Service 中 | 状态判断在 Handler.revokeReview() 中 | 逻辑分散 |
| 3 | Handler 只调用 entity.effective() | Handler 调用 Manager.effectiveContract() | 缺少业务生效操作 |
| 4 | Manager 访问 Service | Manager 不访问 Service | 架构测试失败（循环依赖） |
| 5 | 缺失 revokeReview 方法 | Handler 实现三个方法 | 撤回流程未统一 |
| 6 | 参考文档示例 | 优先参考现有代码案例 | 文档可能过时或错误 |
| 7 | revokeApproval + revoke 两个接口 | 合并成一个 revoke 接口 | 接口冗余 |
| 8 | Service 注入 DingApprovalRepository | Service 只注入 ReviewManager | 依赖过多 |

### 开发要点

1. **优先参考现有代码案例**
   - `MaterialPurchaseContractReviewHandler.java`
   - `ProductionContractReviewHandler.java`

2. **Handler 三个方法必须实现**
   - `startReview()` - 发起审批
   - `handleResult()` - 处理回调
   - `revokeReview()` - 撤回审批（状态判断）

3. **Service 只负责委托**
   - Service 不注入 DingClient、DingApprovalRepository
   - Service 只注入 ReviewManager

4. **编译后运行测试**
   - `./mvnw test` 会检查架构规则
   - Manager 访问 Service 会导致测试失败

---

## 参考资料

| 文件 | 用途 |
|------|------|
| `doc/backend/approval-flow.md` | 审批流开发规范（完整） |
| `doc/backend/entity.md` | 实体设计规范 |
| `doc/backend/service.md` | Service 层设计规范 |
| `doc/backend/controller.md` | Controller 层设计规范 |
| `doc/backend/model.md` | Model 定义规范 |
| MaterialPurchaseContractReviewHandler.java | 现有案例参考（采购合同审批） |
| ProductionContractReviewHandler.java | 现有案例参考（加工合同审批） |
| MaterialPurchaseContractStatus.java | 状态枚举案例参考 |