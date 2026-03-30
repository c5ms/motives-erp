package com.motiveschina.erp.application.service.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 物料需求计算器
 * <p>
 * 负责采购物料需求和生产物料需求的计算、合并、更新。
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>采购需求：基于订单数量 × 采购单耗，用于采购计划</li>
 *   <li>生产需求：基于排产数量 × 大货单耗，用于生产发料</li>
 *   <li>采购分发需求：基于排产数量 × 采购单耗，用于采购分发计算</li>
 * </ul>
 *
 * <h3>计算流程</h3>
 * <ol>
 *   <li>解析物料：根据SKU配置确定实际物料</li>
 *   <li>计算数量：数量 × 单耗 = 需求量</li>
 *   <li>分组汇总：按物料+供应商分组</li>
 *   <li>合并更新：匹配现有需求，增量更新</li>
 *   <li>清理无效：删除或清空不再需要的需求</li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialDemandCalculator {

    private final MaterialRepository materialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;

    // ==================== 采购物料需求计算 ====================

    /**
     * 计算采购物料需求（基于大货订单）
     * <p>
     * 触发场景：BOM物料确认后，为每个有效订单生成采购需求。
     * </p>
     *
     * @param bulkMaterial 物料清单物料
     * @param order        大货订单
     * @return 计算结果，包含创建/更新的需求列表
     */
    public PurchaseDemandResult calculatePurchaseDemand(BulkMaterial bulkMaterial, BulkOrder order) {
        var bulkBom = bulkMaterial.getGroup().getBom();

        // 1. 计算需求明细
        var newItems = calculatePurchaseDemandItems(bulkMaterial, order.getItems());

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
                // 更新现有需求
                existing.setItems(items);
                savedRequests.add(materialRequestRepository.save(existing));
            } else {
                // 创建新需求
                var request = createPurchaseRequest(bulkMaterial, order, items);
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
     * 计算采购物料需求（基于物料采购订单）
     * <p>
     * 触发场景：创建物料采购订单时，直接生成采购需求。
     * </p>
     *
     * @param order 物料采购订单
     * @return 计算结果
     */
    public PurchaseDemandResult calculatePurchaseDemand(MaterialPurchaseOrder order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return PurchaseDemandResult.empty();
        }

        // 1. 计算需求明细
        var newItems = order.getItems().stream()
            .map(this::createPurchaseRequestItem)
            .filter(Objects::nonNull)
            .filter(MaterialRequestItem::isActive)
            .toList();

        if (newItems.isEmpty()) {
            return PurchaseDemandResult.empty();
        }

        // 2. 获取现有需求
        var existingRequests = materialRequestRepository.findByPurchaseOrder_Id(order.getId());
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
                var request = createPurchaseRequest(order, items);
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
     * 删除采购物料需求
     * <p>
     * 触发场景：订单删除、物料从BOM移除、采购订单删除。
     * </p>
     *
     * @param order 大货订单
     * @return 删除的数量
     */
    public int removePurchaseDemand(BulkOrder order) {
        var requests = materialRequestRepository.findByBulkOrder_Id(order.getId());
        for (var request : requests) {
            removePurchaseRequest(request);
        }
        return requests.size();
    }

    public int removePurchaseDemand(BulkMaterial bulkMaterial) {
        var requests = materialRequestRepository.findByBulkMaterial_Id(bulkMaterial.getId());
        for (var request : requests) {
            removePurchaseRequest(request);
        }
        return requests.size();
    }

    public int removePurchaseDemand(MaterialPurchaseOrder order) {
        var requests = materialRequestRepository.findByPurchaseOrder_Id(order.getId());
        for (var request : requests) {
            removePurchaseRequest(request);
        }
        return requests.size();
    }

    // ==================== 生产物料需求计算 ====================

    /**
     * 计算生产物料需求
     * <p>
     * 触发场景：排产确认后，为每个物料生成生产需求。
     * </p>
     *
     * <h4>计算规则</h4>
     * <ul>
     *   <li>生产需求量 = 排产数量 × 大货单耗（用于齐料判断）</li>
     *   <li>采购需求量 = 排产数量 × 采购单耗（用于分发计算）</li>
     * </ul>
     *
     * <h4>合并策略</h4>
     * <ul>
     *   <li>已分发需求：保留，更新明细数量</li>
     *   <li>未分发需求：匹配则更新，不匹配则删除</li>
     * </ul>
     *
     * @param schedule  生产排期
     * @param materials 物料清单列表
     * @return 计算结果
     */
    public ProductionDemandResult calculateProductionDemand(ProductionSchedule schedule, List<BulkMaterial> materials) {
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
            .collect(Collectors.toMap(this::productionRequestKey, r -> r));

        // 2. 计算新需求并合并
        var savedRequests = new ArrayList<ProductionMaterialRequest>();
        var processedKeys = new HashSet<String>();

        for (var bulkMaterial : materials) {
            if (!bulkMaterial.canGenerateMaterialRequest()) {
                continue;
            }

            // 计算该物料的所有需求明细
            var newItems = calculateProductionDemandItems(bulkMaterial, scheduleItems);
            if (newItems.isEmpty()) {
                continue;
            }

            // 按物料+供应商分组
            var itemGroups = newItems.stream()
                .collect(Collectors.groupingBy(ProductionMaterialRequestItem::groupKey));

            for (var entry : itemGroups.entrySet()) {
                var items = entry.getValue();
                var material = items.get(0).getMaterial();
                var supplier = items.get(0).getSupplier();

                var key = productionRequestKey(schedule, bulkMaterial, material, supplier);
                processedKeys.add(key);

                var existing = existingMap.get(key);
                if (existing != null) {
                    // 更新现有需求：匹配明细，增量更新
                    mergeProductionRequestItems(existing, items);
                    savedRequests.add(productionMaterialRequestRepository.save(existing));
                } else {
                    // 创建新需求
                    var request = createProductionRequest(schedule, bulkMaterial, bulkOrder, items);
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
                    // 已分发：清空明细，保留需求（数量变为0）
                    request.clear();
                    productionMaterialRequestRepository.save(request);
                    clearedCount++;
                } else {
                    // 未分发：直接删除
                    productionMaterialRequestRepository.delete(request);
                    removedCount++;
                }
            }
        }

        return new ProductionDemandResult(savedRequests, clearedCount, removedCount);
    }

    // ==================== 物料解析 ====================

    /**
     * 解析实际物料
     * <p>
     * 根据物料配置解析实际使用的物料：
     * <ul>
     *   <li>SKU模式：根据订单明细的颜色/尺码等属性匹配物料</li>
     *   <li>固定模式：直接返回配置的物料</li>
     * </ul>
     *
     * @param bulkMaterial  物料清单物料
     * @param bulkOrderItem 订单明细
     * @return 解析到的物料，可能为空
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

    // ==================== 私有方法：采购需求计算 ====================

    /**
     * 计算采购需求明细列表
     */
    private List<MaterialRequestItem> calculatePurchaseDemandItems(BulkMaterial bulkMaterial, List<BulkOrderItem> orderItems) {
        return orderItems.stream()
            .map(orderItem -> createPurchaseRequestItem(bulkMaterial, orderItem))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .filter(MaterialRequestItem::isActive)
            .toList();
    }

    /**
     * 创建单个采购需求明细
     * <p>
     * 计算：订单数量 × 采购单耗 = 需求量
     * </p>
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
     * 创建采购需求明细（从采购订单明细）
     */
    private MaterialRequestItem createPurchaseRequestItem(MaterialPurchaseOrderItem item) {
        if (item.getMaterial() == null) {
            return null;
        }
        var demandQty = item.getQuantity();
        if (demandQty == null || demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return MaterialRequestItem.create(item.getMaterial(), demandQty);
    }

    /**
     * 创建采购需求主实体
     */
    private MaterialRequest createPurchaseRequest(BulkMaterial bulkMaterial, BulkOrder order, List<MaterialRequestItem> items) {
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
        request.setPurpose(MaterialRequestPurpose.PURCHASE_FOR_BULK);
        request.setItems(items);
        return request;
    }

    /**
     * 创建采购需求主实体（从采购订单）
     */
    private MaterialRequest createPurchaseRequest(MaterialPurchaseOrder order, List<MaterialRequestItem> items) {
        var material = items.get(0).getMaterial();
        var request = new MaterialRequest();
        request.setMaterial(material);
        request.setSupplier(material.getSupplier());
        request.setIsCustomerSpecified(material.getIsCustomerSpecified());
        request.setPurchaseOrder(order);
        request.setPurpose(MaterialRequestPurpose.valueOf(order.getPurpose().name()));
        request.setStyle(order.getStyle());
        request.setCustomer(order.getCustomer());
        request.setItems(items);
        return request;
    }

    /**
     * 删除采购需求
     * <p>
     * 如果已关联采购计划，则清空明细保留记录；否则直接删除。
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

    // ==================== 私有方法：生产需求计算 ====================

    /**
     * 计算生产需求明细列表
     */
    private List<ProductionMaterialRequestItem> calculateProductionDemandItems(BulkMaterial bulkMaterial, List<ProductionScheduleItem> scheduleItems) {
        return scheduleItems.stream()
            .map(scheduleItem -> createProductionRequestItem(bulkMaterial, scheduleItem))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .filter(ProductionMaterialRequestItem::isActive)
            .toList();
    }

    /**
     * 创建单个生产需求明细
     * <p>
     * 计算：
     * <ul>
     *   <li>生产需求量 = 排产数量 × 大货单耗</li>
     *   <li>采购需求量 = 排产数量 × 采购单耗</li>
     * </ul>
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
     * 创建生产需求主实体
     */
    private ProductionMaterialRequest createProductionRequest(ProductionSchedule schedule, BulkMaterial bulkMaterial, BulkOrder bulkOrder, List<ProductionMaterialRequestItem> items) {
        var material = items.get(0).getMaterial();
        var supplier = items.get(0).getSupplier();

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
        return request;
    }

    /**
     * 合并生产需求明细
     * <p>
     * 按排期明细ID匹配：
     * <ul>
     *   <li>存在则更新数量和单耗</li>
     *   <li>不存在则新增明细</li>
     *   <li>多余的明细则删除</li>
     * </ul>
     */
    private void mergeProductionRequestItems(ProductionMaterialRequest request, List<ProductionMaterialRequestItem> newItems) {
        // 建立现有明细索引
        var existingItemMap = request.getItems().stream()
            .filter(item -> item.getProductionScheduleItem() != null)
            .collect(Collectors.toMap(
                item -> item.getProductionScheduleItem().getId(),
                item -> item
            ));

        // 更新或新增
        for (var newItem : newItems) {
            var scheduleItemId = newItem.getProductionScheduleItem().getId();
            var existing = existingItemMap.remove(scheduleItemId);

            if (existing != null) {
                // 更新现有明细
                existing.setDemandQty(newItem.getDemandQty());
                existing.setPurchaseDemandQty(newItem.getPurchaseDemandQty());
                existing.setProductionConsumption(newItem.getProductionConsumption());
                existing.setPurchaseConsumption(newItem.getPurchaseConsumption());
            } else {
                // 新增明细
                newItem.setRequest(request);
                request.getItems().add(newItem);
            }
        }

        // 删除不再需要的明细
        request.getItems().removeAll(existingItemMap.values());

        // 重新汇总
        request.tidy();
    }

    /**
     * 生成生产需求唯一键
     * <p>
     * 键 = 排期ID : 物料清单ID : 物料ID : 供应商ID
     * </p>
     */
    private String productionRequestKey(ProductionMaterialRequest request) {
        return productionRequestKey(
            request.getSchedule(),
            request.getBulkMaterial(),
            request.getMaterial(),
            request.getSupplier()
        );
    }

    private String productionRequestKey(ProductionSchedule schedule, BulkMaterial bulkMaterial, Material material, Supplier supplier) {
        return schedule.getId() + ":" +
            bulkMaterial.getId() + ":" +
            material.getId() + ":" +
            (supplier != null ? supplier.getId() : "null");
    }

    // ==================== 计算结果对象 ====================

    /**
     * 采购需求计算结果
     */
    public record PurchaseDemandResult(List<MaterialRequest> savedRequests, int removedCount) {
        public PurchaseDemandResult(List<MaterialRequest> savedRequests, int removedCount) {
            this.savedRequests = savedRequests != null ? savedRequests : List.of();
            this.removedCount = removedCount;
        }

        public static PurchaseDemandResult empty() {
            return new PurchaseDemandResult(List.of(), 0);
        }

    }

    /**
     * 生产需求计算结果
     */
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
}
