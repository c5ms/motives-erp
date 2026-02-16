---
name: 开发领域模型
description: 根据业务规则创建领域实体，遵循 domain 包的设计约束与 DDD/充血模型原则。
---

# 开发领域模型

## 基本约定

- **包与类**：`com.motiveschina.erp.domain.<限界上下文>`，表名 `@Table(name = "snake_case")`，列名 `@Column(name = "snake_case")`。BigDecimal 用 `DomainConstants.DECIMAL_PRECISION/SCALE`。枚举 `@Enumerated(EnumType.STRING)` 并实现 `DomainEnum`。关联 `@ManyToOne(fetch = LAZY)`、`@JoinColumn`；一对多 `@OneToMany(mappedBy, cascade = ALL, orphanRemoval = true)`，集合初始化为 `new ArrayList<>()`。业务单号用 `No` + `NoJpaConverter`，新类型在 NoType 中扩展。不设 `nullable=false`。
- **聚合根**：继承 `AbstractDomainRoot`，不再声明 id/version/审计字段。非聚合根自管 `@Id`、`@GeneratedValue(IDENTITY)`，按需 `@Version`。值对象 `@Embeddable`，实体 `@Embedded`。
- **风格**：`@Getter`、`@Setter`、`@FieldNameConstants`。尽量不写注释；实体内校验用 `AssertionUtils.must(条件, "描述")`，不必强求领域内校验，可放在 Service。
- **充血**：只加业务规则直接要求的属性与行为。适合放实体的：仅依赖本实体字段的状态变更（submit/complete/enable）、派生值、工厂方法。不放进实体的：跨聚合编排、外部系统、纯查询。可先瘦后充血，重复逻辑再收进实体。

## 场景与方案

| 场景 | 做法 |
|------|------|
| 新建聚合根 | 继承 AbstractDomainRoot，表名与包对应限界上下文 |
| 新建非聚合根/独立表 | 自管 id/version，按需审计字段 |
| 状态/类型 | 枚举同包或子包，实现 DomainEnum |
| 需联查 | 可配 @NamedEntityGraph / @NamedAttributeNode |

## 典型示例

实体类用 Lombok，字段与表一致；状态变更方法如 `entity.enable()`、`entity.review()` 在实体内实现，Service 只做 load → 调领域方法 → save。
