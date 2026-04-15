# VAS BOM（随单物料）设计方案

---

## 1. 需求背景

### 1.1 背景

客户会发来一种 VAS（Value Added Service）物料清单，是根据订单 SKU 说明要使用多少纸箱、多少吊牌等随单物料。它们的特点是不像 BulkBOM 那样根据单耗 × SKU 数量得出物料需求，而是固定的采购数量。

例如：A 订单 36s SKU 需要 3 个纸箱，200 个吊牌（吊牌印刷"xxx价格"）。而且客户会经常变更这些 VAS 随单物料。

### 1.2 目标

- 支持固定采购数量的随单物料需求管理
- 支持需求变更跟踪和采购进度跟踪
- 与 BulkBOM 分开不同业务线，独立管理

### 1.3 范围

**做什么**：
- 创建和管理 VAS BOM（随单物料清单）
- 生成物料需求，复用现有采购链路
- 跟踪采购进度

**不做什么**：
- 不处理根据单耗计算的物料需求（由 BulkBOM 处理）
- 不处理生产物料需求（由 ProductionMaterialRequest 处理）

---

## 2. 业务上下文

### 2.1 模块定位

VAS BOM 属于**大货订单域**，与 BulkBom 平级，负责处理固定采购数量的随单物料需求。

**与 BulkBOM 的核心区别**：

| 维度 | BulkBOM | VAS BOM |
|------|---------|---------|
| 需求计算 | 单耗 × SKU 数量 | 固定数量（用户直接录入） |
| 关联粒度 | 客户 + 款式 + 多订单 | 客户 + 款式 + 单订单 |
| 变更频率 | 相对稳定 | 频繁变更 |
| 物料需求 | 按 (订单 + 物料) 汇总 | 一对一（每个 Item 对应一个 Request） |

### 2.2 业务流程

```
订单下达 → VAS BOM 创建 → 确认 → 生成物料需求 → 生成采购计划 → 采购合同 → 收料
                ↑                              ↓
                └────── 变更重算 ←─────────────┘
```

### 2.3 数据流

```
VasBom
  └── VasBomItem (物料需求行)
        ├── material (物料)
        ├── bulkOrderItem (订单SKU)
        └── quantity (固定数量)
              ↓
        MaterialRequest (物料需求，按物料合并)
              ├── vasBom (聚合根)
              ├── material (物料)
              ├── demandQty = SUM(items.quantity)
              ├── purchaseQty (已采购数量)
              └── items: List<MaterialRequestItem>
                    ├── MaterialRequestItem 1 (VasBomItem A, SKU A, qty)
                    └── MaterialRequestItem 2 (VasBomItem B, SKU B, qty)
              ↓
        MaterialPurchaseSchedule (采购计划)
              ↓
        MaterialPurchaseContract (采购合同)
              ↓
        MaterialPurchaseReceipt (收料)
```

### 2.4 依赖明细

| 方向 | 模块 | 内容 | 调用方式 |
|------|------|------|----------|
| 上游 | BulkOrder | 订单信息、SKU 信息 | 注入 Repository |
| 上游 | Material | 物料主数据 | 注入 Repository |
| 下游 | MaterialRequest | 物料需求 | 按物料合并生成 |
| 下游 | MaterialPurchaseSchedule | 采购计划 | 复用现有流程 |

---

## 3. 领域模型设计

### 3.1 实体设计

#### VasBom（VAS 物料清单）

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

    @Column(name = "remark")
    private String remark;

    @OneToMany(mappedBy = "vasBom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VasBomItem> items = new ArrayList<>();

    public void submit() {
        this.status = VasBomStatus.EFFECTIVE;
    }

    public boolean isEffective() {
        return this.status == VasBomStatus.EFFECTIVE;
    }
}
```

#### VasBomItem（VAS 物料需求行）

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

    @Column(name = "quantity", precision = 19, scale = 4)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "is_purchased", columnDefinition = "boolean default false")
    private Boolean isPurchased = false;

    @Column(name = "remark")
    private String remark;

    public void updatePurchasedQty(BigDecimal purchasedQty) {
        this.isPurchased = purchasedQty != null 
            && purchasedQty.compareTo(this.quantity) >= 0;
    }

    /**
     * 是否可以修改物料
     */
    public boolean canModifyMaterial() {
        return !Boolean.TRUE.equals(this.isPurchased);
    }

    /**
     * 是否可以删除
     */
    public boolean canDelete() {
        return !Boolean.TRUE.equals(this.isPurchased);
    }
}
```

