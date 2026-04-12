---
description: 评审代码质量（模型/语义/分包/规范/风险/测试）。用法：/m-review <代码文件路径>
subtask: true
---

评审文件：$1

调用 motives-review skill 执行代码评审。

---

**输入**： 用户需要提供代码文件路径。

**步骤**

1. **调用 motives-review skill**

   使用 **skill** 工具调用 `motives-review` skill：
   - Step 1：阅读代码与探索上下游（gitnexus）
   - Step 2：理解业务与确认不确定项
   - Step 3：架构师评审代码质量
   - Step 4：BA 评审业务符合度
   - Step 5：双角色合并讨论与结论

2. **输出评审报告**

   skill 会输出：
   - 评审摘要（符合度、问题级别）
   - 问题列表（P0/P1/P2）

**输出**

完成后输出：
- 评审摘要
- 问题列表（含位置、级别、角色、建议）

**约束**

- 如果用户没有提供文件路径，询问要评审哪个文件
- 必须调用 motives-review skill
- 评审采用双角色机制（BA + Architect）