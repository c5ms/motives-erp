# VAS 物料清单 设计方案

智普 官网coding plan 5.1 套餐

> **简化规则**：
> - 无复杂状态流转（仅 DRAFT / EFFECTIVE 两态）→ 状态设计简化
> - 无上下游事件交互 → 依赖图简化为文字描述
> - 有新增接口 → 包含接口设计

---

## 1. 需求背景

### 1.1 背景

部分客户（经销商）会发送 VAS（Value-Added Service）随单物料清单，包含纸箱、吊牌等随单物料。与 BulkBOM 通过「单耗 × SKU数量」计算需求不同，VAS 物料是客户直接给定的固定采购数量，且具备以下业务特征：

- 客户指定订单 SKU 的打包要求（分包到 A包、B包，每个包是一个送货单元）
- 客户频繁变更（今天送A门店、明天送B门店）
- 需要跟踪计划需求数量 vs 已采购数量

当前系统只有 BulkBOM 通过消耗率计算物料需求，无法满足固定数量 + 分包管理的场景。

### 1.2 目标

- 支持 VAS 随单物料的固定数量管理（与 BulkBOM 分开不同业务线）
- 支持包装分组标识（A包/B包，理解为送货单元）
- 支持频繁变更，实时跟踪计划需求与已采购数量
- 走完整采购流程（采购安排 → 合同 → 收料）

### 1.3 范围

**做什么**：
- 新建 VasBom 模块（与 BulkBom 平级独立）
- VasBom 关联客户+款式+订单，管理 VAS 物料行
- 物料行支持包装编号、固定计划数量
- 生成 MaterialRequest 并复用现有采购链路

**不做什么**：
- 不做消耗率计算（与 BulkBOM 的核心区别）
- 不做包装的独立实体管理（MVP 阶段 packageCode 为字符串标识）
- 不做独立的采购流程（复用现有 MaterialPurchaseSchedule → 合同 → 收料）

---

## 2. 业务上下文

### 2.1 模块定位

VasBom 是与 BulkBom 平级的物料清单单据，客户+款式维度，管理 VAS 随单物料的固定数量需求和采购跟踪。与 BulkBom 的核心区别：不做消耗率计算，用户直接录入固定数量。

### 2.2 上下游依赖

```
BulkOrder → VasBom(关联订单) → VasBomItem(物料行)
                                     ↓
                              MaterialRequest（物料需求）
                                     ↓
                          MaterialPurchaseSchedule（采购安排）
                                     ↓
                          MaterialPurchaseContract（采购合同）
                                     ↓
                          MaterialPurchaseReceipt（收料）
```

### 2.3 依赖明细

| 方向 | 模块 | 内容 | 调用方式/触发时机 |
|------|------|------|------------------|
| 上游 | BulkOrder | 关联订单，选择订单 SKU | VasBomItem 引用 BulkOrder/BulkOrderItem |
| 上游 | Material | 物料主数据 | VasBomItem 引用 Material |
| 上游 | Customer/Style | 客户、款式 | VasBom 直接引用 |
| 下游 | MaterialRequest | 物料需求（计划数量、已采购数量跟踪） | VasBom 提交/变更时生成 |
| 下游 | MaterialPurchaseSchedule | 采购安排 | 从 MaterialRequest 生成，复用现有流程 |

---

## 3. 领域模型设计

### 3.1 实体设计

#### VasBom（VAS 物料清单）

**设计说明**：VAS 物料清单根实体，客户+款式维度，与 BulkBom 平级。管理关联订单和物料行，支持生效后编辑。

```java
@Entity
@Table(name = "vas_bom")
public class VasBom extends AbstractDomainRoot {

    // 单据编号（系统生成）
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 状态：DRAFT / EFFECTIVE（生效后仍可编辑物料行）
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private VasBomStatus status = VasBomStatus.DRAFT;

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 物料行
    @OneToMany(mappedBy = "vasBom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VasBomItem> items = new ArrayList<>();

    // 提交生效
    public void submit() {
        this.status = VasBomStatus.EFFECTIVE;
    }

    public boolean isEffective() {
        return this.status == VasBomStatus.EFFECTIVE;
    }

    // 创建物料行
    public VasBomItem createItem() {
        var item = new VasBomItem();
        item.setVasBom(this);
        this.items.add(item);
        return item;
    }
}
```

