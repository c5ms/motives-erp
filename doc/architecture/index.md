# 代码导航索引

> **索引只快速定位，具体看代码+注释** | 更新: 2026-05-01 | 版本: 最新
>
> **代码注释规范**：
> - 关键计算公式请标记 `公式：xxx=xxx`，AI可搜索定位
> - 业务规则请标记 `规则：xxx`，AI可搜索定位

---

## 一、领域包结构

### 1.1 全局内核

**位置**：`domain/core`

**职责**：建模基础元素（值对象、枚举、常量）

**内容**：
- `model/`：公用值对象和枚举（Money、CostType、FeeType、ProfitType、DeliveryTradeMode、ContainerMode、FeeAllocationMethod 等）
- `constants/`：全局常量
- `no/`：编号生成器

### 1.2 领域上下文

| 领域 | 包路径 | 说明 |
|------|--------|------|
| **财务域** | `domain.financial` | cost、otherfee、profit、settlement、payment、invoice、bill、material（无 core 包） |
| **交付域** | `domain.delivery` | booking、request（无 core 包） |
| **大货域** | `domain.bulk` | order、cost、shipment、bom、budget、quotation、technic、vas（无 core 包） |
| **物料域** | `domain.material` | purchase、receive、request、develop、sample、manage、order、shipment（无 core 包） |
| **生产域** | `domain.production` | schedule、transfer、material、report（无 core 包） |
| **库存域** | `domain.inventory` | stock、transaction、collate、transfer（无 core 包） |
| **关务域** | `domain.customs` | 关务相关（无 core 包） |
| **打样域** | `domain.develop` | order、production、delivery、receive、usage（无 core 包） |
| **审批域** | `domain.approval` | 钉钉审批（无 core 包） |
| **系统域** | `domain.sys` | company、partner、style、warehouse、material、user、clause、comment、dictionary、exchange、file、profit、serial、tax（无 core 包） |

---

## 二、领域模型图

```mermaid
graph TB
    subgraph "基础域"
        BASE[客户, 款式, 物料<br/>工厂, 供应商, 仓库]
    end

    subgraph "打样域"
        SORDER[打样订单] --> SPS[打样排产]
        SORDER --> SDEL[打样出货] & SREC[打样收货] & SUSAGE[打样领料]
    end

    subgraph "订单域"
        ORDER[大货订单] --> QUOT[报价单] & BUDGET[预算单] & TECH[工艺单]
        ORDER --> BOM[物料清单] --> BM[大货物料] --> MR[物料需求]
        ORDER --> VAS[增值服务清单]
        ORDER --> SHIPCOST[出货成本]
    end

    subgraph "物料域"
        MR --> MPO[采购订单] --> MPS[采购计划] --> MPC[采购合同]
        MPC --> RECEIPT[收货单]
    end

    subgraph "库存域"
        RECEIPT --> STOCK[库存]
        STOCK --> STRANS[库存交易]
    end

    subgraph "生产域"
        ORDER --> PS[排产计划] --> PC[加工合同]
        PS --> PTRANS[调厂申请] & PR[生产报告] & PMR[生产物料需求]
    end

    subgraph "交付域"
        PS --> BS[出货单] --> DR[订舱申请] --> DB[订舱单]
    end

    subgraph "结算域"
        MPC --> MPSET[采购结算]
        PC --> PSET[生产结算]
        DB --> DBSET[物流结算]
    end

    subgraph "财务域"
        INV[发票] --> IM[发票匹配申请]
        DBSET --> LBR[物流账单]
    end

    subgraph "付款域"
        MPSET & PSET & DBSET & LBR & IM --> PAY[付款申请]
    end

    BASE --> ORDER & SORDER & MPC & PS
```

---

## 三、聚合根索引

