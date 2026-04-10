package com.motiveschina.erp.application.service.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchasePurpose;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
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
 *   <li>采购需求 = 订单数量 × 采购单耗 → 采购计划</li>
 *   <li>生产需求 = 排产数量 × 大货单耗 → 生产发料</li>
 *   <li>采购分发需求 = 排产数量 × 采购单耗 → 分发计算</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>BOM生效 → calculatePurchaseDemand(BulkBom) → BulkBomService</li>
 *   <li>VAS BOM生效 → calculatePurchaseDemand(VasBom) → VasBomService</li>
 *   <li>排产确认 → calculateProductionDemandBatch → BulkBomService</li>
 *   <li>物料采购订单 → calculatePurchaseDemand(MaterialPurchaseOrder) → MaterialPurchaseOrderService</li>
 *   <li>走货成本 → calculateMaterialConsumption → ShipmentCostManager</li>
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
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final VasBomItemRepository vasBomItemRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;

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
     * 计算排产物料需求（批量）
     * <p>
     * 从BOM提取物料，查询有效订单的排产计划，计算生产需求
     * </p>
     */
    public void calculateProductionDemandBatch(BulkBom bom, List<BulkOrder> orders) {
        var materials = bom.getGroups().stream()
            .flatMap(g -> g.getMaterials().stream())
            .toList();

        var effectiveOrders = orders.stream()
            .filter(BulkOrder::isEffective)
            .toList();

        for (var order : effectiveOrders) {
            var schedules = productionScheduleRepository.findByBulkOrderId(order.getId());
            for (var schedule : schedules) {
                calculateProductionDemand(schedule, materials);
            }
        }
    }

    /**
     * 计算VAS物料需求
     * <p>
     * 按物料合并，相同物料的VasBomItem合并到同一个MaterialRequest
     * </p>
     */
    public PurchaseDemandResult calculatePurchaseDemand(VasBom vasBom) {
        var existingRequests = materialRequestRepository.findByVasBom_Id(vasBom.getId());
        var existingMap = existingRequests.stream()
            .collect(Collectors.toMap(r -> r.getMaterial().getId(), r -> r));

        var itemGroups = vasBom.getItems().stream()
            .filter(VasBomItem::isConfirmed)
            .collect(Collectors.groupingBy(item -> item.getMaterial().getId()));

        var savedRequests = new ArrayList<MaterialRequest>();
        var processedMaterialIds = new HashSet<Long>();

        for (var entry : itemGroups.entrySet()) {
            var materialId = entry.getKey();
            var vasBomItems = entry.getValue();
            processedMaterialIds.add(materialId);

            var requestItems = vasBomItems.stream()
                .map(vasBomItem -> {
                    var item = MaterialRequestItem.create(vasBomItem.getMaterial(), vasBomItem.getQuantity());
                    item.setVasBomItem(vasBomItem);
                    return item;
                })
                .toList();

            var existing = existingMap.get(materialId);
            if (existing != null) {
                existing.setItems(requestItems);
                savedRequests.add(materialRequestRepository.save(existing));
            } else {
                var material = requestItems.get(0).getMaterial();
                var request = new MaterialRequest();
                request.setVasBom(vasBom);
                request.setMaterial(material);
                request.setSupplier(material.getSupplier());
                request.setCustomer(vasBom.getCustomer());
                request.setStyle(vasBom.getStyle());
                request.setItems(requestItems);
                savedRequests.add(materialRequestRepository.save(request));
            }
        }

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
     * 计算采购需求（物料采购订单）
     */
    public void calculatePurchaseDemand(MaterialPurchaseOrder order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return;
        }

        for (var item : order.getItems()) {
            if (item.getMaterial() == null) {
                continue;
            }
            var quantity = item.getQuantity();
            if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            var schedule = new MaterialPurchaseSchedule();
            schedule.setPurchaseOrder(order);
            schedule.setMaterial(item.getMaterial());
            schedule.setSupplier(item.getMaterial().getSupplier());
            schedule.setPurpose(MaterialPurchasePurpose.PREPARE);
            schedule.setPurchaseQuantity(quantity);
            schedule.setCustomer(order.getCustomer());
            schedule.setStyle(order.getStyle());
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
     * 删除采购需求（物料采购订单维度）
     */
    public void removePurchaseDemand(MaterialPurchaseOrder order) {
        materialPurchaseScheduleRepository.deleteByPurchaseOrder_Id(order.getId());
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
     * 计算核料理论消耗
     */
    public BigDecimal calculateExpectedConsumeQty(ProductionMaterialRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalConsumeQty = BigDecimal.ZERO;

        for (ProductionMaterialRequestItem item : request.getItems()) {
            var scheduleItem = item.getProductionScheduleItem();
            if (scheduleItem == null) {
                continue;
            }

            Integer deliveredQty = scheduleItem.getDeliveredQty();
            BigDecimal consumption = item.getProductionConsumption();

            if (deliveredQty == null || deliveredQty <= 0 || consumption == null) {
                continue;
            }

            BigDecimal itemConsumeQty = BigDecimal.valueOf(deliveredQty).multiply(consumption);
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
     */
    public Map<Long, BigDecimal> calculateMaterialConsumption(List<BulkMaterial> bulkMaterials, List<BulkShipmentItem> items) {

        Map<Long, BigDecimal> result = new HashMap<>();

        for (var item : items) {
            var itemQty = item.getShipQuantity();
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

                var consume = NumberUtil.mul(productionConsumption, BigDecimal.valueOf(itemQty));
                result.merge(resolved.get().getId(), consume, BigDecimal::add);
            }
        }

        return result;
    }

    // ==================== 计算结果对象 ====================

    public record PurchaseDemandResult(List<MaterialRequest> savedRequests, int removedCount) {
        public PurchaseDemandResult(List<MaterialRequest> savedRequests, int removedCount) {
            this.savedRequests = savedRequests != null ? savedRequests : List.of();
            this.removedCount = removedCount;
        }

        public static PurchaseDemandResult empty() {
            return new PurchaseDemandResult(List.of(), 0);
        }
    }

    public record ProductionDemandResult(List<ProductionMaterialRequest> savedRequests, int clearedCount, int removedCount) {
        public ProductionDemandResult(List<ProductionMaterialRequest> savedRequests, int clearedCount, int removedCount) {
            this.savedRequests = savedRequests != null ? savedRequests : List.of();
            this.clearedCount = clearedCount;
            this.removedCount = removedCount;
        }

        public static ProductionDemandResult empty() {
            return new ProductionDemandResult(List.of(), 0, 0);
        }
    }

    // ==================== 私有方法（内部实现） ====================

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
     * 计算生产需求（单排产）
     */
    private ProductionDemandResult calculateProductionDemand(ProductionSchedule schedule, List<BulkMaterial> materials) {
        if (schedule == null || schedule.getFactory() == null) {
            return ProductionDemandResult.empty();
        }

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder == null) {
            return ProductionDemandResult.empty();
        }

        var scheduleItems = schedule.getItems();
        if (scheduleItems == null || scheduleItems.isEmpty()) {
            return ProductionDemandResult.empty();
        }

        // 1. 获取现有需求，建立索引
        var existingRequests = productionMaterialRequestRepository.findByScheduleId(schedule.getId());
        var existingMap = existingRequests.stream()
            .collect(Collectors.toMap(
                r -> r.getSchedule().getId() + ":" + r.getBulkMaterial().getId() + ":" + r.getMaterial().getId() + ":" + (r.getSupplier() != null ? r.getSupplier().getId() : "null"),
                r -> r
            ));

        // 2. 计算新需求并合并
        var savedRequests = new ArrayList<ProductionMaterialRequest>();
        var processedKeys = new HashSet<String>();

        for (var bulkMaterial : materials) {
            if (!bulkMaterial.canGenerateMaterialRequest()) {
                continue;
            }

            var newItems = scheduleItems.stream()
                .map(scheduleItem -> createProductionRequestItem(bulkMaterial, scheduleItem))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(ProductionMaterialRequestItem::isActive)
                .toList();

            if (newItems.isEmpty()) {
                continue;
            }

            var itemGroups = newItems.stream()
                .collect(Collectors.groupingBy(ProductionMaterialRequestItem::groupKey));

            for (var entry : itemGroups.entrySet()) {
                var items = entry.getValue();
                var material = items.get(0).getMaterial();
                var supplier = items.get(0).getSupplier();

                var key = schedule.getId() + ":" + bulkMaterial.getId() + ":" + material.getId() + ":" + (supplier != null ? supplier.getId() : "null");
                processedKeys.add(key);

                var existing = existingMap.get(key);
                if (existing != null) {
                    mergeProductionRequestItems(existing, items);
                    savedRequests.add(productionMaterialRequestRepository.save(existing));
                } else {
                    var request = new ProductionMaterialRequest();
                    request.setSchedule(schedule);
                    request.setFactory(schedule.getFactory());
                    request.setBulkOrder(bulkOrder);
                    request.setBulkBom(bulkMaterial.getBom());
                    request.setBulkMaterial(bulkMaterial);
                    request.setMaterial(material);
                    request.setSupplier(supplier);
                    request.setCustomer(bulkOrder.getCustomer());
                    request.setStyle(bulkOrder.getStyle());
                    request.setItems(items);
                    savedRequests.add(productionMaterialRequestRepository.save(request));
                }
            }
        }

        // 3. 清理不再需要的需求
        var clearedCount = 0;
        var removedCount = 0;
        for (var entry : existingMap.entrySet()) {
            if (!processedKeys.contains(entry.getKey())) {
                var request = entry.getValue();
                var hasReceiptItem = receiptItemRepository.existsByProductionMaterialRequestId(request.getId());

                if (hasReceiptItem) {
                    request.clear();
                    productionMaterialRequestRepository.save(request);
                    clearedCount++;
                } else {
                    productionMaterialRequestRepository.delete(request);
                    removedCount++;
                }
            }
        }

        return new ProductionDemandResult(savedRequests, clearedCount, removedCount);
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
     * 创建生产需求明细
     */
    private Optional<ProductionMaterialRequestItem> createProductionRequestItem(BulkMaterial bulkMaterial, ProductionScheduleItem scheduleItem) {
        var bulkOrderItem = scheduleItem.getBulkOrderItem();
        if (bulkOrderItem == null) {
            return Optional.empty();
        }

        var scheduleQty = scheduleItem.getScheduleQty();
        if (scheduleQty == null || scheduleQty <= 0) {
            return Optional.empty();
        }

        return resolveMaterial(bulkMaterial, bulkOrderItem).map(material -> {
            var productionConsumption = bulkMaterial.getProductionConsumption();
            var purchaseConsumption = bulkMaterial.getPurchaseConsumption();

            var demandQty = NumberUtil.mul(scheduleQty, productionConsumption);
            var purchaseDemandQty = NumberUtil.mul(scheduleQty, purchaseConsumption);

            if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }

            return ProductionMaterialRequestItem
                .create(material, demandQty, productionConsumption, purchaseDemandQty, purchaseConsumption)
                .setProductionScheduleItem(scheduleItem)
                .setBulkOrderItem(bulkOrderItem);
        });
    }

    /**
     * 合并生产需求明细
     */
    private void mergeProductionRequestItems(ProductionMaterialRequest request, List<ProductionMaterialRequestItem> newItems) {
        var existingItemMap = request.getItems().stream()
            .filter(item -> item.getProductionScheduleItem() != null)
            .collect(Collectors.toMap(
                item -> item.getProductionScheduleItem().getId(),
                item -> item
            ));

        for (var newItem : newItems) {
            var scheduleItemId = newItem.getProductionScheduleItem().getId();
            var existing = existingItemMap.remove(scheduleItemId);

            if (existing != null) {
                existing.setDemandQty(newItem.getDemandQty());
                existing.setPurchaseDemandQty(newItem.getPurchaseDemandQty());
                existing.setProductionConsumption(newItem.getProductionConsumption());
                existing.setPurchaseConsumption(newItem.getPurchaseConsumption());
            } else {
                newItem.setRequest(request);
                request.getItems().add(newItem);
            }
        }

        request.getItems().removeAll(existingItemMap.values());
        request.tidy();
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
}
