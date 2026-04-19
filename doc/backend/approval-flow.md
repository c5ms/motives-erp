# 钉钉审批流开发

> **应用场景**：将业务聚合根对接钉钉审批流（采购合同、加工合同等）
> 
> **注释规范**：参见 `comment-conventions.md`

---

## 1. 开发概述

### 要开发什么

将一个聚合根对接钉钉审批流，需要开发以下内容：

| 开发内容 | 文件 | 说明 |
|---------|------|------|
| **状态枚举** | `XxxStatus.java` | 定义审批相关状态 |
| **实体状态方法** | `Xxx.java` | 添加状态流转方法 |
| **审批处理器** | `XxxReviewHandler.java` | 发起审批、处理回调、撤回审批 |
| **Manager 业务方法** | `XxxManager.java` | 审批通过生效、撤销合同 |
| **Service 方法** | `XxxService.java` | 提交审批、撤销/撤回（只负责委托） |
| **Controller 接口** | `XxxController.java` | 提交、撤销接口 |
| **Action 权限** | `XxxAction.java` + `XxxActionChecker.java` | 按钮权限控制 |

### 已有基础设施（无需开发）

| 基础设施 | 文件 | 说明 |
|---------|------|------|
| 审批协调者 | `ReviewManager.java` | 筛选Handler、同步钉钉数据、撤回审批 |
| 钉钉客户端 | `DingClient.java` | 封装钉钉API |
| 审批实例实体 | `DingApproval.java` | 存储审批流程数据 |
| 业务基本信息 | `DingApprovalBasicInfo.java` | 关联业务实体 |

---

## 2. 架构规则（必读）

### 分层职责表

| 层级 | 职责 | 可调用 | 禁止调用 | 禁止原因 |
|------|------|--------|---------|---------|
| **Service** | 委托、事务控制 | Repository、Manager、ReviewManager | DingClient、DingApprovalRepository | 绕过 ReviewManager 破坏架构一致性 |
| **ReviewManager** | 统一调度审批操作 | DingClient、DingApprovalRepository、Handler | Service、Manager | Manager 访问 Service 导致循环依赖 |
| **ReviewHandler** | 状态判断 + 业务分发 | Manager、Repository | DingClient | Handler 不应直接调用钉钉 API |
| **Manager** | 业务逻辑核心 | Repository、Domain | Service、Handler | 会形成循环依赖 |

### 核心架构原则

1. **所有审批操作必须通过 ReviewManager**
   - 发起审批：`Service → ReviewManager.startReview() → Handler → DingClient`
   - 撤回审批：`Service → ReviewManager.revokeReview() → Handler → Manager/DingClient`

2. **Handler 负责 状态判断，Service 只负责委托**
   - 状态判断逻辑在 Handler 的 `revokeReview()` 方法中
   - Service 不做状态判断，只负责加载实体 + 委托

3. **Manager 负责 业务处理**
   - 审批通过后的业务生效：`Manager.effectiveContract()`
   - 撤销合同的业务处理：`Manager.revokeContract()`

### 架构测试规则

```
Manager 不能访问 Service → 否则测试失败（循环依赖）
Service 不能直接调用 DingClient → 否则违反架构一致性
```

---

## 3. ReviewHandler 接口

### 接口定义

```java
public interface ReviewHandler<T extends AbstractDomainRoot> {

    /**
     * 判断能否处理该领域实体的审批发起
     */
    boolean supports(AbstractDomainRoot domain);

    /**
     * 判断能否处理该审批结果回调
     */
    boolean supports(DingApproval approval);

    /**
     * 发起审批流程
     * 职责：构建审批实例、调用钉钉 API
     */
    DingApproval startReview(T domain);

    /**
     * 处理审批结果回调
     * 职责：根据审批状态更新业务实体
     */
    void handleResult(DingApproval approval);

    /**
     * 撤回审批
     * 职责：处理撤回后的业务状态变更
     * 规则：
     * - 判断实体状态是否允许撤回（REVIEW 或 EFFECTIVE）
     * - REVIEW 状态：调用实体 refuse() 方法
     * - EFFECTIVE 状态：调用 Manager.revokeContract() 方法
     */
    void revokeReview(T domain, DingApproval approval);
}
```

