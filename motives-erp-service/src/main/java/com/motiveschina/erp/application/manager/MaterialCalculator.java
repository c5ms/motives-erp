package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemRepository;
import com.motiveschina.erp.domain.bulk.vas.VasBomSku;
import com.motiveschina.erp.domain.core.model.MaterialBatchStatus;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestCategory;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.purchase.request.PurchaseRequest;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 物料需求计算器
 * <p>
 * 负责：采购需求计算、生产需求计算、物料解析、消耗计算
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：采购需求 = 订单数量 × 采购单耗 → 采购计划</li>
 *   <li>公式：生产需求 = 排产数量 × 大货单耗 → 生产发料</li>
 *   <li>公式：采购分发需求 = 排产数量 × 采购单耗 → 分发计算</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>BOM生效 → calculatePurchaseDemand(BulkBom) → BulkBomService</li>
 *   <li>VAS BOM生效 → calculatePurchaseDemand(VasBom) → VasBomService</li>
 *   <li>排产确认 → updateProductionDemand → ProductionScheduleService</li>
 *   <li>物料采购单 → calculatePurchaseDemand(MaterialPurchaseOrder) → MaterialPurchaseOrderService</li>
 *   <li>走货成本 → calculateMaterialConsumption → CostCalculator</li>
 *   <li>核料 → calculateExpectedConsumeQty → ProductionManager</li>
 * </ul>
 *
 * <h3>删除策略</h3>
 * <ul>
 *   <li>已采购：清空明细保留记录</li>
 *   <li>未采购：直接删除</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialCalculator {

    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final PurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final VasBomItemRepository vasBomItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;

    // ==================== 公开方法（对外接口） ====================

    /**
     * 计算大货物料需求（批量）
     * <p>
     * 流程：清理已解绑订单 → 清理无效订单 → 计算有效订单
     * </p>
     */
    public PurchaseDemandResult calculatePurchaseDemand(BulkBom bom, List<BulkOrder> orders) {
        // 1. 清理已解绑订单的需求
        removeOrphanPurchaseDemand(bom, orders);

        // 2. 清理无效订单的需求
        orders.stream()
            .filter(o -> !o.isEffective())
            .forEach(this::removePurchaseDemand);

        // 3. 计算有效订单的需求
        var effectiveOrders = orders.stream()
            .filter(BulkOrder::isEffective)
            .toList();

        var materials = bom.getGroups().stream()
            .flatMap(g -> g.getMaterials().stream())
            .toList();

        var savedRequests = new ArrayList<MaterialRequest>();
        var totalRemovedCount = 0;

        for (var material : materials) {
            for (var order : effectiveOrders) {
                var result = calculatePurchaseDemand(material, order);
                savedRequests.addAll(result.savedRequests());
                totalRemovedCount += result.removedCount();
            }
        }

        return new PurchaseDemandResult(savedRequests, totalRemovedCount);
    }

    /**
     * 更新排产物料需求
     * <p>
     * 场景：排产确认时，更新 MaterialRequest 的生产需求字段
     * <br>
     * 流程：查询排产计划 → 查询关联的 MaterialRequest → 计算并更新生产需求
     * </p>
     */
    public void updateProductionDemand(ProductionSchedule schedule, List<BulkMaterial> materials) {
        if (schedule == null || schedule.getFactory() == null) {
            return;
        }

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder == null) {
            return;
        }

        var scheduleItems = schedule.getBulkOrder().getItems();
        if (scheduleItems == null || scheduleItems.isEmpty()) {
            return;
        }

        // 1. 查询订单关联的所有 MaterialRequest
        var existingRequests = materialRequestRepository.findByBulkOrder_Id(bulkOrder.getId());
        var existingMap = existingRequests.stream()
            .collect(Collectors.groupingBy(
                r -> r.getBulkMaterial() != null ? r.getBulkMaterial().getId() : 0L
            ));

        // 2. 遍历物料，更新生产需求
        for (var bulkMaterial : materials) {
            if (!bulkMaterial.canGenerateMaterialRequest()) {
                continue;
            }

            var existingList = existingMap.get(bulkMaterial.getId());
            if (existingList == null || existingList.isEmpty()) {
                continue;
            }

            // 3. 计算排产明细的生产需求
            var productionDemandQty = BigDecimal.ZERO;

            for (var bulkOrderItem : scheduleItems) {
                if (bulkOrderItem == null) {
                    continue;
                }

                var scheduleQty = bulkOrderItem.getTotalQuantity();
                if (scheduleQty == null || scheduleQty <= 0) {
                    continue;
                }

                var resolved = resolveMaterial(bulkMaterial, bulkOrderItem);
                if (resolved.isEmpty()) {
                    continue;
                }

                var productionConsumption = bulkMaterial.getProductionConsumption();

                // 公式：生产需求 = 排产数量 × 生产单耗
                var itemProductionDemand = NumberUtil.mul(scheduleQty, productionConsumption);

                productionDemandQty = productionDemandQty.add(itemProductionDemand);
            }

            // 4. 更新所有对应的 MaterialRequest（批量更新）
            for (var existing : existingList) {
                existing.setProductionSchedule(schedule);
                existing.setFactory(schedule.getFactory());
                existing.setProductionDemandQty(productionDemandQty);
                // 回填核料明细的大货单耗
                for (var item : existing.getItems()) {
                    item.setProductionConsumption(bulkMaterial.getProductionConsumption());
                }
                materialRequestRepository.save(existing);
            }
        }
    }

    /**
     * 计算VAS物料需求
     * <p>
     * 流程：清理旧数据 → 清理已解绑订单 → 清理无效订单 → 计算有效订单
     * </p>
     */
    public PurchaseDemandResult calculatePurchaseDemand(VasBom vasBom) {
        var orders = bulkOrderRepository.findByVasBomId(vasBom.getId());
        if (orders.isEmpty()) {
            var existingRequests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
            for (var existing : existingRequests) {
                removePurchaseRequest(existing);
            }
            return PurchaseDemandResult.empty();
        }

        // 1. 清理旧的没有 bulkOrder 的记录（按物料维度创建的旧数据，一次性处理）
        var existingRequests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
        for (var existing : existingRequests) {
            if (existing.getBulkOrder() == null) {
                removePurchaseRequest(existing);
            }
        }

        // 2. 清理已解绑订单的需求
        removeOrphanVasPurchaseDemand(vasBom, orders);

        // 3. 清理无效订单的需求
        orders.stream()
            .filter(o -> !o.isEffective())
            .forEach(this::removePurchaseDemand);

        // 4. 计算有效订单的需求
        var effectiveOrders = orders.stream()
            .filter(BulkOrder::isEffective)
            .toList();

        if (effectiveOrders.isEmpty()) {
            return PurchaseDemandResult.empty();
        }

        existingRequests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
        var existingMap = existingRequests.stream()
            .collect(Collectors.toMap(
                r -> r.getBulkOrder().getId() + ":" + r.getMaterial().getId(),
                r -> r
            ));

        var savedRequests = new ArrayList<MaterialRequest>();
        var processedKeys = new HashSet<String>();

        for (var order : effectiveOrders) {
            var confirmedItems = vasBom.getItems().stream()
                .filter(VasBomItem::isConfirmed)
                .toList();

            var itemGroups = confirmedItems.stream()
                .collect(Collectors.groupingBy(item -> item.getMaterial().getId()));

            for (var entry : itemGroups.entrySet()) {
                var materialId = entry.getKey();
                var vasBomItems = entry.getValue();
                var key = order.getId() + ":" + materialId;
                processedKeys.add(key);

                var requestItems = vasBomItems.stream()
                    .map(vasBomItem -> {
                        var skuQty = calculateOrderSkuQuantity(order, vasBom, vasBomItem.getSkuCode());
                        var item = MaterialRequestItem.create(vasBomItem.getMaterial(), skuQty);
                        item.setVasBomItem(vasBomItem);
                        return item;
                    })
                    .filter(MaterialRequestItem::isActive)
                    .toList();

                if (requestItems.isEmpty()) {
                    continue;
                }

                var existing = existingMap.get(key);
                if (existing != null) {
                    existing.setItems(requestItems);
                    savedRequests.add(materialRequestRepository.save(existing));
                } else {
                    var material = requestItems.get(0).getMaterial();
                    var request = new MaterialRequest();
                    request.setVasBom(vasBom);
                    request.setBulkOrder(order);
                    request.setMaterial(material);
                    request.setSupplier(material.getSupplier());
                    request.setCustomer(vasBom.getCustomer());
                    request.setStyle(order.getStyle());
                    request.setCategory(MaterialRequestCategory.VAS);
                    request.setItems(requestItems);
                    savedRequests.add(materialRequestRepository.save(request));
                }

                for (var vasBomItem : vasBomItems) {
                    var skuQty = calculateOrderSkuQuantity(order, vasBom, vasBomItem.getSkuCode());
                    vasBomItem.setQuantity(skuQty);
                    vasBomItemRepository.save(vasBomItem);
                }
            }
        }

        var removedCount = 0;
        for (var entry : existingMap.entrySet()) {
            if (!processedKeys.contains(entry.getKey())) {
                removePurchaseRequest(entry.getValue());
                removedCount++;
            }
        }

        return new PurchaseDemandResult(savedRequests, removedCount);
    }

    /**
     * 计算SKU在指定订单下的数量
     */
    private BigDecimal calculateOrderSkuQuantity(BulkOrder order, VasBom vasBom, String skuCode) {
        var sku = findSkuByCode(vasBom, skuCode);
        if (sku == null || sku.getBulkOrderItemIds() == null || sku.getBulkOrderItemIds().isEmpty()) {
            return BigDecimal.ZERO;
        }

        return order.getItems().stream()
            .filter(item -> sku.getBulkOrderItemIds().contains(item.getId()))
            .map(item -> BigDecimal.valueOf(item.getTotalQuantity() != null ? item.getTotalQuantity() : 0))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算采购需求（物料采购申请单）
     */
    public void calculatePurchaseDemand(PurchaseRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            return;
        }

        for (var item : request.getItems()) {
            if (item.getMaterial() == null) {
                continue;
            }
            var quantity = item.getQuantity();
            if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            var schedule = new PurchaseSchedule();
            schedule.setPurchaseRequest(request);
            schedule.setMaterial(item.getMaterial());
            schedule.setSupplier(item.getMaterial().getSupplier());
            schedule.setPurpose(PurchasePurpose.PREPARE);
            schedule.setPurchaseQuantity(quantity);
            schedule.setCustomer(request.getCustomer());
            schedule.setStyle(request.getStyle());
            schedule.setIsCustomerSpecified(item.getMaterial().getIsCustomerSpecified());

            materialPurchaseScheduleRepository.save(schedule);
        }
    }

    /**
     * 删除采购需求（物料维度）
     */
    public int removePurchaseDemand(BulkMaterial bulkMaterial) {
        var requests = materialRequestRepository.findByBulkMaterial_Id(bulkMaterial.getId());
        for (var request : requests) {
            removePurchaseRequest(request);
        }
        return requests.size();
    }

    /**
     * 删除采购需求（物料采购申请单维度）
     */
    public void removePurchaseDemand(PurchaseRequest request) {
        materialPurchaseScheduleRepository.deleteByPurchaseRequest_Id(request.getId());
    }

    /**
     * 解析实际物料
     * <p>
     * SKU模式：根据订单明细的颜色/尺码匹配物料
     * 固定模式：直接返回配置的物料
     * </p>
     */
    public Optional<Material> resolveMaterial(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        if (bulkMaterial.isSkuBased()) {
            var group = bulkMaterial.getGroup();
            if (group == null) {
                return Optional.empty();
            }
            var itemSku = group.createSku(bulkOrderItem);
            if (itemSku.isEmpty()) {
                return Optional.empty();
            }
            var materialId = bulkMaterial.getMaterialBySku(itemSku.getCode());
            return materialId.map(materialRepository::require);
        } else {
            return Optional.ofNullable(bulkMaterial.getMaterial());
        }
    }

    /**
     * 计算核料理论消耗（按走货）
     * <p>
     * 场景：核料时计算理论消耗数量
     * <br>
     * 公式：理论消耗 = Σ(shipmentItem.shipQuantity × bulkMaterial.productionConsumption)
     * </p>
     */
    public BigDecimal calculateExpectedConsumeQty(MaterialRequest request, BulkShipment shipment) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (shipment.getItems() == null || shipment.getItems().isEmpty()) {
            return BigDecimal.ZERO;
        }

        var bulkMaterial = request.getBulkMaterial();
        if (bulkMaterial == null || bulkMaterial.getProductionConsumption() == null) {
            return BigDecimal.ZERO;
        }
        var productionConsumption = bulkMaterial.getProductionConsumption();

        BigDecimal totalConsumeQty = BigDecimal.ZERO;

        for (var shipmentItem : shipment.getItems()) {
            var bulkOrderItem = shipmentItem.getBulkOrderItem();
            if (bulkOrderItem == null) {
                continue;
            }

            var shipQty = shipmentItem.getShipQuantity();
            if (shipQty == null || shipQty <= 0) {
                continue;
            }

            // 检查该走货明细是否对应当前 MaterialRequest 的物料
            var resolved = resolveMaterial(bulkMaterial, bulkOrderItem);
            if (resolved.isEmpty()) {
                continue;
            }

            // 公式：consume = shipQuantity × productionConsumption（基本单位数量）
            BigDecimal itemConsumeQty = BigDecimal.valueOf(shipQty).multiply(productionConsumption);
            totalConsumeQty = totalConsumeQty.add(itemConsumeQty);
        }

        return totalConsumeQty;
    }

    /**
     * 解析走货明细涉及的物料ID集合
     */
    public Set<Long> resolveMaterialIds(List<BulkMaterial> bulkMaterials, List<BulkShipmentItem> items) {
        Set<Long> result = new HashSet<>();

        for (var item : items) {
            var bulkOrderItem = item.getBulkOrderItem();
            if (bulkOrderItem == null) continue;

            for (var material : bulkMaterials) {
                resolveMaterial(material, bulkOrderItem)
                    .map(Material::getId)
                    .ifPresent(result::add);
            }
        }

        return result;
    }

    /**
     * 计算走货成本物料消耗量
     * <p>
     * 场景：走货成本计算时，计算物料消耗量
     * <br>
     * 流程：遍历走货明细 → 解析物料 → 计算消耗量 → 累加结果
     * </p>
     */
    public Map<Long, BigDecimal> calculateMaterialConsumption(List<BulkMaterial> bulkMaterials, List<BulkShipmentItem> items) {

        Map<Long, BigDecimal> result = new HashMap<>();

        for (var item : items) {
            var itemQty = item.getShipQuantity();
            // 规则：走货数量 > 0 才计算消耗
            if (itemQty == null || itemQty <= 0) {
                continue;
            }

            var bulkOrderItem = item.getBulkOrderItem();
            if (bulkOrderItem == null) {
                continue;
            }

            for (var material : bulkMaterials) {
                var resolved = resolveMaterial(material, bulkOrderItem);
                if (resolved.isEmpty()) {
                    continue;
                }

                var productionConsumption = material.getProductionConsumption();
                if (productionConsumption == null) {
                    continue;
                }

                // 公式：consume = productionConsumption × shipQuantity
                var consume = NumberUtil.mul(productionConsumption, BigDecimal.valueOf(itemQty));
                result.merge(resolved.get().getId(), consume, BigDecimal::add);
            }
        }

        return result;
    }

    // ==================== 计算结果对象 ====================

    /**
     * 计算采购需求（单物料单订单）
     */
    private PurchaseDemandResult calculatePurchaseDemand(BulkMaterial bulkMaterial, BulkOrder order) {
        // 1. 计算需求明细
        var newItems = order.getItems().stream()
            .map(orderItem -> createPurchaseRequestItem(bulkMaterial, orderItem))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .filter(MaterialRequestItem::isActive)
            .toList();

        // 2. 获取现有需求
        var existingRequests = materialRequestRepository.findByBulkOrder_IdAndBulkMaterial_Id(
            order.getId(), bulkMaterial.getId());
        var existingMap = existingRequests.stream()
            .collect(Collectors.toMap(r -> r.getMaterial().getId(), r -> r));

        // 3. 按物料分组
        var itemGroups = newItems.stream()
            .collect(Collectors.groupingBy(item -> item.getMaterial().getId()));

        // 4. 合并更新
        var savedRequests = new ArrayList<MaterialRequest>();
        var processedMaterialIds = new HashSet<Long>();

        for (var entry : itemGroups.entrySet()) {
            var materialId = entry.getKey();
            var items = entry.getValue();
            processedMaterialIds.add(materialId);

            var existing = existingMap.get(materialId);
            if (existing != null) {
                existing.setItems(items);
                existing.setPurchasePosition(bulkMaterial.getPurchasePosition());
                savedRequests.add(materialRequestRepository.save(existing));
            } else {
                var material = items.get(0).getMaterial();
                var request = new MaterialRequest();
                request.setMaterial(material);
                request.setSupplier(material.getSupplier());
                request.setIsCustomerSpecified(bulkMaterial.isCustomerSpecified());
                request.setBulkOrder(order);
                request.setBulkBom(bulkMaterial.getBom());
                request.setStyle(order.getStyle());
                request.setCustomer(order.getCustomer());
                request.setBulkMaterial(bulkMaterial);
                request.setPurchasePosition(bulkMaterial.getPurchasePosition());
                request.setCategory(MaterialRequestCategory.BULK);
                request.setItems(items);
                savedRequests.add(materialRequestRepository.save(request));
            }
        }

        // 5. 清理无效需求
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
     * 删除采购需求（订单维度）
     */
    private int removePurchaseDemand(BulkOrder order) {
        var requests = materialRequestRepository.findByBulkOrder_Id(order.getId());
        for (var request : requests) {
            removePurchaseRequest(request);
        }
        return requests.size();
    }

    // ==================== 私有方法（内部实现） ====================

    /**
     * 清理已解绑订单的需求
     */
    private void removeOrphanPurchaseDemand(BulkBom bom, List<BulkOrder> boundOrders) {
        var boundOrderIds = boundOrders.stream()
            .map(BulkOrder::getId)
            .collect(Collectors.toSet());

        var requests = materialRequestRepository.findByBulkBom_Id(bom.getId());
        var orphanOrderIds = requests.stream()
            .map(r -> r.getBulkOrder() != null ? r.getBulkOrder().getId() : null)
            .filter(Objects::nonNull)
            .filter(id -> !boundOrderIds.contains(id))
            .distinct()
            .toList();

        for (var orderId : orphanOrderIds) {
            var order = bulkOrderRepository.require(orderId);
            removePurchaseDemand(order);
        }
    }

    /**
     * 清理VAS已解绑订单的需求
     */
    private void removeOrphanVasPurchaseDemand(VasBom vasBom, List<BulkOrder> boundOrders) {
        var boundOrderIds = boundOrders.stream()
            .map(BulkOrder::getId)
            .collect(Collectors.toSet());

        var requests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
        var orphanOrderIds = requests.stream()
            .map(r -> r.getBulkOrder() != null ? r.getBulkOrder().getId() : null)
            .filter(Objects::nonNull)
            .filter(id -> !boundOrderIds.contains(id))
            .distinct()
            .toList();

        for (var orderId : orphanOrderIds) {
            var order = bulkOrderRepository.require(orderId);
            removePurchaseDemand(order);
        }
    }

    /**
     * 创建采购需求明细
     */
    private Optional<MaterialRequestItem> createPurchaseRequestItem(BulkMaterial bulkMaterial, BulkOrderItem orderItem) {
        if (!bulkMaterial.canGenerateMaterialRequest()) {
            return Optional.empty();
        }

        return resolveMaterial(bulkMaterial, orderItem).map(material -> {
            var orderQuantity = orderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                return null;
            }

            var purchaseConsumption = bulkMaterial.getPurchaseConsumption();
            var demandQty = NumberUtil.mul(orderQuantity, purchaseConsumption);
            if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }

            return MaterialRequestItem
                .create(material, demandQty)
                .setSupplier(material.getSupplier())
                .setBulkOrderItem(orderItem)
                .setPurchaseConsumption(purchaseConsumption);
        });
    }

    /**
     * 删除采购需求（内部）
     * <p>
     * 已采购：清空明细保留记录
     * 未采购：直接删除
     * </p>
     */
    private void removePurchaseRequest(MaterialRequest request) {
        if (request.isNew()) {
            return;
        }
        if (request.hasPurchaseAny()) {
            request.clear();
            materialRequestRepository.save(request);
        } else {
            materialRequestRepository.delete(request);
        }
    }

    /**
     * 计算 VAS 物料需求
     *
     * @param vasBom VAS 清单
     * @return 计算结果
     */
    public PurchaseDemandResult calculateVasDemand(VasBom vasBom) {
        return calculatePurchaseDemand(vasBom);
    }

    /**
     * 计算 SKU 数量（订单维度）
     * <p>
     * 遍历 VasBomSku.bulkOrderItemIds，累加 BulkOrderItem.totalQuantity
     * </p>
     */
    private BigDecimal calculateSkuQuantity(VasBom vasBom, String skuCode) {
        var sku = findSkuByCode(vasBom, skuCode);
        if (sku == null || sku.getBulkOrderItemIds() == null || sku.getBulkOrderItemIds().isEmpty()) {
            return BigDecimal.ZERO;
        }

        var orders = bulkOrderRepository.findByVasBomId(vasBom.getId());
        var totalQty = 0;

        for (var order : orders) {
            for (var orderItem : order.getItems()) {
                if (sku.getBulkOrderItemIds().contains(orderItem.getId())) {
                    totalQty += orderItem.getTotalQuantity() != null ? orderItem.getTotalQuantity() : 0;
                }
            }
        }

        return BigDecimal.valueOf(totalQty);
    }

    /**
     * 计算 SKU 在排产计划中的数量
     */
    private int calculateScheduleSkuQuantity(ProductionSchedule schedule, List<Long> bulkOrderItemIds) {
        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder == null || bulkOrder.getItems() == null || bulkOrder.getItems().isEmpty()) {
            return 0;
        }

        return bulkOrder.getItems().stream()
            .filter(item -> bulkOrderItemIds.contains(item.getId()))
            .mapToInt(item -> item.getTotalQuantity() != null ? item.getTotalQuantity() : 0)
            .sum();
    }

    /**
     * 查找 SKU
     */
    private VasBomSku findSkuByCode(VasBom vasBom, String skuCode) {
        if (vasBom.getSkus() == null || skuCode == null) {
            return null;
        }
        return vasBom.getSkus().stream()
            .filter(s -> skuCode.equals(s.getCode()))
            .findFirst()
            .orElse(null);
    }

    public record PurchaseDemandResult(List<MaterialRequest> savedRequests, int removedCount) {
        public PurchaseDemandResult(List<MaterialRequest> savedRequests, int removedCount) {
            this.savedRequests = savedRequests != null ? savedRequests : List.of();
            this.removedCount = removedCount;
        }

        public static PurchaseDemandResult empty() {
            return new PurchaseDemandResult(List.of(), 0);
        }
    }

    // ==================== 物料需求收到数量同步 ====================

    /**
     * 同步物料需求收到数量（采购收货）
     */
    public void syncMaterialRequestReceivedQty(MaterialReceipt receipt) {
        if (receipt == null || receipt.getItems() == null || receipt.getItems().isEmpty()) {
            return;
        }
        var mrIds = receipt.getItems().stream()
            .map(MaterialBatch::getMaterialRequest)
            .filter(mr -> mr != null && mr.getId() != null)
            .map(MaterialRequest::getId)
            .distinct().toList();
        syncMaterialRequestReceivedQtyByIds(mrIds);
    }

    /**
     * 同步物料需求收到数量（调拨单）
     */
    public void syncMaterialRequestReceivedQty(StockTransferOrder order) {
        if (order == null || order.getId() == null) {
            return;
        }
        var mrIds = materialTransferScheduleRepository.findByStockTransferOrder_Id(order.getId())
            .stream()
            .map(MaterialTransferSchedule::getRequest)
            .filter(mr -> mr != null && mr.getId() != null)
            .map(MaterialRequest::getId)
            .distinct().toList();
        syncMaterialRequestReceivedQtyByIds(mrIds);
    }

    /**
     * 核心逻辑：汇总满足指定状态的批次数量
     */
    private void syncMaterialRequestReceivedQtyByIds(List<Long> mrIds) {
        for (var mrId : mrIds) {
            var request = materialRequestRepository.require(mrId);
            var purchaseReceived = materialBatchRepository.sumReceiveQtyByMrIdAndStatuses(
                mrId, List.of(MaterialBatchStatus.RECEIVED));
            request.setReceivedQty(purchaseReceived);
            materialRequestRepository.save(request);
        }
    }
}
