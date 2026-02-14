---
name: 开发应用层
description: 根据当前项目应用层代码分析，指导如何开发 Service 与 Manager。
---

# Service 与 Manager 应用层开发

## 何时使用此技能

- 用户要求编写/新增 **Service**、**Manager** 时
- 用户要求做应用层编排、跨聚合流程、或询问 service 与 manager 职责划分时
- 需要实现用例入口（Controller 调用的 Service）或可复用的跨聚合编排（Manager）时

---

本技能基于 motives-erp-service 现有 `application/service` 与 `application/service/manager` 的实现归纳，用于指导应用层开发。

## 应用层结构

```
application/service/
├── XxxService.java           # 用例入口，面向 Controller
├── manager/                  # 跨聚合/可复用编排
│   ├── XxxManager.java
│   └── ApprovalHandler.java  # 审批等扩展点
├── handler/                  # 业务扩展（如审批结果处理）
├── support/                  # 工具、生成器、外部客户端
└── infrastructure/          # 文件、字典等基础设施
```

## Service 层

**定位**：用例入口。Controller 只调 Service，不直接调 Manager 或 Repository（除只读查询若在 Controller 时按项目规约）。

**约定**：

- 类：`@Service`、`@RequiredArgsConstructor`，包 `com.motiveschina.erp.application.service`。
- 依赖：本域及关联域的 **Repository**；需要跨聚合或复用流程时注入 **Manager**；必要时 support/infrastructure（如 `ServiceUtils`、`FileManager`）。
- 写操作：`@Transactional(rollbackFor = Exception.class)`。
- 读操作：若查询放在 Service（当前项目多数如此），使用 `@Transactional(readOnly = true)`；Filter 用 `XxxFilter.builder().build()`，再 `repository.findAll(filter.toSpec(), pageable)` 或项目内等价查询。
- 校验：`AssertionUtils.must(condition, "消息")` 或领域提供的 `INVALID_STATUS.message("...")`。
- **save**：兼顾新增与更新。`Optional.ofNullable(dto.getId()).map(repository::require).orElseGet(Entity::new)`，再根据 DTO 设值，最后 `repository.save(entity)`。
- 仅编写当前用例需要的方法，不写未被调用的方法。

**典型流程**：

1. 由 DTO/Command 解析或校验必要参数。
2. 通过 Repository 加载聚合（`require(id)` 或 `findBy...`）。
3. 调用领域行为（如 `entity.review()`、`entity.addItemsFromSchedules(schedules)`）。
4. 若有关联域或跨聚合步骤，委托给 **Manager**（如 `materialPlanManager.signupContract(schedule, contract)`、`approvalManager.startReview(contract)`）。
5. 需要时再加载并保存关联实体，最后 `repository.save(aggregate)`。

## Manager 层

**定位**：跨聚合编排、可被多个 Service 复用的流程、与外部系统交互的封装。不入参 DTO，入参以**领域对象**为主, Manager之间不能互相调用。

**约定**：

- 类：`@Component`、`@RequiredArgsConstructor`，包 `com.motiveschina.erp.application.service.manager`。
- 依赖：多个 **Repository**、领域服务或 **support/infrastructure**（如 `FileManager`、`PurchaseContractGenerator`、`DingClient`）。
- 事务：多数不加 `@Transactional`，由调用方 Service 的事务传播；若 Manager 需独立事务（如单独被异步/定时任务调用），可加 `@Transactional(rollbackFor = Exception.class)`。
- 方法签名：以领域对象为入参（如 `MaterialPlan plan`、`MaterialSchedule schedule`、`PurchaseContract contract`），必要时加 ID 等简单参数；不直接接收 DTO。
- 内部：可调用多个 Repository 的查询与保存，调用领域行为，再 `repository.save()`；避免在 Manager 里做 DTO 解析或 Controller 层校验。

**何时引入 Manager**：

1. **跨聚合/多 Repository**：一段流程涉及多个聚合或多次持久化（如物料计划 + 采购计划 + 大货 BOM 状态），且可能被多处复用。
2. **多 Service 复用**：同一套编排被多个 Service 调用（如 `MaterialPlanManager.requestFor` 被物料准备、大货订单等不同入口使用）。
3. **外部系统**：与钉钉审批、文件生成等交互（如 `ApprovalManager`、`PurchaseContractManager.generateContractFileIfPossible`）。

**示例职责**：

- `MaterialPlanManager`：物料计划与采购计划、大货 BOM 的创建/更新/删除编排，`requestFor`/`removeFor`/`createSchedule`/`signupContract`/`completePurchase` 等。
- `PurchaseContractManager`：合同提交、合同文件生成（调 Generator + FileManager）。
- `BulkManager`：大货出运单与生产排程数量等联动。
- `SettlementManager`：采购/生产结算失效等联动。
- `ApprovalManager`：发起审批、拉取审批结果并驱动 Handler。

## 与领域层的关系

- **领域模型**：承载状态与业务规则（充血模型）。Service/Manager 不替代“是否可删除、是否可审核”等判断，应调用 `entity.canDelete()`、`entity.review()` 等。
- **Repository**：仅面向聚合根，定义在 domain 包；Service/Manager 只做“加载 → 调领域方法 → 保存”，不写业务规则。

## 规约速查

- 尽量不写注释，代码即注释。
- 不写当前不需要的方法。
- 链式调用可换行，其余尽量一行。
- 复杂入参用 Command；分页条件用 Query + Filter。
- Filter 模式只用来处理前端条件查询，业务场景使用独立些repo方法和jpql的模式。
- 优先使用 Apache Commons 等已有工具，避免手写集合/字符串判断。
