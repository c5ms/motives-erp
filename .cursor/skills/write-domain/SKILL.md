---
name: create-domain-entity
description: 根据用户提供的业务规则创建领域实体，遵循当前项目 domain 包的设计约束与 DDD/充血模型原则。在用户要求创建领域实体、entity、聚合根、值对象或根据业务规则建模时使用。
---

# 创建领域实体

根据用户给出的业务规则，在 `motives-erp-service` 的 `com.motiveschina.erp.domain` 下创建领域实体。先分析现有 domain 包中同类型实体的设计模式，再按下列约束与原则实现。

## 何时使用本技能

- 用户描述业务规则并要求创建对应的领域模型、实体、聚合根或值对象时
- 用户要求“按现有风格”或“按 domain 包规范”新增实体时

## 工作流程

1. **明确边界**：从业务规则中识别聚合根、实体、值对象，以及所属限界上下文（如 bulk、purchase、inventory、financial 等）。
2. **对照现有**：在 `domain` 包中查找同上下文或相似业务的实体，作为风格与表名、字段、关系的参考。
3. **只做必要**：只创建当前业务规则需要的属性和方法，不提前做“可能以后会用到”的设计。
4. **落库与充血**：先保证 JPA 映射与基础属性正确；再判断哪些逻辑应放在实体内（见下文“充血程度”）。

## 项目内约束（从 domain 包归纳）

### 包与类

- 包路径：`com.motiveschina.erp.domain.<限界上下文>[.<子包>]`，例如 `bulk.order`、`purchase.contract`、`inventory`。
- 表名：`@Table(name = "snake_case")`，与数据库表一致，如 `bulk_order`、`production_schedule`。
- 类名：大驼峰，与业务概念一致；状态/类型枚举与实体同包或紧邻子包。

### 聚合根与基类

- **聚合根**：继承 `com.motiveschina.erp.framework.core.AbstractDomainRoot`，获得 `id`、`version`、`createBy`、`createAt`、`updateBy`、`updateAt`，不再重复声明这些字段。
- **非聚合根的实体**（如排产、库存等独立表）：不继承 `AbstractDomainRoot`，自行声明 `@Id`、`@GeneratedValue(strategy = GenerationType.IDENTITY)`；若需乐观锁可加 `@Version`；按需决定是否要审计字段。
- **值对象**：无标识，用 `@Embeddable`，被实体 `@Embedded` 引用；若多处复用可放在 `domain.shared` 或当前上下文的子包。

### JPA 与字段

- 列名：`@Column(name = "snake_case")`，与表结构一致。
- **BigDecimal**：一律使用 `DomainConstants.DECIMAL_PRECISION`、`DomainConstants.DECIMAL_SCALE`（即 precision=18, scale=8）。  
  引用：`com.motiveschina.erp.domain.shared.constants.DomainConstants`。
- 枚举持久化：`@Enumerated(EnumType.STRING)`，枚举实现 `com.motiveschina.erp.framework.core.DomainEnum`（空接口）。
- 关联：`@ManyToOne(fetch = FetchType.LAZY)`、`@JoinColumn(name = "xxx_id")`；一对多：`@OneToMany(mappedBy = "xxx", cascade = CascadeType.ALL, orphanRemoval = true)`，集合字段初始化为 `new ArrayList<>()`。
- 业务单号：若为项目内“No”体系，使用 `com.motiveschina.erp.domain.shared.no.No` 与 `NoJpaConverter`；如需新类型则在 `NoType` 中增加枚举项。
- 列表等复杂类型：按现有做法使用项目内已有 Converter（如 `StringListConverter`）。
- 字段不需要设置`nullable=false`这种限制 

### Lombok 与风格

- 实体类：`@Getter`、`@Setter`、`@FieldNameConstants`。
- 非聚合根或需限制 setter 时：可用 `@Setter(AccessLevel.PROTECTED)` 或包内可见，再通过方法暴露变更。
- 尽量不写注释，命名即注释；确需说明时再写简短注释。

### 命名与可选增强

- **校验**：如果没有必要，领域实体可以不校验，例如状态控制交给 service 应用层校验。若在实体内做校验，直接用 `AssertionUtils.must(条件, "描述文案")`，例如：`AssertionUtils.must(this.status == MaterialDevelopmentStatus.DRAFT, "物料开发单状态不允许此操作");`，不使用 `SimpleErrorCode`。
- 需要联查时：可为实体配置 `@NamedEntityGraph` / `@NamedAttributeNode`，与现有实体风格一致即可。

## DDD 与充血程度（不过分追求充血）

- **以业务规则为唯一依据**：只加业务规则直接要求的属性和行为，不臆想“将来可能”的扩展。
- **适合放在实体里的逻辑**：
  - 仅依赖本实体自身字段的**状态变更**（如 `submit()`、`complete()`、`enable()`）。
  - 由本实体字段**推导出的值**（如从明细列表合计总量、汇总尺码）。

  - **工厂方法**：无参构造不利于表达必填含义时，用 `static create(...)` 或 `createXxx()` 封装创建；链式配置可用 `withXxx(...)` 返回 this。
- **不应塞进实体的逻辑**：
  - 跨多个聚合/实体的流程编排、事务边界划分。
  - 与外部系统、仓储、查询服务的交互。
  - 纯查询、报表、批量统计（应留在 controller/service 或读模型）。
- **初始可偏“瘦”**：若业务规则尚未涉及复杂状态机或派生规则，可先只做属性和 JPA 映射，待 service 出现“只操作本实体属性”的重复逻辑时，再抽到实体中，逐步充血。

## 输出检查

- 包、类名、表名、列名符合上述约定。
- BigDecimal 使用 `DomainConstants` 的精度与尺度。
- 聚合根继承 `AbstractDomainRoot`；非聚合根按需自管 id/version。
- 仅包含当前业务规则需要的字段与方法，无未使用的方法或过度设计。
- 状态/类型枚举实现 `DomainEnum`，并按需在 `NoType` 中扩展单号类型。
