# Tasks

- [x] Task 1: 添加按钮和 Dialog 状态管理
  - [x] SubTask 1.1: 在 template #buttons 区域添加"采购"按钮（icon: ShoppingCart）
  - [x] SubTask 1.2: 在 template #buttons 区域添加"调拨"按钮（icon: Operation）
  - [x] SubTask 1.3: 添加 Dialog 显示状态变量（purchaseDialogVisible、transferDialogVisible）
  - [x] SubTask 1.4: 添加编辑模式状态（通过 purchaseFormData.id / transferFormData.id 判断）

- [x] Task 2: 添加表格操作列
  - [x] SubTask 2.1: 在表格右侧添加"操作"列（width: 120, fixed="right"）
  - [x] SubTask 2.2: 操作列显示"编辑"按钮（icon: Edit），点击打开对应 Dialog
  - [x] SubTask 2.3: 操作列显示"删除"按钮（icon: Delete），点击弹出确认框
  - [x] SubTask 2.4: 采购计划已生效合同时禁用编辑和删除按钮（isPurchaseLocked 方法）

- [x] Task 3: 实现采购计划 Dialog
  - [x] SubTask 3.1: 创建 el-dialog 结构，标题根据编辑模式动态显示
  - [x] SubTask 3.2: 添加采购物料选择表单项（MaterialSelectV2）
  - [x] SubTask 3.3: 添加采购数量输入表单项（带自动调整按钮）
  - [x] SubTask 3.4: 添加备注输入表单项
  - [x] SubTask 3.5: 添加保存、删除（编辑模式）、新建（编辑模式）、取消按钮
  - [x] SubTask 3.6: 已生效合同时禁用表单和保存按钮（:disabled="isPurchaseLocked(purchaseFormData)"）

- [x] Task 4: 实现调拨计划 Dialog
  - [x] SubTask 4.1: 创建 el-dialog 结构，标题根据编辑模式动态显示
  - [x] SubTask 4.2: 添加库存物料选择表单项（StockSelectV2）
  - [x] SubTask 4.3: 添加调拨数量输入表单项
  - [x] SubTask 4.4: 添加收料工厂选择表单项（加载 receivableFactories）
  - [x] SubTask 4.5: 添加备注输入表单项
  - [x] SubTask 4.6: 添加保存、删除（编辑模式）、新建（编辑模式）、取消按钮

- [x] Task 5: 实现采购计划 CRUD 逻辑
  - [x] SubTask 5.1: 添加采购表单数据对象（purchaseFormData）和 selectedMaterial
  - [x] SubTask 5.2: 实现打开新增 Dialog 方法（handleOpenPurchaseDialog，初始化默认物料和待规划数量）
  - [x] SubTask 5.3: 实现打开编辑 Dialog 方法（handleEditPurchase，填充现有计划数据）
  - [x] SubTask 5.4: 实现保存方法 handleSavePurchase（参考 MaterialScheduler.vue）
  - [x] SubTask 5.5: 实现自动调整数量方法 handleAutoAdjustPurchaseQuantity
  - [x] SubTask 5.6: 实现删除方法 handleDeletePurchase
  - [x] SubTask 5.7: 保存/删除成功后刷新列表并触发 changed 事件

- [x] Task 6: 实现调拨计划 CRUD 逻辑
  - [x] SubTask 6.1: 添加调拨表单数据对象（transferFormData）和 selectedStock
  - [x] SubTask 6.2: 加载收料工厂列表（loadReceivableFactories，参考 MaterialScheduler.vue）
  - [x] SubTask 6.3: 实现打开新增 Dialog 方法（handleOpenTransferDialog，清空表单、设置默认收料工厂）
  - [x] SubTask 6.4: 实现打开编辑 Dialog 方法（handleEditTransfer，填充现有计划数据）
  - [x] SubTask 6.5: 实现保存方法 handleSaveTransfer（参考 MaterialScheduler.vue）
  - [x] SubTask 6.6: 实现删除方法 handleDeleteTransfer
  - [x] SubTask 6.7: 保存/删除成功后刷新列表并触发 changed 事件

- [x] Task 7: 添加必要的 imports 和依赖
  - [x] SubTask 7.1: 导入新图标（ShoppingCart、Operation、Edit、Delete）
  - [x] SubTask 7.2: 导入 MaterialSelectV2、StockSelectV2、MaterialCell 组件
  - [x] SubTask 7.3: 导入 Notifier、factoryApi、materialRequestApi
  - [x] SubTask 7.4: 导入 PurchaseOrderStatus 枚举、XEUtils

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 1]
- [Task 5] depends on [Task 3, Task 7]
- [Task 6] depends on [Task 4, Task 7]
- [Task 7] 可并行执行