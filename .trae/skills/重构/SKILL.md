---
name: 重构
description: 重命名、mv、Rename。重构类/文件/组件时用。
---

# 重构

## 原则

先改文件名/路径，再改代码内符号（类名、组件名、引用、变量）。

## 场景方案

- **如果要** 重命名后端包/类 **，就** 先 `mv` 目录或 IDE 重命名文件 → 改类名 → 全局替换 `XxxService`/`XxxController` 等引用 → 改所有 import。
- **如果要** 重命名前端组件 **，就** 先重命名 `.vue`/`.ts` 文件 → 改组件 `name` → 改路由配置中的 path → 改其他文件的 import 引用。
- **如果要** 移动文件到新包 **，就** 先 `mv` 到新目录 → 改 package 声明 → 全局替换所有 import 路径。

## 检查清单

| 层级 | 检查项 |
|------|--------|
| 后端 | 包名、类名、import、引用处（Controller/Service/Manager） |
| 前端 | 文件名、组件 name、路由 path、import 引用 |
