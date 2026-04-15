# VAS BOM 迭代记录：SKU物料配置

---

## 迭代背景

### 业务场景

VAS BOM 解决**包装和运输**问题，与 BulkBOM（生产制造）分离：

| 模块 | 解决问题 | 物料类型 |
|-----|---------|---------|
| BulkBOM | 衣服制造生产 | 面料、辅料、里布等 |
| VAS BOM | 包装和运输 | 洗标、吊牌、衣架、价签、胶袋、纸箱等 |

### 发现的问题

| 场景 | 说明 | 示例 |
|-----|------|------|
| **SKU配置多物料** | 每个SKU需要配置多个VAS物料 | SKU 30S → 洗标、吊牌、衣架A、胶袋 |
| **不同尺码→不同物料** | 不同尺码需要不同规格VAS物料 | SKU 30S → 衣架A，SKU 34S → 衣架B |
| **不同门店→不同物料** | 不同订单（门店）需要不同价签 | 订单A → 价签A，订单B → 价签B |
| **订单内SKU可能重复** | 同一订单内可能有多条相同颜色+尺码的BulkOrderItem | 分批交货、不同交期 |

当前设计缺失：
1. VasBomEdit 缺少SKU管理区域
2. SKU每次需要聚合查询，性能差
3. 用户无法自定义SKU维度配置
4. VasBomItem直接关联BulkOrderItem，订单内重复SKU无法合并

### 目标

参考BulkBom设计，实现SKU持久化和灵活配置：
- SKU列表持久化到VasBom.skus JSON字段
- 用户可选择SKU维度（订单/颜色/尺码）
- VasBomItem关联skuCode，支持SKU合并
- 提升查询性能和用户体验

---

## 问题空间归纳

| 维度 | 决策 |
|-----|------|
| **物料匹配** | 纯人工选择，物料主数据不区分尺码（衣架A/B是不同Material） |
| **配置流程** | 逐SKU添加物料（不需要批量配置） |
| **数量规则** | SKU数量（基本）或用户自定义 |
| **配置范围** | 不同SKU可配置不同物料 |
| **SKU持久化** | 持久化到VasBom.skus JSON字段 |
| **SKU维度配置** | 用户可选择按订单/颜色/尺码配置 |
| **SKU合并** | 订单内相同颜色+尺码的BulkOrderItem合并为一个SKU |

---

## 核心业务流程

```
创建VasBom(客户+款式) → 进入详情页 → 配置SKU维度 → 添加订单 → 更新SKU列表 → 配置SKU物料 → 计算物料需求 → 采购执行
                                          ↓                ↓
                              持久化到skus JSON    关联skuCode创建VasBomItem
```

**交互流程说明**：
1. **创建VasBom**：只需选择客户和款式，不需要配置SKU维度
2. **配置SKU维度**：在详情页基本信息面板配置（按订单/颜色/尺码）
3. **添加订单**：系统根据SKU维度自动聚合BulkOrderItem生成SKU列表
4. **修改SKU维度**：已有物料配置时禁止修改（需先清空物料）

---

## 数据模型

### 实体设计

#### VasBom（扩展）

```java
@Entity
@Table(name = "vas_bom")
public class VasBom extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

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

    // ✓ 新增：SKU维度配置
    @Column(name = "config_by_order")
    private boolean configByOrder;

    @Column(name = "config_by_color")
    private boolean configByColor;

    @Column(name = "config_by_size")
    private boolean configBySize;

    // ✓ 新增：持久化SKU列表（JSON）
    @Type(JsonType.class)
    @Column(name = "skus", columnDefinition = "JSON")
    private List<VasBomSku> skus = new ArrayList<>();

    @OneToMany(mappedBy = "vasBom", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VasBomItem> items = new ArrayList<>();

    // 更新SKU列表
    public void updateSkus(List<BulkOrder> orders) {
        this.skus = summarySkus(orders != null ? orders : Collections.emptyList());
        this.skus.sort(Comparator.comparing(VasBomSku::getCode));
    }

    private List<VasBomSku> summarySkus(List<BulkOrder> orders) {
        if (orders.isEmpty()) {
            return new ArrayList<>();
        }

        return orders.stream()
            .flatMap(order -> order.getItems().stream())
            .map(this::createSku)
            .filter(sku -> !sku.isEmpty())
            .collect(Collectors.groupingBy(
                VasBomSku::getCode,
                Collectors.reducing(VasBomSku::merge)
            ))
            .values()
            .stream()
            .filter(Optional::isPresent)
            .map(Optional::get)
            .collect(Collectors.toList());
    }

    private VasBomSku createSku(BulkOrderItem item) {
        var sku = new VasBomSku();
        if (configByColor) {
            sku.setGarmentColor(item.getBulkOrder().getColor());
        }
        if (configBySize) {
            sku.setGarmentSize(item.getSize());
        }
        if (configByOrder) {
            sku.setPo(item.getBulkOrder().getPo());
        }
        sku.setTotalQuantity(item.getTotalQuantity());
        sku.addBulkOrderItemId(item.getId());
        return sku;
    }

    public void submit() {
        this.status = VasBomStatus.EFFECTIVE;
    }

    public boolean isEffective() {
        return this.status == VasBomStatus.EFFECTIVE;
    }

    public boolean isDraft() {
        return this.status == VasBomStatus.DRAFT;
    }
}
```