### 三个核心方法职责

| 方法 | 触发场景 | 职责 |
|------|---------|------|
| `startReview()` | 用户点击提交 | 构建审批实例 + 调钉钉发起 |
| `handleResult()` | 钉钉回调 | 审批通过 → Manager.effectiveContract() |
| `revokeReview()` | 用户点击撤销 | **状态判断** + REVIEW→refuse / EFFECTIVE→Manager.revokeContract |

---

## 4. ReviewManager 方法

### 发起审批

```java
public void startReview(AbstractDomainRoot entity) {
    var approval = handlers.stream()
        .filter(handler -> handler.supports(entity))
        .findFirst()
        .map(handler -> handler.startReview(entity))
        .orElseThrow(...);
    
    this.refreshReview(approval);
    dingApprovalRepository.save(approval);
}
```

### 撤回审批

```java
public void revokeReview(AbstractDomainRoot entity) {
    var approval = dingApprovalRepository.findByBasicInfoId(entity.getId())
        .orElseThrow(() -> BusinessException.of("审批实例不存在"));

    dingClient.revokeProcessInstance(
        approval.getProcessInstanceId(),
        ServiceUtils.getDingUser().getUserId(),
        "发起人撤回"
    );

    approval.setStatus(DingApprovalStatus.TERMINATED);
    dingApprovalRepository.save(approval);

    handlers.stream()
        .filter(handler -> handler.supports(entity))
        .findFirst()
        .ifPresent(handler -> handler.revokeReview(entity, approval));
}
```

---

## 5. 开发步骤

### 步骤1：定义状态枚举

**位置**：`domain/xxx/XxxStatus.java`

```java
public enum XxxStatus implements DomainEnum {
    DRAFT,      // 草稿中
    REVIEW,     // 审批中
    EFFECTIVE,  // 已生效（审批通过）
    REFUSE,     // 已驳回
    REVOKED     // 已撤销（生效后撤销）
}
```

### 步骤2：添加实体状态方法

**位置**：`domain/xxx/Xxx.java`

```java
/**
 * 提交审批
 * 职责：状态流转
 * 规则：仅草稿、已驳回、已撤销可提交
 */
public void review() {
    AssertionUtils.must(
        this.status == DRAFT || this.status == REFUSE || this.status == REVOKED,
        "只有草稿、已驳回、已撤销可提交"
    );
    this.status = REVIEW;
}

/**
 * 审批通过（生效）
 * 职责：状态流转
 * 规则：仅审批中可通过
 */
public void effective() {
    AssertionUtils.must(this.status == REVIEW, "只有审批中可生效");
    this.status = EFFECTIVE;
}

/**
 * 审批驳回/撤回
 * 职责：状态流转
 * 规则：仅审批中可驳回
 */
public void refuse() {
    AssertionUtils.must(this.status == REVIEW, "只有审批中可驳回");
    this.status = REFUSE;
}

/**
 * 撤销合同（生效后）
 * 职责：状态流转
 * 规则：仅已生效可撤销
 */
public void revoke() {
    AssertionUtils.must(this.status == EFFECTIVE, "只有已生效可撤销");
    this.status = REVOKED;
}
```

### 步骤3：创建 Manager 业务方法

**位置**：`application/manager/XxxManager.java`

```java
/**
 * 合同生效（审批通过后）
 * 职责：状态流转 + 保存 + 业务生效
 */
public void effectiveContract(Xxx contract) {
    contract.effective();
    xxxRepository.save(contract);
    // 业务生效操作（如生成合同文件、同步排产等）
    generateContractFile(contract);
    syncRelatedData(contract);
}

/**
 * 撤销合同（生效后）
 * 职责：状态流转 + 保存 + 业务回退
 */
public void revokeContract(Xxx contract) {
    contract.revoke();
    xxxRepository.save(contract);
    // 业务回退操作
    syncRelatedData(contract);
}
```

