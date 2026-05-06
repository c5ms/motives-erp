---
description: 业务设计优化（信息架构、字段组织、交互流程）。用法：/m-refine <前端页面文件>
---

优化页面：$1

调用 motives-refine skill 执行业务设计优化。

---

**输入**： 用户需要提供前端页面文件路径（Vue 组件）。

**步骤**

1. **调用 motives-refine skill**

   使用 **skill** 工具调用 `motives-refine` skill：
   - Step 1：准备工作（阅读 AGENTS.md、gitnexus 查询）
   - Step 2：业务解析与按需提问
   - Step 3：深度重构

2. **输出重构方案**

   skill 会输出：
   - 重构锚点（核心信息架构调整）
   - 重构后的完整代码

**输出**

完成后输出：
- 重构锚点（简洁描述调整逻辑）
- 重构后的代码

**约束**

- 如果用户没有提供文件路径，询问要优化哪个页面
- 必须调用 motives-refine skill，不能自己设计
- 优化只针对前端页面，不适用于后端代码