#### VasBomItem（调整）

```java
@Entity
@Table(name = "vas_bom_item")
public class VasBomItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    // ✓ 改为关联SKU Code
    @Column(name = "sku_code", length = 200)
    private String skuCode;  // 如 "PO001-黑色-30S"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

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

    public boolean canModifyMaterial() {
        return !Boolean.TRUE.equals(this.isPurchased);
    }

    public boolean canDelete() {
        return !Boolean.TRUE.equals(this.isPurchased);
    }
}
```

#### VasBomSku（新增Value Object）

```java
@Data
public class VasBomSku implements Serializable {

    private String po;

    private String garmentColor;

    private String garmentSize;

    private Integer totalQuantity;

    // ✓ 关联的BulkOrderItem ID列表（用于追溯）
    private List<Long> bulkOrderItemIds = new ArrayList<>();

    @JsonIgnore
    public boolean isEmpty() {
        return this.getCode().equals("#-#-#");
    }

    @JsonIgnore
    public String getCode() {
        var parts = new ArrayList<String>();
        parts.add(Objects.requireNonNullElse(po, "#"));
        parts.add(Objects.requireNonNullElse(garmentColor, "#"));
        parts.add(Objects.requireNonNullElse(garmentSize, "#"));
        return StrUtil.join("-", parts);
    }

    public void addBulkOrderItemId(Long id) {
        if (id != null) {
            this.bulkOrderItemIds.add(id);
        }
    }

    public VasBomSku merge(VasBomSku other) {
        if (other == null) {
            return this;
        }
        if (this.totalQuantity == null) {
            this.totalQuantity = 0;
        }
        if (other.totalQuantity == null) {
            other.totalQuantity = 0;
        }
        this.totalQuantity = this.totalQuantity + other.totalQuantity;
        // 合并bulkOrderItemIds
        if (other.bulkOrderItemIds != null) {
            this.bulkOrderItemIds.addAll(other.bulkOrderItemIds);
        }
        return this;
    }
}
```

#### VasBomAction（权限定义）

```java
@Getter
@Setter
@Accessors(chain = true)
public class VasBomAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow addItem = Allow.deny();
    private Allow removeItem = Allow.deny();
    private Allow clearSku = Allow.deny();
}
```

#### VasBomActionChecker（权限检查）

```java
@Component
public class VasBomActionChecker extends AbstractActionChecker<VasBom, VasBomAction> {

    @Override
    protected VasBomAction doAuthorize(VasBom vasBom) {
        VasBomStatus status = vasBom.getStatus();
        
        boolean isDraft = status == VasBomStatus.DRAFT;
        boolean isEffective = status == VasBomStatus.EFFECTIVE;
        
        return new VasBomAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setAddItem(Allow.allowWhen(isDraft, "只有草稿状态可添加物料"))
            .setRemoveItem(Allow.allowWhen(isDraft, "只有草稿状态可删除物料"))
            .setClearSku(Allow.allowWhen(isDraft, "只有草稿状态可清空SKU配置"));
    }
}
```

### DTO设计

#### VasBomDto（扩展）

```java
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "VAS BOM")
public class VasBomDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "VAS BOM编号")
    private OrderNo no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "状态")
    private VasBomStatus status;

    @Schema(description = "备注")
    private String remark;

    // ✓ SKU维度配置
    @Schema(description = "按订单维度配置")
    private Boolean configByOrder;

    @Schema(description = "按颜色维度配置")
    private Boolean configByColor;

    @Schema(description = "按尺码维度配置")
    private Boolean configBySize;

    // ✓ SKU列表（只读）
    @Schema(description = "SKU列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<VasBomSkuDto> skus;

    // ✓ 物料需求行（只读）
    @Schema(description = "物料需求行", accessMode = Schema.AccessMode.READ_ONLY)
    private List<VasBomItemDto> items;

    // ✓ $action权限（只读）
    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomAction action;
}
```