### 步骤4：创建审批处理器

**位置**：`application/manager/review/XxxReviewHandler.java`

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class XxxReviewHandler implements ReviewHandler<Xxx> {

    public static final String BUSINESS_TYPE = "xxx合同";

    private final XxxRepository repository;
    private final XxxManager xxxManager;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof Xxx;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return BUSINESS_TYPE.equals(approval.getBasicInfo().getName());
    }

    @Override
    public DingApproval startReview(Xxx entity) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getXxx();

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(buildTitle(entity));
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(entity.getId());
        approval.getBasicInfo().setNo(entity.getNo());
        approval.getBasicInfo().setName(BUSINESS_TYPE);

        List<FormComponentValueVo> formValues = buildFormValues(entity);
        String processInstanceId = dingClient.startProcessInstance(...);
        approval.setProcessInstanceId(processInstanceId);

        return approval;
    }

    @Override
    public void handleResult(DingApproval approval) {
        Long entityId = approval.getBasicInfo().getId();
        Xxx entity = repository.require(entityId);

        if (entity.getStatus() != REVIEW) {
            return;
        }

        if (approval.getStatus() == DingApprovalStatus.COMPLETED) {
            if (approval.getResult() == DingApprovalResult.agree) {
                xxxManager.effectiveContract(entity);  // ✓ 调用 Manager
            } else if (approval.getResult() == DingApprovalResult.refuse) {
                entity.refuse();
                repository.save(entity);
            }
        } else if (approval.getStatus() == DingApprovalStatus.TERMINATED) {
            entity.refuse();
            repository.save(entity);
        }
    }

    @Override
    public void revokeReview(Xxx entity, DingApproval approval) {
        // ✓ 状态判断在 Handler 中
        if (entity.getStatus() == XxxStatus.REVIEW) {
            entity.refuse();
            repository.save(entity);
        } else if (entity.getStatus() == XxxStatus.EFFECTIVE) {
            xxxManager.revokeContract(entity);  // ✓ 调用 Manager
        } else {
            throw BusinessException.of("只有审批中或已生效可撤销");
        }
    }
}
```

### 步骤5：添加 Service 方法

**位置**：`application/service/XxxService.java`

**重要**：Service 只负责委托，不做状态判断

```java
@Service
@RequiredArgsConstructor
public class XxxService {

    private final XxxRepository repository;
    private final XxxConverter converter;
    private final ReviewManager reviewManager;

    /**
     * 提交审批
     * 职责：只负责委托给 ReviewManager
     */
    @Transactional(rollbackFor = Exception.class)
    public XxxDto review(Long id) {
        var entity = repository.require(id);
        reviewManager.startReview(entity);
        repository.save(entity);
        return converter.toDto(entity);
    }

    /**
     * 撤销/撤回
     * 职责：只负责委托给 ReviewManager
     * 注意：状态判断在 Handler.revokeReview() 中
     */
    @Transactional(rollbackFor = Exception.class)
    public XxxDto revoke(Long id) {
        var entity = repository.require(id);
        reviewManager.revokeReview(entity);  // ✓ 委托给 ReviewManager
        return converter.toDto(entity);
    }
}
```

### 步骤6：添加 Controller 接口

```java
@RestController
@RequiredArgsConstructor
public class XxxController {

    private final XxxService service;

    @Operation(summary = "提交审批")
    @PostMapping("Xxx.review")
    public XxxDto review(@Parameter(description = "ID") @RequestParam Long id) {
        return service.review(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("Xxx.revoke")
    public XxxDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }
}
```

### 步骤7：添加 Action 权限

```java
@Getter @Setter
@Accessors(chain = true)
public class XxxAction implements Action {
    private Allow edit = Allow.deny();
    private Allow review = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();
}

@Component
public class XxxActionChecker extends AbstractActionChecker<Xxx, XxxAction> {

