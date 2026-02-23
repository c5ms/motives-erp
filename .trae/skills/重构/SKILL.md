---
name: 重构
description: 重命名、mv、Rename。重构类/文件/组件时用。
---

# 重构

## 顺序

先改文件名/路径，再改代码内符号（类名、组件名、引用、变量）。

## 做法

| 层级 | 做法 |
|------|------|
| 后端 | mv 或 IDE 重命名包/文件 → 改类名、import、所有调用处 |
| 前端 | 重命名 .vue/.ts → 改 name、引用路径、变量名 |

## Demo

- **后端**：包 `application.service.Xxx` 改名为 `Yyy` → 重命名目录与类 → 全局替换 `XxxService`/`XxxController` 等及 import。
- **前端**：`XxxMgr.vue` 改名为 `YyyMgr.vue` → 改组件 name 与路由/引用中的路径与组件名。