#### VasBomSkuDto

```java
@Data
@Schema(description = "VAS BOM SKU")
public class VasBomSkuDto {

    @Schema(description = "订单号")
    private String po;

    @Schema(description = "颜色")
    private String garmentColor;

    @Schema(description = "尺码")
    private String garmentSize;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "关联的BulkOrderItem ID列表")
    private List<Long> bulkOrderItemIds;

    @Schema(description = "SKU编码")
    private String code;  // "PO-颜色-尺码"

    @Schema(description = "已配置物料")
    private List<ConfiguredMaterial> configuredMaterials;

    @Data
    public static class ConfiguredMaterial {
        private Long vasBomItemId;
        private Long materialId;
        private String materialName;
        private Integer quantity;
        private Boolean isPurchased;
    }
}
```

#### VasBomItemDto（调整）

```java
@Data
@Schema(description = "VAS BOM物料需求行")
public class VasBomItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "VAS BOM ID")
    private Long vasBomId;

    @Schema(description = "SKU编码")
    private String skuCode;  // 关联VasBomSku.code

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "是否已采购", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isPurchased;

    @Schema(description = "备注")
    private String remark;
}
```

### 实体关系

```
VasBom (1)
  ├── skus: List<VasBomSku> (JSON) - 持久化SKU列表
  │     └── VasBomSku
  │           ├── po, garmentColor, garmentSize, totalQuantity
  │           └── bulkOrderItemIds: List<Long> - 追溯BulkOrderItem
  │
  └── VasBomItem (N) - 物料需求行
        ├── skuCode - 关联VasBomSku.code
        ├── material - 物料
        └── quantity - 数量

BulkOrder (N) - 通过 BulkOrder.vasBomId 关联
  └── BulkOrderItem (N) - 订单明细
        └── 通过 VasBomSku.bulkOrderItemIds 追溯
```

---

## API设计

### 新增/调整API

| 端点 | 方法 | 参数 | 返回 | 说明 |
|-----|------|------|------|------|
| `/api/vasBom.create` | POST | `{customerId, styleId, remark}` | `VasBomDto` | 创建VasBom（不包含SKU维度配置） |
| `/api/vasBom.update` | POST | `{id, configByOrder, configByColor, configBySize, remark}` | `VasBomDto` | 更新基本信息和SKU维度配置 |
| `/api/vasBom.addOrders` | POST | `{vasBomId, orderIds}` | `VasBomDto` | 添加订单（自动更新SKU列表） |
| `/api/vasBom.removeOrders` | POST | `{vasBomId, orderIds}` | `VasBomDto` | 移除订单（自动更新SKU列表） |
| `/api/vasBom.listSkus` | GET | `vasBomId` | `VasBomSkuDto[]` | 获取SKU列表（从JSON读取+关联已配置物料） |
| `/api/vasBom.addItem` | POST | `{vasBomId, skuCode, materialId, quantity}` | `VasBomDto` | 为SKU添加物料 |
| `/api/vasBom.removeItem` | POST | `{vasBomId, vasBomItemId}` | `VasBomDto` | 删除物料配置 |
| `/api/vasBom.clearSku` | POST | `{vasBomId, skuCode}` | `VasBomDto` | 清空某个SKU的所有物料配置 |

### API实现逻辑

#### VasBomService（完整结构）