#### VasBomStatus（状态枚举）

```java
public enum VasBomStatus implements DomainEnum {
    DRAFT,      // 草稿
    EFFECTIVE   // 已生效
}
```

#### MaterialRequest（物料需求 - 扩展）

```java
@Entity
@Table(name = "material_request")
public class MaterialRequest extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_bom_id")
    private BulkBom bulkBom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_material_id")
    private BulkMaterial bulkMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    @Embedded
    private MaterialRequestQuantity quantity = MaterialRequestQuantity.empty();

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequestItem> items = new ArrayList<>();

    @Column(name = "is_completed", columnDefinition = "boolean default false")
    private Boolean isCompleted = false;

    public boolean isVasScenario() {
        return vasBom != null;
    }
}
```

#### MaterialRequestItem（物料需求明细 - 扩展）

```java
@Entity
@Table(name = "material_request_item")
public class MaterialRequestItem {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id")
    private MaterialRequest plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;

    @Column(name = "demand_qty")
    private BigDecimal demandQty = BigDecimal.ZERO;

    public static MaterialRequestItem create(VasBomItem vasBomItem) {
        var item = new MaterialRequestItem();
        item.material = vasBomItem.getMaterial();
        item.vasBomItem = vasBomItem;
        item.demandQty = vasBomItem.getQuantity();
        return item;
    }
}
```

### 3.2 关系说明

**VasBomItem 与 MaterialRequest 是多对一关系（按物料合并）**：

| VasBomItem | MaterialRequest | MaterialRequestItem |
|------------|-----------------|---------------------|
| 多个物料需求行（相同物料） | 合并为一个物料需求 | 每个 VasBomItem 对应一个明细 |
| quantity | demandQty = SUM(items.quantity) | demandQty = VasBomItem.quantity |
| isPurchased | isCompleted | 从 plan.purchaseQty 计算 |

**合并维度**：按 `(vasBom + material)` 合并，相同物料的 VasBomItem 合并到同一个 MaterialRequest。

**设计理由**：
1. 与 BulkBOM 合并模式一致，便于采购集中管理
2. 通过 MaterialRequestItem 保留明细，可追踪每个 VasBomItem 的采购进度
3. 相同物料合并后，采购合同更简洁

### 3.3 状态设计

**状态流转图**：

```
[草稿 DRAFT] --提交--> [已生效 EFFECTIVE]
```

**VasBom 状态规则表**：

| 操作 | DRAFT | EFFECTIVE |
|------|-------|-----------|
| 编辑基本信息 | ✅ | ❌ |
| 编辑物料行 | ✅ | ❌ |
| 删除物料行 | ✅ | ❌ |
| 删除 VAS BOM | ✅ | ❌ |
| 提交生效 | ✅ | ❌ |
| 计算物料需求 | ❌ | ✅ |

**VasBomItem 修改规则表**：

| 操作 | 未采购 (isPurchased=false) | 已采购 (isPurchased=true) |
|------|---------------------------|--------------------------|
| 修改物料 | ✅ | ❌ |
| 修改数量 | ✅ | ✅（重算需求） |
| 删除 | ✅ | ❌ |

**采购状态判断逻辑**：
- `VasBomItem.isPurchased` = 已采购数量 >= 计划数量（由 PurchaseManager 同步）

### 3.4 业务规则

**基本校验规则**：

| 规则名称 | 规则描述 | 校验时机 | 实现位置 |
|----------|----------|----------|----------|
| 订单唯一性 | 一个订单只能有一个 VAS BOM | 创建时 | Service |
| 订单关联 | VAS BOM 必须关联订单 | 创建时 | Service |
| 物料必填 | 物料需求行必须关联物料主数据 | 保存时 | Service |
| 数量必填 | 物料需求行的数量必须大于 0 | 保存时 | Service |

