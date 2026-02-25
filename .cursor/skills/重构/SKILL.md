---
name: 重构
description: 重命名、mv、Rename。重构类/文件/组件时用。
---

# 重构

## 顺序

1. 先 `mv` 或 IDE 重命名文件/路径
2. 再改代码内符号（类名、import、调用处）

不做反序：避免大量 search-replace 时误伤，且 mv 后 IDE 可辅助定位 broken references。

## 后端

1. **mv 重命名**（按需）：
   - 领域：`Xxx.java` → `Yyy.java`，`XxxStatus.java` → `YyyStatus.java`
   - 仓储：`XxxRepository.java` → `YyyRepository.java`
   - 应用层：`XxxService`、`XxxController`、`XxxConverter`、`XxxDto`、`XxxQuery`、`XxxVo`

2. **改代码内符号**：
   - 类/接口/枚举名、import、泛型
   - 若 Controller 改名：`@GetMapping` / `@PostMapping` 路径（如 `xxx.query` → `yyy.query`）
   - 全局替换引用：Repository、Service、Converter、Dto、Status、Vo 等

## 前端

1. **mv 重命名**（按需）：
   - `XxxDto.ts`、`XxxQuery.ts`、`XxxService.ts`、`xxxApi.ts`、`XxxStatus.ts`
   - `XxxMgr.vue`、`XxxEditor.vue`

2. **改代码内符号**：
   - 接口/导出名、import 路径、变量类型
   - API 调用路径（与后端 Controller 映射一致）
   - 路由 path、组件引用、SysDictionary 等

## 全栈联动示例

实体 `MaterialPurchase` → `MaterialPurchaseItem` 时，同步重命名：

- 后端：Entity、Repository、Service、Controller、Converter、Dto、Query、Status、Vo
- 前端：Dto、Query、Service、Api、Status、Mgr、Editor
- API 路径：`materialPurchase.xxx` → `materialPurchaseItem.xxx`