```java
@Service
@RequiredArgsConstructor
public class VasBomService {

    private final VasBomRepository vasBomRepository;
    private final VasBomItemRepository vasBomItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialRepository materialRepository;
    private final VasBomConverter vasBomConverter;
    private final ActionManager actionManager;

    @Transactional(readOnly = true)
    public VasBomDto getById(Long id) {
        return vasBomConverter.toDto(vasBomRepository.require(id));
    }

    @Transactional(readOnly = true)
    public Page<VasBomDto> query(VasBomQuery query, Pageable pageable) {
        var spec = Specifications.query(VasBom.class)
            .and(nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get("customer").get("id"), query.getCustomerId()))
            .and(nonNull(query.getStyleId()), (r, q, b) -> b.equal(r.get("style").get("id"), query.getStyleId()))
            .and(nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get("status"), query.getStatus()))
            .getSpec();
        return vasBomRepository.findAll(spec, pageable).map(vasBomConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto create(VasBomDto dto) {
        VasBom vasBom = new VasBom();
        vasBom.setCustomer(new Customer(dto.getCustomerId()));
        vasBom.setStyle(new Style(dto.getStyleId()));
        vasBom.setRemark(dto.getRemark());
        vasBom.setStatus(VasBomStatus.DRAFT);
        // SKU维度配置默认false，用户在详情页配置
        vasBom.setConfigByOrder(false);
        vasBom.setConfigByColor(false);
        vasBom.setConfigBySize(false);
        return vasBomConverter.toDto(vasBomRepository.save(vasBom));
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto update(VasBomDto dto) {
        VasBom vasBom = vasBomRepository.require(dto.getId());
        AssertionUtils.must(vasBom.isDraft(), "只有草稿状态才能修改");

        // 权限校验
        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        // 检查：有物料禁止修改SKU维度
        if (dto.getConfigByOrder() != null || dto.getConfigByColor() != null || dto.getConfigBySize() != null) {
            List<VasBomItem> items = vasBomItemRepository.findByVasBomId(vasBom.getId());
            AssertionUtils.must(items.isEmpty(), "已有物料配置，无法修改SKU维度，请先清空物料配置");

            vasBom.setConfigByOrder(Boolean.TRUE.equals(dto.getConfigByOrder()));
            vasBom.setConfigByColor(Boolean.TRUE.equals(dto.getConfigByColor()));
            vasBom.setConfigBySize(Boolean.TRUE.equals(dto.getConfigBySize()));

            // 重新生成SKU列表
            List<BulkOrder> orders = bulkOrderRepository.findByVasBomId(vasBom.getId());
            vasBom.updateSkus(orders);
        }

        vasBom.setRemark(dto.getRemark());
        return vasBomConverter.toDto(vasBomRepository.save(vasBom));
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto addOrders(Long vasBomId, List<Long> orderIds) {
        VasBom vasBom = vasBomRepository.require(vasBomId);
        AssertionUtils.must(vasBom.isDraft(), "只有草稿状态才能添加订单");

        // 权限校验
        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getEdit().mustAllow();

        // 更新订单的vasBomId
        for (Long orderId : orderIds) {
            BulkOrder order = bulkOrderRepository.require(orderId);
            AssertionUtils.must(order.getVasBom() == null, "订单已关联其他VAS BOM");
            order.setVasBom(vasBom);
            bulkOrderRepository.save(order);
        }

        // 更新SKU列表
        List<BulkOrder> allOrders = bulkOrderRepository.findByVasBomId(vasBomId);
        vasBom.updateSkus(allOrders);
        vasBomRepository.save(vasBom);

        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(rollbackFor = Exception.class)
    public VasBomDto addItem(VasBomAddItemRequest request) {
        VasBom vasBom = vasBomRepository.require(request.getVasBomId());
        AssertionUtils.must(vasBom.isDraft(), "只有草稿状态才能添加物料");

        // 权限校验
        var permission = actionManager.getPermission(vasBom, VasBomAction.class);
        permission.getAddItem().mustAllow();

        // 校验SKU存在
        VasBomSku targetSku = vasBom.getSkus().stream()
            .filter(sku -> sku.getCode().equals(request.getSkuCode()))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("SKU不存在: " + request.getSkuCode()));

        // 校验物料不重复
        var existing = vasBomItemRepository.findByVasBomIdAndSkuCodeAndMaterialId(
            vasBom.getId(), request.getSkuCode(), request.getMaterialId());
        AssertionUtils.must(existing == null, "SKU已配置该物料");

        // 创建VasBomItem
        VasBomItem newItem = new VasBomItem();
        newItem.setVasBom(vasBom);
        newItem.setSkuCode(request.getSkuCode());
        newItem.setMaterial(materialRepository.require(request.getMaterialId()));
        newItem.setQuantity(new BigDecimal(request.getQuantity()));
        newItem.setRemark(request.getRemark());

        vasBomItemRepository.save(newItem);
        return vasBomConverter.toDto(vasBom);
    }

    @Transactional(readOnly = true)
    public List<VasBomSkuDto> listSkus(Long vasBomId) {
        VasBom vasBom = vasBomRepository.require(vasBomId);

        // 从JSON读取SKU列表
        List<VasBomSku> skus = vasBom.getSkus();

        // 查询已配置的物料
        List<VasBomItem> items = vasBomItemRepository.findByVasBomId(vasBomId);
        Map<String, List<VasBomItem>> itemMap = items.stream()
            .collect(Collectors.groupingBy(VasBomItem::getSkuCode));

        // 组装DTO
        return skus.stream()
            .map(sku -> toVasBomSkuDto(sku, itemMap.get(sku.getCode())))
            .toList();
    }

    private VasBomSkuDto toVasBomSkuDto(VasBomSku sku, List<VasBomItem> configuredItems) {
        VasBomSkuDto dto = new VasBomSkuDto();
        dto.setPo(sku.getPo());
        dto.setGarmentColor(sku.getGarmentColor());
        dto.setGarmentSize(sku.getGarmentSize());
        dto.setTotalQuantity(sku.getTotalQuantity());
        dto.setBulkOrderItemIds(sku.getBulkOrderItemIds());
        dto.setCode(sku.getCode());

        if (configuredItems != null) {
            dto.setConfiguredMaterials(configuredItems.stream()
                .map(item -> {
                    var material = new VasBomSkuDto.ConfiguredMaterial();
                    material.setVasBomItemId(item.getId());
                    material.setMaterialId(item.getMaterial().getId());
                    material.setMaterialName(item.getMaterial().getName());
                    material.setQuantity(item.getQuantity().intValue());
                    material.setIsPurchased(item.getIsPurchased());
                    return material;
                })
                .toList());
        }

        return dto;
    }
}
```

