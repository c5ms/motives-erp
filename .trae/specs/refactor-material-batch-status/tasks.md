# Tasks

## Phase 1: 后端枚举修改

- [x] Task 1: 创建 MaterialBatchStatus 枚举
  - [x] SubTask 1.1: 在 domain.core.model 包中创建 MaterialBatchStatus.java
  - [x] SubTask 1.2: 定义 PENDING 和 RECEIVED 两个状态
  - [x] SubTask 1.3: 编译验证

- [x] Task 2: 删除 MaterialReceiveStatus 枚举（垃圾代码清理）
  - [x] SubTask 2.1: 删除 MaterialReceiveStatus.java 文件
  - [x] SubTask 2.2: 编译验证（预期有编译错误，后续任务修复）

## Phase 2: 后端实体修改

- [x] Task 3: 修改 MaterialBatch 实体
  - [x] SubTask 3.1: 将 receiveStatus 字段重命名为 status
  - [x] SubTask 3.2: 将字段类型改为 MaterialBatchStatus
  - [x] SubTask 3.3: 编译验证

- [x] Task 4: 修改 MaterialReceipt 实体
  - [x] SubTask 4.1: 删除 receiveStatus 字段
  - [x] SubTask 4.2: 编译验证

## Phase 3: 后端 DTO/VO/Query 修改

- [x] Task 5: 修改 MaterialBatchDto
  - [x] SubTask 5.1: 将 receiveStatus 字段类型改为 MaterialBatchStatus
  - [x] SubTask 5.2: 编译验证

- [x] Task 6: 修改 MaterialReceiptDto
  - [x] SubTask 6.1: 删除 receiveStatus 字段
  - [x] SubTask 6.2: 编译验证

- [x] Task 7: 修改 MaterialReceiptVo
  - [x] SubTask 7.1: 删除 receiveStatus 字段
  - [x] SubTask 7.2: 编译验证

- [x] Task 8: 修改 MaterialBatchQuery
  - [x] SubTask 8.1: 添加 receiveStatus 查询条件（类型为 MaterialBatchStatus）
  - [x] SubTask 8.2: 编译验证

- [x] Task 9: 修改 MaterialReceiptQuery（前端）
  - [x] SubTask 9.1: 删除 receiveStatus 查询条件（如有）
  - [x] SubTask 9.2: 编译验证

## Phase 4: 后端 Converter 修改

- [x] Task 10: 修改 MaterialBatchConverter
  - [x] SubTask 10.1: 修改 toDto 方法中的 receiveStatus 映射为 status
  - [x] SubTask 10.2: 编译验证

- [x] Task 11: 修改 MaterialReceiptConverter
  - [x] SubTask 11.1: 删除 receiveStatus 映射逻辑
  - [x] SubTask 11.2: 编译验证

## Phase 5: 后端 Repository 修改

- [x] Task 12: 修改 MaterialBatchRepository
  - [x] SubTask 12.1: 修改 findByMrIdAndReceiveStatus 方法参数类型为 MaterialBatchStatus
  - [x] SubTask 12.2: 修改 findItemsForShipment 查询中的 receiveStatus 为 status
  - [x] SubTask 12.3: 编译验证

- [x] Task 13: 修改 MaterialReceiptRepository
  - [x] SubTask 13.1: 修改 findAvailableForSettlement 查询，使用 status = 'EFFECTIVE' 替代 receiveStatus = 'RECEIVED'
  - [x] SubTask 13.2: 编译验证

## Phase 6: 后端 Service/Manager 修改

- [x] Task 14: 修改 MaterialReceiptService
  - [x] SubTask 14.1: 修改 receive() 方法，删除 receipt.setReceiveStatus，改用 receipt.setStatus(MaterialReceiptStatus.EFFECTIVE)
  - [x] SubTask 14.2: 修改 receive() 方法，批次状态改为 item.setStatus(MaterialBatchStatus.RECEIVED)
  - [x] SubTask 14.3: 修改 revoke() 方法，删除 receipt.setReceiveStatus，改用批次状态回退
  - [x] SubTask 14.4: 修改 revoke() 方法，批次状态改为 item.setStatus(MaterialBatchStatus.PENDING)
  - [x] SubTask 14.5: 编译验证

- [x] Task 15: 修改 MaterialReceiptActionChecker
  - [x] SubTask 15.1: 修改 canReceive() 方法，检查 status 而非 receiveStatus
  - [x] SubTask 15.2: 修改 canRevoke() 方法，检查 status 而非 receiveStatus
  - [x] SubTask 15.3: 编译验证

- [x] Task 16: 修改 ProductionManager
  - [x] SubTask 16.1: 修改 syncMaterialRequestReceivedQtyByIds 方法，使用 status 替代 receiveStatus
  - [x] SubTask 16.2: 编译验证

- [x] Task 17: 修改 PurchaseSettlementService
  - [x] SubTask 17.1: 修改 addReceipts 方法中的校验逻辑，使用 status 替代 receiveStatus
  - [x] SubTask 17.2: 编译验证

