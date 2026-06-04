# Tasks

## 后端开发任务

- [x] Task 1: 创建 ImportOrderDto、MaterialImportDto、MaterialBondedDto
  - [x] SubTask 1.1: 创建 ImportOrderDto（基本信息字段：no、goodType、remark、status）
  - [x] SubTask 1.2: 创建 MaterialImportDto（关联实体ID、数量、价格、报关信息字段）
  - [x] SubTask 1.3: 创建 MaterialBondedDto（关联实体ID、保税数量、保税金额字段）

- [x] Task 2: 创建 ImportOrderVo、MaterialImportVo、MaterialBondedVo
  - [x] SubTask 2.1: 创建 ImportOrderVo（基本信息字段 + 物料进口明细列表）
  - [x] SubTask 2.2: 创建 MaterialImportVo（完整字段 + 保税物料列表）
  - [x] SubTask 2.3: 创建 MaterialBondedVo（完整字段）

- [x] Task 3: 创建 ImportOrderQuery
  - [x] SubTask 3.1: 创建 ImportOrderQuery（筛选字段：status、goodType、no）

- [x] Task 4: 创建 ImportOrderConverter
  - [x] SubTask 4.1: 创建 ImportOrderConverter（DTO ↔ Entity转换方法）
  - [x] SubTask 4.2: 创建 MaterialImportConverter（DTO ↔ Entity转换方法）
  - [x] SubTask 4.3: 创建 MaterialBondedConverter（DTO ↔ Entity转换方法）

- [x] Task 5: 创建 ImportOrderService
  - [x] SubTask 5.1: 创建 ImportOrderService（创建进口单方法）
  - [x] SubTask 5.2: 实现提交进口单方法（submit）
  - [x] SubTask 5.3: 实现完成进口单方法（complete）
  - [x] SubTask 5.4: 实现撤销进口单方法（revoke）
  - [x] SubTask 5.5: 实现删除进口单方法（delete）
  - [x] SubTask 5.6: 实现查询进口单列表方法（query）
  - [x] SubTask 5.7: 实现查询进口单详情方法（getById）
  - [x] SubTask 5.8: 实现新增物料进口明细方法（addMaterialImport）
  - [x] SubTask 5.9: 实现编辑物料进口明细方法（updateMaterialImport）
  - [x] SubTask 5.10: 实现删除物料进口明细方法（deleteMaterialImport）
  - [x] SubTask 5.11: 实现新增保税物料方法（addMaterialBonded）
  - [x] SubTask 5.12: 实现编辑保税物料方法（updateMaterialBonded）
  - [x] SubTask 5.13: 实现删除保税物料方法（deleteMaterialBonded）

- [x] Task 6: 创建 ImportOrderController
  - [x] SubTask 6.1: 创建 ImportOrderController（REST接口定义）
  - [x] SubTask 6.2: 实现创建进口单接口（POST /import-orders）
  - [x] SubTask 6.3: 实现编辑进口单接口（PUT /import-orders/{id}）
  - [x] SubTask 6.4: 实现查询进口单列表接口（GET /import-orders）
  - [x] SubTask 6.5: 实现查询进口单详情接口（GET /import-orders/{id}）
  - [x] SubTask 6.6: 实现提交进口单接口（POST /import-orders/{id}/submit）
  - [x] SubTask 6.7: 实现完成进口单接口（POST /import-orders/{id}/complete）
  - [x] SubTask 6.8: 实现撤销进口单接口（POST /import-orders/{id}/revoke）
  - [x] SubTask 6.9: 实现删除进口单接口（DELETE /import-orders/{id}）
  - [x] SubTask 6.10: 实现新增物料进口明细接口（POST /import-orders/{id}/materials）
  - [x] SubTask 6.11: 实现编辑物料进口明细接口（PUT /import-orders/{id}/materials/{materialId}）
  - [x] SubTask 6.12: 实现删除物料进口明细接口（DELETE /import-orders/{id}/materials/{materialId}）
  - [x] SubTask 6.13: 实现新增保税物料接口（POST /import-orders/{id}/materials/{materialId}/bondeds）
  - [x] SubTask 6.14: 实现编辑保税物料接口（PUT /import-orders/{id}/materials/{materialId}/bondeds/{bondedId}）
  - [x] SubTask 6.15: 实现删除保税物料接口（DELETE /import-orders/{id}/materials/{materialId}/bondeds/{bondedId})

## 前端开发任务

- [x] Task 7: 创建前端 API 封装
  - [x] SubTask 7.1: 创建 ImportOrderApi（查询、创建、编辑、删除、提交、完成、撤销方法）
  - [x] SubTask 7.2: 创建 MaterialImportApi（新增、编辑、删除方法）
  - [x] SubTask 7.3: 创建 MaterialBondedApi（新增、编辑、删除方法）

