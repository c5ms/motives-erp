---
name: refactoring
description: 重命名类/文件/组件或移动包/目录时使用。不用于业务逻辑修改或新功能开发。
---

# 重构

重命名、移动文件、重构类/文件/组件时使用。

## 工作流程

1. **确定目标**：明确要重命名的符号或要移动的文件
2. **评估影响**：使用 impact 分析影响范围
3. **执行重命名**：使用 rename 工具或 IDE 重构
4. **验证变更**：检查所有引用处是否更新

## 场景方案

### 重命名后端包/类

```
1. mv 目录或 IDE 重命名文件
2. 改类名
3. 全局替换 XxxService/XxxController 等引用
4. 改所有 import
```

### 重命名前端组件

```
1. 重命名 .vue/.ts 文件
2. 改组件 name
3. 改路由配置中的 path
4. 改其他文件的 import 引用
```

### 移动文件到新包

```
1. mv 到新目录
2. 改 package 声明
3. 全局替换所有 import 路径
```

## 检查清单

| 层级 | 检查项 |
|------|--------|
| 后端 | 包名、类名、import、引用处（Controller/Service/Manager） |
| 前端 | 文件名、组件 name、路由 path、import 引用 |

## 工具使用

**分析影响：**
```
使用 gitnexus_impact 分析变更影响范围
```

**执行重命名：**
```
使用 gitnexus_rename 执行安全重命名
```

## 验证

重命名后运行：
```bash
# 前端
npm run type-check
npm run lint

# 后端
mvn compile
```
