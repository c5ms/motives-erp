---
description: 按设计方案的步骤增量开发。
agent: plan
---

# dev

1. 定位设计方案（文件路径/模块名/列出已有）
2. 识别目标步骤（指定 step N 或展示所有供选择）
3. 读取对应技能，制定开发计划
4. **确认后执行**（用户主导，一次一个 step）

验证：
- 后端 `./mvnw.cmd clean compile`
- 前端 `pnpm vue-tsc --noEmit`