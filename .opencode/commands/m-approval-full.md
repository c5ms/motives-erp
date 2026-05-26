---
description: 业务审批流程开发全过程（后端+前端+撤销）。用法：/m-approval-full <审批流名称或聚合根名称>
---

为 $ARGUMENTS 开发完整的审批流程，包含：
- 后端审批发起、审批回调、审批撤销
- 前端审批菜单、审批列表、审批详情、业务单据只读视图、撤销按钮

---

## 输入

用户需要提供：
- **审批流名称**：如"大货预算审批"、"采购收料审批"
- **目标聚合根**：如 BulkBudget、MaterialReceipt
- **钉钉表单字段**（可选）：JSON 或文本描述

如无明确输入，使用 **question** 工具询问。

---

## 重要提醒：业务实体状态差异

> **每个业务实体的状态枚举和方法命名可能不同**，开发前必须先查看该实体的实际定义！

| 业务实体 | 状态枚举 | 审批中状态 | 已生效状态 | 驳回状态 | 撤销状态 |
|---------|---------|-----------|-----------|---------|---------|
| BulkBudget | BulkBudgetStatus | REVIEW | EFFECTIVE | REFUSE | REVOKED |
| MaterialReceipt | MaterialReceiptStatus | REVIEW | EFFECTIVE | REFUSE | **CANCELED** |
| PaymentRequest | PaymentRequestStatus | REVIEW | EFFECTIVE | REFUSE | REVOKED |
| BulkCost | BulkCostStatus | REVIEW | EFFECTIVE | REFUSE | **CANCELLED** |
| BulkQuotation | BulkQuotationStatus | REVIEW | EFFECTIVE | REFUSE | REVOKED |
| PurchaseOrder | PurchaseOrderStatus | **REVIEWING** | EFFECTIVE | **REFUSED** | REVOKED |
| ProductionContract | ProductionContractStatus | **REVIEWING** | EFFECTIVE | **REFUSED** | REVOKED |

**关键差异**：
1. 有的用 `REVIEW`，有的用 `REVIEWING`
2. 有的用 `REFUSE`，有的用 `REFUSED`
3. 有的用 `REVOKED`，有的用 `CANCELED/CANCELLED`

---

## 开发概述

### 开发范围

| 阶段 | 开发内容 | 涉及文件 |
|------|----------|----------|
| **后端触发** | 业务提交时发起审批 | Service.submit() → ReviewManager → Handler |
| **审批生成** | DingApproval 实体创建 | ReviewManager.startReview() → Handler.toDingApproval() |
| **审批回调** | 处理审批结果 | ReviewManager.refreshReview() → Handler.agree/refuse/terminate() |
| **审批撤销** | 撤销审批流程 | Service.revoke() → ReviewManager → Handler.terminate() |
| **前端菜单** | 审批列表管理页 | XxxApprovalMgr.vue、AppDescriptor.ts |
| **审批详情** | 展示审批流程+业务单据 | ApprovalDetailLayout、XxxReadOnlyView |
| **前端撤销** | 撤销按钮功能 | ApprovalDetailLayout（已实现） |

### 现有基础设施（无需开发）

| 基础设施 | 文件 | 说明 |
|---------|------|------|
| 审批协调者 | `ReviewManager.java` | 筛选Handler、同步钉钉数据、撤回审批 |
| 钉钉客户端 | `DingClient.java` | 封装钉钉API |
| 审批实例实体 | `DingApproval.java` | 存储审批流程数据 |
| 业务基本信息 | `DingApprovalBasicInfo.java` | 关联业务实体 |
| 审批详情布局 | `ApprovalDetailLayout.vue` | 展示审批流程+业务单据+撤销按钮 |
| 审批Handler接口 | `ReviewHandler.java` | 定义9个核心方法 |

---

## 一、后端开发（7步）

### 步骤1：确认业务实体状态

**重要**：开发前必须先查看目标实体的状态枚举和方法定义！