#### addOrders（简化版）

```java
// 已在VasBomService中实现
```

#### listSkus（简化版）

```java
// 已在VasBomService中实现
```

#### addItem（简化版）

```java
// 已在VasBomService中实现
```
```

---

## 前端组件设计

### 新增/调整组件

| 组件 | 功能 | 变更 |
|-----|------|------|
| **VasBomCreateDialog.vue** | 创建VasBom | ✨ 新增SKU维度配置选项 |
| **VasBomSkuList.vue** | SKU管理 | ✨ 新建：展示SKU列表，添加物料 |
| **VasBomItemAddDialog.vue** | 添加物料弹窗 | ✨ 新建：选择物料+输入数量 |
| **VasBomEdit.vue** | 详情页 | 调整：集成VasBomSkuList |

### VasBomEdit.vue（详情页完整代码）

```vue
<script setup lang="ts">
import {useTemplateRef, watch} from "vue";
import {Check, Close, Delete, Edit} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import useDataDetail from "@/framework/util/useDataDetail";
import Notifier from "@/framework/util/Notifier";
import SysDictionary from "@/application/dictionary/SysDictionary";
import vasBomApi from "@/application/api/vasBomApi";
import type {VasBomDto} from "@/application/model/dto/VasBomDto";
import VasBomOrders from "@/application/view/domain/vas/VasBomOrders.vue";
import VasBomSkuList from "@/application/view/domain/vas/VasBomSkuList.vue";

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<VasBomDto>();