- [x] Task 18: 修改 MaterialBatchService
  - [x] SubTask 18.1: 添加 receiveStatus 查询条件支持
  - [x] SubTask 18.2: 编译验证

## Phase 7: 前端枚举修改

- [x] Task 19: 创建 MaterialBatchStatus 枚举
  - [x] SubTask 19.1: 创建 MaterialBatchStatus.ts 文件
  - [x] SubTask 19.2: 定义 PENDING 和 RECEIVED 两个状态
  - [x] SubTask 19.3: 运行 `npm run typecheck` 验证

- [x] Task 20: 删除 MaterialReceiveStatus 枚举（垃圾代码清理）
  - [x] SubTask 20.1: 删除 MaterialReceiveStatus.ts 文件
  - [x] SubTask 20.2: 运行 `npm run typecheck` 验证（预期有错误，后续任务修复）

## Phase 8: 前端 DTO/Query 修改

- [x] Task 21: 修改 MaterialBatchDto.ts
  - [x] SubTask 21.1: 将 receiveStatus 字段类型注释改为 MaterialBatchStatus
  - [x] SubTask 21.2: 运行 `npm run typecheck` 验证

- [x] Task 22: 修改 MaterialReceiptDto.ts
  - [x] SubTask 22.1: 删除 receiveStatus 字段
  - [x] SubTask 22.2: 运行 `npm run typecheck` 验证

- [x] Task 23: 修改 MaterialBatchQuery.ts
  - [x] SubTask 23.1: 保留 receiveStatus 查询条件（类型注释改为 MaterialBatchStatus）
  - [x] SubTask 23.2: 运行 `npm run typecheck` 验证

- [x] Task 24: 修改 MaterialReceiptQuery.ts
  - [x] SubTask 24.1: 删除 receiveStatus 查询条件
  - [x] SubTask 24.2: 运行 `npm run typecheck` 验证

## Phase 9: 前端字典修改

- [x] Task 25: 修改 SysDictionary.ts
  - [x] SubTask 25.1: 删除 MaterialReceiveStatus 字典引用
  - [x] SubTask 25.2: 新增 MaterialBatchStatus 字典引用
  - [x] SubTask 25.3: 运行 `npm run typecheck` 验证

## Phase 10: 前端页面修改

- [x] Task 26: 修改 MaterialBatchMgr.vue
  - [x] SubTask 26.1: 修改入库状态列，使用 MaterialBatchStatus 字典
  - [x] SubTask 26.2: 运行 `npm run typecheck` 验证

- [x] Task 27: 修改 MaterialReceiptMgr.vue
  - [x] SubTask 27.1: 删除入库状态查询条件
  - [x] SubTask 27.2: 删除入库状态列
  - [x] SubTask 27.3: 运行 `npm run typecheck` 验证

- [x] Task 28: 修改 MaterialReceiptEdit.vue
  - [x] SubTask 28.1: 删除入库状态显示（HeroStat）
  - [x] SubTask 28.2: 删除 MaterialReceiveStatus 导入
  - [x] SubTask 28.3: 运行 `npm run typecheck` 验证

- [x] Task 29: 修改 PurchaseSettlementReceipts.vue
  - [x] SubTask 29.1: 删除入库状态列
  - [x] SubTask 29.2: 运行 `npm run typecheck` 验证

## Phase 11: 数据库迁移（暂不执行）

- [ ] Task 30: 创建 Flyway 迁移脚本（仅创建文件，不执行）
  - [ ] SubTask 30.1: 创建迁移脚本：material_batch 表 receive_status 列改名为 status
  - [ ] SubTask 30.2: 创建迁移脚本：material_receipt 表删除 receive_status 列

## Phase 12: 测试验证

- [x] Task 31: 后端测试
  - [x] SubTask 31.1: 运行 `./mvnw compile` 确保编译通过

- [x] Task 32: 前端测试
  - [x] SubTask 32.1: 运行 `npm run typecheck` 确保类型正确

# Task Dependencies

- Task 2 依赖 Task 1（先创建新枚举再删除旧枚举）
- Task 3-4 可并行（实体修改）
- Task 5-9 依赖 Task 3-4（DTO 依赖实体）
- Task 10-11 依赖 Task 5-7（Converter 依赖 DTO）
- Task 12-13 依赖 Task 3-4（Repository 依赖实体）
- Task 14-18 依赖 Task 1-13（Service 依赖枚举、实体、Repository）
- Task 20 依赖 Task 19（先创建新枚举再删除旧枚举）
- Task 21-24 依赖 Task 19-20（DTO 依赖枚举）
- Task 25 依赖 Task 19-20（字典依赖枚举）
- Task 26-29 依赖 Task 21-25（页面依赖 DTO 和字典）
- Task 30 可与 Task 1-29 并行（数据库迁移脚本）
- Task 31-32 依赖 Task 1-29（测试在所有修改后）