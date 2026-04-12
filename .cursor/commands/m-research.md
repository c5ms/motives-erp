---
description: 调查代码如何工作（业务规则、代码逻辑、执行流程）。用法：/m-research <问题描述>
subtask: true
---

调查问题：$ARGUMENTS

调用 motives-research skill 执行代码调查。

---

**输入**： 用户提出问题（自然语言描述）。

**步骤**

1. **调用 motives-research skill**

   使用 **skill** 工具调用 `motives-research` skill：
   - Step 1：Architecture 文档搜索
   - Step 2：代码调查（gitnexus 查询）
   - Step 3：记录到 Architecture（可选）

2. **输出调查结果**

   skill 会输出：
   - 问题答案（简洁，少于 4 行）
   - 可选：记录到 research-log.md

**输出**

完成后输出：
- 问题答案
- 代码位置（如有）
- 询问是否记录到 architecture 文档

**约束**

- 如果用户没有提供问题，询问要调查什么
- 必须调用 motives-research skill
- 优先搜索 architecture 文档，再调查代码