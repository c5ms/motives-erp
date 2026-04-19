# 钉钉审批流开发

> **应用场景**：将业务聚合根对接钉钉审批流（采购合同、费用报销等）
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
| **审批处理器** | `XxxReviewHandler.java` | 发起审批、处理回调 |
| **Service 方法** | `XxxService.java` | 提交审批、撤回审批 |
| **Controller 接口** | `XxxController.java` | 提交、撤回接口 |
| **Action 权限** | `XxxAction.java` + `XxxActionChecker.java` | 按钮权限控制 |

### 已有基础设施（无需开发）

| 基础设施 | 文件 | 说明 |
|---------|------|------|
| 审批协调者 | `ReviewManager.java` | 筛选Handler、同步钉钉数据 |
| 钉钉客户端 | `DingClient.java` | 封装钉钉API |
| 审批实例实体 | `DingApproval.java` | 存储审批流程数据 |
| 业务基本信息 | `DingApprovalBasicInfo.java` | 关联业务实体 |

---

## 2. 开发步骤

### 步骤1：定义状态枚举

**位置**：`domain/xxx/XxxStatus.java`

**规则**：
- 根据实际业务需求定义状态枚举
- 参考现有案例：`MaterialPurchaseContractStatus`、`ProductionContractStatus`
- 常见状态：`DRAFT`（草稿）、`REVIEW`（审批中）、`EFFECTIVE`（已生效）、`REFUSE`（已驳回/已撤销）

**示例**：

```java
public enum MaterialPurchaseContractStatus implements DomainEnum {
    DRAFT,      // 草稿中
    REVIEW,     // 审批中
    EFFECTIVE,  // 已审批通过
    REFUSE      // 已驳回/已撤销
}
```

> **注意**：状态枚举需根据实际业务需求定义，以上为常见模式参考。

---

### 步骤2：添加实体状态方法

**位置**：`domain/xxx/Xxx.java`

**规则**：
- 状态字段默认值 `DRAFT`
- 提供三个状态流转方法：`review()`、`effective()`、`refuse()`
- 每个方法内部校验当前状态

**示例**：

```java
@Entity
@Table(name = "material_purchase_contract")
@Getter @Setter
public class MaterialPurchaseContract extends AbstractDomainRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    private MaterialPurchaseContractStatus status = MaterialPurchaseContractStatus.DRAFT;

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
     * 审批通过
     * 职责：状态流转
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
}
```

---

### 步骤3：创建审批处理器

**位置**：`application/manager/review/XxxReviewHandler.java`

**规则**：
- 实现 `ReviewHandler<Xxx>` 接口
- 定义 `BUSINESS_TYPE` 常量（业务类型名称）
- 实现 `supports(domain)` - 判断实体类型
- 实现 `supports(approval)` - 判断业务类型名称
- 实现 `startReview()` - 构建审批实例、调用钉钉API
- 实现 `handleResult()` - 处理审批结果、更新实体状态

**示例**：

