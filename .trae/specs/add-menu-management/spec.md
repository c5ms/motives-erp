# 菜单管理功能 Spec

## Why
现有系统菜单配置在前端代码中静态定义（`AppDescriptor.ts`），新增或调整菜单需要前端发版。需要提供后台管理界面，让运营人员可以自助配置菜单结构和权限。

## What Changes
- 新增菜单管理页面（MenuMgr.vue），以树状结构展示菜单
- 新增菜单相关 API（menuApi.ts）
- 新增菜单相关 DTO/Query（MenuDto.ts、MenuQuery.ts）
- 新增菜单 Repository（MenuRepository.java）
- 新增菜单 Service（MenuService.java）
- 新增菜单 Controller（MenuController.java）
- 在 SystemPages.ts 中添加 MenuMgr 页面常量
- 在 AppDescriptor.ts 中添加菜单管理入口（开发阶段）

## Impact
- Affected specs: 无
- Affected code:
  - 前端：新增 `view/manager/MenuMgr.vue`、`api/menuApi.ts`、`model/dto/MenuDto.ts`
  - 后端：新增 `MenuRepository.java`、`MenuService.java`、`MenuController.java`
  - 配置：`SystemPages.ts`、`AppDescriptor.ts`

## ADDED Requirements

### Requirement: 菜单树展示
系统 SHALL 以树状结构展示所有菜单，支持展开/折叠。

#### Scenario: 展示菜单树
- **WHEN** 用户进入菜单管理页面
- **THEN** 左侧面板显示完整的菜单树结构
- **AND** 一级菜单（分组）显示为树节点
- **AND** 二级菜单显示为子节点
- **AND** 按钮权限（BUTTON类型）显示为叶子节点

#### Scenario: 展示菜单详情
- **WHEN** 用户点击树节点
- **THEN** 右侧面板显示该菜单的详细信息
- **AND** 显示菜单名称、路径、组件、权限码、状态等字段

### Requirement: 菜单增删改
系统 SHALL 支持菜单的新增、编辑、删除操作。

#### Scenario: 新增菜单
- **WHEN** 用户点击"新增"按钮
- **THEN** 打开编辑窗口
- **AND** 用户可填写菜单名称、路径、组件、权限码等
- **AND** 用户可选择菜单类型（MENU/BUTTON）
- **AND** 用户可选择父菜单（顶级菜单无需选择）

#### Scenario: 编辑菜单
- **WHEN** 用户点击菜单名称链接
- **THEN** 打开编辑窗口显示该菜单详情
- **AND** 用户可修改各字段
- **AND** 保存后刷新菜单树

#### Scenario: 删除菜单
- **WHEN** 用户点击"删除"按钮
- **THEN** 弹出确认对话框
- **AND** 确认后删除该菜单及其所有子菜单
- **AND** 删除后刷新菜单树

### Requirement: 菜单排序
系统 SHALL 支持通过 sortOrder 字段控制菜单显示顺序。

#### Scenario: 调整菜单顺序
- **WHEN** 用户修改菜单的 sortOrder 字段
- **THEN** 菜单树按 sortOrder 升序排列
- **AND** 同级菜单按 sortOrder 排序显示

### Requirement: 菜单状态控制
系统 SHALL 支持菜单的启用/禁用状态切换。

#### Scenario: 禁用菜单
- **WHEN** 用户将菜单状态改为 DISABLED
- **THEN** 该菜单不显示在菜单树中（或显示为灰色）
- **AND** 该菜单不参与权限授权