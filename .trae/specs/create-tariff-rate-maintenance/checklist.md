# Checklist

## 后端验证
- [x] TariffRateDto.java 包含所有必要字段
- [x] TariffRateQuery.java 包含查询条件字段
- [x] TariffRateConverter.java 正确转换实体与 DTO
- [x] TariffRateRepository 提供查询方法
- [x] TariffRateService 实现标准 CRUD 方法
- [x] TariffRateService 实现时间段重叠唯一性校验
- [x] TariffRateController 提供标准 REST API
- [x] 后端编译通过（./mvnw test）

## 前端验证
- [x] TariffRateDto.ts 包含所有字段
- [x] TariffRateQuery.ts 包含查询条件字段
- [x] tariffRateApi.ts 提供标准 CRUD API
- [x] TariffRateMgr.vue 使用简单模式（单文件）
- [x] 列表显示国家、生效日期、失效日期、税种、税率、备注
- [x] 查询表单包含国家、税种、日期范围查询
- [x] 编辑表单包含所有字段
- [x] 前端类型检查通过（npm run typecheck）

## 功能验证
- [x] 可以查询关税税率列表
- [x] 可以按国家、税种、日期范围查询
- [x] 可以创建关税税率记录
- [x] 可以编辑关税税率记录
- [x] 可以删除关税税率记录
- [x] 创建时唯一性校验生效（同一时间段同一税种不能重复）
- [x] 更新时唯一性校验生效（同一时间段同一税种不能重复）