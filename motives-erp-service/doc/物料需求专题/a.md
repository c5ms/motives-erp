分析 BulkMaterial 的增删改查对 materialPlan 的影响。先了解相关代码结构。


[5 tools called]


继续查看物料需求计算和生成逻辑：


[5 tools called]


查看订单修改时如何调整计划：


[2 tools called]


基于代码分析，给出用例场景分析和处理方案。

## 一、用例场景分析（正交矩阵）

### 核心公式
```
（订单 + 订单项） × （物料 + 单耗） = （物料需求）
```

### 影响因素矩阵

| 操作类型 | 操作对象 | MaterialPlan状态 | 是否有已获取数量 | 影响范围 |
|---------|---------|-----------------|-----------------|---------|
| 新增 | 订单项 | 未生成 | - | 需生成新计划 |
| 新增 | 订单项 | 已生成 | 无 | 需生成新计划项 |
| 新增 | 订单项 | 已生成 | 有 | 需生成新计划项（增量） |
| 修改 | 订单项数量 | 已生成 | 无 | 需更新需求数量 |
| 修改 | 订单项数量 | 已生成 | 有 | 需更新需求数量（增量） |
| 修改 | 订单项颜色 | 已生成 | 无 | 可能改变物料颜色分组 |
| 修改 | 订单项颜色 | 已生成 | 有 | 需撤销旧计划，生成新计划 |
| 修改 | 订单项尺码 | 已生成 | 无 | 可能改变物料尺码分组 |
| 修改 | 订单项尺码 | 已生成 | 有 | 需撤销旧计划，生成新计划 |
| 删除 | 订单项 | 已生成 | 无 | 需删除对应计划项 |
| 删除 | 订单项 | 已生成 | 有 | 需撤销对应计划项 |
| 新增 | 物料 | - | - | 需为所有订单生成计划 |
| 修改 | 物料本身 | 已生成 | 无 | 需更新物料信息 |
| 修改 | 物料本身 | 已生成 | 有 | 需撤销旧计划，生成新计划 |
| 修改 | 物料单耗 | 已生成 | 无 | 需重新计算需求数量 |
| 修改 | 物料单耗 | 已生成 | 有 | 需重新计算需求数量（增量） |
| 修改 | 物料损耗率 | 已生成 | 无 | 需重新计算需求数量 |
| 修改 | 物料损耗率 | 已生成 | 有 | 需重新计算需求数量（增量） |
| 修改 | 物料分色配置 | 已生成 | 无 | 需重新生成计划（颜色分组可能变化） |
| 修改 | 物料分色配置 | 已生成 | 有 | 需撤销旧计划，生成新计划 |
| 修改 | 物料分码配置 | 已生成 | 无 | 需重新生成计划（尺码分组可能变化） |
| 修改 | 物料分码配置 | 已生成 | 有 | 需撤销旧计划，生成新计划 |
| 修改 | 物料分用量配置 | 已生成 | 无 | 需重新计算需求数量 |
| 修改 | 物料分用量配置 | 已生成 | 有 | 需重新计算需求数量（增量） |
| 删除 | 物料 | 已生成 | 无 | 需删除所有相关计划 |
| 删除 | 物料 | 已生成 | 有 | 需撤销所有相关计划 |
| 确认 | 物料 | - | - | 需生成物料计划 |
| 撤销 | 物料 | 已生成 | - | 需撤销物料计划 |

## 二、处理策略设计

### 1. 核心原则

- 有已获取数量（acquiredQty > 0）：不能直接删除，只能撤销（revoke）
- 无已获取数量：可以删除或撤销
- 影响分组（颜色/尺码）的修改：需撤销旧计划，重新生成
- 仅影响数量的修改：可增量更新

### 2. 具体处理方案

#### 场景1：订单项增删改

```java
// 在 BulkOrderService 中
private void adjustPlan(BulkOrder bulkOrder) {
    if (bulkOrder.isNew()) {
        return;
    }

    var planId = bulkOrder.getBulkPlanId();
    if (planId == null) {
        return;
    }

    var plan = bulkPlanRepository.require(planId);

    // 如果物料需求已提交，需要重新计算
    if (plan.getMaterialPlanStatus() == BulkPlanMaterialStatus.COMPLETED) {
        // 重新计算所有已确认物料的计划
        for (BulkMaterial material : plan.getMaterials()) {
            if (material.isReadyForMrp() && bulkOrder.isEffective()) {
                materialPlanManager.createFor(material, bulkOrder);
            }
        }
    } else {
        // 未提交状态，标记为待处理即可
        plan.pendingMaterialPlan();
    }

    bulkPlanRepository.save(plan);
}
```

#### 场景2：物料修改

在 `BulkMaterialService.saveMaterials` 中，保存后需要检查：

