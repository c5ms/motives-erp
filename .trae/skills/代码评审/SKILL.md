---
name: 代码评审
description: 评审代码的模型设计、业务语义、分包结构与技术规范。关注领域模型边界与职责、字段方法命名是否符合业务意图、包与模块划分、以及 motives-erp 既有规则。用户请求 code review、代码评审、PR 审查时使用。
---

# 代码评审

## 输出格式

```
## 评审摘要
- 符合度：X/10
- 问题：P0×n | P1×n | P2×n

## 问题列表
| 位置 | 级别 | 维度 | 建议 |
|------|------|------|------|
| File:Line | P0/P1/P2 | 模型/语义/结构/规范 | 具体建议 |
```

**级别**：P0 必改、P1 建议、P2 可选。

## 场景方案

- **如果要** 评审领域边界 **，就** 检查实体归属的限界上下文是否正确，跨聚合操作是否经 Manager，跨域关联是否用 id。
- **如果要** 评审聚合边界 **，就** 检查聚合根与子实体划分是否合理，子项是否作为内部类或同包子实体。
- **如果要** 评审字段命名 **，就** 检查是否语义明确（如 `settlementStatus` 优于 `status`，`paidAmount` 优于 `amount`）。
- **如果要** 评审方法命名 **，就** 检查是否表达业务意图（如 `submit()`/`confirm()` 优于 `setStatus()`，`canDelete()` 优于 `check()`）。
- **如果要** 评审分层依赖 **，就** 检查 Controller 只调 Service、Service 只调 Repository/Manager/Converter、Manager 入参为领域对象、Manager 间不互调。
- **如果要** 评审事务注解 **，就** 检查写操作是否用 `@Transactional(rollbackFor = Exception.class)`，只读是否用 `@Transactional(readOnly = true)`。
- **如果要** 评审业务校验 **，就** 检查是否用 `AssertionUtils.must(condition, "消息")` 或 `BusinessException.of("消息")`，禁止手写 if 抛异常。
- **如果要** 评审加载逻辑 **，就** 检查是否用 `repository.require(id)` 加载实体，Save 模式是否用 `Optional.ofNullable(dto.getId()).map(repo::require).orElseGet(Entity::new)`。
- **如果要** 评审前端页面 **，就** 检查是否用 useDataGrid/useDataEditor，按钮是否用 XxxService.canXxx 判断，禁止手写 `status === 'DRAFT'`。
- **如果要** 评审代码风格 **，就** 检查是否有注释（应无必要不写注释）、是否刻意拆行（应能一行不拆行）、是否预写未来代码（应避免过度设计）。

## 评审流程

1. **理解业务**：通读变更，识别业务场景与上下文。
2. **模型分析**：检查领域边界、聚合边界、职责、数据结构是否合理。
3. **语义检查**：扫描字段、方法、类命名是否符合业务意图。
4. **结构检查**：检查包、分类、模块划分。
5. **规范对照**：逐条对照技术规范。
6. **汇总输出**：按输出格式汇总为 P0/P1/P2。