```bash
# 查看状态枚举
grep "enum.*Status.*implements DomainEnum" domain/xxx/XxxStatus.java

# 查看状态方法
grep "public void" domain/xxx/Xxx.java
```

### 步骤2：实体状态方法（根据实际情况）

**位置**：`domain/xxx/Xxx.java`

**示例：BulkBudget（标准模式）**

```java
public void review() {
    this.status = REVIEW;
}

public void effective() {
    this.status = EFFECTIVE;
}

public void refuse() {
    AssertionUtils.must(this.status == REVIEW, "只有审批中可驳回");
    this.status = REFUSE;
}

public void revoke() {
    AssertionUtils.must(this.status == EFFECTIVE, "只有已生效可撤销");
    this.status = REVOKED;
}
```

**示例：PurchaseOrder（特殊模式）**

```java
public void submit() {
    this.status = EFFECTIVE;  // 直接生效，无审批中状态
}

public void revoke() {
    this.status = REVOKED;
}
```

**示例：MaterialReceipt（取消模式）**

```java
public void review() {
    this.status = REVIEW;
}

public void effective() {
    this.status = EFFECTIVE;
}

public void refuse() {
    this.status = REFUSE;
}

// 注意：撤销状态是 CANCELED，不是 REVOKED
public void cancel() {
    AssertionUtils.must(this.status == EFFECTIVE, "只有已生效可取消");
    this.status = CANCELED;
}
```

### 步骤3：判断是否需要 Manager

**重要**：Manager 不是必须的！只有在需要额外业务逻辑时才创建。

#### 需要创建 Manager 的场景

当审批生效/驳回后需要执行额外业务逻辑时：

| 场景 | Manager 方法 | 示例 |
|------|-------------|------|
| 需要同步关联数据 | `syncOrderSchedules()` | PurchaseOrder 需同步采购计划 |
| 需要生成后续单据 | `generateContract()` | PurchaseOrder 需生成合同文件 |
| 需要更新关联状态 | `updateRelatedStatus()` | 生产合同需更新生产计划状态 |
| 需要释放资源 | `releaseResources()` | 审批驳回需释放库存 |

#### 不需要 Manager 的场景

当审批只是简单的状态变更，无需额外业务逻辑时：

```java
// ✅ 正确做法：直接在 Handler 中调用 entity 的状态方法
@Override
public void agree(BulkBudget budget) {
    budget.effective();
    budgetRepository.save(budget);
}

@Override
public void refuse(BulkBudget budget) {
    budget.refuse();
    budgetRepository.save(budget);
}
```

#### 现有 Handler 的实际实现

| Handler | 是否使用 Manager | 原因 |
|---------|---------------|------|
| BulkBudgetReviewHandler | ❌ 不使用 | 简单状态变更，无需额外逻辑 |
| MaterialReceiptReviewHandler | ❌ 不使用 | 简单状态变更，无需额外逻辑 |
| PaymentRequestReviewHandler | ❌ 不使用 | 简单状态变更，无需额外逻辑 |
| BulkCostReviewHandler | ❌ 不使用 | 简单状态变更，无需额外逻辑 |
| BulkQuotationReviewHandler | ❌ 不使用 | 简单状态变更，无需额外逻辑 |
| **PurchaseOrderReviewHandler** | ✅ 使用 PurchaseManager | 需同步采购计划状态 |
| **ProductionContractReviewHandler** | ✅ 使用 ProductionManager | 需更新生产计划状态 |

### 步骤4：Manager业务方法（可选，仅在需要时创建）

**位置**：`application/manager/XxxManager.java`

**创建前提**：审批生效/驳回后需要执行额外业务逻辑

