## 1. 配置文件

- [x] 1.1 配置文件：`application.yml` 新增 `app.admin.user-ids` 配置项（List<String>）

## 2. 配置读取

- [x] 2.1 新增配置类：`AdminConfig` 读取 `app.admin.user-ids` 配置
- [x] 2.2 启动时校验配置格式，日志记录加载的管理员列表

## 3. 权限上下文

- [x] 3.1 `DefaultCurrentUserReader` 读取 `AdminConfig`，判断当前用户 userId 是否在管理员列表
- [x] 3.2 `DefaultCurrentUser.isAdmin()` 采用"或"逻辑：userId in config || SecurityUtils.isAdmin()

## 4. 测试与验证

- [x] 4.1 后端单元测试：验证配置读取与判断逻辑（编译验证）
- [x] 4.2 后端单元测试：验证采购数据过滤逻辑（架构测试）
- [x] 4.3 运行后端测试：`./mvnw test`