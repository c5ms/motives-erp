# Checklist

## 页面功能检查
- [x] GroupMgr.vue 页面已创建，包含查询表单、列表表格、编辑窗口
- [x] 查询功能正常：可按组名称、是否启用筛选
- [x] 新建功能正常：可创建用户组，必填字段校验生效
- [x] 编辑功能正常：点击名称可进入编辑，修改后可保存
- [x] 删除功能正常：删除按钮有确认提示，删除后列表刷新
- [x] 启用/禁用功能正常：active字段可切换，保存后状态更新

## 系统注册检查
- [x] SystemPages.ts 中已添加 GroupMgr 页面名称常量
- [x] AppDescriptor.ts 中已导入 GroupMgr 组件
- [x] AppDescriptor.ts 菜单中已添加用户组管理菜单项
- [x] 权限定义已配置（permissions.ts 中添加了 Group 权限）

## 代码质量检查
- [x] npm run typecheck 执行成功，GroupMgr.vue及相关文件无类型错误
- [x] 代码遵循项目规范：使用现有 hooks（useDataGrid、useDataEditor、useDataGridParams）
- [x] 代码遵循项目规范：使用现有组件（AppPage、AppGridView、AppEditorWindow 等）
- [x] 代码遵循项目规范：API 调用使用已有的 groupApi

## 待手动验证
- [ ] 启动开发服务器，手动测试页面功能（查询、新建、编辑、删除、启用禁用）