```java
/**
 * 业务协调器
 * 职责：封装审批状态变更 + 额外业务逻辑
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class XxxManager {

    private final XxxRepository xxxRepository;

    /**
     * 审批生效（审批通过后）
     */
    public void effectiveXxx(Xxx entity) {
        entity.effective();
        xxxRepository.save(entity);
        // 额外业务逻辑：如同步关联数据、生成后续单据等
        syncRelatedData(entity);
    }

    /**
     * 审批终止（驳回/撤销）
     */
    public void terminateXxx(Xxx entity) {
        if (entity.getStatus() == XxxStatus.REVIEW) {
            entity.refuse();
        } else if (entity.getStatus() == XxxStatus.EFFECTIVE) {
            entity.revoke();
        }
        xxxRepository.save(entity);
        // 额外业务逻辑：如回退关联数据、释放资源等
        rollbackRelatedData(entity);
    }
}
```

**示例：PurchaseManager（有额外业务逻辑）**

```java
public void submitOrder(PurchaseOrder order) {
    order.submit();
    purchaseOrderRepository.save(order);
    syncOrderSchedules(order);  // ✅ 额外逻辑：同步采购计划
}

public void revokeOrder(PurchaseOrder contract) {
    contract.revoke();
    purchaseOrderRepository.save(contract);
    syncOrderSchedules(contract);  // ✅ 额外逻辑：同步采购计划
}
```

### 步骤5：ReviewHandler实现（核心）

**位置**：`application/manager/review/XxxReviewHandler.java`

**ReviewHandler 接口的9个方法**：

| 方法 | 调用时机 | 职责 |
|------|---------|------|
| `supports(AbstractDomainRoot)` | 筛选Handler | 判断能否处理该业务实体 |
| `supports(DingApproval)` | 筛选Handler | 判断能否处理该审批实例 |
| `retrieveDomain(DingApproval)` | 同步审批 | 从审批实例获取业务实体 |
| `toDingApproval(T)` | 发起审批 | 构建审批实例（不调用钉钉） |
| `toDingForm(T)` | 发起审批 | 构建钉钉表单数据 |
| `start(T)` | 发起审批后 | 处理业务状态变更 |
| `agree(T)` | 审批通过 | **两种方式**：直接调用 entity.effective() 或调用 Manager |
| `refuse(T)` | 审批驳回 | **两种方式**：直接调用 entity.refuse() 或调用 Manager |
| `terminate(T)` | 审批撤销/终止 | **两种方式**：直接调用 entity.refuse() 或调用 Manager |

#### 方式一：直接调用 entity（大多数情况）

当审批只是简单的状态变更，无需额外业务逻辑时：

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class XxxReviewHandler implements ReviewHandler<Xxx> {

    private final XxxRepository repository;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof Xxx;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_XXX);
    }

    @Override
    public Xxx retrieveDomain(DingApproval approval) {
        Long entityId = approval.getBasicInfo().getId();
        return repository.require(entityId);
    }

    @Override
    public DingApproval toDingApproval(Xxx entity) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getXxx();

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(buildTitle(entity));
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(entity.getId());
        approval.getBasicInfo().setNo(entity.getNo());

        return approval;  // 只返回对象，不调用钉钉API
    }

    @Override
    public List<FormComponentValueVo> toDingForm(Xxx entity) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(entity.getNo().toString(), "系统编号"));
        formValues.add(DingClient.buildMultiSelectComponent(
            List.of(String.valueOf(ServiceUtils.getCurrentUser().getDeptId())), "部门"
        ));
        return formValues;
    }

    @Override
    public void start(Xxx entity) {
        entity.review();
        repository.save(entity);
    }

    // ✅ 直接调用 entity 的状态方法
    @Override
    public void agree(Xxx entity) {
        entity.effective();
        repository.save(entity);
    }

    @Override
    public void refuse(Xxx entity) {
        entity.refuse();
        repository.save(entity);
    }

    @Override
    public void terminate(Xxx entity) {
        entity.refuse();
        repository.save(entity);
    }

    private String buildTitle(Xxx entity) {
        return String.format("xxx审批 - %s", entity.getNo());
    }
}
```

#### 方式二：调用 Manager（需要额外业务逻辑时）

当审批生效/驳回后需要执行额外业务逻辑时：

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class XxxReviewHandler implements ReviewHandler<Xxx> {

    private final XxxRepository repository;
    private final XxxManager xxxManager;  // ✅ 注入 Manager
    private final DingProperties dingProperties;

    // ... 其他方法同上 ...

    // ✅ 调用 Manager 处理状态变更 + 额外业务逻辑
    @Override
    public void agree(Xxx entity) {
        xxxManager.effectiveXxx(entity);
    }

    @Override
    public void refuse(Xxx entity) {
        xxxManager.terminateXxx(entity);
    }

    @Override
    public void terminate(Xxx entity) {
        xxxManager.terminateXxx(entity);
    }
}
```

