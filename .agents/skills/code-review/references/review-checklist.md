# 评审检查清单

与 [`SKILL.md`](../SKILL.md) 配合使用。评审时逐项对照。

---

## 领域边界

| 检查项 | 说明 |
|--------|------|
| 实体归属 | 实体是否放在正确的限界上下文（domain.bulk、domain.material 等）？ |
| 跨聚合操作 | 是否通过 Manager 处理跨聚合逻辑？Service 不应直接调用其他聚合的 Repository |
| 跨域关联 | 是否用 id 关联而非直接持有其他聚合的实体引用？ |

---

## 聚合边界

| 检查项 | 说明 |
|--------|------|
| 聚合根识别 | 是否正确识别聚合根（如 BulkOrder 而非 BulkOrderItem）？ |
| 子实体归属 | 子实体是否作为聚合根的同包子实体或内部类？ |
| 子实体操作 | 是否通过聚合根方法操作子实体而非直接操作？ |

---

## 字段命名

| 检查项 | 正确示例 | 错误示例 |
|--------|----------|----------|
| 语义明确 | `settlementStatus` | `status`（歧义） |
| 业务意图 | `paidAmount` | `amount`（意图不清） |
| 外键命名 | `customerId` + `customerVo` | `customer`（混淆） |

---

## 方法命名

| 检查项 | 正确示例 | 错误示例 |
|--------|----------|----------|
| 业务意图 | `submit()`、`confirm()` | `setStatus()` |
| 能力判断 | `canDelete()`、`canSubmit()` | `check()`、`validate()` |
| 查询语义 | `findByIdNotEqualAndCode` | `findExclude` |

---

## 分层依赖

| 层级 | 允许调用 | 禁止调用 |
|------|----------|----------|
| Controller | Service | Converter、Repository、Manager、其它 Controller |
| Service | Repository、Manager、Converter | Controller、其它 Service |
| Manager | Repository、领域实体 | Service、Controller、其它 Manager |
| Converter | 模型类、BeanUtil | Service、Manager |

---

## 技术规范

| 检查项 | 要求 |
|--------|------|
| 写操作 | `@Transactional(rollbackFor = Exception.class)` |
| 只读查询 | `@Transactional(readOnly = true)` |
| 业务校验 | `AssertionUtils.must(condition, "消息")` |
| 加载实体 | `repository.require(id)` 而非 `findById().orElseThrow()` |
| DTO 可选字段 | 全部用 `?` 标记可选 |

---

## 代码风格

| 检查项 | 要求 |
|--------|------|
| 注释 | 无必要不写注释 |
| 行数 | 能一行不拆行 |
| 设计 | 避免过度设计 |
| 魔法值 | 禁止，使用常量或枚举 |

---

## 前端专项

| 检查项 | 要求 |
|--------|------|
| 状态比较 | 用 `XxxService.canEdit(row)` 而非 `row.status === 'DRAFT'` |
| 格式化 | 用 `appGridFormatter` 而非手写箭头函数 |
| 空值处理 | 默认留空，不批量加 `|| '-'` |
| DTO 导出 | 命名导出，禁止 default |
| 组件 props | 子组件优先只接收聚合根 DTO |

---

## 评审流程

1. 理解业务：通读变更，识别业务场景
2. 模型分析：检查领域边界、聚合边界
3. 语义检查：扫描命名是否符合业务意图
4. 结构检查：检查包、分层、模块划分
5. 规范对照：逐条对照技术规范
6. 汇总输出：按 P0/P1/P2 分类汇总