    @Override
    protected XxxAction doAuthorize(Xxx entity) {
        XxxStatus status = entity.getStatus();

        boolean canEditOrReviewOrDelete = 
            status == DRAFT || status == REFUSE || status == REVOKED;
        boolean canRevoke = 
            status == REVIEW || status == EFFECTIVE;

        return new XxxAction()
            .setEdit(Allow.allowWhen(canEditOrReviewOrDelete, "..."))
            .setReview(Allow.allowWhen(canEditOrReviewOrDelete, "..."))
            .setRevoke(Allow.allowWhen(canRevoke, "..."))
            .setDelete(Allow.allowWhen(canEditOrReviewOrDelete, "..."));
    }
}
```

---

## 6. 状态流转规则

### 业务实体状态

| 状态 | 枚举值 | 说明 |
|------|--------|------|
| 草稿中 | `DRAFT` | 用户保存，未提交审批 |
| 审批中 | `REVIEW` | 已提交钉钉，等待审批结果 |
| 已生效 | `EFFECTIVE` | 审批通过，业务生效 |
| 已驳回 | `REFUSE` | 审批人驳回 |
| 已撤销 | `REVOKED` | 生效后撤销 |

### 状态流转图

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 创建单据
    DRAFT --> DRAFT: 保存
    DRAFT --> REVIEW: 提交审批
    DRAFT --> [*]: 删除
    REVIEW --> EFFECTIVE: 审批通过
    REVIEW --> REFUSE: 审批驳回/撤回
    REFUSE --> REVIEW: 重新提交
    EFFECTIVE --> REVOKED: 撤销合同
    REVOKED --> REVIEW: 重新提交
    EFFECTIVE --> [*]: 终态
```

---

## 7. 完整调用链路

### 发起审批流程

```
用户点击提交
    → Controller.review()
    → Service.review(id)
        → 加载实体
        → reviewManager.startReview(entity)
            → Handler.startReview(entity)
                → 构建 DingApproval
                → dingClient.startProcessInstance()
            → refreshReview(approval)
            → dingApprovalRepository.save(approval)
        → repository.save(entity)
    → 返回 DTO
```

### 审批通过回调

```
钉钉回调
    → ReviewManager.refreshReview()
        → Handler.handleResult(approval)
            → 加载实体
            → xxxManager.effectiveContract(entity)
                → entity.effective()
                → repository.save(entity)
                → 业务生效操作
```

### 撤回/撤销流程

```
用户点击撤销
    → Controller.revoke()
    → Service.revoke(id)
        → 加载实体
        → reviewManager.revokeReview(entity)  ✓ 委托给 ReviewManager
            → 查找审批实例
            → dingClient.revokeProcessInstance()
            → approval.setStatus(TERMINATED)
            → dingApprovalRepository.save(approval)
            → Handler.revokeReview(entity, approval)  ✓ 调用 Handler
                → if (status == REVIEW) entity.refuse() + save
                → if (status == EFFECTIVE) xxxManager.revokeContract()
    → 返回 DTO
```

---

## 8. 开发任务清单

| 序号 | 任务 | 文件 | 参考文档 |
|------|------|------|---------|
| 1 | 定义状态枚举 | `domain/xxx/XxxStatus.java` | entity.md |
| 2 | 添加实体状态方法 | `domain/xxx/Xxx.java` | entity.md |
| 3 | 添加 Manager 业务方法 | `application/manager/XxxManager.java` | service.md |
| 4 | 创建审批处理器 | `application/manager/review/XxxReviewHandler.java` | 本文档 |
| 5 | 添加 Service 方法 | `application/service/XxxService.java` | service.md |
| 6 | 添加 Controller 接口 | `application/controller/XxxController.java` | controller.md |
| 7 | 添加 Action 权限 | `application/actions/XxxAction.java` | model.md |
| 8 | 添加 ActionChecker | `application/actions/XxxActionChecker.java` | model.md |
| 9 | 配置钉钉模板代码 | `application/common/DingProperties.java` | 配置文件 |

---

## 9. 典型案例

| 案例 | Handler | Manager 方法 | 状态枚举 |
|------|---------|-------------|---------|
| 采购合同 | `MaterialPurchaseContractReviewHandler` | `PurchaseManager.submitContract/revokeContract` | `MaterialPurchaseContractStatus` |
| 加工合同 | `ProductionContractReviewHandler` | `ProductionManager.effectiveContract/revokeContract` | `ProductionContractStatus` |

---

## 10. 经验教训

### 常见错误与正确做法

| # | 错误做法 | 正确做法 | 根本原因 |
|---|---------|---------|---------|
| 1 | Service 直接调用 DingClient | Service 调用 ReviewManager | 绕过架构一致性 |
| 2 | 状态判断在 Service 中 | 状态判断在 Handler.revokeReview() 中 | 逻辑分散 |
| 3 | Handler 只调用 entity.effective() | Handler 调用 Manager.effectiveContract() | 缺少业务生效操作 |
| 4 | Manager 访问 Service | Manager 不访问 Service | 架构测试失败（循环依赖） |
| 5 | 缺失 revokeReview 方法 | Handler 实现三个方法（startReview + handleResult + revokeReview） | 撤回流程未统一 |
| 6 | 参考文档示例 | 优先参考现有代码案例 | 文档可能过时或错误 |
| 7 | revokeApproval + revoke 两个接口 | 合并成一个 revoke 接口 | 接口冗余 |
| 8 | Service 注入 DingApprovalRepository | Service 只注入 ReviewManager | 依赖过多 |

### 开发要点

1. **优先参考现有代码案例**
   - `MaterialPurchaseContractReviewHandler.java`（采购合同）
   - `ProductionContractReviewHandler.java`（加工合同）

2. **三个方法必须实现**
   - `startReview()` - 发起审批
   - `handleResult()` - 处理回调
   - `revokeReview()` - 撤回审批

3. **状态判断在 Handler 中**
   - Handler.revokeReview() 中判断 REVIEW/EFFECTIVE
   - Service 不做状态判断

4. **Service 只负责委托**
   - Service 不注入 DingClient、DingApprovalRepository
   - Service 只注入 ReviewManager

5. **编译后运行测试**
   - `./mvnw test` 会检查架构规则
   - 违反架构规则会导致测试失败

---

## 11. 验证清单

### 编译验证

```bash
./mvnw clean compile -f motives-erp-service/pom.xml
./mvnw test -f motives-erp-service/pom.xml  # 架构测试
```

### 功能验证

| 功能 | 验证点 |
|------|--------|
| 保存草稿 | 状态保持 DRAFT |
| 提交审批 | 状态变 REVIEW，DingApproval 创建 |
| 审批通过 | 状态变 EFFECTIVE，业务生效 |
| 审批驳回 | 状态变 REFUSE |
| 撤回审批（REVIEW） | 状态变 REFUSE |
| 撤销合同（EFFECTIVE） | 状态变 REVOKED，业务回退 |
| 重新提交 | REFUSE/REVOKED → REVIEW |
| 按钮权限 | review/revoke 按钮按状态显示 |

---

## 参考资料

| 文件 | 用途 |
|------|------|
| `entity.md` | 实体设计规范 |
| `service.md` | Service 层设计规范 |
| `controller.md` | Controller 层设计规范 |
| `model.md` | Model 定义规范 |
| `ReviewHandler.java` | 审批处理器接口 |
| `ReviewManager.java` | 审批协调者 |
| `MaterialPurchaseContractReviewHandler.java` | 采购合同案例 |
| `ProductionContractReviewHandler.java` | 加工合同案例 |