### 步骤6：Service方法（只委托）

**位置**：`application/service/XxxService.java`

```java
@Transactional(rollbackFor = Exception.class)
public XxxDto submit(Long id) {
    var entity = repository.require(id);
    reviewManager.startReview(entity);
    return converter.toDto(entity);
}

@Transactional(rollbackFor = Exception.class)
public XxxDto revoke(Long id) {
    var entity = repository.require(id);
    reviewManager.revokeReview(entity);
    return converter.toDto(entity);
}
```

### 步骤7：Controller接口

**位置**：`application/controller/XxxController.java`

```java
@Operation(summary = "提交审批")
@PostMapping("xxx.submit")
public XxxDto submit(@RequestParam Long id) {
    return service.submit(id);
}

@Operation(summary = "撤销")
@PostMapping("xxx.revoke")
public XxxDto revoke(@RequestParam Long id) {
    return service.revoke(id);
}
```

### 步骤8：Action权限

**位置**：`application/actions/XxxAction.java`

```java
@Getter @Setter
@Accessors(chain = true)
public class XxxAction implements Action {
    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();
}
```

---

## 二、ReviewManager 协调流程（核心理解）

### 发起审批流程

```
Service.submit()
  → ReviewManager.startReview(entity)
      → Handler.toDingApproval(entity)          // 构建审批实例
      → Handler.toDingForm(entity)              // 构建表单数据
      → DingClient.startProcessInstance()       // 调用钉钉API（Manager调用）
      → DingApproval.setProcessInstanceId()     // 设置审批ID
      → dingApprovalRepository.save(approval)   // 保存审批实例
      → Handler.start(entity)                   // 处理业务状态变更
```

### 审批回调流程

```
钉钉回调 / 定时同步
  → ReviewManager.refreshReview(approval)
      → DingClient.getProcessInstance()         // 同步钉钉数据
      → applyProcessInstanceToApproval()        // 更新审批实例
      → dingApprovalRepository.save(approval)   // 保存审批实例
      
      → 根据审批状态调用Handler方法：
          - COMPLETED + agree  → Handler.agree(entity) → Manager.effectiveXxx()
          - COMPLETED + refuse → Handler.refuse(entity) → Manager.terminateXxx()
          - TERMINATED         → Handler.terminate(entity) → Manager.terminateXxx()
```

### 撤销审批流程

```
Service.revoke()
  → ReviewManager.revokeReview(entity)
      → DingApprovalRepository.findByBasicInfoId()  // 查找审批实例
      → DingClient.revokeProcessInstance()          // 调用钉钉撤回API
      → approval.setStatus(TERMINATED)              // 更新审批状态
      → dingApprovalRepository.save(approval)       // 保存审批实例
      → Handler.terminate(entity)                   // 调用 Manager.terminateXxx()
```

---

## 三、前端开发（5步）

### 步骤1：审批菜单配置

**位置**：`application/AppDescriptor.ts`

```typescript
{
  label: "审批",
  icon: markRaw(Stamp),
  children: [
    {label: "xxx审批", name: SystemPages.xxx_approval_mgr, 
     path: "/XxxApprovalMgr", component: XxxApprovalMgr},
  ]
}
```

### 步骤2：审批列表页开发

**位置**：`application/view/manager/XxxApprovalMgr.vue`

