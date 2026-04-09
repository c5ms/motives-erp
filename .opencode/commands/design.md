---
description: 新功能设计入口。
agent: plan
---

# design

1. 首先阅读 `AGENTS.md` 理解所有 `skill`

    - 利用 `gitnexus` 分析代码
    - 利用 `dev-backend` 做后台设计
    - 利用 `dev-frontend` 做前台设计

2. 判断复杂度，如果用户没有说明是否复杂，判断其功能复杂度，然后：

    - **复杂功能**（新模块/多实体/状态流转/审批流程）：
        > → 运用 `design-module`，产出设计方案文档到 `doc/功能设计/`
    - **简单功能**（单页面/字段调整/小改动）：
        > → 运用 `design-feature`，产出方案后直接开发