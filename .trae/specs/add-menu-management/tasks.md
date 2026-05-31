# Tasks

## 后端任务
- [x] Task 1: 创建 MenuRepository
  - [x] SubTask 1.1: 创建 MenuRepository.java，提供基础 CRUD 方法
  - [x] SubTask 1.2: 添加 findByParentId 方法（查询子菜单）
  - [x] SubTask 1.3: 添加 findAllByStatus 方法（查询启用的菜单）

- [x] Task 2: 创建 MenuDto 和 MenuQuery
  - [x] SubTask 2.1: 创建 MenuDto.java（后端 DTO）
  - [x] SubTask 2.2: 创建 MenuQuery.java（查询参数）
  - [x] SubTask 2.3: 创建 MenuConverter.java（实体转换）

- [x] Task 3: 创建 MenuService
  - [x] SubTask 3.1: 创建 MenuService.java，提供 CRUD 业务逻辑
  - [x] SubTask 3.2: 实现菜单树构建方法（buildMenuTree）
  - [x] SubTask 3.3: 实现删除菜单时级联删除子菜单

- [x] Task 4: 创建 MenuController
  - [x] SubTask 4.1: 创建 MenuController.java
  - [x] SubTask 4.2: 实现 list 接口（返回菜单树）
  - [x] SubTask 4.3: 实现 getById 接口
  - [x] SubTask 4.4: 实现 save 接口
  - [x] SubTask 4.5: 实现 delete 接口

## 前端任务
- [x] Task 5: 创建前端 DTO 和 API
  - [x] SubTask 5.1: 创建 MenuDto.ts
  - [x] SubTask 5.2: 创建 menuApi.ts

- [x] Task 6: 创建 MenuMgr.vue 页面
  - [x] SubTask 6.1: 创建页面基础结构（左侧树 + 右侧详情）
  - [x] SubTask 6.2: 实现菜单树加载和渲染
  - [x] SubTask 6.3: 实现菜单详情展示
  - [x] SubTask 6.4: 实现新增/编辑功能（使用 AppEditorWindow）
  - [x] SubTask 6.5: 实现删除功能

- [x] Task 7: 注册页面入口
  - [x] SubTask 7.1: 在 SystemPages.ts 添加 MenuMgr 常量
  - [x] SubTask 7.2: 在 AppDescriptor.ts 添加菜单管理入口（开发阶段）

## Task Dependencies
- Task 2 依赖 Task 1（Repository 需要先创建）
- Task 3 依赖 Task 1、Task 2
- Task 4 依赖 Task 3
- Task 5 可与 Task 1-4 并行
- Task 6 依赖 Task 5
- Task 7 依赖 Task 6