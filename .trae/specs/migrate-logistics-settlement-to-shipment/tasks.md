# Tasks

## Phase 1: 领域层修改

- [x] Task 1: 修改 ShipmentFee 实体
  - [x] SubTask 1.1: 添加 `settlement` 字段（ManyToOne 关联 LogisticsSettlement）
  - [x] SubTask 1.2: 添加 `isSettled` 字段（Boolean，默认 false）
  - [x] SubTask 1.3: 添加 `@PrePersist/@PreUpdate` 校验（已结算必须关联结算单）

- [x] Task 2: 修改 LogisticsSettlement 实体
  - [x] SubTask 2.1: 将 `logisticsAcceptance` 字段改为 `shipmentOrder`（ManyToOne 关联 ShipmentOrder）
  - [x] SubTask 2.2: 修改 `@JoinColumn` 从 `logistics_acceptance_id` 改为 `shipment_order_id`
  - [x] SubTask 2.3: 修改 `create()` 方法参数从 `LogisticsAcceptance` 改为 `ShipmentOrder`
  - [x] SubTask 2.4: 删除 `import com.motiveschina.erp.domain.shipment.logistics.LogisticsAcceptance`

- [x] Task 3: 修改 LogisticsSettlementFee 实体
  - [x] SubTask 3.1: 将 `logisticsFee` 字段改为 `shipmentFee`（ManyToOne 关联 ShipmentFee）
  - [x] SubTask 3.2: 修改 `@JoinColumn` 从 `logistics_fee_id` 改为 `shipment_fee_id`
  - [x] SubTask 3.3: 修改 `from()` 方法参数从 `LogisticsFee` 改为 `ShipmentFee`
  - [x] SubTask 3.4: 删除 `import com.motiveschina.erp.domain.shipment.logistics.LogisticsFee`

## Phase 2: 数据库迁移

- [x] Task 4: 创建数据库迁移脚本
  - [x] SubTask 4.1: 修改 `logistics_settlement` 表列名 `logistics_acceptance_id` → `shipment_order_id`
  - [x] SubTask 4.2: 修改 `logistics_settlement_fee` 表列名 `logistics_fee_id` → `shipment_fee_id`
  - [x] SubTask 4.3: 添加 `shipment_fee` 表字段 `is_settled` 和 `logistics_settlement_id`

## Phase 3: 应用层修改

- [x] Task 5: 修改 LogisticsSettlementService
  - [x] SubTask 5.1: 查找所有引用 `LogisticsAcceptance` 的代码
  - [x] SubTask 5.2: 改为引用 `ShipmentOrder`
  - [x] SubTask 5.3: 修改 Repository 查询方法
  - [x] SubTask 5.4: 修改 `availableFees` 方法返回 `ShipmentFee` 而非 `LogisticsFee`
  - [x] SubTask 5.5: 修改 `addFees` 方法接收 `ShipmentFee` ID

- [x] Task 6: 修改 LogisticsSettlementConverter
  - [x] SubTask 6.1: 修改 DTO 转换逻辑（logisticsAcceptance → shipmentOrder）
  - [x] SubTask 6.2: 字段名映射调整

- [x] Task 7: 修改 LogisticsSettlementFeeConverter
  - [x] SubTask 7.1: 修改 DTO 转换逻辑（logisticsFee → shipmentFee）
  - [x] SubTask 7.2: 字段名映射调整

- [x] Task 8: 修改其他引用 logistics 包的文件
  - [x] SubTask 8.1: 搜索所有 `import com.motiveschina.erp.domain.shipment.logistics` 的文件
  - [x] SubTask 8.2: 逐个修改为 shipment 包引用

## Phase 4: 删除废弃代码

- [x] Task 9: 删除 logistics 包文件
  - [x] SubTask 9.1: 删除 `LogisticsAcceptance.java`
  - [x] SubTask 9.2: 删除 `LogisticsAcceptanceRepository.java`
  - [x] SubTask 9.3: 删除 `LogisticsAcceptanceStatus.java`
  - [x] SubTask 9.4: 删除 `LogisticsFee.java`
  - [x] SubTask 9.5: 删除 `LogisticsFeeRepository.java`

## Phase 5: 验证

- [x] Task 10: 运行测试验证
  - [x] SubTask 10.1: 运行 `./mvnw compile` 验证编译通过
  - [x] SubTask 10.2: 运行 `./mvnw test` 验证测试通过

# Task Dependencies
- Task 2, Task 3 依赖 Task 1（ShipmentFee 先添加字段）
- Task 5, Task 6, Task 7, Task 8 依赖 Task 1, Task 2, Task 3（领域层先完成）
- Task 9 依赖 Task 5, Task 6, Task 7, Task 8（应用层先完成）
- Task 10 依赖所有前置任务