- [x] Task 8: 创建前端 DTO/VO/Query/Enums
  - [x] SubTask 8.1: 创建 ImportOrderDto、MaterialImportDto、MaterialBondedDto
  - [x] SubTask 8.2: 创建 ImportOrderVo、MaterialImportVo、MaterialBondedVo
  - [x] SubTask 8.3: 创建 ImportOrderQuery
  - [x] SubTask 8.4: 创建 ImportOrderStatus 枚举

- [x] Task 9: 创建进口单管理页面
  - [x] SubTask 9.1: 创建 ImportOrderMgr.vue（列表页面）
  - [x] SubTask 9.2: 实现列表查询、筛选、排序、分页
  - [x] SubTask 9.3: 实现创建进口单按钮和表单
  - [x] SubTask 9.4: 实现编辑进口单按钮和表单（仅草稿状态）
  - [x] SubTask 9.5: 实现提交进口单按钮（仅草稿状态）
  - [x] SubTask 9.6: 实现完成进口单按钮（仅已提交状态）
  - [x] SubTask 9.7: 实现撤销进口单按钮（仅已提交状态）
  - [x] SubTask 9.8: 实现删除进口单按钮（仅草稿状态）
  - [x] SubTask 9.9: 实现查看详情按钮

- [x] Task 10: 创建进口单详情页面
  - [x] SubTask 10.1: 创建 ImportOrderDetail.vue（详情页面）
  - [x] SubTask 10.2: 实现基本信息展示
  - [x] SubTask 10.3: 实现物料进口明细列表展示
  - [x] SubTask 10.4: 实现保税物料列表展示

- [x] Task 11: 创建物料进口明细组件
  - [x] SubTask 11.1: 创建 MaterialImportEdit.vue（编辑组件）
  - [x] SubTask 11.2: 实现物料选择器
  - [x] SubTask 11.3: 实现供应商选择器
  - [x] SubTask 11.4: 实现收货工厂选择器
  - [x] SubTask 11.5: 实现公司主体选择器
  - [x] SubTask 11.6: 实现采购排产选择器
  - [x] SubTask 11.7: 实现数量、价格、报关信息输入
  - [x] SubTask 11.8: 实现价格自动计算展示

- [x] Task 12: 创建保税物料组件
  - [x] SubTask 12.1: 创建 MaterialBondedEdit.vue（编辑组件）
  - [x] SubTask 12.2: 实现电子手册选择器
  - [x] SubTask 12.3: 实现保税数量输入
  - [x] SubTask 12.4: 实现保税金额自动计算展示

## 测试验证任务

- [x] Task 13: 后端测试验证
  - [x] SubTask 13.1: 运行 `./mvnw test` 确保编译通过
  - [x] SubTask 13.2: 验证进口单创建功能
  - [x] SubTask 13.3: 验证进口单提交功能（DRAFT → SUBMITTED）
  - [x] SubTask 13.4: 验证进口单完成功能（SUBMITTED → COMPLETED）
  - [x] SubTask 13.5: 验证进口单撤销功能（SUBMITTED → DRAFT）
  - [x] SubTask 13.6: 验证进口单删除功能（仅草稿）
  - [x] SubTask 13.7: 验证物料进口明细管理功能
  - [x] SubTask 13.8: 验证保税物料管理功能
  - [x] SubTask 13.9: 验证价格自动计算功能

- [x] Task 14: 前端测试验证
  - [x] SubTask 14.1: 运行 `npm run typecheck` 确保类型正确
  - [x] SubTask 14.2: 验证进口单列表页面功能
  - [x] SubTask 14.3: 验证进口单创建功能
  - [x] SubTask 14.4: 验证进口单编辑功能（仅草稿）
  - [x] SubTask 14.5: 集成进口单提交功能（仅草稿）
  - [x] SubTask 14.6: 验证进口单完成功能（仅已提交）
  - [x] SubTask 14.7: 验证进口单撤销功能（仅已提交）
  - [x] SubTask 14.8: 验证进口单删除功能（仅草稿）
  - [x] SubTask 14.9: 验证物料进口明细组件功能
  - [x] SubTask 14.10: 验证保税物料组件功能

# Task Dependencies

- Task 5 依赖 Task 1、Task 2、Task 3、Task 4
- Task 6 依赖 Task 5
- Task 9 依赖 Task 7、Task 8
- Task 10 依赖 Task 7、Task 8
- Task 11 依赖 Task 7、Task 8
- Task 12 依赖 Task 7、Task 8
- Task 13 依赖 Task 1、Task 2、Task 3、Task 4、Task 5、Task 6
- Task 14 依赖 Task 7、Task 8、Task 9、Task 10、Task 11、Task 12