```java
@Transactional(rollbackFor = Exception.class)
public List<BulkMaterial> saveMaterials(Long planId, List<BulkMaterialDto> materialDtos) {
    var plan = bulkPlanRepository.require(planId);
    var sortNum = new LongAdder();

    var materials = materialDtos.stream().map(dto -> {
        // ... 现有保存逻辑 ...

        var existingMaterial = Optional.ofNullable(dto.getId())
            .flatMap(plan::findMaterial);

        // 检查是否需要重新计算物料计划
        if (existingMaterial.isPresent()) {
            var oldMaterial = existingMaterial.get();
            var newMaterial = bulkMaterial; // 保存后的物料

            // 检查影响分组的字段是否变化
            boolean groupingChanged = hasGroupingChanged(oldMaterial, newMaterial);

            // 检查影响计算的字段是否变化
            boolean calculationChanged = hasCalculationChanged(oldMaterial, newMaterial);

            if (groupingChanged || calculationChanged) {
                // 如果物料已确认且计划已提交，需要重新计算
                if (oldMaterial.isReadyForMrp() &&
                    plan.getMaterialPlanStatus() == BulkPlanMaterialStatus.COMPLETED) {
                    // 先撤销旧计划
                    materialPlanManager.revokeFor(oldMaterial);
                    // 如果新物料也满足条件，重新生成
                    if (newMaterial.isReadyForMrp()) {
                        for (BulkOrder order : plan.getOrders()) {
                            if (order.isEffective()) {
                                materialPlanManager.createFor(newMaterial, order);
                            }
                        }
                    }
                }
            }
        }

        return bulkMaterial;
    }).toList();

    bulkPlanRepository.save(plan);
    return materials;
}

private boolean hasGroupingChanged(BulkMaterial old, BulkMaterial new_) {
    // 检查分色、分码配置是否变化
    return old.isColorSeparated() != new_.isColorSeparated() ||
           old.isSizeSeparated() != new_.isSizeSeparated() ||
           !Objects.equals(old.getColor(), new_.getColor()) ||
           !Objects.equals(old.getSize(), new_.getSize()) ||
           !Objects.equals(old.getColors(), new_.getColors()) ||
           !Objects.equals(old.getSizes(), new_.getSizes());
}

private boolean hasCalculationChanged(BulkMaterial old, BulkMaterial new_) {
    // 检查单耗、损耗率、分用量配置是否变化
    return !Objects.equals(old.getConsumption(), new_.getConsumption()) ||
           !Objects.equals(old.getLossRate(), new_.getLossRate()) ||
           old.isConsumptionSeparated() != new_.isConsumptionSeparated() ||
           !Objects.equals(old.getConsumptions(), new_.getConsumptions());
}
```

#### 场景3：物料删除

```java
@Transactional(rollbackFor = Exception.class)
public void deleteMaterials(List<Long> materialIds) {
    var materials = bulkMaterialRepository.findAllById(materialIds);

    for (BulkMaterial material : materials) {
        // 检查是否有物料采购计划（MaterialSchedule）
        var hasAnyMaterialSchedule = materialScheduleRepository.existsByBulkMaterialId(material.getId());
        AssertionUtils.mustNot(hasAnyMaterialSchedule,
            "该物料下有未完成物料采购计划，请取消这些计划后再删除物料！");

        // 删除物料计划
        materialPlanManager.removeFor(material);

        // 删除物料
        bulkMaterialRepository.delete(material);
    }
}
```

#### 场景4：MaterialPlanManager 增强

```java
public void createFor(BulkMaterial bulkMaterial, BulkOrder order) {
    // ... 现有逻辑 ...

    // 关键改进：处理已有计划时的合并策略
    var existingPlans = materialPlanRepository.findByBulkOrderIdAndBulkMaterialId(
        order.getId(), bulkMaterial.getId());

    // 按物料颜色+尺码分组
    var itemGroup = allItems.stream()
        .collect(Collectors.groupingBy(MaterialPlanItem::buildGroupKey));

    for (var entry : itemGroup.entrySet()) {
        var items = entry.getValue();
        var firstItem = items.get(0);
        var materialColor = firstItem.getMaterialColor();
        var materialSize = firstItem.getMaterialSize();

        // 查找匹配的已有计划
        var plan = existingPlans.stream()
            .filter(ep -> Objects.equals(ep.getMaterialColor(), materialColor) &&
                         Objects.equals(ep.getMaterialSize(), materialSize))
            .findFirst()
            .orElseGet(MaterialPlan::empty)
            .withMaterial(material)
            .withBulkOrder(order.getId(), bulkMaterial.getId(), customer, bulkMaterial.getStyleNo())
            .withMaterialColorAndSize(materialColor, materialSize);

        // 如果物料未准备好，清空计划项
        if (!bulkMaterial.isReadyForMrp()) {
            plan.mergeItems(new ArrayList<>());
        } else {
            // 合并计划项（增量更新）
            plan.mergeItems(items);
        }

        if (plan.isEmpty()) {
            // 如果计划为空且有已获取数量，撤销；否则删除
            if (plan.getQuantity().hasAcquiredAny()) {
                plan.revoke();
                materialPlanRepository.save(plan);
            } else {
                materialPlanRepository.delete(plan);
            }
        } else {
            materialPlanRepository.save(plan);
        }
    }

    // 清理不再需要的计划（订单项被删除的情况）
    for (MaterialPlan plan : existingPlans) {
        if (plan.isEmpty()) {
            if (plan.getQuantity().hasAcquiredAny()) {
                plan.revoke();
                materialPlanRepository.save(plan);
            } else {
                materialPlanRepository.delete(plan);
            }
        }
    }
}
```

## 三、关键设计点

1. 增量更新 vs 全量重建
    - 仅数量变化：增量更新 `MaterialPlanItem`
    - 分组变化（颜色/尺码）：撤销旧计划，重建新计划

2. 已获取数量的处理
    - `acquiredQty > 0`：不能删除，只能撤销（`revoke()`）
    - `acquiredQty == 0`：可以删除

3. 物料修改的特殊流程
    - 检查是否影响分组或计算
    - 已确认且计划已提交时，自动重新计算

4. 状态管理
    - 物料需求未提交：标记为 `pendingMaterialPlan`
    - 物料需求已提交：立即重新计算

## 四、建议的实施步骤

1. 增强 `MaterialPlanManager.createFor`，支持增量更新
2. 在 `BulkMaterialService.saveMaterials` 中增加变更检测和自动重算
3. 优化 `BulkOrderService.adjustPlan`，区分已提交/未提交状态
4. 增加单元测试覆盖主要场景

需要我继续实现这些改进吗？
