# 推断式出运/报关需求前端改造 Spec

## Why
后端已实现委托进度推断逻辑，前端需要配合实现动态区域显示，让用户只需添加物料，系统自动推断需要补充哪些信息，简化用户体验。

## What Changes
- 详情页出运信息/报关信息区域根据 shipmentProgress/customsProgress 动态显示/隐藏
- 列表页删除报关模式列（报关方向信息价值较低）
- 新建弹窗删除报关方向字段（推断后再在详情页补充）
- HeroHeader 元信息根据 customsProgress 显示报关状态

## Impact
- Affected specs: infer-delivery-request-progress-from-materials（后端已完成）
- Affected code:
  - `DeliveryRequestDetail.vue`（详情页区域动态显示）
  - `DeliveryRequestMgr.vue`（列表页删除报关模式列）
  - `DeliveryRequestCreate.vue`（新建弹窗删除报关方向）
  - `DeliveryRequestHeroHeader.vue`（元信息显示）

## ADDED Requirements

### Requirement: 详情页动态区域显示
系统 SHALL 根据 shipmentProgress/customsProgress 动态显示/隐藏区域：

| 区域 | 显示条件 |
|------|----------|
| 公共信息 | 始终显示 |
| 出运信息 | shipmentProgress !== ShipmentProgress.NA.name |
| 报关信息 | customsProgress !== CustomsProgress.NA.name |

#### Scenario: 无物料时区域隐藏
- **WHEN** shipmentProgress = NA 且 customsProgress = NA
- **THEN** 只显示公共信息区域，出运信息和报关信息区域隐藏

#### Scenario: 有物料需要出运时显示出运区域
- **WHEN** shipmentProgress !== NA
- **THEN** 显示出运信息区域，出运字段标记必填（红色星号）

#### Scenario: 有物料需要报关时显示报关区域
- **WHEN** customsProgress !== NA
- **THEN** 显示报关信息区域，报关方向下拉必填

### Requirement: 列表页删除报关模式列
系统 SHALL 删除 DeliveryRequestMgr.vue 中的报关模式列，保留物流状态列和报关状态列。

#### Scenario: 列表页列调整
- **WHEN** 用户查看委托列表
- **THEN** 显示物流状态列、报关状态列，不显示报关模式列

### Requirement: 新建弹窗删除报关方向字段
系统 SHALL 在新建委托弹窗中删除报关方向字段，用户添加物料后系统推断，再在详情页补充。

#### Scenario: 新建委托流程
- **WHEN** 用户新建委托
- **THEN** 不显示报关方向字段，用户添加物料后系统自动推断

### Requirement: HeroHeader 元信息显示
系统 SHALL 根据 customsProgress 显示报关状态：

| 条件 | 显示内容 |
|------|----------|
| customsProgress !== NA | 显示报关方向标签 |
| customsProgress === NA | 显示"不需要报关" |

#### Scenario: HeroHeader 报关状态显示
- **WHEN** 用户查看委托详情页 HeroHeader
- **THEN** 根据 customsProgress 显示对应的报关状态信息

## MODIFIED Requirements

### Requirement: 禁止硬编码字符串
系统 SHALL 使用枚举 `.name` 属性判断，禁止硬编码字符串：

| 正确示例 | 错误示例 |
|----------|----------|
| `ShipmentProgress.NA.name` | `'NA'` |
| `CustomsProgress.NA.name` | `'NA'` |

### Requirement: 引入枚举文件
系统 SHALL 在组件中正确引入枚举：

```typescript
import ShipmentProgress from '@/application/model/enums/ShipmentProgress'
import CustomsProgress from '@/application/model/enums/CustomsProgress'
```

## REMOVED Requirements

### Requirement: 报关模式列
**Reason**: 报关方向信息价值较低，删除简化界面
**Migration**: 删除列表页报关模式列配置

### Requirement: 新建弹窗报关方向字段
**Reason**: 用户添加物料后系统推断，无需新建时选择
**Migration**: 删除新建弹窗报关方向字段配置