#### VasBomItem（VAS 物料行）

**设计说明**：VAS 物料清单的核心行项目，每行代表一个「订单SKU + 包装编号 + 物料 + 固定数量」的组合。用户直接录入固定计划数量，不做消耗率计算。

```java
@Entity
@Table(name = "vas_bom_item")
public class VasBomItem extends AbstractDomainRoot {

    // 所属 VasBom
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    // 关联大货订单（从已关联订单中选择）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 关联订单 SKU（可选，粒度到 SKU 级别）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_item_id")
    private BulkOrderItem bulkOrderItem;

    // 包装编号（如 A、B、C，标识送货单元，MVP 阶段为自由字符串）
    @Column(name = "package_code", length = 50)
    private String packageCode;

    // 物料主数据（必须关联系统物料）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 计划需求数量（固定，用户直接录入）
    @Column(name = "plan_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal planQty;

    // 备注（如 "吊牌印刷xxx价格"）
    @Column(name = "remark", length = 500)
    private String remark;
}
```

#### VasBomStatus（VAS 物料清单状态）

**设计说明**：VAS 物料清单只有两个状态，与 BulkBom 不同的是生效后仍可编辑。

```java
public enum VasBomStatus implements DomainEnum {
    DRAFT,      // 草稿：可编辑基本信息、关联订单、物料行
    EFFECTIVE   // 已生效：可修改物料行（频繁变更场景），不可改客户/款式
}
```

---

#### 对现有实体的修改

**MaterialRequest** — 增加 VAS 来源引用：

```java
// 新增：VAS BOM 来源（与 bulkBom/bulkMaterial 互斥，二选一）
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "vas_bom_id")
private VasBom vasBom;
```

**MaterialRequestItem** — 增加 VasBomItem 引用：

```java
// 新增：VAS 物料行来源
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "vas_bom_item_id")
private VasBomItem vasBomItem;
```

**BulkOrder** — 增加 VasBom 关联：

```java
// 新增：VAS 物料清单（与大货物料清单独立，可同时关联）
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "vas_bom_id")
private VasBom vasBom;
```

---

### 3.2 状态设计

**状态流转图**：

```
[草稿] --提交--> [已生效]
```

**说明**：VAS 物料清单状态简单，只有草稿和已生效。与 BulkBom 的区别在于生效后物料行仍可编辑（支持频繁变更场景）。

### 3.3 业务规则

| 规则名称 | 规则描述 | 校验时机 | 实现位置 |
|----------|----------|----------|----------|
| 固定数量 | planQty 由用户直接录入，不做消耗率计算 | 保存时 | VasBomService |
| 需求计算 | 按 VasBom + Material 分组汇总 planQty，生成 MaterialRequest.demandQty | 提交/变更时 | VasBomService |
| 生效后可编辑 | EFFECTIVE 状态仍可增删物料行和修改 planQty，系统自动重算需求 | 编辑时 | VasBomService |
| 已采购数量保护 | planQty 减少时，若已采购数量 > 新 planQty，需提示警告 | 修改时 | VasBomService |
| 订单关联 | 先添加订单到 VasBom，物料行中从已关联订单选择 SKU | 保存时 | VasBomService |
| 删除校验 | 已有采购安排的 VasBom 不可删除；有采购安排的物料行不可直接删除 | 删除时 | VasBomService |
| 客户款式锁定 | 生效后不可修改客户和款式 | 保存时 | VasBomService |
| 物料必须关联主数据 | VasBomItem.material 不能为空 | 保存时 | VasBomService |

### 3.4 接口设计

