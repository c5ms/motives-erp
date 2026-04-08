# VAS BOM（随单物料）设计方案

> **简化规则**：以下章节按需填写，无相关内容时跳过并在文档中注明"不涉及"。

---

## 1. 需求背景

### 1.1 背景

客户会发来一种 VAS（Value Added Service）物料清单，是根据订单 SKU 说明要使用多少纸箱、多少吊牌等随单物料。它们的特点是不像 BulkBOM 那样根据单耗 × SKU 数量得出物料需求，而是固定的采购数量。用户会指定一些订单 SKU 的打包要求，可能根据不同的打包需要不同的物料。

例如：A 订单 36s 200 件打包成 A 包装，给 xx 门店，需要 3 个纸箱，200 个吊牌（吊牌印刷"xxx价格"）。而且客户会经常变更这些 VAS 随单物料，今天送 A 门店，明天送 B 门店。这种就是经销商为我们的上游客户的情况。

### 1.2 目标

- 支持固定采购数量的随单物料需求管理
- 支持分包管理（一个订单 SKU 可以拆分到多个包）
- 支持需求变更跟踪和采购进度跟踪
- 与 BulkBOM 分开不同业务线，独立管理

### 1.3 范围

**做什么**：
- 创建和管理 VAS BOM（随单物料清单）
- 支持分包管理（A 包、B 包等）
- 生成物料需求和采购计划
- 跟踪采购进度和变更历史

**不做什么**：
- 不处理根据单耗计算的物料需求（由 BulkBOM 处理）
- 不处理生产物料需求（由 ProductionMaterialRequest 处理）

---

## 2. 业务上下文

### 2.1 模块定位

VAS BOM 属于**大货订单域**，与 BulkBom 平级，负责处理固定采购数量的随单物料需求。在业务流程中的位置：

```
订单下达 → VAS BOM 创建 → 物料需求生成 → 采购计划生成 → 采购合同签订 → 收料 → 结算
```

### 2.2 上下游依赖

```mermaid
graph LR
    BulkOrder[大货订单] --> VasBom[VAS BOM]
    Material[物料主数据] --> VasBom
    VasBom --> MaterialRequest[物料需求]
    MaterialRequest --> MaterialPurchaseSchedule[采购计划]
    MaterialPurchaseSchedule --> MaterialPurchaseContract[采购合同]
```

### 2.3 依赖明细

| 方向 | 模块 | 内容 | 调用方式/触发时机 |
|------|------|------|------------------|
| 上游 | BulkOrder | 订单信息、SKU 信息 | 注入 Repository |
| 上游 | Material | 物料主数据 | 注入 Repository |
| 下游 | MaterialRequest | 物料需求 | 手动触发生成 |
| 下游 | MaterialPurchaseSchedule | 采购计划 | 手动触发生成 |

---

## 3. 领域模型设计

### 3.1 实体设计

#### VasBom（VAS 物料清单）

**设计说明**：处理固定采购数量的随单物料需求，与 BulkBOM 独立，支持分包管理和需求跟踪。

```java
@Entity
@Table(name = "vas_bom")
public class VasBom extends AbstractDomainRoot {
    
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private VasBomStatus status = VasBomStatus.DRAFT;
    
    @Column(name = "is_purchased", columnDefinition = "boolean default false")
    private Boolean isPurchased = false;
    
    @Column(name = "remark")
    private String remark;
    
    @OneToMany(mappedBy = "vasBom", cascade = CascadeType.ALL)
    private List<VasBomItem> items = new ArrayList<>();
    
    public void confirm() {
        AssertionUtils.must(this.status == VasBomStatus.DRAFT, "只有草稿状态才能确认");
        this.status = VasBomStatus.CONFIRMED;
    }
    
    public void revoke() {
        AssertionUtils.must(this.status == VasBomStatus.CONFIRMED, "只有已确认状态才能撤销");
        AssertionUtils.must(!this.isPurchased, "已采购状态不能撤销");
        this.status = VasBomStatus.DRAFT;
    }
}
```

#### VasBomItem（VAS 物料需求行）

**设计说明**：存储固定采购数量的物料需求，支持分包标识和订单 SKU 关联。

```java
@Entity
@Table(name = "vas_bom_item")
public class VasBomItem extends AbstractDomainRoot {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_item_id")
    private BulkOrderItem bulkOrderItem;
    
    @Column(name = "package_code", length = 20)
    private String packageCode;
    
    @Column(name = "quantity", precision = 19, scale = 4)
    private BigDecimal quantity = BigDecimal.ZERO;
    
    @Column(name = "remark")
    private String remark;
}
```

#### MaterialRequest（物料需求 - 扩展）

**设计说明**：复用现有物料需求实体，添加 VAS BOM 关联字段。

```java
@Entity
@Table(name = "material_request")
public class MaterialRequest extends AbstractDomainRoot {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_bom_id")
    private BulkBom bulkBom;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;
    
    public boolean isVasScenario() {
        return vasBomItem != null;
    }
    
    @PrePersist
    @PreUpdate
    public void tidy() {
        if (isVasScenario() && bulkBom != null) {
            throw new IllegalStateException("VAS 场景与大货场景不能同时存在");
        }
    }
}
```

#### MaterialPurchaseSchedule（采购计划 - 扩展）

