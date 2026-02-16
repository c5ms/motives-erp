---
name: 重构
description: 重构时先通过 mv 重命名文件，再局部修改代码中的类名、变量名及前端的组件名与变量。
---

# 重构

## 基本约定

先改文件名/路径，再改代码内的符号。避免只改类名漏改文件名或只改文件名导致引用报错。

## 场景与方案

| 层级 | 顺序 |
|------|------|
| 后端 | 用 mv 或 IDE 先移动/重命名包或 .java 文件，再改类名、变量、import 及所有调用处；有成对 Repository/Service/Controller/Converter 时先改领域类与包再改应用层/接口层 |
| 前端 | 先重命名组件文件或目录，再改组件名、注册/引用名、本组件内变量与 props/emits |

## 典型示例

后端：`mv OldService.java NewService.java`（或整包 Rename），再全局改类名与引用。前端：`OldName.vue` → `NewName.vue`，再改 name/defineOptions、父组件引用、变量名。检查：文件与类名一致、import 与调用已更新、构建通过。
