# 常见技术方案

> **应用场景**：后端开发常见问题的标准做法

---

## 事务控制

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| Service 事务 | Service 加 `@Transactional`，Manager 不加 | Manager 加事务 |
| 批量保存 | `repository.saveAll(entities)` | 循环 `save()` |

---

## 实体操作

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 加载实体 | `repository.require(id, '错误信息')` | `getById(id)` + 手动判空 |
| 判断 ID 相同 | `entity.hasTheSameId(other)` | `Objects.equals(entity.getId(), other.getId())` |
| 新建判断 | `entity.isNew()` | `entity.getId() == null` |
| 子实体管理 | 主实体提供 `addItem/removeItem/findItem` | 子实体自己管理集合 |

---

## 业务校验

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 业务检查 | `AssertionUtils.must(condition, "错误信息")` | 手写 if-throw |
| 权限校验 | `permission.getSubmit().mustAllow()` | 仅靠前端隐藏按钮 |

---

## 异常处理

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 业务异常 | `BusinessException.of("错误信息")` | 其他异常类型 |
| 参数校验异常 | Spring Validation 自动抛出 | 手写校验逻辑 |

---

## 数据计算

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| 金额计算 | `NumberUtil.add(a, b)` | 手写 null 检查 + add |
| 数据汇总 | 数据库 `SUM()` 查询 | 内存循环累加 |
| 事件回放 | `SUM(出入库记录)` 计算当前库存 | 内存累加 `a = a - b` |

---

## 实体生命周期

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| tidy() 方法 | 只做汇总计算 | 调用 Repository 或业务方法 |
| 静态工厂 | `Xxx.create(requiredParam)` | Service 里直接 `new Xxx()` |

---

## 分层依赖

| 问题 | ✅ 正确做法 | ❌ 错误做法 |
|------|-----------|-----------|
| Controller | 只调用 Service | 调用 Repository、Manager |
| Service | 调用 Repository、Manager、Converter、Domain | 调用 EntityManager、其他 Service |
| Manager | 调用 Repository、Domain | 调用 Service、加事务 |
| Converter | 调用 Domain、Model | 调用 Repository、Service、Manager |

---

## 复杂校验模式

| 校验类型 | 示例 |
|---------|------|
| 基础状态 | `AssertionUtils.must(entity.getStatus() == Status.DRAFT, "只有草稿可操作")` |
| 关联完整性 | `AssertionUtils.must(entity.getItems() != null && !entity.getItems().isEmpty(), "必须有明细")` |
| 字段有效性 | `AssertionUtils.must(entity.getItems().stream().allMatch(item -> item.getQty() != null), "明细数量必填")` |
| 跨实体状态 | `AssertionUtils.must(contract.getStatus() == Status.EFFECTIVE, "关联合同必须已生效")` |