**设计说明**：复用现有采购计划实体，添加 VAS BOM 关联字段。

```java
@Entity
@Table(name = "material_purchase_schedule")
public class MaterialPurchaseSchedule extends AbstractDomainRoot {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaterialRequest request;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;
}
```

### 3.2 状态设计

**状态流转图**：

```
[草稿] --确认--> [已确认]
[已确认] --撤销--> [草稿]
```

**状态明细表**：

| 状态值 | 含义 | 可执行操作 | 说明 |
|--------|------|------------|------|
| DRAFT | 草稿 | 编辑、删除、确认 | VAS BOM 创建后的初始状态 |
| CONFIRMED | 已确认 | 生成物料需求、撤销 | 已确认，可以生成物料需求 |

**流转规则表**：

| 动作 | 前置状态 | 目标状态 | 业务规则 |
|------|----------|----------|----------|
| 确认 | DRAFT | CONFIRMED | 无 |
| 撤销 | CONFIRMED | DRAFT | 未采购状态才能撤销 |

**采购状态**：使用独立的 `isPurchased` 字段，与状态枚举分离，参考 BulkShipment#isSettled 模式。

### 3.3 业务规则

| 规则名称 | 规则描述 | 校验时机 | 实现位置 |
|----------|----------|----------|----------|
| 订单唯一性 | 一个订单只能有一个 VAS BOM | 创建时 | Service |
| 订单关联 | VAS BOM 必须关联订单 | 创建时 | Service |
| SKU 关联 | 物料需求行必须关联订单 SKU | 创建/编辑时 | Service |
| 物料选择 | 物料需求行必须从物料主数据选择 | 创建/编辑时 | Service |
| 数量必填 | 物料需求行的数量必须大于 0 | 创建/编辑时 | Service |
| 草稿可编辑 | 仅草稿状态可编辑物料需求行 | 编辑时 | Service |
| 草稿可删除 | 仅草稿状态可删除 VAS BOM | 删除时 | Service |
| 草稿可确认 | 仅草稿状态可确认 | 确认时 | 实体 |
| 已确认可撤销 | 已确认状态可撤销，未采购状态可撤销 | 撤销时 | 实体 |
| 已确认可生成需求 | 已确认状态可生成物料需求 | 生成需求时 | Service |
| 采购状态判断 | 所有物料需求都已采购完成时，标记为已采购 | 收料时 | Manager |

### 3.4 接口设计

| API 端点 | 方法 | 作用 |
|----------|------|------|
| /api/vasBom.create | POST | 创建 VAS BOM |
| /api/vasBom.update | POST | 更新 VAS BOM |
| /api/vasBom.delete | POST | 删除 VAS BOM |
| /api/vasBom.getById | GET | 根据 ID 获取 VAS BOM |
| /api/vasBom.query | GET | 分页查询 VAS BOM |
| /api/vasBom.confirm | POST | 确认 VAS BOM |
| /api/vasBom.revoke | POST | 撤销 VAS BOM |
| /api/vasBom.generateMaterialRequest | POST | 生成物料需求 |
| /api/vasBom.listMaterialRequests | GET | 查询物料需求列表 |

---

## 4. 待确认事项

| 事项 | 影响范围 | 状态 | 决策 |
|------|----------|------|------|
| 是否需要记录物料需求的变更历史 | 变更跟踪功能 | □ 待确认 | 暂不实现，后续根据需求添加 |
| 是否需要支持物料调拨 | 采购进度跟踪 | □ 待确认 | 暂不实现，后续根据需求添加 |

---

## 5. 实施步骤

### Step 1：数据模型调整

- [ ] 创建 VasBom 实体
- [ ] 创建 VasBomItem 实体
- [ ] 创建 VasBomStatus 枚举
- [ ] 扩展 MaterialRequest 实体（添加 vasBomItem 字段）
- [ ] 扩展 MaterialPurchaseSchedule 实体（添加 vasBomItem 字段）
- [ ] 创建 VasBomRepository
- [ ] 创建 VasBomItemRepository

**对应技能**：`backend-development`

### Step 2：应用层逻辑调整

- [ ] 创建 VasBomService
- [ ] 创建 VasBomController
- [ ] 创建 VasBomConverter
- [ ] 创建 VasBomDto、VasBomItemDto
- [ ] 创建 VasBomQuery
- [ ] 实现业务规则校验逻辑
- [ ] 实现生成物料需求逻辑
- [ ] 实现采购状态判断逻辑

**对应技能**：`backend-development`

### Step 3：前端UI适配调整

- [ ] 创建 VasBom 列表页
- [ ] 创建 VasBom 新增/编辑表单
- [ ] 创建 VasBomItem 编辑组件
- [ ] 实现字段校验规则
- [ ] 实现状态操作按钮（确认、撤销）
- [ ] 实现生成物料需求按钮

**对应技能**：`frontend-development`

### Step 4：集成与验收

- [ ] 完成与 BulkOrder 的集成
- [ ] 完成与 MaterialRequest 的集成
- [ ] 完成与 MaterialPurchaseSchedule 的集成
- [ ] 端到端测试验证

### Step 5：代码Review与整改

- [ ] 运行 lint 和类型检查
- [ ] 代码Review
- [ ] 完成整改项

**对应技能**：`review`
