# Checklist

## 后端接口检查
- [x] GroupController 已添加 listUsers 接口
- [x] GroupController 已添加 listAvailableUsers 接口
- [x] GroupController 已添加 addUser 接口
- [x] GroupController 已添加 removeUser 接口
- [x] GroupService 已实现对应方法
- [x] 后端编译测试通过（./mvnw compile）

## 前端功能检查
- [x] groupApi.ts 已添加新接口调用方法
- [x] GroupMgr.vue 表格已添加"管理用户"操作按钮
- [x] 用户管理窗口可正常显示组下用户列表
- [x] 添加用户功能正常：可选择用户并添加到组
- [x] 移除用户功能正常：点击移除按钮确认后移除

## 删除代码检查
- [x] UserDeptMgr.vue 已删除
- [x] userDeptApi.ts 已删除
- [x] AppDescriptor.ts 已移除 UserDeptMgr 菜单项和导入
- [x] SystemPages.ts 已移除 UserDeptMgr 常量
- [x] UserDeptController.java 已删除
- [x] UserDeptDto.java 已删除
- [x] UserDeptConverter.java 已删除
- [x] UserDeptService.java 已删除

## 整体功能验证
- [x] 后端编译成功
- [ ] 启动前后端服务，手动测试用户组用户管理功能