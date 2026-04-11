---
description: 调查现有代码
agent: plan
---

# research

适用场景：当用户询问某个功能，或者某段代码是如何工作的

## 调查流程

1. 加载技能：使用 `skill` 工具加载 `gitnexus-exploring` 技能  
   或直接使用工具：
   - `gitnexus_query` - 搜索执行流程和符号关系
   - `gitnexus_context` - 查看符号的 360° 视图
   - `gitnexus_cypher` - 自定义图谱查询

2. 补充验证：使用 `grep`/`read` 查看具体代码实现