**物料需求计算规则**：

| 规则名称 | 规则描述 |
|----------|----------|
| 计算前置条件 | VAS BOM 必须为已生效状态 |
| 触发方式 | 人工点击"计算物料需求"按钮，不自动触发 |
| 合并策略 | 相同物料的 VasBomItem 合并到同一个 MaterialRequest |
| 明细保留 | 每个 VasBomItem 对应一个 MaterialRequestItem |
| 需求数量 | demandQty = SUM(VasBomItem.quantity) |
| 清理策略 | 不存在的物料自动清理对应的 MaterialRequest |
| 生产需求 | 不计算（VAS 物料不参与生产发料） |

**物料修改限制规则**：

| 规则名称 | 规则描述 | 实现位置 |
|----------|----------|----------|
| 已采购不可改物料 | isPurchased=true 时不允许修改物料字段 | VasBomItem.canModifyMaterial() |
| 已采购不可删除 | isPurchased=true 时不允许删除物料行 | VasBomItem.canDelete() |
| 数量修改允许 | 始终允许修改数量，修改后需重新计算需求 | Service |

**采购状态同步规则**：

| 规则名称 | 规则描述 | 实现位置 |
|----------|----------|----------|
| 采购完成同步 | MaterialRequest.isCompleted=true 时同步到 VasBomItem | PurchaseManager |

### 3.5 接口设计

| API 端点 | 方法 | 作用 |
|----------|------|------|
| /api/vasBom.create | POST | 创建 VAS BOM |
| /api/vasBom.update | POST | 更新 VAS BOM 基本信息 |
| /api/vasBom.delete | POST | 删除 VAS BOM（仅草稿） |
| /api/vasBom.getById | GET | 获取 VAS BOM 详情 |
| /api/vasBom.query | GET | 分页查询 VAS BOM |
| /api/vasBom.submit | POST | 提交生效 VAS BOM |
| /api/vasBom.saveItems | POST | 保存物料需求行 |
| /api/vasBom.calculateMaterialRequest | POST | 生成物料需求 |
| /api/vasBom.listMaterialRequests | GET | 查询物料需求列表 |

---

## 4. 核心逻辑设计

### 4.1 物料需求生成逻辑

**扩展 MaterialCalculator，新增 VAS 场景计算方法**：

```java
@Component
public class MaterialCalculator {

    // ==================== VAS 采购物料需求计算 ====================

    /**
     * 计算 VAS 物料需求（基于 VAS BOM）
     * <p>
     * 触发场景：VAS BOM 生效后，人工触发计算。
     * 合并策略：按物料合并，相同物料的 VasBomItem 合并到同一个 MaterialRequest。
     * </p>
     *
     * @param vasBom VAS 物料清单
     * @return 计算结果
     */
    public PurchaseDemandResult calculatePurchaseDemand(VasBom vasBom) {
        // 1. 获取现有需求
        var existingRequests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
        var existingMap = existingRequests.stream()
            .collect(Collectors.toMap(r -> r.getMaterial().getId(), r -> r));

        // 2. 按 VasBomItem 的物料分组
        var itemGroups = vasBom.getItems().stream()
            .collect(Collectors.groupingBy(item -> item.getMaterial().getId()));

        // 3. 合并更新
        var savedRequests = new ArrayList<MaterialRequest>();
        var processedMaterialIds = new HashSet<Long>();

        for (var entry : itemGroups.entrySet()) {
            var materialId = entry.getKey();
            var vasBomItems = entry.getValue();
            processedMaterialIds.add(materialId);

            var requestItems = vasBomItems.stream()
                .map(MaterialRequestItem::create)
                .toList();

            var existing = existingMap.get(materialId);
            if (existing != null) {
                existing.setItems(requestItems);
                savedRequests.add(materialRequestRepository.save(existing));
            } else {
                var request = createPurchaseRequest(vasBom, requestItems);
                savedRequests.add(materialRequestRepository.save(request));
            }
        }

        // 4. 清理无效需求
        var removedCount = 0;
        for (var existing : existingRequests) {
            if (!processedMaterialIds.contains(existing.getMaterial().getId())) {
                removePurchaseRequest(existing);
                removedCount++;
            }
        }

        return new PurchaseDemandResult(savedRequests, removedCount);
    }

    /**
     * 删除 VAS 物料需求
     */
    public int removePurchaseDemand(VasBom vasBom) {
        var requests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
        for (var request : requests) {
            removePurchaseRequest(request);
        }
        return requests.size();
    }

    private MaterialRequest createPurchaseRequest(VasBom vasBom, List<MaterialRequestItem> items) {
        var material = items.get(0).getMaterial();
        var request = new MaterialRequest();
        request.setVasBom(vasBom);
        request.setMaterial(material);
        request.setSupplier(material.getSupplier());
        request.setBulkOrder(vasBom.getBulkOrder());
        request.setCustomer(vasBom.getCustomer());
        request.setStyle(vasBom.getStyle());
        request.setItems(items);
        return request;
    }
}
```