```java
/**
 * 采购合同审批处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractReviewHandler implements ReviewHandler<MaterialPurchaseContract> {

    public static final String BUSINESS_TYPE = "采购合同";

    private final MaterialPurchaseContractRepository repository;
    private final PurchaseManager purchaseManager;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof MaterialPurchaseContract;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return BUSINESS_TYPE.equals(approval.getBasicInfo().getName());
    }

    @Override
    public DingApproval startReview(MaterialPurchaseContract contract) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getPurchase();

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(buildTitle(contract));
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(contract.getId());
        approval.getBasicInfo().setNo(contract.getNo());
        approval.getBasicInfo().setName(BUSINESS_TYPE);

        List<FormComponentValueVo> formValues = buildFormValues(contract);
        String processInstanceId = dingClient.startProcessInstance(
            processCode, dingUser.getUserId(), dingUser.getDeptId(), formValues
        );
        approval.setProcessInstanceId(processInstanceId);

        return approval;
    }

    @Override
    public void handleResult(DingApproval approval) {
        Long contractId = approval.getBasicInfo().getId();
        MaterialPurchaseContract contract = repository.require(contractId);

        if (contract.getStatus() != REVIEW) {
            return;
        }

        if (approval.getStatus() == DingApprovalStatus.COMPLETED) {
            if (approval.getResult() == DingApprovalResult.agree) {
                purchaseManager.submitContract(contract);
            } else if (approval.getResult() == DingApprovalResult.refuse) {
                contract.refuse();
            }
        } else if (approval.getStatus() == DingApprovalStatus.TERMINATED) {
            contract.refuse();
        }

        repository.save(contract);
    }

    private List<FormComponentValueVo> buildFormValues(MaterialPurchaseContract contract) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(buildTitle(contract), "标题"));
        formValues.add(DingClient.buildTextComponent(contract.getNo().toString(), "合同编号"));
        formValues.add(DingClient.buildTextComponent(
            contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString(),
            "完税金额"
        ));
        formValues.add(DingClient.buildTextComponent(contract.getCustomer().getShortName(), "客户"));
        formValues.add(DingClient.buildTextComponent(contract.getSupplier().getShortName(), "供应商"));
        return formValues;
    }

    private String buildTitle(MaterialPurchaseContract contract) {
        return String.format("客户%s&%s的采购合同",
            contract.getCustomer().getShortName(),
            contract.getSupplier().getShortName()
        );
    }
}
```

**关键点**：

| 关键点 | 说明 |
|-------|------|
| `BUSINESS_TYPE` | 业务类型名称，用于匹配审批回调 |
| `processCode` | 钉钉审批模板代码，从 `DingProperties` 获取 |
| `basicInfo.id` | 业务实体ID，用于回调时加载实体 |
| `basicInfo.name` | 业务类型名称，必须与 `BUSINESS_TYPE` 一致 |
| `handleResult` | 根据 `approval.status` 和 `approval.result` 更新实体状态 |

---

### 步骤4：添加 Service 方法

**位置**：`application/service/XxxService.java`

**规则**：
- 提交审批：校验状态 → 调用 `review()` → 调用 `reviewManager.startReview()`
- 撤回审批：校验状态 → 查找审批实例 → 调用钉钉撤销 → 调用 `refuse()`

**示例**：

```java
@Service
@RequiredArgsConstructor
public class MaterialPurchaseContractService {

    private final MaterialPurchaseContractRepository repository;
    private final MaterialPurchaseContractConverter converter;
    private final ReviewManager reviewManager;
    private final DingClient dingClient;
    private final DingApprovalRepository dingApprovalRepository;

    /**
     * 提交审批
     */
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto submit(Long id) {
        var contract = repository.require(id);

        AssertionUtils.must(
            contract.getStatus() == DRAFT || contract.getStatus() == REFUSE,
            "只有草稿、已驳回可提交"
        );

        contract.review();
        reviewManager.startReview(contract);

        return converter.toDto(repository.save(contract));
    }

    /**
     * 撤回审批
     */
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseContractDto revoke(Long id) {
        var contract = repository.require(id);

        AssertionUtils.must(contract.getStatus() == REVIEW, "只有审批中可撤回");

        DingApproval approval = dingApprovalRepository.findByBasicInfoId(id)
            .orElseThrow(() -> new BusinessException("审批实例不存在"));

        dingClient.revokeProcessInstance(
            approval.getProcessInstanceId(),
            ServiceUtils.getDingUser().getUserId(),
            "发起人撤回"
        );

        contract.refuse();

        return converter.toDto(repository.save(contract));
    }
}
```

---

### 步骤5：添加 Controller 接口

**位置**：`application/controller/XxxController.java`

**规则**：
- 提交接口：`Xxx.submit`，POST 方法
- 撤回接口：`Xxx.revoke`，POST 方法

**示例**：

```java
@RestController
@RequiredArgsConstructor
public class MaterialPurchaseContractController {

    private final MaterialPurchaseContractService service;

    @Operation(summary = "提交审批")
    @PostMapping("MaterialPurchaseContract.submit")
    public MaterialPurchaseContractDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤回审批")
    @PostMapping("MaterialPurchaseContract.revoke")
    public MaterialPurchaseContractDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }
}
```

---

### 步骤6：添加 Action 权限