参考：`PurchaseApprovalMgr.vue` 或 `QuotationApprovalMgr.vue`

### 步骤3：审批详情页组件

使用现有组件：`ApprovalDetailLayout.vue`（已包含撤销按钮）

### 步骤4：业务单据只读视图

**位置**：`application/view/domain/approval/XxxReadOnlyView.vue`

**Props命名规范**：

| 业务实体 | Props属性名 |
|---------|-----------|
| BulkBudget | `budget` |
| MaterialReceipt | `receipt` |
| PaymentRequest | `payment` |
| BulkCost | `cost` |
| BulkQuotation | `quotation` |
| PurchaseOrder | `order` |
| ProductionContract | `contract` |

### 步骤5：ApprovalDetailLayout对接

**位置**：`application/view/domain/approval/ApprovalDetailLayout.vue`

在现有分支中添加新的 ReadOnlyView：

```vue
<xxx-read-only-view 
  v-else-if="detail.businessOrderType === 'XXX'" 
  :entity="businessOrderData as XxxDto" />
```

---

## 四、现有 Handler 实现方式对比

### 直接调用 entity（大多数情况）

| Handler | 实现方式 | 原因 |
|---------|---------|------|
| BulkBudgetReviewHandler | ✅ entity.effective() | 简单状态变更，无需额外逻辑 |
| MaterialReceiptReviewHandler | ✅ entity.effective() | 简单状态变更，无需额外逻辑 |
| PaymentRequestReviewHandler | ✅ entity.effective() | 简单状态变更，无需额外逻辑 |
| BulkCostReviewHandler | ✅ entity.effective() | 简单状态变更，无需额外逻辑 |
| BulkQuotationReviewHandler | ✅ entity.effective() | 简单状态变更，无需额外逻辑 |

### 调用 Manager（需要额外业务逻辑）

| Handler | Manager | 原因 |
|---------|---------|------|
| PurchaseOrderReviewHandler | PurchaseManager.submitOrder() | 需同步采购计划状态 |
| ProductionContractReviewHandler | ProductionManager.submit() | 需更新生产计划状态 |

### 实际代码示例

**BulkBudgetReviewHandler（直接调用 entity）**：

```java
@Override
public void agree(BulkBudget budget) {
    budget.effective();  // ✅ 直接调用 entity.effective()
    budgetRepository.save(budget);
}
```

**PurchaseOrderReviewHandler（调用 Manager）**：

```java
@Override
public void agree(PurchaseOrder purchaseOrder) {
    purchaseManager.submitOrder(purchaseOrder);  // ✅ 调用 Manager
}
```

**PurchaseManager（有额外业务逻辑）**：

```java
public void submitOrder(PurchaseOrder order) {
    order.submit();
    purchaseOrderRepository.save(order);
    syncOrderSchedules(order);  // ✅ 额外逻辑：同步采购计划
}
```

---

## 五、现有业务实体状态详解

### BulkBudget（标准模式）

**状态枚举**：`BulkBudgetStatus`
- DRAFT, REVIEW, EFFECTIVE, REFUSE, REVOKED

**状态方法**：
```java
public void review() { this.status = REVIEW; }
public void effective() { this.status = EFFECTIVE; }
public void refuse() { this.status = REFUSE; }
public void revoke() { this.status = REVOKED; }
```

**Manager方法**：
```java
public void effectiveBudget(BulkBudget budget) {
    budget.effective();
    bulkBudgetRepository.save(budget);
}

public void terminateBudget(BulkBudget budget) {
    if (budget.getStatus() == BulkBudgetStatus.REVIEW) {
        budget.refuse();
    } else if (budget.getStatus() == BulkBudgetStatus.EFFECTIVE) {
        budget.revoke();
    }
    bulkBudgetRepository.save(budget);
}
```

### MaterialReceipt（取消模式）

**状态枚举**：`MaterialReceiptStatus`
- DRAFT, REVIEW, EFFECTIVE, REFUSE, **CANCELED**

