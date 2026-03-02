---
name: UML
description: PlantUML、类图、时序图、流程图、.puml。画领域模型与业务流程时用。
---

# 绘制 UML

## 约定

- **工具与格式**：PlantUML，文件后缀 `.puml`。
- **存放位置**：领域模型放 `doc/领域模型/`，流程图放 `doc/流程图/`。
- **类图**：left to right；package 按域名分，可加 #颜色；类只写业务字段；枚举可写 `状态：草稿/已生效`。关系用 `-->`、`*--`、`..>`。
- **时序图**：用 box 分组，`== 阶段 ==` 分阶段，actor/participant 区分角色。

## 场景方案

- **如果要** 画领域模型类图 **，就** 用 `left to right direction`，package 按限界上下文分组，类只写 id 和业务字段，枚举列出所有状态值，关系用 `-->` 关联、`*--` 组合、`..>` 依赖。
- **如果要** 画业务流程时序图 **，就** 用 `box` 分组（如用户/Controller/Service/Repository），`== 阶段名 ==` 分割流程阶段，actor 表示人，participant 表示系统组件。
- **如果要** 画状态流转图 **，就** 用 `[*] --> 状态` 定义初态，`状态 --> 状态 : 事件/动作` 定义流转，`状态 --> [*]` 定义终态。

## Demo：类图片段

```plantuml
@startuml
left to right direction
package "domain.sys.partner" #E8F4E8 {
  class Customer {
    id: Long
    code: String
    name: String
    status: PartnerStatus
  }
  enum PartnerStatus {
    DRAFT
    ENABLED
    DISABLED
  }
}
Customer --> PartnerStatus : status
@enduml
```

## Demo：时序图片段

```plantuml
@startuml
actor 用户
participant "Controller" as C
participant "Service" as S
participant "Repository" as R

== 提交 ==
用户 -> C: POST customer.submit(id)
C -> S: submit(id)
S -> R: require(id)
S -> S: customer.submit()
S -> R: save(customer)
R --> S: customer
S --> C: customer
C --> 用户：CustomerDto
@enduml
```

## 典型示例

| 用途 | 位置 |
|------|------|
| 领域模型 | doc/领域模型/ |
| 业务流程 | doc/流程图/ |
```