| 类名 | 中文名 | 核心职责 | 关键状态 |
|------|--------|----------|----------|
| **基础域** ||||
| Customer | 客户 | 合作伙伴-客户 | - |
| Supplier | 供应商 | 合作伙伴-供应商 | - |
| Factory | 工厂 | 合作伙伴-工厂 | - |
| Material | 物料 | 物料基础信息 | - |
| Style | 款式 | 款式基础信息 | - |
| Warehouse | 仓库 | 仓库基础信息 | - |
| **打样域** ||||
| SampleOrder | 打样订单 | 打样订单全生命周期管理 | DRAFT → ONGOING → COMPLETED → CANCELED |
| SampleProductionSchedule | 打样排产 | 打样生产排期管理 | - |
| SampleOrderDelivery | 打样出货 | 打样成衣出货管理 | - |
| SampleOrderReceipt | 打样收货 | 打样物料收货管理 | - |
| SampleUsage | 打样领料 | 打样生产领料管理 | - |
| **订单域** ||||
| BulkOrder | 大货订单 | 订单全生命周期管理 | DRAFT → EFFECTIVE → DELIVERED → REVOKED |
| BulkQuotation | 报价单 | 订单报价信息管理 | DRAFT → EFFECTIVE |
| BulkBudget | 预算单 | 订单成本预算管理 | DRAFT → EFFECTIVE → REVOKED |
| BulkTechnic | 工艺单 | 订单工艺要求管理 | DRAFT → EFFECTIVE |
| BulkBom | 物料清单 | 款式物料配置和单耗 | DRAFT → EFFECTIVE |
| BulkMaterial | 大货物料 | 订单物料需求管理 | DRAFT → CONFIRMED → CANCELED |
| VasBom | 增值服务清单 | 订单增值服务项目 | DRAFT → EFFECTIVE |
| BulkShipmentCost | 出货成本 | 出货物料成本计算 | DRAFT → EFFECTIVE → CANCELLED |
| MaterialRequest | 物料需求 | 订单物料需求汇总 | EFFECTIVE → INVALID |
| BulkShipment | 出货单 | 订单出货执行 | DRAFT → EFFECTIVE |
| **物料域** ||||
| MaterialDevOrder | 物料开发单 | 新物料开发流程 | DRAFT → PENDING → ONGOING → COMPLETED |
| MaterialSampleOrder | 物料打样单 | 物料打样流程 | DRAFT → PENDING → ONGOING → COMPLETED |
| MaterialRegisterOrder | 物料登记单 | 新物料信息登记 | DRAFT → EFFECTIVE |
| MaterialPurchaseOrder | 备料采购单 | 备料采购单 | DRAFT → EFFECTIVE |
| MaterialPurchaseSchedule | 采购计划 | 具体采购计划管理 | PENDING_CONTRACT → DRAFT → CONTRACT_EFFECTIVE |
| MaterialPurchaseContract | 采购合同 | 与供应商采购合同 | DRAFT → REVIEW → EFFECTIVE → REVOKED |
| MaterialPurchaseReceipt | 收货单 | 物料收货入库 | DRAFT → EFFECTIVE → CANCELED |
| MaterialTransferSchedule | 调拨计划 | 工厂间物料调拨计划 | ORDER_PENDING → ORDER_EFFECTIVE |
| **库存域** ||||
| Stock | 库存 | 物料库存数量和价值 | NORMAL → EMPTY |
| StockTransferOrder | 调拨单 | 工厂间物料调拨执行 | DRAFT → EFFECTIVE → REVOKED |
| StockCollateOrder | 盘点单 | 库存盘点管理 | DRAFT → ONGOING → REVIEW → COMPLETED |
| StockTransaction | 库存交易 | 库存出入库交易流水 | - |
| **生产域** ||||
| ProductionSchedule | 排产计划 | 订单生产排期和进度 | DRAFT → EFFECTIVE → CONTRACTED → TRANSFERRED |
| ProductionContract | 加工合同 | 与工厂加工合同 | DRAFT → REVIEW → EFFECTIVE → REVOKED |
| ProductionTransfer | 调厂申请 | 生产调厂申请管理 | DRAFT → EFFECTIVE → REVOKED |
| ProductionReport | 生产报告 | 生产进度记录 | - |
| ProductionMaterialRequest | 生产物料需求 | 排产物料需求汇总 | DRAFT → EFFECTIVE → COMPLETED |
| ProductionMaterialReturn | 核料单 | 生产物料消耗核算 | PENDING → COMPLETED → CANCELED |
| **交付域** ||||
| DeliveryRequest | 订舱申请 | 物流订舱申请 | DRAFT → PENDING → PROCESSING → BOOKED → READY → SHIPPED → DELIVERED |
| DeliveryBooking | 订舱单 | 物流订舱和费用管理 | DRAFT → EFFECTIVE → BOOKED → READY → SHIPPED → DELIVERED |
| **结算域** ||||
| MaterialPurchaseSettlement | 采购结算 | 与供应商采购结算 | DRAFT → SUBMITTED → CONFIRMED → CANCELED |
| ProductionSettlement | 生产结算 | 与工厂生产结算 | DRAFT → SUBMITTED → CONFIRMED → CANCELED |
| DeliveryBookingSettlement | 物流结算 | 物流费用结算 | DRAFT → EFFECTIVE → CANCELED |
| **台账域** ||||
| MaterialLedger | 物料台账 | 物料收发存和成本 | EFFECTIVE → OUT_OF_STOCK |
| **财务域** ||||
| Invoice | 发票 | 供应商发票管理 | DRAFT → SUBMITTED → CANCELED |
| InvoiceMatchRequest | 发票匹配申请 | 发票与结算单匹配 | DRAFT → EFFECTIVE → CANCELED |
| LogisticsBillRequest | 物流账单 | 物流费用账单 | DRAFT → SUBMITTED |
| OtherFee | 其他费用 | 其他费用记录 | DRAFT → EFFECTIVE → CANCELED |
| **付款域** ||||
| PaymentRequest | 付款申请 | 各类付款执行管理 | DRAFT → SUBMITTED → PAID |
| **审批域** ||||
| DingApproval | 钉钉审批 | 钉钉审批流程管理 | ONGOING → APPROVED → REFUSED |