**VasBomService 调用入口**：

```java
@Service
public class VasBomService {

    private final MaterialCalculator materialCalculator;

    /**
     * 计算物料需求（人工触发）
     * <p>
     * 前置条件：VAS BOM 必须为已确认状态
     * 计算内容：采购需求（按物料合并），不计算生产需求
     * </p>
     */
    @Transactional
    public List<MaterialRequest> calculateMaterialRequest(Long vasBomId) {
        var vasBom = vasBomRepository.require(vasBomId);
        
        // 校验状态：只有已生效状态才能计算
        AssertionUtils.must(vasBom.isEffective(), "只有已生效状态才能计算物料需求");
        
        var result = materialCalculator.calculatePurchaseDemand(vasBom);
        return result.savedRequests();
    }
}
```

### 4.2 采购状态同步逻辑

**扩展现有 PurchaseManager**，在采购完成/待定方法中增加 VAS 场景处理：

```java
@Component
public class PurchaseManager {

    private void completePurchase(MaterialRequest request) {
        request.completePurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var hasUnCompleted = materialRequestRepository.existsByBulkMaterial_IdAndIsCompleted(
                request.getBulkMaterial().getId(), false);
            if (!hasUnCompleted) {
                var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
                bomMaterial.setProgress(BulkMaterialProgress.COMPLETED);
                bulkMaterialRepository.save(bomMaterial);
            }
        }
        if (request.getBulkBom() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBom());
        }
        
        if (request.isVasScenario()) {
            refreshVasBomPurchaseProgress(request);
        }
    }

    private void pendingPurchase(MaterialRequest request) {
        request.pendingPurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
            var purchaseCount = materialPurchaseScheduleRepository.countByBulkMaterial_Id(bomMaterial.getId());
            if (purchaseCount > 0) {
                bomMaterial.setProgress(BulkMaterialProgress.ONGOING);
            } else {
                bomMaterial.setProgress(BulkMaterialProgress.PENDING);
            }
            bulkMaterialRepository.save(bomMaterial);
        }
        if (request.getBulkBom() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBom());
        }
        
        if (request.isVasScenario()) {
            refreshVasBomPurchaseProgress(request);
        }
    }

    private void refreshVasBomPurchaseProgress(MaterialRequest request) {
        // 更新 VasBomItem 的采购状态
        for (var item : request.getItems()) {
            var vasBomItem = item.getVasBomItem();
            if (vasBomItem != null) {
                vasBomItem.updatePurchasedQty(request.getQuantity().getPurchaseQty());
                vasBomItemRepository.save(vasBomItem);
            }
        }
    }
}
```

**触发时机**：
- 采购合同生效时（PurchaseManager.syncContractSchedules）
- 收料单确认时

### 4.3 变更处理逻辑

**场景 1：用户修改 VasBomItem 物料**

```java
@Service
public class VasBomService {

    @Transactional
    public void updateItemMaterial(Long itemId, Material newMaterial) {
        var item = vasBomItemRepository.require(itemId);
        
        // 校验：已采购不允许修改物料
        AssertionUtils.must(item.canModifyMaterial(), "已采购的物料不允许修改");
        
        item.setMaterial(newMaterial);
        vasBomItemRepository.save(item);
    }
}
```

