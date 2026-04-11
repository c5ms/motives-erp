## 1. 前端 - 移除申请表单结果信息字段

- [x] 1.1 移除 MaterialTestRequestMgr.vue 表单中的"结果信息"分隔符及相关字段（报告号、报告日期、结算金额）
- [x] 1.2 验证申请表单不显示结果信息字段（新建和编辑场景）

## 2. 前端 - 添加完成操作按钮

- [x] 2.1 在 MaterialTestRequestMgr.vue 列表页操作栏添加"完成"按钮
- [x] 2.2 在 MaterialTestRequestMgr.vue 详情页按钮组添加"完成"按钮
- [x] 2.3 配置按钮仅在 ONGOING 状态显示（通过 action.complete 权限控制）
- [x] 2.4 验证按钮显示逻辑（ONGOING 显示，其他状态不显示）

## 3. 前端 - 创建完成对话框

- [x] 3.1 创建完成对话框组件，包含报告号和报告日期输入字段
- [x] 3.2 配置报告号必填验证（非空校验）
- [x] 3.3 配置报告日期必填验证（非空校验）
- [x] 3.4 添加二次确认对话框，显示测试项等关键信息
- [x] 3.5 实现完成操作逻辑（调用 materialTestRequestApi.complete）

## 4. 前端 - API 调用集成

- [x] 4.1 确认 materialTestRequestApi.ts 已包含 complete 方法
- [x] 4.2 验证 complete API 参数格式（id, reportNo, reportDate）
- [x] 4.3 测试完成后状态更新和数据刷新

## 5. 后端验证

- [x] 5.1 确认 MaterialTestRequestController.complete 接口可用
- [x] 5.2 确认 MaterialTestRequestAction.complete 权限配置正确
- [x] 5.3 确认 MaterialTestRequestActionChecker 权限逻辑正确（ONGOING 状态允许）
- [x] 5.4 验证后端状态流转逻辑（ONGOING → COMPLETED）

## 6. 测试验证

- [x] 6.1 测试新建申请不显示结果信息字段
- [x] 6.2 测试 ONGOING 状态显示完成按钮
- [x] 6.3 测试完成操作成功录入报告号和报告日期
- [x] 6.4 测试必填字段校验（报告号、报告日期）
- [x] 6.5 测试完成后状态变为 COMPLETED
- [x] 6.6 测试非 ONGOING 状态无法完成