---

## 四、应用服务索引

### 3.1 Service索引

**bulk（订单域）**
BulkOrderService, BulkQuotationService, BulkBudgetService, BulkTechnicService, BulkBomService, BulkMaterialService, BulkShipmentService, BulkShipmentCostService, BulkShipmentCostSummaryService, VasBomService

**material（物料域）**
MaterialService, MaterialDevOrderService, MaterialSampleOrderService, MaterialRegisterOrderService, MaterialPurchaseOrderService, MaterialPurchaseScheduleService, MaterialPurchaseContractService, MaterialPurchaseReceiptService, MaterialTransferScheduleService, MaterialRequestService, MaterialLedgerService, MaterialPurchaseSettlementService, MaterialTypeService

**production（生产域）**
ProductionScheduleService, ProductionContractService, ProductionReportService, ProductionTransferService, ProductionMaterialRequestService, ProductionMaterialReturnService, ProductionSettlementService

**delivery（交付域）**
DeliveryRequestService, DeliveryBookingService, DeliveryBookingSettlementService

**financial（财务域）**
InvoiceService, InvoiceMatchRequestService, LogisticsBillRequestService, OtherFeeService

**payment（付款域）**
PaymentRequestService

**customs（关务域）**
SasInvtHeadService, SasNptsEmlService, DeclarationElementService

**develop（打样域）**
SampleOrderService, SampleProductionScheduleService, SampleProductionReportService, SampleOrderDeliveryService, SampleOrderReceiptService, SampleUsageService

**inventory（库存域）**
StockService, StockTransferOrderService, StockCollateOrderService

**sys（系统域）**
CustomerService, SupplierService, FactoryService, ForwarderService, ThirdCompanyService, CompanyService, WarehouseService, StyleService, RoleService, DingUserService, DingDeptService, PurchasePositionService, ClauseService, CommentService, SysFileService, BizDictService, ExchangeRateService

**approval（审批域）**
ApprovalService

### 3.2 Manager索引

| Manager | 职责 | 代码位置 |
|---------|------|----------|
| PurchaseManager | 采购合同生命周期、采购计划管理、物料需求状态联动 | `PurchaseManager.java` |
| ProductionManager | 排产生命周期、合同关联、核料流程、调厂管理 | `ProductionManager.java` |
| StockManager | 库存交易、库存盘点、样衣FIFO | `StockManager.java` |
| LedgerManager | 采购结算台账创建、出运台账创建 | `LedgerManager.java` |
| FinancialManager | 发票剩余金额计算、开票状态判定 | `FinancialManager.java` |
| PaymentManager | 付款金额计算、付款结算确认 | `PaymentManager.java` |
| CustomsManager | 核注清单导入/删除时的手册用量同步 | `CustomsManager.java` |
| SampleManager | 打样排产创建与已生产数同步 | `SampleManager.java` |
| ReviewManager | 钉钉审批数据同步、审批流程触发 | `ReviewManager.java` |
| CostCalculator | FIFO成本计算、成本生效/撤销 | `CostCalculator.java` |
| MaterialCalculator | 采购/生产/VAS需求计算、物料解析 | `MaterialCalculator.java` |
| ShipmentValidator | 出货前物料齐料校验、入库结算状态校验 | `ShipmentValidator.java` |

---

*本文档为 AI 开发入口，建议定期同步更新。*