**状态方法**：
```java
public void review() { this.status = REVIEW; }
public void effective() { this.status = EFFECTIVE; }
public void refuse() { this.status = REFUSE; }
// 注意：没有 revoke() 方法，撤销状态是 CANCELED
```

**Manager方法**：
```java
public void effectiveReceipt(MaterialReceipt receipt) {
    receipt.effective();
    materialReceiptRepository.save(receipt);
}

public void terminateReceipt(MaterialReceipt receipt) {
    if (receipt.getStatus() == MaterialReceiptStatus.REVIEW) {
        receipt.refuse();
    } else if (receipt.getStatus() == MaterialReceiptStatus.EFFECTIVE) {
        receipt.cancel();  // 或直接设置 CANCELED 状态
    }
    materialReceiptRepository.save(receipt);
}
```

### PaymentRequest（标准模式）

**状态枚举**：`PaymentRequestStatus`
- DRAFT, REVIEW, EFFECTIVE, PAID, REFUSE, REVOKED

**状态方法**：
```java
public void review() { this.status = REVIEW; }
public void effective() { this.status = EFFECTIVE; }
public void refuse() { this.status = REFUSE; }
public void revoke() { this.status = REVOKED; }
```

### BulkCost（取消模式）

**状态枚举**：`BulkCostStatus`
- DRAFT, REVIEW, EFFECTIVE, REFUSE, **CANCELLED**

**状态方法**：
```java
public void review() { this.status = REVIEW; }
public void effective() { this.status = EFFECTIVE; }
public void refuse() { this.status = REFUSE; }
// 注意：没有 revoke() 方法，撤销状态是 CANCELLED
```

### BulkQuotation（标准模式）

**状态枚举**：`BulkQuotationStatus`
- DRAFT, REVIEW, EFFECTIVE, REFUSE, REVOKED

**状态方法**：
```java
public void review() { this.status = REVIEW; }
public void effective() { this.status = EFFECTIVE; }
public void refuse() { this.status = REFUSE; }
public void revoke() { this.status = REVOKED; }
```

### PurchaseOrder（特殊模式）

**状态枚举**：`PurchaseOrderStatus`
- DRAFT, **REVIEWING**, EFFECTIVE, REVOKED, **REFUSED**, INVALID

**状态方法**：
```java
// 注意：方法名不同
public void submit() { this.status = EFFECTIVE; }  // 直接生效
public void revoke() { this.status = REVOKED; }
public void invalidate() { this.status = INVALID; }
```

**Manager方法**：
```java
public void submitOrder(PurchaseOrder order) {
    order.submit();  // 审批通过后生效
    purchaseOrderRepository.save(order);
    syncOrderSchedules(order);  // 同步采购计划
}

public void revokeOrder(PurchaseOrder order) {
    order.revoke();  // 撤销合同
    purchaseOrderRepository.save(order);
    syncOrderSchedules(order);  // 同步采购计划
}
```

### ProductionContract（特殊模式）

**状态枚举**：`ProductionContractStatus`
- DRAFT, **REVIEWING**, EFFECTIVE, **REFUSED**, REVOKED, INVALID

**状态方法**：
```java
// 注意：方法名不同
public void reviewing() { this.status = REVIEWING; }
public void refused() { this.status = REFUSED; }
public void invalidate() { this.status = INVALID; }
```

---

## 六、完整开发任务清单

### 后端任务（8项）

```
- [ ] 1.1 确认业务实体状态 —— 查看状态枚举和状态方法（根据实际情况）
- [ ] 1.2 判断是否需要 Manager —— 检查是否需要额外业务逻辑（同步关联数据等）
- [ ] 1.3 XxxManager.java —— 【可选】如需额外业务逻辑，创建 Manager
- [ ] 1.4 XxxReviewHandler.java —— 实现9个方法（直接调用 entity 或调用 Manager）
- [ ] 1.5 XxxService.java —— submit/revoke（只委托）
- [ ] 1.6 XxxController.java —— xxx.submit/revoke 接口
- [ ] 1.7 XxxAction.java + XxxActionChecker.java —— 权限定义与判断
- [ ] 1.8 ApprovalService.convertNoTypeToBusinessType() —— businessOrderType映射
```

