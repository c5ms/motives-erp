---
name: code-review
description: 评审代码的模型设计、业务语义、分包结构与技术规范。用户请求 code review、代码评审、PR 审查时使用。
---

# 代码评审

评审代码的模型设计、业务语义、分包结构与技术规范。

## 快速索引

| 任务 | 参考文件 |
|------|----------|
| 评审检查清单 | `references/review-checklist.md` |
| 常见问题模式 | `references/common-issues.md` |

## 输出格式

```markdown
## 评审摘要
- 符合度：X/10
- 问题：P0×n | P1×n | P2×n

## 问题列表
| 位置 | 级别 | 维度 | 建议 |
|------|------|------|------|
| File:Line | P0/P1/P2 | 模型/语义/结构/规范 | 具体建议 |
```

**级别：** P0 必改、P1 建议、P2 可选

## 评审维度

### 领域边界

- 实体归属的限界上下文是否正确
- 跨聚合操作是否经 Manager
- 跨域关联是否用 id

### 聚合边界

- 聚合根与子实体划分是否合理
- 子项是否作为内部类或同包子实体

### 字段命名

- 语义明确（如 `settlementStatus` 优于 `status`）
- 业务意图清晰（如 `paidAmount` 优于 `amount`）

### 方法命名

- 表达业务意图（如 `submit()`/`confirm()` 优于 `setStatus()`）
- `canDelete()` 优于 `check()`

### 分层依赖

- Controller 只调 Service
- Service 只调 Repository/Manager/Converter
- Manager 入参为领域对象
- Manager 间不互调

### 技术规范

- 写操作：`@Transactional(rollbackFor = Exception.class)`
- 只读：`@Transactional(readOnly = true)`
- 业务校验：`AssertionUtils.must(condition, "消息")`
- 加载实体：`repository.require(id)`

### 代码风格

- 无必要不写注释
- 能一行不拆行
- 避免过度设计

## 评审流程

1. **理解业务**：通读变更，识别业务场景与上下文
2. **模型分析**：检查领域边界、聚合边界、职责、数据结构
3. **语义检查**：扫描字段、方法、类命名是否符合业务意图
4. **结构检查**：检查包、分类、模块划分
5. **规范对照**：逐条对照技术规范
6. **汇总输出**：按输出格式汇总为 P0/P1/P2
