# 重构 ShipmentGoodType 为 GoodType Spec

## Why
`ShipmentGoodType` 命名冗余，`Shipment` 前缀不必要。该枚举定义在 `domain.core.model` 包中，属于全局核心建模元素，应使用更简洁的 `GoodType` 命名，提高代码可读性。

## What Changes
- 将 `ShipmentGoodType` 枚举重命名为 `GoodType`
- 更新所有引用该枚举的 Java 文件（37 个文件，约 100 处引用）
- **BREAKING**: API 响应中的枚举值名称从 `ShipmentGoodType.BULK` 变为 `GoodType.BULK`（但序列化值 `BULK`/`MATERIAL` 保持不变，前端无需修改）

## Impact
- Affected specs: 无
- Affected code:
  - `domain/core/model/ShipmentGoodType.java` → 重命名为 `GoodType.java`
  - 37 个 Java 文件需要更新 import 和引用

## ADDED Requirements
### Requirement: 枚举重命名
系统 SHALL 将 `ShipmentGoodType` 枚举重命名为 `GoodType`，保持枚举值 `BULK` 和 `MATERIAL` 不变。

#### Scenario: 重命名成功
- **WHEN** 执行重命名操作
- **THEN** 所有 Java 文件中的 `ShipmentGoodType` 引用变为 `GoodType`
- **AND** 枚举值 `BULK`/`MATERIAL` 保持不变
- **AND** API 序列化值保持不变（前端兼容）

## MODIFIED Requirements
无

## REMOVED Requirements
无