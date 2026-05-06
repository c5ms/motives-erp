# Tasks

## 后端重构

- [x] Task 1: 重命名领域层实体和枚举
  - [x] SubTask 1.1: 重命名 MaterialPurchaseSettlement.java → PurchaseSettlement.java
  - [x] SubTask 1.2: 重命名 MaterialPurchaseSettlementFee.java → PurchaseSettlementFee.java
  - [x] SubTask 1.3: 重命名 MaterialPurchaseSettlementStatus.java → PurchaseSettlementStatus.java
  - [x] SubTask 1.4: 更新实体中的表名注解（@Table）
  - [x] SubTask 1.5: 重命名 Repository 接口

- [x] Task 2: 重命名应用层文件
  - [x] SubTask 2.1: 重命名 Service（MaterialPurchaseSettlementService → PurchaseSettlementService）
  - [x] SubTask 2.2: 重命名 Controller（MaterialPurchaseSettlementController → PurchaseSettlementController）
  - [x] SubTask 2.3: 重命名 Converter（MaterialPurchaseSettlementConverter、MaterialPurchaseSettlementFeeConverter）
  - [x] SubTask 2.4: 重命名 DTO（MaterialPurchaseSettlementDto、MaterialPurchaseSettlementFeeDto 等）
  - [x] SubTask 2.5: 重命名 VO（MaterialPurchaseSettlementVo）
  - [x] SubTask 2.6: 重命名 Query（MaterialPurchaseSettlementQuery 等）
  - [x] SubTask 2.7: 重命名 Action 和 ActionChecker

- [x] Task 3: 更新后端所有引用
  - [x] SubTask 3.1: 批量替换所有 Java 文件中的 MaterialPurchaseSettlement 引用
  - [x] SubTask 3.2: 批量替换所有变量名（materialPurchaseSettlement → purchaseSettlement）
  - [x] SubTask 3.3: 编译验证

## 前端重构

- [x] Task 4: 重命名前端文件
  - [x] SubTask 4.1: 重命名 API 文件（materialPurchaseSettlementApi.ts → purchaseSettlementApi.ts）
  - [x] SubTask 4.2: 重命名 DTO 文件
  - [x] SubTask 4.3: 重命名 Query 文件
  - [x] SubTask 4.4: 重命名 Vue 组件文件

- [x] Task 5: 更新前端所有引用（重点：组件标签）
  - [x] SubTask 5.1: 批量替换所有 TypeScript 文件中的类型引用
  - [x] SubTask 5.2: 批量替换所有 Vue 文件中的 import 语句
  - [x] SubTask 5.3: **重点**批量替换所有 Vue 模板中的 kebab-case 标签名
    - `<material-purchase-settlement-*>` → `<purchase-settlement-*>`
    - `</material-purchase-settlement-*>` → `</purchase-settlement-*>`
  - [x] SubTask 5.4: 更新字典定义（SysDictionary.ts）
  - [x] SubTask 5.5: 更新路由配置（AppDescriptor.ts）
  - [x] SubTask 5.6: 类型检查验证

## 数据库迁移

- [x] Task 6: 创建数据库迁移脚本
  - [x] SubTask 6.1: 创建表重命名 SQL（material_purchase_settlement → purchase_settlement）
  - [x] SubTask 6.2: 创建表重命名 SQL（material_purchase_settlement_fee → purchase_settlement_fee）

## 验证

- [x] Task 7: 全面验证
  - [x] SubTask 7.1: 后端编译验证
  - [x] SubTask 7.2: 前端类型检查验证
  - [x] SubTask 7.3: 检查所有组件标签名是否正确更新

# Task Dependencies
- Task 2 依赖 Task 1
- Task 3 依赖 Task 2
- Task 5 依赖 Task 4
- Task 7 依赖 Task 3 和 Task 5 和 Task 6