### 前端任务（8项）

```
- [ ] 2.1 AppDescriptor.ts —— 审批菜单配置
- [ ] 2.2 SystemPages.ts —— 页面名称枚举
- [ ] 2.3 XxxApprovalMgr.vue —— 审批列表页
- [ ] 2.4 XxxReadOnlyView.vue —— 业务单据只读视图
- [ ] 2.5 ApprovalDetailLayout.vue —— 添加 businessOrderType 分支
- [ ] 2.6 SysDictionary.ts —— 状态枚举注册
- [ ] 2.7 XxxDto.ts —— DTO 定义（如有新增字段）
- [ ] 2.8 ApprovalDetailLayout 撤销按钮 —— 已实现，无需额外开发
```

---

## 七、验证清单

### 编译验证

```bash
# 后端
./mvnw test

# 前端
npm run typecheck
```

### 功能验证

| 功能 | 验证点 |
|------|--------|
| **保存草稿** | 状态保持 DRAFT |
| **提交审批** | 状态变 REVIEW/REVIEWING，钉钉审批发起 |
| **审批通过** | 状态变 EFFECTIVE，Manager.effectiveXxx() 执行 |
| **审批驳回** | 状态变 REFUSE/REFUSED，Manager.terminateXxx() 执行 |
| **审批中撤销** | 状态变 REFUSE/REFUSED，Manager.terminateXxx() 执行 |
| **生效后撤销** | 状态变 REVOKED/CANCELED，Manager.terminateXxx() 执行 |
| **审批详情** | 业务单据完整展示 |
| **前端撤销** | 撤销按钮可用，权限判断正确 |

---

## 八、经验教训

### Handler 实现原则

| 问题 | 解决方案 |
|------|----------|
| 什么时候需要 Manager？ | **判断标准**：审批后是否需要额外业务逻辑（如同步关联数据、生成后续单据） |
| Handler 可以直接调用 entity.effective()吗？ | ✅ **可以**，如果只是简单的状态变更 |
| toDingApproval 中调用钉钉API | **错误**：Manager 调用钉钉，Handler 只构建数据 |
| 状态方法命名不一致 | 查看实体实际方法名，不要假设统一 |

### Manager 实现原则

| 问题 | 解决方案 |
|------|----------|
| Manager 是否必须创建？ | ❌ **不是必须**，只在需要额外业务逻辑时创建 |
| Manager 内部做什么？ | 状态变更 + 额外业务逻辑（同步关联数据、生成后续单据等） |
| Manager 访问 Service | **禁止**：Manager 不访问 Service（循环依赖） |

### 前端常见问题

| 问题 | 解决方案 |
|------|----------|
| Props 属性名错误 | 参考典型案例表，使用正确属性名 |
| 嵌套对象无值 | 使用 `v-slot="{ row }"` 手动取值 |
| 金额格式错误 | 使用 `utils.formatter.money(amount, { currency })` |
| 字典未注册 | 在 SysDictionary/BizDictionary 中注册枚举 |

---

## 参考资料

| 文件 | 用途 |
|------|------|
| `ReviewHandler.java` | 审批Handler接口定义（9个方法） |
| `ReviewManager.java` | 审批协调器实现 |
| `BulkBudgetReviewHandler.java` | **典型案例**：直接调用 entity.effective() |
| `PurchaseOrderReviewHandler.java` | **典型案例**：调用 Manager（有额外业务逻辑） |
| `PurchaseManager.java` | Manager 案例（有额外业务逻辑：syncOrderSchedules） |
| `ApprovalDetailLayout.vue` | 审批详情布局（含撤销按钮） |
| `PurchaseOrderReadOnlyView.vue` | ReadOnlyView 案例 |