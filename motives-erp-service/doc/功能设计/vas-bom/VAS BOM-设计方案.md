# VAS BOM（随单物料）设计方案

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
        ├── packageCode (分包标识)
        └── quantity (固定数量)
              ↓
        MaterialRequest (物料需求，一对一)
              ├── demandQty = VasBomItem.quantity
              ├── purchaseQty (已采购数量)
              └── isCompleted (采购完成标记)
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
| 下游 | MaterialRequest | 物料需求 | VasBomItem 一对一生成 |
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

    @Column(name = "is_purchased", columnDefinition = "boolean default false")
    private Boolean isPurchased = false;

    @Column(name = "remark")
    private String remark;

    @OneToMany(mappedBy = "vasBom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VasBomItem> items = new ArrayList<>();

    public void confirm() {
        AssertionUtils.must(this.status == VasBomStatus.DRAFT, "只有草稿状态才能确认");
        AssertionUtils.must(!this.items.isEmpty(), "物料需求行不能为空");
        this.status = VasBomStatus.CONFIRMED;
    }

    public void revoke() {
        AssertionUtils.must(this.status == VasBomStatus.CONFIRMED, "只有已确认状态才能撤销");
        AssertionUtils.must(!this.isPurchased, "已采购状态不能撤销");
        this.status = VasBomStatus.DRAFT;
    }

    public boolean isConfirmed() {
        return this.status == VasBomStatus.CONFIRMED;
    }

    public void markPurchased() {
        this.isPurchased = this.items.stream().allMatch(VasBomItem::getIsPurchased);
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

    @Column(name = "package_code", length = 20)
    private String packageCode;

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
}
```

#### VasBomStatus（状态枚举）

```java
public enum VasBomStatus implements DomainEnum {
    DRAFT,      
    CONFIRMED   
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
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;

    @Embedded
    private MaterialRequestQuantity quantity = MaterialRequestQuantity.empty();

    @Column(name = "is_completed", columnDefinition = "boolean default false")
    private Boolean isCompleted = false;

    public boolean isVasScenario() {
        return vasBomItem != null;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (isVasScenario() && bulkBom != null) {
            throw new IllegalStateException("VAS 场景与大货场景不能同时存在");
        }
        if (isVasScenario() && bulkMaterial != null) {
            throw new IllegalStateException("VAS 场景与大货物料不能同时存在");
        }
    }

    public void syncToVasBomItem() {
        if (vasBomItem != null) {
            vasBomItem.updatePurchasedQty(this.quantity.getPurchaseQty());
        }
    }
}
```

#### MaterialPurchaseSchedule（采购计划 - 扩展）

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

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (request != null && request.isVasScenario()) {
            this.vasBomItem = request.getVasBomItem();
        }
    }
}
```

### 3.2 关系说明

**VasBomItem 与 MaterialRequest 是一对一关系**：

| VasBomItem | MaterialRequest |
|------------|-----------------|
| 一个物料需求行 | 对应一个物料需求 |
| quantity | demandQty |
| isPurchased | isCompleted |

**设计理由**：
1. VAS 场景是固定数量，不需要按订单 SKU 汇总
2. 一对一关系便于跟踪每个物料行的采购进度
3. 与 BulkBOM 的多对一关系区分开

### 3.3 状态设计

**状态流转图**：

```
[草稿 DRAFT] --确认--> [已确认 CONFIRMED]
[已确认 CONFIRMED] --撤销--> [草稿 DRAFT]
```

**状态明细表**：

| 状态值 | 含义 | 可执行操作 |
|--------|------|------------|
| DRAFT | 草稿 | 编辑基本信息、编辑物料行、删除、确认 |
| CONFIRMED | 已确认 | 生成物料需求、撤销（未采购时） |

**采购状态**：使用独立的 `isPurchased` 字段，与状态枚举分离。

**状态判断逻辑**：
- `VasBom.isPurchased` = 所有 Item 都已采购完成
- `VasBomItem.isPurchased` = 已采购数量 >= 计划数量

### 3.4 业务规则

| 规则名称 | 规则描述 | 校验时机 | 实现位置 |
|----------|----------|----------|----------|
| 订单唯一性 | 一个订单只能有一个 VAS BOM | 创建时 | Service |
| 订单关联 | VAS BOM 必须关联订单 | 创建时 | Service |
| 物料必填 | 物料需求行必须关联物料主数据 | 保存时 | Service |
| 数量必填 | 物料需求行的数量必须大于 0 | 保存时 | Service |
| 草稿可编辑 | 仅草稿状态可编辑 | 编辑时 | Service |
| 草稿可删除 | 仅草稿状态可删除 | 删除时 | Service |
| 确认校验 | 确认时物料行不能为空 | 确认时 | 实体 |
| 撤销校验 | 已采购状态不能撤销 | 撤销时 | 实体 |
| 采购状态同步 | 收料后同步更新 Item 和 BOM 的采购状态 | 收料时 | Manager |

### 3.5 接口设计

| API 端点 | 方法 | 作用 |
|----------|------|------|
| /api/vasBom.create | POST | 创建 VAS BOM |
| /api/vasBom.update | POST | 更新 VAS BOM 基本信息 |
| /api/vasBom.delete | POST | 删除 VAS BOM（仅草稿） |
| /api/vasBom.getById | GET | 获取 VAS BOM 详情 |
| /api/vasBom.query | GET | 分页查询 VAS BOM |
| /api/vasBom.confirm | POST | 确认 VAS BOM |
| /api/vasBom.revoke | POST | 撤销 VAS BOM |
| /api/vasBom.saveItems | POST | 保存物料需求行 |
| /api/vasBom.calculateMaterialRequest | POST | 生成物料需求 |
| /api/vasBom.listMaterialRequests | GET | 查询物料需求列表 |

---

## 4. 核心逻辑设计

### 4.1 物料需求生成逻辑

```java
@Service
public class VasBomService {

    @Transactional
    public List<MaterialRequest> calculateMaterialRequest(Long vasBomId) {
        var vasBom = vasBomRepository.require(vasBomId);
        AssertionUtils.must(vasBom.isConfirmed(), "只有已确认状态才能生成物料需求");

        var savedRequests = new ArrayList<MaterialRequest>();

        for (var item : vasBom.getItems()) {
            var requestOpt = materialRequestRepository.findByVasBomItem_Id(item.getId());
            
            MaterialRequest request;
            if (requestOpt.isPresent()) {
                request = requestOpt.get();
                var newQuantity = request.getQuantity().withDemandQty(item.getQuantity());
                request.setQuantity(newQuantity);
            } else {
                request = createMaterialRequest(item);
            }
            
            savedRequests.add(materialRequestRepository.save(request));
        }

        return savedRequests;
    }

    private MaterialRequest createMaterialRequest(VasBomItem item) {
        var request = new MaterialRequest();
        request.setVasBomItem(item);
        request.setMaterial(item.getMaterial());
        request.setSupplier(item.getMaterial().getSupplier());
        request.setBulkOrder(item.getVasBom().getBulkOrder());
        request.setCustomer(item.getVasBom().getCustomer());
        request.setStyle(item.getVasBom().getStyle());
        
        var quantity = MaterialRequestQuantity.empty();
        quantity.setDemandQty(item.getQuantity());
        request.setQuantity(quantity);
        
        return request;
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
        var item = request.getVasBomItem();
        item.updatePurchasedQty(request.getQuantity().getPurchaseQty());
        vasBomItemRepository.save(item);

        var vasBom = item.getVasBom();
        vasBom.markPurchased();
        vasBomRepository.save(vasBom);
    }
}
```

**触发时机**：
- 采购合同生效时（PurchaseManager.syncContractSchedules）
- 收料单确认时

### 4.3 变更处理逻辑

**场景 1：用户修改 VasBomItem.quantity**

```java
@Service
public class VasBomService {

    @Transactional
    public void updateItemQuantity(Long itemId, BigDecimal newQuantity) {
        var item = vasBomItemRepository.require(itemId);
        var oldQuantity = item.getQuantity();
        
        item.setQuantity(newQuantity);
        vasBomItemRepository.save(item);

        if (item.getVasBom().isConfirmed()) {
            var request = materialRequestRepository.requireByVasBomItem_Id(itemId);
            var newRequestQty = request.getQuantity().withDemandQty(newQuantity);
            request.setQuantity(newRequestQty);
            materialRequestRepository.save(request);

            if (newQuantity.compareTo(oldQuantity) < 0) {
                log.warn("VAS物料数量减少，可能需要调整采购计划: itemId={}, old={}, new={}", 
                    itemId, oldQuantity, newQuantity);
            }
        }
    }
}
```

**场景 2：用户删除 VasBomItem**

```java
@Service
public class VasBomService {

    @Transactional
    public void removeItem(Long itemId) {
        var item = vasBomItemRepository.require(itemId);
        var vasBom = item.getVasBom();
        
        AssertionUtils.must(vasBom.getStatus() == VasBomStatus.DRAFT, "只有草稿状态才能删除物料行");
        
        materialRequestRepository.findByVasBomItem_Id(itemId)
            .ifPresent(request -> {
                if (request.hasPurchaseAny()) {
                    request.clear();
                    materialRequestRepository.save(request);
                } else {
                    materialRequestRepository.delete(request);
                }
            });
        
        vasBom.getItems().remove(item);
        vasBomItemRepository.delete(item);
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
| packageCode 是否需要预定义可选值 | 前端输入 | ☑ 已确认 | MVP 自由输入 |

---

## 6. 实施步骤

### Step 1：数据模型调整

- [ ] 创建 VasBom 实体
- [ ] 创建 VasBomItem 实体（含 isPurchased 字段）
- [ ] 创建 VasBomStatus 枚举
- [ ] 扩展 MaterialRequest 实体（添加 vasBomItem 字段）
- [ ] 扩展 MaterialPurchaseSchedule 实体（添加 vasBomItem 字段）
- [ ] 创建 VasBomRepository
- [ ] 创建 VasBomItemRepository
- [ ] MaterialRequestRepository 添加 findByVasBomItem_Id 方法

### Step 2：应用层逻辑调整

- [ ] 创建 VasBomService
- [ ] 创建 VasBomController
- [ ] 创建 VasBomConverter
- [ ] 创建 VasBomDto、VasBomItemDto
- [ ] 创建 VasBomQuery
- [ ] 实现业务规则校验逻辑
- [ ] 实现生成物料需求逻辑（一对一关系）
- [ ] 扩展 PurchaseManager（添加 refreshVasBomPurchaseProgress 方法）
- [ ] 在 PurchaseManager.completePurchase/pendingPurchase 中集成 VAS 场景
- [ ] 实现 VasBomItem 删除时的 MaterialRequest 清理逻辑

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
- [ ] 完成与 MaterialRequest 的集成（一对一关系验证）
- [ ] 完成与 MaterialPurchaseSchedule 的集成
- [ ] 完成采购状态同步逻辑验证
- [ ] 端到端测试验证

### Step 5：代码Review与整改

- [ ] 运行 lint 和类型检查
- [ ] 代码Review
- [ ] 完成整改项
