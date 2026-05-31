# Checklist

## 后端检查
- [x] MenuRepository 提供基础 CRUD 和树查询方法
- [x] MenuDto 包含所有必要字段（parentId、name、path、component、sortOrder、type、perms、status）
- [x] MenuConverter 正确转换实体和 DTO
- [x] MenuService 实现菜单树构建逻辑
- [x] MenuService 删除菜单时级联删除子菜单
- [x] MenuController 提供 list、getById、save、delete 接口
- [x] 后端编译通过（./mvnw compile）

## 前端检查
- [x] MenuDto.ts 包含所有必要字段
- [x] menuApi.ts 提供 list、getById、save、delete 方法
- [x] MenuMgr.vue 左侧显示菜单树
- [x] MenuMgr.vue 右侧显示菜单详情
- [x] MenuMgr.vue 支持新增/编辑菜单
- [x] MenuMgr.vue 支持删除菜单
- [x] SystemPages.ts 包含 MenuMgr 常量
- [x] AppDescriptor.ts 包含菜单管理入口
- [x] 前端类型检查通过（npm run typecheck）