**位置**：`application/model/action/XxxAction.java`

**规则**：
- 定义 `submit` 和 `revoke` 权限字段
- 默认值 `Allow.deny()`

**示例**：

```java
@Getter @Setter
@Accessors(chain = true)
public class MaterialPurchaseContractAction implements Action {
    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
}
```

**位置**：`application/model/action/XxxActionChecker.java`

**规则**：
- `submit` 权限：`status == DRAFT || status == REFUSE`
- `revoke` 权限：`status == REVIEW`

**示例**：

```java
@Component
public class MaterialPurchaseContractActionChecker
    extends AbstractActionChecker<MaterialPurchaseContract, MaterialPurchaseContractAction> {

    @Override
    protected MaterialPurchaseContractAction doAuthorize(MaterialPurchaseContract contract) {
        MaterialPurchaseContractStatus status = contract.getStatus();

        boolean canEdit = status == DRAFT || status == REFUSE;
        boolean canSubmit = status == DRAFT || status == REFUSE;
        boolean canDelete = status == DRAFT;
        boolean canRevoke = status == REVIEW;

        return new MaterialPurchaseContractAction()
            .setEdit(Allow.allowWhen(canEdit, "只有草稿、已驳回可编辑"))
            .setSubmit(Allow.allowWhen(canSubmit, "只有草稿、已驳回可提交"))
            .setDelete(Allow.allowWhen(canDelete, "只有草稿可删除"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有审批中可撤回"));
    }
}
```

---

### 步骤7：配置钉钉审批模板代码

**位置**：`application/common/DingProperties.java`

**规则**：
- 在 `code` 配置中添加审批模板代码
- 模板代码从钉钉后台获取

**示例**：

```java
@Data
public class DingProperties {
    private DingCode code;

    @Data
    public static class DingCode {
        private String purchase;  // 采购合同审批模板代码
        private String expense;   // 费用报销审批模板代码
    }
}
```

---

## 3. 开发任务清单

| 序号 | 任务 | 文件 | 参考文档 |
|------|------|------|---------|
| 1 | 定义状态枚举 | `domain/xxx/XxxStatus.java` | entity.md |
| 2 | 添加实体状态方法 | `domain/xxx/Xxx.java` | entity.md |
| 3 | 创建审批处理器 | `application/manager/review/XxxReviewHandler.java` | 本文档 |
| 4 | 添加 Service 方法 | `application/service/XxxService.java` | service.md |
| 5 | 添加 Controller 接口 | `application/controller/XxxController.java` | controller.md |
| 6 | 添加 Action 权限 | `application/model/action/XxxAction.java` | model.md |
| 7 | 添加 ActionChecker | `application/model/action/XxxActionChecker.java` | model.md |
| 8 | 配置钉钉模板代码 | `application/common/DingProperties.java` | 配置文件 |

---

## 4. 状态流转规则

### 业务实体状态

| 状态 | 枚举值 | 说明 |
|------|--------|------|
| 草稿中 | `DRAFT` | 用户保存，未提交审批 |
| 审批中 | `REVIEW` | 已提交钉钉，等待审批结果 |
| 已审批通过 | `EFFECTIVE` | 审批完成，业务生效 |
| 已驳回/已撤销 | `REFUSE` | 审批人驳回或发起人撤回 |

### 状态流转图

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 创建单据
    DRAFT --> DRAFT: 保存
    DRAFT --> REVIEW: 提交审批
    DRAFT --> [*]: 删除
    REVIEW --> EFFECTIVE: 审批通过
    REVIEW --> REFUSE: 审批驳回/撤销
    REFUSE --> REVIEW: 重新提交
    EFFECTIVE --> [*]: 终态
