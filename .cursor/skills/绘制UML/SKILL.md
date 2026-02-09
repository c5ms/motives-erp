---
name: drawing-uml
description: 基于 motives-erp-service/doc 现有 UML 约定，指导如何用 PlantUML 绘制类图、时序图与流程图。在用户要画 UML、维护 doc 下 .puml、或根据领域代码更新/新增领域模型图时使用。
---

# 绘制 UML（基于 doc 约定）

本技能总结自 `motives-erp-service/doc` 下既有 .puml 与领域模型 .cursorrules，统一使用 **PlantUML**（.puml），不引入其他 UML 工具。

## 文档结构

| 目录 | 用途 | 主要图类型 |
|------|------|------------|
| 代码规范 | 架构、分层 | 时序图 |
| 领域模型 | 业务实体与关系 | 类图 |
| 流程图 | 业务流程（大货出运、物料生命周期等） | 时序图 |
| 新贝科分析 | 业务分析、大货订单等 | 时序图 |

## 类图（领域模型）

- **方向**：`left to right direction`
- **标题**：`title 业务模型名`（中文）
- **分包**：用 `package 域名 #颜色 { ... }`，常见：
  - 基础域：`#lightcyan`
  - 订单域/库存域等业务域：`#lightblue`
- **类**：中文类名，只写**业务核心字段**，不写 id/version/createAt/updateAt 等技术字段，**不写方法**。
- **枚举**：不单独画枚举类，在字段后用冒号列出取值：
  - `状态:草稿/已生效/已关闭`
  - `订单类型:外贸/内贸`
- **值对象**：不单独画类，将 @Embeddable 字段展开到主实体中。
- **关系**：
  - 一对多：`客户 "1" --> "n" 大货订单`
  - 组合：`大货订单 "1" *-- "1" 订单预算`
  - 引用（通过 ID）：`大货订单 ..> 报价单 : 引用`
- **注释**：关键实体用 `note right of 类名` 说明业务含义。

示例片段：

```plantuml
@startuml
title 订单业务模型
left to right direction

package 基础域 #lightcyan{
    class 客户 { 编码\n名称 }
}

package 订单域 #lightblue{
    class 大货订单 {
        订单状态:草稿/已生效
        订单类型:外贸/内贸
    }
}

客户 "1" --> "n" 大货订单
note right of 大货订单
  订单需要绑定报价才能提交。
end note
@enduml
```

## 时序图（架构 / 流程 / 业务）

- **开头**：可注释 `'https://plantuml.com/sequence-diagram`，便于查阅语法。
- **常用**：`autonumber`、`autoactivate on`。
- **分区**：用 `box "分区名" #颜色` 将 participant 分组，例如：
  - Endpoint / Application / Domain / Infra（架构图）
  - 业务域名（大货订单、采购、库存、出运、收款、付款等）
- **参与者**：
  - 人/角色：`actor 业务`、`actor 船务部`
  - 系统/单据：`participant 大货出运单`、`control "RestAPI" as endpoint`
- **流程分段**：用 `== 阶段标题 ==` 区分大步骤。
- **分支**：`alt / else / end`；强调用 `group #颜色 说明`。
- **强调**：重要系统动作用 `<color:orange>...</color>` 或 `#orange` 标出。
- **说明**：`note over 参与者` 或 `note left/right of 参与者`。

示例片段（流程）：

```plantuml
autonumber
autoactivate on

actor 业务
participant 大货出运单
participant 系统后台 #orange

== 大货-大货出运单（业务） ==
业务 -> 大货出运单: 创建，登记出运发票号
    大货出运单 -> 系统后台: 请求生成出运单号
    系统后台 -> 大货出运单: <color:orange>生成出运单号</color>
    return
```

示例片段（架构）：

```plantuml
box "Application" #LightBlue
    participant Service as Service
    participant Transaction as Transaction
end box
box "Domain layer"
    participant Manager as manager
    entity Aggregate as model
end box
```

## 从领域代码更新领域模型图

遵循 `doc/领域模型/.cursorrules` 的规则摘要：

1. 只保留业务核心字段，移除 id/version/createAt/updateAt/createBy/updateBy 等。
2. 不包含任何方法；值对象字段展开到主实体，不单独画值对象类。
3. 枚举不单独画类，用 `字段名:值1/值2/值3` 标注。
4. 使用中文类名、字段名；类名去掉 Dto/Vo/Entity 等后缀。
5. 关系用 -->、*--、..> 等简化表示；..> 表示“通过 ID 引用”。
6. 按业务域 package 分组，关键实体加 note 说明。
7. 更新流程：读 @Entity → 提业务字段 → 枚举转标注 → 展开值对象 → 识别关系 → 中文命名简化 → 加 note。

## 文件与命名

- 领域模型：放在 `doc/领域模型/`，文件名如 `2.订单模型.puml`、`加工合同模型.puml`。
- 流程图：放在 `doc/流程图/`，可与同名的 .md 说明并存（如 大货出运.puml / 大货出运.md）。
- 架构/分析：放在 `doc/代码规范/` 或 `doc/新贝科分析/`，按主题命名。

## 参考文件

- 领域模型规则全文：`motives-erp-service/doc/领域模型/.cursorrules`
- 类图示例：`doc/领域模型/2.订单模型.puml`、`doc/领域模型/7.库存模型.puml`
- 时序图示例：`doc/代码规范/Arch-service.puml`、`doc/流程图/大货出运.puml`、`doc/新贝科分析/时序图.puml`
