# 修复遗漏问题计划

## 问题

在删除 `ProductionScheduleItem` 实体后，发现 `MaterialRequestRepository` 中有一个方法引用了已删除的字段。

### 遗漏内容

| 文件 | 问题 |
|------|------|
| `MaterialRequestRepository.java` | `deleteItemsByProductionScheduleItemId` 方法引用了 `i.productionScheduleItem.id` |

### 问题代码

```java
@Query("DELETE FROM MaterialRequestItem i WHERE i.productionScheduleItem.id = :productionScheduleItemId")
@Modifying
void deleteItemsByProductionScheduleItemId(@Param("productionScheduleItemId") Long productionScheduleItemId);
```

### 分析

1. 该方法引用了已删除的 `MaterialRequestItem.productionScheduleItem` 字段
2. 搜索结果显示该方法**没有被任何地方调用**
3. 可以安全删除

---

## 实施步骤

### 步骤 1：删除无用方法

删除 `MaterialRequestRepository.java` 中的 `deleteItemsByProductionScheduleItemId` 方法（第 90-93 行）

### 步骤 2：验证

运行后端测试确保编译通过

---

## 影响范围

| 文件 | 修改类型 |
|------|---------|
| `MaterialRequestRepository.java` | 删除方法 |

## 风险评估

| 风险项 | 等级 | 说明 |
|--------|------|------|
| 编译错误 | 无 | 方法未被调用 |
| 运行时错误 | 无 | 方法未被调用 |
