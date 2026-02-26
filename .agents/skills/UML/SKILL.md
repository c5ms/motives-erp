---
name: UML
description: PlantUML、类图、时序图、流程图、.puml。画领域模型与业务流程时用。
---

# 绘制 UML

## 约定

- **工具与格式**：PlantUML，文件后缀 `.puml`。
- **存放位置**：领域模型放 `doc/领域模型/`，流程图放 `doc/流程图/`。
- **类图**：left to right；package 按域名分，可加 #颜色；类只写业务字段；枚举可写 `状态: 草稿/已生效`。关系用 `-->`、`*--`、`..>`。
- **时序图**：用 box 分组，`== 阶段 ==` 分阶段，actor/participant 区分角色。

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
C --> 用户: CustomerDto
@enduml
```

## 场景

| 用途 | 位置 |
|------|------|
| 领域模型 | doc/领域模型/ |
| 业务流程 | doc/流程图/ |