```

### 钉钉审批状态

| 状态 | 枚举值 | 说明 |
|------|--------|------|
| 审批中 | `RUNNING` | 钉钉流程运行中 |
| 已撤销 | `TERMINATED` | 发起人撤销审批 |
| 审批完成 | `COMPLETED` | 钉钉流程结束 |

### 钉钉审批结果

| 结果 | 枚举值 | 说明 |
|------|--------|------|
| 同意 | `agree` | 审批人同意 |
| 拒绝 | `refuse` | 审批人拒绝 |

---

## 5. 表单字段构建

### 钉钉表单组件

| 组件类型 | 构建方法 | 说明 |
|---------|---------|------|
| 文本 | `DingClient.buildTextComponent(value, name)` | 单行文本、多行文本、数字、金额、日期 |
| 多选框 | `DingClient.buildMultiSelectComponent(values, name)` | 多选选项 |
| 附件 | `DingClient.buildAttachmentComponent(list, name)` | 文件附件 |

### 构建示例

```java
private List<FormComponentValueVo> buildFormValues(MaterialPurchaseContract contract) {
    List<FormComponentValueVo> formValues = new ArrayList<>();
    
    formValues.add(DingClient.buildTextComponent("标题内容", "标题"));
    formValues.add(DingClient.buildTextComponent(contract.getNo().toString(), "合同编号"));
    formValues.add(DingClient.buildTextComponent(
        contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString(),
        "完税金额"
    ));
    
    return formValues;
}
```

---

## 6. 审批回调处理

### 回调处理逻辑

| 钉钉状态 | 钉钉结果 | 业务操作 |
|---------|---------|---------|
| `COMPLETED` | `agree` | 调用 `effective()` 或业务生效方法 |
| `COMPLETED` | `refuse` | 调用 `refuse()` |
| `TERMINATED` | - | 调用 `refuse()` |

### 处理示例

```java
@Override
public void handleResult(DingApproval approval) {
    Long entityId = approval.getBasicInfo().getId();
    Xxx entity = repository.require(entityId);

    if (entity.getStatus() != REVIEW) {
        return;
    }

    if (approval.getStatus() == DingApprovalStatus.COMPLETED) {
        if (approval.getResult() == DingApprovalResult.agree) {
            entity.effective();
        } else if (approval.getResult() == DingApprovalResult.refuse) {
            entity.refuse();
        }
    } else if (approval.getStatus() == DingApprovalStatus.TERMINATED) {
        entity.refuse();
    }

    repository.save(entity);
}
```

---

## 7. 测试环境配置

### 跳过审批配置

在测试环境中，可以通过配置跳过钉钉审批流程，自动审批通过：

```yaml
ding:
  skip: true  # 跳过审批，自动通过
```

**效果**：
- `ReviewManager.refreshReview()` 会自动设置 `status=COMPLETED`、`result=agree`
- 无需真实钉钉审批流程

---

## 8. 验证清单

### 编译验证

```bash
./mvnw clean compile -f motives-erp-service/pom.xml
```

### 功能验证

| 功能 | 验证点 |
|------|--------|
| 保存草稿 | 状态保持 DRAFT |
| 提交审批 | 状态变更为 REVIEW，DingApproval 创建成功 |
| 撤回审批 | 状态变更为 REFUSE，钉钉审批撤销成功 |
| 审批通过回调 | 状态变更为 EFFECTIVE |
| 审批驳回回调 | 状态变更为 REFUSE |
| 重新提交 | 状态变更为 REVIEW |
| 删除草稿 | 仅 DRAFT 可删除 |
| 按钮权限 | submit/revoke 按钮按状态显示 |

---

## 9. 典型案例

| 案例 | Handler | 业务类型 | 状态枚举 |
|------|---------|---------|---------|
| 采购合同审批 | `MaterialPurchaseContractReviewHandler` | "采购合同" | `MaterialPurchaseContractStatus` |
| 加工合同审批 | `ProductionContractReviewHandler` | "加工合同" | `ProductionContractStatus` |

---

## 参考资料

| 文件 | 用途 |
|------|------|
| `entity.md` | 实体设计规范 |
| `service.md` | Service 层设计规范 |
| `controller.md` | Controller 层设计规范 |
| `model.md` | Model 定义规范 |
| `ReviewHandler.java` | 审批处理器接口（已存在） |
| `ReviewManager.java` | 审批协调者（已存在） |
| `DingClient.java` | 钉钉客户端（已存在） |
| `DingApproval.java` | 审批实例实体（已存在） |
| `MaterialPurchaseContractReviewHandler.java` | 实现参考 |