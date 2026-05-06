# Motives ERP 项目代码文档

> **版本**: v1.0.0 | **更新日期**: 2026-05-06

---

## 目录

1. [项目概述](#项目概述)
2. [技术架构](#技术架构)
3. [目录结构](#目录结构)
4. [核心模块](#核心模块)
5. [关键类与函数](#关键类与函数)
6. [依赖关系](#依赖关系)
7. [运行方式](#运行方式)
8. [开发规范](#开发规范)

---

## 一、项目概述

**Motives ERP** 是一套面向服装行业的企业资源管理系统，涵盖订单管理、采购管理、生产管理、物流管理、财务管理等核心业务模块。

### 1.1 核心业务领域

| 领域 | 核心功能 |
|------|----------|
| **打样域** | 打样订单、打样排产、打样出货、打样收货、打样领料 |
| **订单域** | 大货订单、报价单、预算单、工艺单、物料清单、增值服务 |
| **物料域** | 物料开发、物料打样、采购订单、收货管理、调拨计划 |
| **生产域** | 排产计划、加工合同、调厂申请、生产报告、物料需求 |
| **交付域** | 订舱申请、订舱单管理、报关要素 |
| **结算域** | 采购结算、生产结算、物流结算 |
| **财务域** | 发票管理、发票匹配、付款申请、物流账单 |
| **库存域** | 库存管理、库存交易、库存盘点、库存调拨 |

### 1.2 业务流程图

```mermaid
graph TB
    subgraph "基础数据"
        CUSTOMER[客户]
        SUPPLIER[供应商]
        FACTORY[工厂]
        MATERIAL[物料]
        STYLE[款式]
        WAREHOUSE[仓库]
    end

    subgraph "打样流程"
        SORDER[打样订单] --> SPS[打样排产]
        SORDER --> SDEL[打样出货] & SREC[打样收货]
    end

    subgraph "大货流程"
        ORDER[大货订单] --> BOM[物料清单] --> MR[物料需求]
        ORDER --> TECH[工艺单] & BUDGET[预算单]
        MR --> PO[采购订单] --> RECEIPT[收货单] --> STOCK[库存]
        ORDER --> PS[排产计划] --> PC[加工合同]
        PS --> BS[出货单] --> DR[订舱申请] --> DB[订舱单]
    end

    subgraph "结算流程"
        PO --> MPSET[采购结算]
        PC --> PSET[生产结算]
        DB --> DBSET[物流结算]
        MPSET & PSET & DBSET --> PAY[付款申请]
    end

    CUSTOMER & SUPPLIER & FACTORY & MATERIAL & STYLE & WAREHOUSE --> ORDER & SORDER
```

---

## 二、技术架构

### 2.1 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **后端** | Java | 17 |
| | Spring Boot | 3.5.11 |
| | Spring Cloud | 2025.0.1 |
| | Spring Data JPA | 3.2.x |
| | Spring Security | 6.2.x |
| | Hibernate | 6.4.x |
| | MySQL | 8.0+ |
| | MapStruct | 1.6.3 |
| | Hutool | 5.8.40 |
| **前端** | Vue | 3.5.32 |
| | Vue Router | 4.6.4 |
| | Element Plus | 2.13.7 |
| | Vite | 8.0.9 |
| | TypeScript | 6.0.3 |
| | Tailwind CSS | 4.2.3 |
| | Axios | 1.15.1 |
| | ECharts | 5.6.0 |

### 2.2 架构风格

- **后端**: 集成式单体应用 (Integrated Monolith)，采用分层架构 + DDD 领域驱动设计
- **前端**: 组件化架构，采用 Vue 3 Composition API

### 2.3 后端分层架构

```
┌─────────────────────────────────────────────────────────┐
│ Controller Layer (REST 入口)                            │
│  - 参数校验、响应封装、路由映射                          │
├─────────────────────────────────────────────────────────┤
│ Service Layer (业务用例)                                │
│  - 事务控制、权限校验、业务编排                          │
├─────────────────────────────────────────────────────────┤
│ Manager Layer (业务逻辑)                                │
│  - 封装专门业务逻辑、跨领域协调                          │
├─────────────────────────────────────────────────────────┤
│ Domain Layer (领域模型)                                 │
│  - 实体、聚合根、值对象、业务规则                        │
├─────────────────────────────────────────────────────────┤
│ Repository Layer (数据访问)                             │
│  - JPA Repository、数据持久化                          │
└─────────────────────────────────────────────────────────┘
```

### 2.4 前端架构

```
┌─────────────────────────────────────────────────────────┐
│ Page Layer (页面视图)                                   │
│  - manager/ (列表管理页)                               │
│  - domain/ (业务详情页)                                │
├─────────────────────────────────────────────────────────┤
│ Component Layer (业务组件)                              │
│  - support/select (选择器)                             │
│  - support/cell (单元格渲染)                           │
│  - support/link (链接跳转)                             │
├─────────────────────────────────────────────────────────┤
│ Data Layer (数据层)                                    │
│  - api/ (API封装)                                     │
│  - model/ (DTO/VO/Enums)                             │
│  - dictionary/ (字典管理)                             │
├─────────────────────────────────────────────────────────┤
│ Framework Layer (框架层)                               │
│  - util/ (工具函数)                                    │
│  - component/ (通用组件)                               │
│  - layout/ (布局组件)                                  │
└─────────────────────────────────────────────────────────┘
```

---

## 三、目录结构

### 3.1 项目根目录

```
motives-erp/
├── .agents/                    # 智能代理配置
├── .claude/                    # Claude AI 配置
├── .opencode/                  # OpenCode 配置
├── .trae/                      # Trae 工具配置
├── .vscode/                    # VSCode 配置
├── dev/                        # 开发文档与待办
├── doc/                        # 项目文档
│   ├── architecture/           # 架构文档
│   ├── backend/                # 后端开发规范
│   └── frontend/               # 前端开发规范
├── motives-erp-service/        # 后端服务
│   ├── src/main/java/          # Java 源码
│   ├── src/main/resources/     # 配置文件
│   └── pom.xml                 # Maven 配置
├── motives-erp-ui/             # 前端应用
│   ├── src/application/        # 业务代码
│   ├── src/framework/          # 框架代码
│   └── package.json            # npm 配置
├── AGENTS.md                   # 开发规范
└── CLAUDE.md                   # Claude 配置
```

### 3.2 后端目录结构

```
motives-erp-service/src/main/java/com/motiveschina/erp/
├── application/                # 应用层
│   ├── actions/                # 操作权限定义
│   ├── common/                 # 配置与常量
│   ├── controller/             # REST 控制器
│   ├── converter/              # DTO转换
│   ├── infra/                  # 基础设施
│   ├── job/                    # 定时任务
│   ├── listener/               # 事件监听器
│   ├── manager/                # 业务管理器
│   ├── model/                  # 数据模型(DTO/VO/Query/Command)
│   └── service/                # 业务服务
├── domain/                     # 领域层
│   ├── approval/               # 审批域
│   ├── bulk/                   # 大货域
│   ├── core/                   # 全局内核(值对象/枚举/常量)
│   ├── customs/                # 关务域
│   ├── delivery/               # 交付域
│   ├── develop/                # 打样域
│   ├── financial/              # 财务域
│   ├── inventory/              # 库存域
│   ├── material/               # 物料域
│   ├── production/             # 生产域
│   ├── purchase/               # 采购域
│   └── sys/                    # 系统域
└── framework/                  # 框架层
    ├── config/                 # 框架配置
    ├── core/                   # 核心基类
    ├── dict/                   # 字典服务
    ├── file/                   # 文件存储
    ├── log/                    # 日志处理
    ├── security/               # 安全组件
    ├── utils/                  # 工具类
    └── web/                    # Web支持
```

### 3.3 前端目录结构

```
motives-erp-ui/src/
├── application/                # 业务应用层
│   ├── api/                    # API接口封装
│   ├── assets/                 # 静态资源
│   ├── common/                 # 常量与配置
│   ├── dictionary/             # 字典管理
│   ├── model/                  # 数据模型
│   │   ├── command/            # 命令对象
│   │   ├── dto/                # 数据传输对象
│   │   ├── enums/              # 枚举定义
│   │   └── query/              # 查询对象
│   └── view/                   # 视图组件
│       ├── analysis/           # 分析报表
│       ├── common/             # 公共组件
│       ├── domain/             # 业务详情页
│       ├── manager/            # 列表管理页
│       └── support/            # 支持组件
├── framework/                  # 框架层
│   ├── component/              # 通用组件
│   ├── layout/                 # 布局组件
│   ├── util/                   # 工具函数
│   └── theme/                  # 主题配置
├── App.vue                     # 根组件
├── AppDescriptor.ts            # 应用配置
└── main.ts                     # 入口文件
```

---

## 四、核心模块

### 4.1 领域模块索引

| 领域 | 路径 | 核心实体 | 说明 |
|------|------|----------|------|
| **审批域** | `domain.approval` | DingApproval, DingApprovalTask | 钉钉审批流程管理 |
| **大货域** | `domain.bulk` | BulkOrder, BulkBom, BulkBudget, BulkShipment | 大货订单与物料管理 |
| **关务域** | `domain.customs` | SasInvtHead, SasNptsEml, DeclarationElement | 海关申报与手册管理 |
| **交付域** | `domain.delivery` | DeliveryBooking, DeliveryRequest | 物流订舱管理 |
| **打样域** | `domain.develop` | SampleOrder, SampleProductionSchedule | 打样订单管理 |
| **财务域** | `domain.financial` | Invoice, PaymentRequest, LogisticsBillRequest | 发票与付款管理 |
| **库存域** | `domain.inventory` | Stock, StockTransaction, StockTransferOrder | 库存管理 |
| **物料域** | `domain.material` | Material, MaterialReceipt, MaterialDevOrder | 物料全生命周期 |
| **生产域** | `domain.production` | ProductionSchedule, ProductionContract, ProductionTransfer | 生产计划管理 |
| **采购域** | `domain.purchase` | PurchaseOrder, PurchaseRequest, PurchaseSchedule | 采购流程管理 |
| **系统域** | `domain.sys` | Customer, Supplier, Factory, Style, Warehouse | 基础数据管理 |

### 4.2 聚合根索引

#### 4.2.1 基础域

| 聚合根 | 中文名 | 核心职责 |
|--------|--------|----------|
| Customer | 客户 | 合作伙伴-客户管理 |
| Supplier | 供应商 | 合作伙伴-供应商管理 |
| Factory | 工厂 | 合作伙伴-工厂管理 |
| Material | 物料 | 物料基础信息 |
| Style | 款式 | 款式基础信息 |
| Warehouse | 仓库 | 仓库基础信息 |

#### 4.2.2 打样域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| SampleOrder | 打样订单 | 打样订单全生命周期管理 | DRAFT → ONGOING → COMPLETED → CANCELED |
| SampleProductionSchedule | 打样排产 | 打样生产排期管理 | - |
| SampleOrderDelivery | 打样出货 | 打样成衣出货管理 | - |
| SampleOrderReceipt | 打样收货 | 打样物料收货管理 | - |
| SampleUsage | 打样领料 | 打样生产领料管理 | - |

#### 4.2.3 订单域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| BulkOrder | 大货订单 | 订单全生命周期管理 | DRAFT → EFFECTIVE → DELIVERED → REVOKED |
| BulkQuotation | 报价单 | 订单报价信息管理 | DRAFT → EFFECTIVE |
| BulkBudget | 预算单 | 订单成本预算管理 | DRAFT → EFFECTIVE → REVOKED |
| BulkTechnic | 工艺单 | 订单工艺要求管理 | DRAFT → EFFECTIVE |
| BulkBom | 物料清单 | 款式物料配置和单耗 | DRAFT → EFFECTIVE |
| BulkMaterial | 大货物料 | 订单物料需求管理 | DRAFT → CONFIRMED → CANCELED |
| VasBom | 增值服务清单 | 订单增值服务项目 | DRAFT → EFFECTIVE |
| BulkShipment | 出货单 | 订单出货执行 | DRAFT → EFFECTIVE |

#### 4.2.4 物料域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| MaterialDevOrder | 物料开发单 | 新物料开发流程 | DRAFT → PENDING → ONGOING → COMPLETED |
| MaterialSampleOrder | 物料打样单 | 物料打样流程 | DRAFT → PENDING → ONGOING → COMPLETED |
| MaterialRegisterOrder | 物料登记单 | 新物料信息登记 | DRAFT → EFFECTIVE |
| PurchaseOrder | 采购合同 | 与供应商采购合同 | DRAFT → REVIEW → EFFECTIVE → REVOKED |
| PurchaseSchedule | 采购计划 | 具体采购计划管理 | PENDING_CONTRACT → DRAFT → CONTRACT_EFFECTIVE |
| MaterialReceipt | 收货单 | 物料收货入库 | DRAFT → EFFECTIVE → CANCELED |
| MaterialTransferSchedule | 调拨计划 | 工厂间物料调拨计划 | ORDER_PENDING → ORDER_EFFECTIVE |

#### 4.2.5 生产域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| ProductionSchedule | 排产计划 | 订单生产排期和进度 | DRAFT → EFFECTIVE → CONTRACTED → TRANSFERRED |
| ProductionContract | 加工合同 | 与工厂加工合同 | DRAFT → REVIEW → EFFECTIVE → REVOKED |
| ProductionTransfer | 调厂申请 | 生产调厂申请管理 | DRAFT → EFFECTIVE → REVOKED |
| ProductionReport | 生产报告 | 生产进度记录 | - |
| ProductionMaterialRequest | 生产物料需求 | 排产物料需求汇总 | DRAFT → EFFECTIVE → COMPLETED |
| ProductionMaterialReturn | 核料单 | 生产物料消耗核算 | PENDING → COMPLETED → CANCELED |

#### 4.2.6 交付域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| DeliveryRequest | 订舱申请 | 物流订舱申请 | DRAFT → PENDING → PROCESSING → BOOKED → READY → SHIPPED → DELIVERED |
| DeliveryBooking | 订舱单 | 物流订舱和费用管理 | DRAFT → EFFECTIVE → BOOKED → READY → SHIPPED → DELIVERED |

#### 4.2.7 结算域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| PurchaseSettlement | 采购结算 | 与供应商采购结算 | DRAFT → SUBMITTED → CONFIRMED → CANCELED |
| ProductionSettlement | 生产结算 | 与工厂生产结算 | DRAFT → SUBMITTED → CONFIRMED → CANCELED |
| DeliveryBookingSettlement | 物流结算 | 物流费用结算 | DRAFT → EFFECTIVE → CANCELED |

#### 4.2.8 财务域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| Invoice | 发票 | 供应商发票管理 | DRAFT → SUBMITTED → CANCELED |
| InvoiceMatchRequest | 发票匹配申请 | 发票与结算单匹配 | DRAFT → EFFECTIVE → CANCELED |
| LogisticsBillRequest | 物流账单 | 物流费用账单 | DRAFT → SUBMITTED |
| OtherFee | 其他费用 | 其他费用记录 | DRAFT → EFFECTIVE → CANCELED |
| PaymentRequest | 付款申请 | 各类付款执行管理 | DRAFT → SUBMITTED → PAID |

#### 4.2.9 库存域

| 聚合根 | 中文名 | 核心职责 | 状态流转 |
|--------|--------|----------|----------|
| Stock | 库存 | 物料库存数量和价值 | NORMAL → EMPTY |
| StockTransferOrder | 调拨单 | 工厂间物料调拨执行 | DRAFT → EFFECTIVE → REVOKED |
| StockCollateOrder | 盘点单 | 库存盘点管理 | DRAFT → ONGOING → REVIEW → COMPLETED |
| StockTransaction | 库存交易 | 库存出入库交易流水 | - |

### 4.3 Manager 层职责

| Manager | 职责 | 代码位置 |
|---------|------|----------|
| PurchaseManager | 采购合同生命周期、采购计划管理、物料需求状态联动 | `application/manager/PurchaseManager.java` |
| ProductionManager | 排产生命周期、合同关联、核料流程、调厂管理 | `application/manager/ProductionManager.java` |
| StockManager | 库存交易、库存盘点、样衣FIFO | `application/manager/StockManager.java` |
| LedgerManager | 采购结算台账创建、出运台账创建 | `application/manager/LedgerManager.java` |
| FinancialManager | 发票剩余金额计算、开票状态判定 | `application/manager/FinancialManager.java` |
| PaymentManager | 付款金额计算、付款结算确认 | `application/manager/PaymentManager.java` |
| CustomsManager | 核注清单导入/删除时的手册用量同步 | `application/manager/CustomsManager.java` |
| SampleManager | 打样排产创建与已生产数同步 | `application/manager/SampleManager.java` |
| ReviewManager | 钉钉审批数据同步、审批流程触发 | `application/manager/ReviewManager.java` |
| CostCalculator | FIFO成本计算、成本生效/撤销 | `application/manager/CostCalculator.java` |
| MaterialCalculator | 采购/生产/VAS需求计算、物料解析 | `application/manager/MaterialCalculator.java` |
| ShipmentValidator | 出货前物料齐料校验、入库结算状态校验 | `application/manager/ShipmentValidator.java` |

---

## 五、关键类与函数

### 5.1 框架核心类

#### 5.1.1 领域基础类

| 类名 | 位置 | 职责 |
|------|------|------|
| AbstractDomainRoot | `framework/core/AbstractDomainRoot.java` | 领域实体基类，提供通用ID、创建时间、更新时间等字段 |
| DomainRepository | `framework/core/DomainRepository.java` | 领域仓储基类，提供通用CRUD方法 |
| BusinessException | `framework/core/BusinessException.java` | 业务异常类 |
| Specifications | `framework/core/Specifications.java` | JPA动态查询构建器 |
| PageResult | `framework/core/PageResult.java` | 分页结果封装 |

#### 5.1.2 工具类

| 类名 | 位置 | 职责 |
|------|------|------|
| AssertionUtils | `framework/utils/AssertionUtils.java` | 断言工具类，用于业务校验 |
| AmountUtil | `framework/utils/AmountUtil.java` | 金额计算工具类 |
| ExcelUtils | `framework/utils/ExcelUtils.java` | Excel读写工具类 |

### 5.2 基础设施类

| 类名 | 位置 | 职责 |
|------|------|------|
| DefaultCurrentUser | `application/infra/DefaultCurrentUser.java` | 当前用户信息 |
| DefaultExchangeRateProvider | `application/infra/DefaultExchangeRateProvider.java` | 汇率提供者 |
| DefaultTaxRateProvider | `application/infra/DefaultTaxRateProvider.java` | 税率提供者 |
| SerialGenerator | `application/infra/SerialGenerator.java` | 编号生成器 |
| FileManager | `application/infra/FileManager.java` | 文件管理服务 |
| DingClient | `application/infra/DingClient.java` | 钉钉API客户端 |

### 5.3 核心服务示例

#### 5.3.1 PurchaseOrderService 关键方法

```java
// 位置: application/service/PurchaseOrderService.java

@Transactional(readOnly = true)
public Page<PurchaseOrderDto> query(PurchaseOrderQuery query, Pageable pageable);
// 职责: 分页查询采购合同

@Transactional(readOnly = true)
public Optional<PurchaseOrderDto> getById(Long id);
// 职责: 根据ID获取采购合同详情

@Transactional(rollbackFor = Exception.class)
public PurchaseOrderDto save(PurchaseOrderDto dto);
// 职责: 保存采购合同（新增或更新）

@Transactional(rollbackFor = Exception.class)
public PurchaseOrderDto review(Long id);
// 职责: 提交审批

@Transactional(rollbackFor = Exception.class)
public PurchaseOrderDto revoke(Long id);
// 职责: 撤销合同

@Transactional(rollbackFor = Exception.class)
public PurchaseOrderDto addItemsFromSchedules(Long contractId, List<Long> scheduleIds);
// 职责: 从采购计划添加合同条目
```

#### 5.3.2 BulkOrderService 关键方法

| 方法名 | 职责 |
|--------|------|
| `save(BulkOrderDto dto)` | 保存大货订单 |
| `submit(Long id)` | 提交大货订单 |
| `revoke(Long id)` | 撤销大货订单 |
| `generateBom(Long id)` | 生成物料清单 |
| `generateBudget(Long id)` | 生成预算单 |
| `generateTechnic(Long id)` | 生成工艺单 |
| `listBoms(Long orderId)` | 查询订单物料清单 |

#### 5.3.3 ProductionScheduleService 关键方法

| 方法名 | 职责 |
|--------|------|
| `save(ProductionScheduleDto dto)` | 保存排产计划 |
| `submit(Long id)` | 提交排产计划 |
| `confirmContract(Long id)` | 确认加工合同 |
| `generateMaterialRequest(Long id)` | 生成生产物料需求 |
| `createTransfer(Long id, ProductionTransferDto dto)` | 创建调厂申请 |

---

## 六、依赖关系

### 6.1 后端依赖关系图

```mermaid
graph LR
    Controller --> Service
    Service --> Manager
    Service --> Repository
    Manager --> Repository
    Manager --> Domain
    Converter --> Domain
    Converter --> Model
    Service --> Converter
    Service --> Infra
    Manager --> Infra
    Infra --> Framework
```

### 6.2 调用规则

| 模块 | 允许调用 | 禁止调用 |
|------|----------|----------|
| Controller | Service | Repository, Manager |
| Service | Repository, Manager, Converter, Infra, Framework | EntityManager, other Service |
| Manager | Repository, Domain, Infra | Service, EntityManager, DTO |
| Converter | Domain, Model, Repository, Infra, Framework | Service, Manager, other Converter |
| Infra | Common, Framework, Domain | Controller, Service, Manager, Converter, Model |
| Job | Service, Manager, Infra | Repository, EntityManager |
| Listener | Service, Manager, Infra | Repository, EntityManager |

### 6.3 核心依赖版本

| 依赖 | GroupId | ArtifactId | 版本 |
|------|---------|------------|------|
| Spring Boot | org.springframework.boot | spring-boot-starter-web | 3.5.11 |
| Spring Data JPA | org.springframework.boot | spring-boot-starter-data-jpa | 3.2.x |
| Spring Security | org.springframework.boot | spring-boot-starter-security | 6.2.x |
| MySQL Driver | com.mysql | mysql-connector-j | 8.3.x |
| MapStruct | org.mapstruct | mapstruct | 1.6.3 |
| Hutool | cn.hutool | hutool-all | 5.8.40 |
| Guava | com.google.guava | guava | 33.3.1-jre |
| Knife4j | com.github.xiaoymin | knife4j-openapi3-jakarta-spring-boot-starter | 4.5.0 |
| DingTalk SDK | com.aliyun | dingtalk | 2.2.41 |

---

## 七、运行方式

### 7.1 环境要求

| 环境 | 版本要求 |
|------|----------|
| JDK | 17+ |
| Maven | 3.9+ |
| Node.js | 20+ |
| MySQL | 8.0+ |

### 7.2 后端运行

#### 7.2.1 开发环境

```bash
cd motives-erp-service

# 开发模式运行
./mvnw spring-boot:run -Dspring.profiles.active=dev

# 或使用 IDE 运行
# 主类: com.motiveschina.ErpApplication
# 激活 profile: dev
```

#### 7.2.2 打包部署

```bash
cd motives-erp-service

# 打包
./mvnw clean package

# 运行
java -jar target/motives-erp-service-1.0.0.jar --spring.profiles.active=prod
```

#### 7.2.3 配置文件

配置文件位于 `src/main/resources/`:
- `application-dev.properties` - 开发环境
- `application-test.properties` - 测试环境
- `application-prod.properties` - 生产环境
- `bootstrap.yml` - Spring Cloud 配置

### 7.3 前端运行

#### 7.3.1 开发模式

```bash
cd motives-erp-ui

# 安装依赖
npm install

# 开发模式运行
npm run dev
```

#### 7.3.2 生产构建

```bash
cd motives-erp-ui

# 生产构建
npm run build

# 预览构建结果
npm run preview
```

### 7.4 访问地址

| 服务 | 地址 |
|------|------|
| 后端 API | http://localhost:9000 |
| 前端应用 | http://localhost:5173 |
| Swagger UI | http://localhost:9000/doc.html |

---

## 八、开发规范

### 8.1 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 类名 | 大驼峰 | PurchaseOrderService |
| 方法名 | 小驼峰 | savePurchaseOrder |
| 变量名 | 小驼峰 | purchaseOrderDto |
| 常量名 | 全大写+下划线 | BIZ_MATERIAL_PURCHASE_CONTRACT |
| 枚举名 | 大驼峰 | PurchaseOrderStatus |

### 8.2 代码注释规范

```java
// 公式：入账金额 = 结算数量 × 开票单价
BigDecimal amount = settlementQty.multiply(invoicePrice);

// 规则：只有草稿状态的合同可以删除
AssertionUtils.must(contract.canDelete(), "只有草稿状态的合同可以删除");

// 1. 更新订单状态
order.setStatus(OrderStatus.EFFECTIVE);
// 2. 生成物料需求
materialRequestService.generate(order);
// 3. 发送通知
notificationService.notify(order);
```

### 8.3 代码检查清单

| 检查项 | 标准 |
|--------|------|
| 判断归属正确 | Domain只操作自己属性，Manager无DTO，Service无业务计算 |
| 主入口步骤清晰 | 使用 `// 1. xxx` 标记业务步骤 |
| 封装动机正确 | 有独立业务目的 + 可独立理解 |
| 调用处写明目的 | 每个封装方法调用处有业务目的注释 |
| 锚点标记完整 | 公式用 `// 公式：xxx=xxx`，规则用 `// 规则：xxx` |
| 支持类提取合理 | 有真实复用需求 + 单一职责 + 可独立理解 |

### 8.4 执行命令

| 检查项 | 命令 | 目录 |
|--------|------|------|
| 后端测试 | `./mvnw test` | motives-erp-service |
| 前端类型检查 | `npm run typecheck` | motives-erp-ui |
| 前端构建 | `npm run build` | motives-erp-ui |

---

## 附录：业务流程图

### A.1 采购流程

```mermaid
flowchart LR
    A[创建采购计划] --> B[提交审批]
    B --> C{审批通过?}
    C -->|是| D[采购合同生效]
    C -->|否| E[修改后重新提交]
    E --> B
    D --> F[创建采购订单]
    F --> G[供应商发货]
    G --> H[收货入库]
    H --> I[采购结算]
    I --> J[付款申请]
```

### A.2 生产流程

```mermaid
flowchart LR
    A[创建排产计划] --> B[提交审批]
    B --> C{审批通过?}
    C -->|是| D[创建加工合同]
    C -->|否| E[修改后重新提交]
    E --> B
    D --> F[工厂确认]
    F --> G[生成物料需求]
    G --> H[物料领料]
    H --> I[生产开始]
    I --> J[生产报告]
    J --> K{生产完成?}
    K -->|是| L[生产结算]
    K -->|否| I
    L --> M[付款申请]
```

---

*文档更新时间: 2026-05-06*

---

**相关文档**:
- [架构设计](file:///d:/codes/motives-erp/doc/architecture/index.md)
- [后端开发规范](file:///d:/codes/motives-erp/doc/backend/backend-development.md)
- [前端开发规范](file:///d:/codes/motives-erp/doc/frontend/frontend-development.md)
- [开发规范总览](file:///d:/codes/motives-erp/AGENTS.md)