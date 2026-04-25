---
description: 业务建模指导，评审和优化实体/表/属性设计。用法：/m-modeling <评审/设计需求>
agent: plan
---

$ARGUMENTS

调用 motives-modeling skill 执行建模指导。

---

**输入**

用户提供的建模需求：
- 评审现有模型：`/m-modeling 评审下 xxx 模型设计`
- 分析属性设计：`/m-modeling 分析下 xxx 类的属性设计`
- 重新设计：`/m-modeling 全面重新设计下 xxx`
- 设计新实体：`/m-modeling 设计 xxx 实体`

---

**步骤**

1. **调用 motives-modeling skill**

   使用 **skill** 工具调用 `motives-modeling` skill：
   - Step 1：理解用户业务（读取现有模型或确认需求）
   - Step 2：按照指导手册判定（七条判定 + 合并判定）
   - Step 3：输出分析结果（只分析不修改）

2. **输出建模分析报告**

   skill 会输出：
   - 现有设计理解
   - 拆分判定表格
   - 最终建议
   - 组合检查
   - 红线检查

---

**输出**

完成后输出：
- 建模分析报告
- 优化建议（含判定理由）
- 只有用户明确要求写代码才修改

---

**约束**

- 如果用户需求不明确，询问具体要评审/设计什么
- 必须调用 motives-modeling skill
- 只输出分析结果，不修改代码
- 用户明确要求写代码时才修改