**场景 2：用户修改 VasBomItem.quantity**

```java
@Service
public class VasBomService {

    @Transactional
    public void updateItemQuantity(Long itemId, BigDecimal newQuantity) {
        var item = vasBomItemRepository.require(itemId);
        var vasBom = item.getVasBom();
        
        item.setQuantity(newQuantity);
        vasBomItemRepository.save(item);

        if (vasBom.isEffective()) {
            // 重新计算物料需求（合并模式需要重新汇总）
            calculateMaterialRequest(vasBom.getId());
        }
    }
}
```

**场景 3：用户删除 VasBomItem**

```java
@Service
public class VasBomService {

    @Transactional
    public void removeItem(Long itemId) {
        var item = vasBomItemRepository.require(itemId);
        
        // 校验：已采购不允许删除
        AssertionUtils.must(item.canDelete(), "已采购的物料不允许删除");
        
        var vasBom = item.getVasBom();

        vasBom.getItems().remove(item);
        vasBomItemRepository.delete(item);

        if (vasBom.isEffective()) {
            // 重新计算物料需求
            calculateMaterialRequest(vasBom.getId());
        }
    }
}
```

### 4.4 设计决策说明

**为什么不使用 mrpDirty 标记**：

BulkBom 使用 `mrpDirty` 标记来判断是否需要重算物料需求，原因是 BulkBom 关联多个订单，变更复杂。VAS BOM 场景简化：

1. VAS BOM 只关联单个订单
2. 物料需求是一对一关系，重算逻辑简单
3. 变更频率高，每次变更直接重算更直观

因此 VAS BOM 不需要 dirty 标记机制，变更后直接触发需求更新即可。

---

## 5. 待确认事项

| 事项 | 影响范围 | 状态 | 决策 |
|------|----------|------|------|
| 是否需要记录物料需求的变更历史 | 变更跟踪功能 | ☑ 已确认 | 暂不实现 |
| 是否需要支持物料调拨 | 采购进度跟踪 | ☑ 已确认 | 暂不实现 |

---

## 6. 实施步骤

### Step 1：数据模型调整

- [ ] 创建 VasBom 实体
- [ ] 创建 VasBomItem 实体（含 isPurchased 字段）
- [ ] 创建 VasBomStatus 枚举
- [ ] 扩展 MaterialRequest 实体（添加 vasBom 字段）
- [ ] 扩展 MaterialRequestItem 实体（添加 vasBomItem 字段）
- [ ] 创建 VasBomRepository
- [ ] 创建 VasBomItemRepository
- [ ] MaterialRequestRepository 添加 findByVasBom_Id 方法

### Step 2：应用层逻辑调整

- [ ] 创建 VasBomService
- [ ] 创建 VasBomController
- [ ] 创建 VasBomConverter
- [ ] 创建 VasBomDto、VasBomItemDto
- [ ] 创建 VasBomQuery
- [ ] 实现业务规则校验逻辑
- [ ] 实现生成物料需求逻辑（按物料合并）
- [ ] 扩展 PurchaseManager（添加 refreshVasBomPurchaseProgress 方法）
- [ ] 在 PurchaseManager.completePurchase/pendingPurchase 中集成 VAS 场景

### Step 3：前端UI适配调整

- [ ] 创建 VasBom 列表页
- [ ] 创建 VasBom 新增/编辑表单
- [ ] 创建 VasBomItem 编辑组件
- [ ] 实现字段校验规则
- [ ] 实现状态操作按钮（确认、撤销）
- [ ] 实现生成物料需求按钮
- [ ] 实现采购进度展示（计划数量 vs 已采购数量）

### Step 4：集成与验收

- [ ] 完成与 BulkOrder 的集成
- [ ] 完成与 MaterialRequest 的集成（按物料合并验证）
- [ ] 完成与 MaterialPurchaseSchedule 的集成
- [ ] 完成采购状态同步逻辑验证
- [ ] 端到端测试验证

### Step 5：代码Review与整改

- [ ] 运行 lint 和类型检查
- [ ] 代码Review
- [ ] 完成整改项