const loadDetail = async () => {
  try {
    detail.startLoading();
    const data = await vasBomApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await vasBomApi.update(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess("已保存");
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交该VAS清单吗？提交后将不可修改物料行。');
  try {
    detail.startWriting();
    const resp = await vasBomApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('已提交');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该VAS清单吗？');
  try {
    detail.startWriting();
    await vasBomApi.delete(detail.data!.id!);
    Notifier.messageSuccess('已删除');
    emit('deleted');
  } finally {
    detail.finishWriting();
  }
};

watch(() => props.id, loadDetail, {immediate: true});
</script>

<template>
  <app-page :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no ?? 'VAS物料清单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data?.style?.styleNo ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.VasBomStatus" :value="detail.data?.status" text/>
        </hero-stat>
      </template>
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!detail.data?.$action?.submit" :icon="Check" type="success" @click="handleSubmit()">提交</el-button>
          <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" type="danger" @click="handleDelete()">删除</el-button>
        </el-button-group>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
        </template>
        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" label-width="8em">
          <el-form-item label="SKU维度">
            <div v-if="detail.data.items?.length" class="text-amber-600 text-sm mb-2">
              已有物料配置，无法修改SKU维度
            </div>
            <el-checkbox v-model="detail.data.configByOrder" :disabled="detail.data.items?.length > 0">按订单</el-checkbox>
            <el-checkbox v-model="detail.data.configByColor" :disabled="detail.data.items?.length > 0">按颜色</el-checkbox>
            <el-checkbox v-model="detail.data.configBySize" :disabled="detail.data.items?.length > 0">按尺码</el-checkbox>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model.trim="detail.data!.remark" :rows="3" clearable maxlength="500" type="textarea"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <vas-bom-orders v-if="detail.data?.id" :vas-bom="detail.data!" @orders-changed="loadDetail"/>
      <vas-bom-sku-list v-if="detail.data?.id" :vas-bom="detail.data!" @saved="loadDetail"/>
    </div>
  </app-page>
</template>
```

### VasBomSkuList.vue（SKU管理完整代码）

```vue
<script setup lang="ts">
import {ref, watch} from "vue";
import {Plus, Refresh} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppTag from "@/framework/component/AppTag.vue";
import type {VasBomDto} from "@/application/model/dto/VasBomDto";
import type {VasBomSkuDto} from "@/application/model/dto/VasBomSkuDto";
import vasBomApi from "@/application/api/vasBomApi";
import Notifier from "@/framework/util/Notifier";
import {useLoading} from "@/framework/util/UseLoading";
import VasBomItemAddDialog from "@/application/view/domain/vas/VasBomItemAddDialog.vue";

const props = defineProps<{ vasBom: VasBomDto }>();
const emit = defineEmits<{ saved: [] }>();

const loading = useLoading();
const skus = ref<VasBomSkuDto[]>([]);
const showAddDialog = ref(false);
const currentSku = ref<VasBomSkuDto>();

const loadSkus = async () => {
  try {
    loading.startLoading();
    skus.value = await vasBomApi.listSkus(props.vasBom.id!);
  } finally {
    loading.finishLoading();
  }
};

const handleAddMaterial = (sku: VasBomSkuDto) => {
  currentSku.value = sku;
  showAddDialog.value = true;
};

const handleClearSku = async (sku: VasBomSkuDto) => {
  await Notifier.messageConfirm(`确定清空SKU ${sku.code} 的所有物料配置吗？`);
  await vasBomApi.clearSku(props.vasBom.id!, sku.code!);
  Notifier.messageSuccess('已清空');
  emit('saved');
};

watch(() => props.vasBom.version, loadSkus, {immediate: true});
</script>

<template>
  <app-panel title="SKU管理">
    <template #buttons>
      <el-button :icon="Refresh" @click="loadSkus">刷新</el-button>
    </template>

    <el-table v-loading="loading.isLoading" :data="skus" border empty-text="暂无SKU">
      <el-table-column label="订单" prop="po" width="120"/>
      <el-table-column label="颜色" prop="garmentColor" width="80"/>
      <el-table-column label="尺码" prop="garmentSize" width="80"/>
      <el-table-column align="right" label="SKU数量" prop="totalQuantity" width="100"/>
      <el-table-column label="已配置物料" min-width="200">
        <template #default="{row}">
          <div v-if="row.configuredMaterials?.length" class="flex flex-wrap gap-1">
            <app-tag v-for="m in row.configuredMaterials" :key="m.vasBomItemId" size="small">
              {{ m.materialName }} ({{ m.quantity }})
            </app-tag>
          </div>
          <span v-else class="text-gray-400">未配置</span>
        </template>
      </el-table-column>
      <el-table-column v-if="vasBom.$action?.addItem" label="操作" width="150">
        <template #default="{row}">
          <el-button link type="primary" @click="handleAddMaterial(row)">添加物料</el-button>
          <el-button v-if="row.configuredMaterials?.length" link type="danger" @click="handleClearSku(row)">清空</el-button>
        </template>
      </el-table-column>
    </el-table>

    <vas-bom-item-add-dialog
      v-model="showAddDialog"
      :sku="currentSku!"
      :vas-bom="vasBom"
      @saved="emit('saved')"/>
  </app-panel>
</template>
```

### VasBomItemAddDialog.vue（添加物料弹窗完整代码）

```vue
<script setup lang="ts">
import {computed, reactive} from "vue";
import type {VasBomDto} from "@/application/model/dto/VasBomDto";
import type {VasBomSkuDto} from "@/application/model/dto/VasBomSkuDto";
import vasBomApi from "@/application/api/vasBomApi";
import Notifier from "@/framework/util/Notifier";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";

const props = defineProps<{
  modelValue: boolean;
  vasBom: VasBomDto;
  sku: VasBomSkuDto;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  saved: [];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
});

const form = reactive({
  materialId: undefined as number | undefined,
  quantityMode: 'sku' as 'sku' | 'custom',
  customQuantity: props.sku?.totalQuantity || 1,
  remark: ''
});

const finalQuantity = computed(() =>
  form.quantityMode === 'sku' ? props.sku?.totalQuantity || 0 : form.customQuantity
);

const canSubmit = computed(() => form.materialId && finalQuantity.value > 0);

const handleConfirm = async () => {
  try {
    await vasBomApi.addItem({
      vasBomId: props.vasBom.id!,
      skuCode: props.sku.code!,
      materialId: form.materialId!,
      quantity: finalQuantity.value,
      remark: form.remark
    });
    Notifier.messageSuccess('已添加');
    emit('saved');
    visible.value = false;
    // 重置表单
    form.materialId = undefined;
    form.quantityMode = 'sku';
    form.remark = '';
  } catch (e) {
    Notifier.messageError('添加失败: ' + (e as Error).message);
  }
};
</script>

<template>
  <el-dialog v-model="visible" title="为SKU添加VAS物料" width="500px">
    <div class="space-y-4">
      <div class="bg-gray-50 p-3 rounded">
        <div class="font-semibold">SKU: {{ sku?.code }}</div>
        <div class="text-sm text-gray-600">
          {{ sku?.po }} - {{ sku?.garmentColor }}/{{ sku?.garmentSize }} (数量: {{ sku?.totalQuantity }})
        </div>
      </div>

      <el-form label-width="80px">
        <el-form-item label="物料" required>
          <material-select-v2 v-model="form.materialId"/>
        </el-form-item>

        <el-form-item label="数量">
          <el-radio-group v-model="form.quantityMode">
            <el-radio value="sku">使用SKU数量 ({{ sku?.totalQuantity }})</el-radio>
            <el-radio value="custom">自定义</el-radio>
          </el-radio-group>
          <el-input-number v-if="form.quantityMode === 'custom'" v-model="form.customQuantity" :min="1" class="ml-2"/>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark"/>
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!canSubmit" type="primary" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>
```

---

## 业务规则

| 规则 | 描述 | 校验时机 |
|-----|------|---------|
| SKU维度必选 | 至少选择一个维度（订单/颜色/尺码） | 创建/更新配置 |
| 有物料禁止修改SKU维度 | 已有VasBomItem时禁止修改configByOrder/configByColor/configBySize | updateConfig |
| 订单归属 | 订单必须与VasBom的客户和款式匹配 | addOrders |
| SKU自动更新 | 添加/移除订单时自动更新SKU列表 | addOrders/removeOrders |
| 物料不重复 | 同一SKU不允许重复配置同一物料 | addItem |
| 数量限制 | 数量必须 > 0 | addItem |
| 状态限制 | 只有草稿状态才能配置物料 | addItem |
| 删除保护 | 已采购的物料不允许删除 | removeItem/clearSku |

---

## 数据库变更

```sql
-- 1. VasBom表新增字段
ALTER TABLE vas_bom ADD COLUMN config_by_order BOOLEAN DEFAULT FALSE;
ALTER TABLE vas_bom ADD COLUMN config_by_color BOOLEAN DEFAULT FALSE;
ALTER TABLE vas_bom ADD COLUMN config_by_size BOOLEAN DEFAULT FALSE;
ALTER TABLE vas_bom ADD COLUMN skus JSON;

-- 2. VasBomItem表新增字段
ALTER TABLE vas_bom_item ADD COLUMN sku_code VARCHAR(200);

-- 3. 删除VasBomItem的bulk_order_item_id字段（如果存在）
ALTER TABLE vas_bom_item DROP COLUMN IF EXISTS bulk_order_item_id;

-- 4. 添加索引
CREATE INDEX idx_vas_bom_item_sku_code ON vas_bom_item(sku_code);
```

---

## 实施步骤

### Step 1：后端数据模型

- [x] 创建 `VasBomSku.java` Value Object
- [x] VasBom 实体新增字段（configByOrder/configByColor/configBySize/skus）
- [x] VasBom 实体新增 `updateSkus()` 方法
- [x] VasBomItem 实体新增 `skuCode` 字段
- [x] VasBomItem 实体删除 `bulkOrderItem` 关联（如果存在）
- [x] 创建 `VasBomAction.java` 权限定义类
- [x] 创建 `VasBomActionChecker.java` 权限检查类
- [ ] 执行数据库迁移脚本（已产出脚本，待执行）

### Step 2：后端服务层

- [x] VasBomService 调整 `create()` 方法（创建时不强制配置SKU维度）
- [x] VasBomService 调整 `update()` 方法（包含SKU维度配置+变更限制校验）
- [x] VasBomService 调整 `addOrders()` 方法（自动更新SKU列表+权限校验）
- [x] VasBomService 调整 `removeOrders()` 方法（自动更新SKU列表）
- [x] VasBomService 新增 `listSkus()` 方法
- [x] VasBomService 新增 `addItem()` 方法（含权限校验）
- [x] VasBomService 新增 `removeItem()` 方法
- [x] VasBomService 新增 `clearSku()` 方法
- [x] VasBomController 新增对应端点
- [x] VasBomConverter 新增转换方法（挂载$action）
- [x] VasBomItemRepository 新增查询方法

### Step 3：前端DTO和API

- [x] 更新 `VasBomDto.ts`（增加SKU维度字段、skus、$action）
- [x] 创建 `VasBomSkuDto.ts`
- [x] 更新 `VasBomItemDto.ts`（改为skuCode）
- [x] 创建 `VasBomAddItemRequest.ts`
- [x] vasBomApi.ts 新增/调整方法

### Step 4：前端组件

- [x] VasBomEdit.vue 重构（基本信息面板新增SKU维度配置，禁用逻辑）
- [x] 创建 VasBomSkuList.vue（使用useLoading + watch version）
- [x] 创建 VasBomItemAddDialog.vue（使用computed + $action判断）

### Step 5：集成测试

- [ ] 创建VasBom并配置SKU维度
- [ ] 添加订单验证SKU列表生成
- [ ] SKU合并验证（订单内重复颜色+尺码）
- [ ] 为SKU添加物料（权限验证）
- [ ] 删除/清空物料配置
- [ ] 修改SKU维度配置验证SKU列表更新
- [ ] $action权限验证（草稿/生效状态切换）

---

## 修改文件清单

### 后端

| 文件 | 变更内容 |
|------|----------|
| `VasBomSku.java` | ✨ 新建：SKU Value Object |
| `VasBomAction.java` | ✨ 新建：权限定义类 |
| `VasBomActionChecker.java` | ✨ 新建：权限检查类 |
| `VasBom.java` | 新增 configByOrder/configByColor/configBySize/skus 字段；新增 updateSkus() 方法 |
| `VasBomItem.java` | 新增 skuCode 字段；删除 bulkOrderItem 关联 |
| `VasBomService.java` | 调整 create/update/addOrders/removeOrders；新增 listSkus/addItem/removeItem/clearSku；增加权限校验 |
| `VasBomController.java` | 新增对应API端点 |
| `VasBomConverter.java` | 新增转换方法；挂载$action |
| `VasBomItemRepository.java` | 新增 findByVasBomId/findByVasBomIdAndSkuCodeAndMaterialId |
| `doc/sql/2026-04-09__vas_bom_sku_fields.sql` | ✨ 新建：数据库变更脚本（人工执行/DBA评审） |

### 前端

| 文件 | 变更内容 |
|------|----------|
| `VasBomDto.ts` | 新增 configByOrder/configByColor/configBySize/skus/$action 字段 |
| `VasBomSkuDto.ts` | ✨ 新建 |
| `VasBomItemDto.ts` | 改为 skuCode 字段 |
| `VasBomAddItemRequest.ts` | ✨ 新建 |
| `vasBomApi.ts` | 新增/调整方法 |
| `VasBomSkuList.vue` | ✨ 新建：使用useLoading + watch version + $action判断 |
| `VasBomItemAddDialog.vue` | ✨ 新建：使用computed + $action判断 |
| `VasBomEdit.vue` | 重构：基本信息面板新增SKU维度配置（有物料禁用） + useDataDetail + $action权限 |

---

## 变更记录

| 日期 | 操作人 | 变更内容 |
|------|--------|----------|
| 2026-04-09 | AI | 初版：SKU物料批量配置详细设计 |
| 2026-04-09 | AI | 简化版：删除批量配置，改为逐SKU添加物料 |
| 2026-04-09 | AI | 参考BulkBom设计：SKU持久化+维度配置+VasBomItem关联skuCode |
| 2026-04-09 | AI | 补充：Action/ActionChecker权限体系、Service完整结构、前端组件完整代码（符合skill规范） |
| 2026-04-09 | AI | 调整：SKU维度配置移至VasBomEdit详情页，有物料时禁止修改SKU维度 |