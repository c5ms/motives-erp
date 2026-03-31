---
name: uml-diagrams
description: 使用 PlantUML 绘制领域模型类图、业务流程时序图、状态流转图。需要产出 .puml 文件或说明模型/流程时使用。
---

# UML  diagrams

使用 PlantUML 绘制领域模型、业务流程、状态流转图。

## 约定

- **工具与格式**：PlantUML，文件后缀 `.puml`
- **存放位置**：`motives-erp-service/doc/领域模型/`、`motives-erp-service/doc/流程图/`
- **类图**：`left to right`；package 按域名分；类只写业务字段
- **时序图**：用 box 分组，`== 阶段 ==` 分阶段

## 场景方案

### 领域模型类图

```plantuml
@startuml
left to right direction
package "domain.bulk.order" #E8F4E8 {
  class BulkOrder {
    id: Long
    no: String
    status: BulkOrderStatus
  }
  class BulkOrderItem {
    id: Long
    quantity: BigDecimal
    price: BigDecimal
  }
  enum BulkOrderStatus {
    DRAFT
    SUBMITTED
    APPROVED
    CANCELED
  }
}

BulkOrder *-- BulkOrderItem : items
BulkOrder --> BulkOrderStatus : status
@enduml
```

**要点：**
- `left to right direction`
- package 按限界上下文分组
- 类只写 id 和业务字段
- 枚举列出所有状态值
- 关系：`-->` 关联、`*--` 组合、`..>` 依赖

### 业务流程时序图

```plantuml
@startuml
actor 用户
participant "Controller" as C
participant "Service" as S
participant "Manager" as M
participant "Repository" as R

== 提交订单 ==
用户 -> C: POST bulkOrder.submit(id)
C -> S: submit(id)
S -> R: require(id)
S -> S: 状态校验
S -> M: submit(order)
M -> M: 跨聚合逻辑
S -> R: save(order)
R --> S: order
S --> C: BulkOrderDto
C --> 用户：result
@enduml
```

**要点：**
- `box` 分组（可选）
- `== 阶段名 ==` 分割流程阶段
- `actor` 表示人
- `participant` 表示系统组件

### 状态流转图

```plantuml
@startuml
[*] --> DRAFT : 创建
DRAFT --> SUBMITTED : 提交
SUBMITTED --> APPROVED : 审批通过
SUBMITTED --> REJECTED : 审批拒绝
APPROVED --> COMPLETED : 完成
APPROVED --> CANCELED : 取消
CANCELED --> [*]
COMPLETED --> [*]
@enduml
```

**要点：**
- `[*] --> 状态` 定义初态
- `状态 --> 状态 : 事件/动作` 定义流转
- `状态 --> [*]` 定义终态

## 典型示例

| 用途 | 位置 |
|------|------|
| 领域模型 | `doc/领域模型/` |
| 业务流程 | `doc/流程图/` |
