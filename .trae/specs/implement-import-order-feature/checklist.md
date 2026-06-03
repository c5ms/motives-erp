# Checklist

## 后端功能检查

- [ ] ImportOrderDto、MaterialImportDto、MaterialBondedDto 定义正确
- [ ] ImportOrderVo、MaterialImportVo、MaterialBondedVo 定义正确
- [ ] ImportOrderQuery 定义正确
- [ ] ImportOrderConverter、MaterialImportConverter、MaterialBondedConverter 转换方法正确
- [ ] ImportOrderService 业务用例实现正确
- [ ] ImportOrderController REST接口定义正确
- [ ] 进口单创建功能实现正确（状态=DRAFT）
- [ ] 进口单提交功能实现正确（DRAFT → SUBMITTED）
- [ ] 进口单完成功能实现正确（SUBMITTED → COMPLETED）
- [ ] 进口单撤销功能实现正确（SUBMITTED → DRAFT）
- [ ] 进口单删除功能实现正确（仅草稿状态）
- [ ] 进口单查询列表功能实现正确
- [ ] 进口单查询详情功能实现正确
- [ ] 物料进口明细新增功能实现正确
- [ ] 物料进口明细编辑功能实现正确
- [ ] 物料进口明细删除功能实现正确
- [ ] 保税物料新增功能实现正确
- [ ] 保税物料编辑功能实现正确
- [ ] 保税物料删除功能实现正确
- [ ] 价格自动计算功能实现正确（MaterialImport.tidy()）
- [ ] 保税金额自动计算功能实现正确（MaterialBonded.tidy()）

## 前端功能检查

- [ ] ImportOrderApi、MaterialImportApi、MaterialBondedApi 定义正确
- [ ] ImportOrderDto、MaterialImportDto、MaterialBondedDto 定义正确
- [ ] ImportOrderVo、MaterialImportVo、MaterialBondedVo 定义正确
- [ ] ImportOrderQuery 定义正确
- [ ] ImportOrderStatus 枚举定义正确
- [ ] ImportOrderMgr.vue 列表页面实现正确
- [ ] ImportOrderDetail.vue 详情页面实现正确
- [ ] MaterialImportEdit.vue 编辑组件实现正确
- [ ] MaterialBondedEdit.vue 编辑组件实现正确
- [ ] 进口单列表查询、筛选、排序、分页功能正确
- [ ] 进口单创建功能正确
- [ ] 进口单编辑功能正确（仅草稿状态）
- [ ] 进口单提交功能正确（仅草稿状态）
- [ ] 进口单完成功能正确（仅已提交状态）
- [ ] 进口单撤销功能正确（仅已提交状态）
- [ ] 进口单删除功能正确（仅草稿状态）
- [ ] 物料进口明细管理功能正确
- [ ] 保税物料管理功能正确
- [ ] 价格自动计算展示正确
- [ ] 保税金额自动计算展示正确

## 测试验证检查

- [ ] 后端编译通过（`./mvnw test`）
- [ ] 前端类型检查通过（`npm run typecheck`）
- [ ] 进口单创建功能测试通过
- [ ] 进口单提交功能测试通过（DRAFT → SUBMITTED）
- [ ] 进口单完成功能测试通过（SUBMITTED → COMPLETED）
- [ ] 进口单撤销功能测试通过（SUBMITTED → DRAFT）
- [ ] 进口单删除功能测试通过（仅草稿）
- [ ] 物料进口明细管理功能测试通过
- [ ] 保税物料管理功能测试通过
- [ ] 价格自动计算功能测试通过
- [ ] 保税金额自动计算功能测试通过