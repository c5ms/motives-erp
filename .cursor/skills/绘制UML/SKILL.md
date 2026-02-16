---
name: 绘制UML
description: 基于 motives-erp-service/doc 现有约定，用 PlantUML 绘制类图、时序图与流程图。
---

# 绘制 UML

## 基本约定

- 使用 PlantUML（.puml），不引入其他工具。领域模型在 `doc/领域模型/`，流程图在 `doc/流程图/`，架构/分析在 `doc/代码规范/` 或 `doc/新贝科分析/`。
- **类图**：`left to right direction`，`title 业务模型名`。用 `package 域名 #颜色 { }` 分包（如 #lightcyan/#lightblue）。类只写业务核心字段，不写 id/version/createAt/updateAt，不写方法。枚举在字段后写 `状态:草稿/已生效`。值对象不单独画，展开到主实体。关系：一对多 `"1" --> "n"`，组合 `*--`，引用 `..>`。
- **时序图**：可用 autonumber、autoactivate on。用 `box "分区名" #颜色` 分组，`== 阶段标题 ==` 分段，alt/else/end 分支。参与者 actor/participant，说明用 note over/left/right of。

## 场景与方案

| 用途 | 位置 | 要点 |
|------|------|------|
| 领域模型 | doc/领域模型/ | 中文类名、业务字段、枚举标注、关系 -->/*--/..> |
| 业务流程 | doc/流程图/ | 阶段分段、分支、强调用 color |
| 从代码更新图 | 读 @Entity → 提业务字段 → 枚举转标注 → 展开值对象 → 关系 → 中文命名 |

## 典型示例

```plantuml
title 订单业务模型
left to right direction
package 订单域 #lightblue {
  class 大货订单 { 订单状态:草稿/已生效 }
}
客户 "1" --> "n" 大货订单
```

时序：`actor 业务`、`participant 大货出运单`，`== 阶段 ==`，`业务 -> 大货出运单: 创建`。详见 doc/领域模型/.cursorrules、2.订单模型.puml、大货出运.puml。