| API 路由 | 方法 | 作用 |
|----------|------|------|
| `vasBom.save` | POST | 创建/保存 VasBom 基本信息 |
| `vasBom.query` | GET | 分页查询 VasBom 列表 |
| `vasBom.getById` | GET | 获取 VasBom 详情（含物料行） |
| `vasBom.delete` | POST | 删除 VasBom（仅草稿） |
| `vasBom.submit` | POST | 提交生效 |
| `vasBom.listAvailableOrders` | GET | 获取可关联的订单列表 |
| `vasBom.addOrders` | POST | 添加关联订单 |
| `vasBom.removeOrders` | POST | 移除关联订单 |
| `vasBom.listBoundOrders` | GET | 获取已关联订单 |
| `vasBom.saveItems` | POST | 批量保存物料行 |
| `vasBom.listMaterialRequest` | GET | 查看采购需求（物料需求跟踪） |
| `vasBom.calculateMaterialRequest` | POST | 计算/重算物料需求 |

---

## 4. 待确认事项

| 事项 | 影响范围 | 状态 | 决策 |
|------|----------|------|------|
| 一个 BulkOrder 是否可以同时关联 BulkBom 和 VasBom？ | BulkOrder 实体 | □ 待确认 | 预计可以（两个字段独立） |
| VasBom 是否需要支持撤销生效回到草稿？ | 状态流转 | □ 待确认 | MVP 不支持 |
| packageCode 是否需要预定义可选值（字典），还是自由输入？ | 前端 | □ 待确认 | MVP 自由输入 |
| 物料需求计算按 VasBom+Material 汇总，还是按 BulkOrder+Material 拆分？ | 需求生成策略 | □ 待确认 | 建议按 VasBom+Material 汇总 |
| MaterialRequest 的 vasBom/bulkBom 如何区分来源类型？ | MaterialRequest 查询 | □ 待确认 | 通过非空字段判断 |

---

## 5. 实施步骤

### Step 1：数据模型

> 创建 VasBom、VasBomItem、VasBomStatus；修改 MaterialRequest/MaterialRequestItem/BulkOrder

- [ ] 创建 `domain/vas/bom` 包结构
- [ ] 创建 VasBom 实体
- [ ] 创建 VasBomItem 实体
- [ ] 创建 VasBomStatus 枚举
- [ ] 创建 VasBomRepository、VasBomItemRepository
- [ ] MaterialRequest 增加 vasBom 字段
- [ ] MaterialRequestItem 增加 vasBomItem 字段
- [ ] BulkOrder 增加 vasBom 字段

**对应技能**：`backend-development`

### Step 2：后端应用层

> VasBomService（CRUD、订单关联、物料行管理、需求计算）

- [ ] 创建 VasBomDto、VasBomItemDto、VasBomQuery、VasBomAction
- [ ] 创建 VasBomConverter、VasBomItemConverter
- [ ] 创建 VasBomService（save、delete、submit、query、getById）
- [ ] 实现订单关联（addOrders、removeOrders、listAvailableOrders、listBoundOrders）
- [ ] 实现物料行管理（saveItems）
- [ ] 实现需求计算（calculateMaterialRequest）
- [ ] 创建 VasBomController

**对应技能**：`backend-development`

### Step 3：前端页面

> VasBom 列表页、详情页（订单关联 + 物料行编辑）、需求跟踪视图

- [ ] 创建 VasBom 列表页
- [ ] 创建 VasBom 详情页（基本信息 + 订单关联 + 物料行编辑）
- [ ] 实现物料行批量编辑（订单选择、包装编号、物料选择、计划数量）
- [ ] 实现物料需求跟踪视图（计划数量 vs 已采购数量）

**对应技能**：`frontend-development`

### Step 4：采购集成

> 确保从 MaterialRequest 到 PurchaseSchedule 的完整流程可用

- [ ] 验证 VAS 来源的 MaterialRequest 能正常生成 MaterialPurchaseSchedule
- [ ] 验证采购合同、收料流程可用
- [ ] 验证物料需求数量回写（purchaseQty 更新 → pendingQty 重算）

**对应技能**：`backend-development`

### Step 5：Review

- [ ] 运行编译检查
- [ ] 代码 Review
- [ ] 完成整改项

**对应技能**：`code-review`
