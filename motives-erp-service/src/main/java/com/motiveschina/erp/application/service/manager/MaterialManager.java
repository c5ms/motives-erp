package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.bom.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderItem;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialManager {

    private final BulkBomRepository bulkBomRepository;
    private final MaterialRepository materialRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;

    public void requestFor(MaterialPurchaseOrder order) {
        var items = order.getItems();

        if (items == null || items.isEmpty()) {
            return;
        }

        var allItems = items.stream()
            .map(this::createRequestItem)
            .filter(Objects::nonNull)
            .filter(MaterialRequestItem::isActive)
            .toList();

        if (allItems.isEmpty()) {
            return;
        }

        var itemGroup = allItems.stream().collect(Collectors.groupingBy(MaterialRequestItem::groupKey));
        var existingRequests = materialRequestRepository.findByPurchaseOrder_Id(order.getId());
        var invalidRequests = new HashSet<>(existingRequests);

        for (var entry : itemGroup.entrySet()) {
            var requestItems = entry.getValue();
            var material = requestItems.get(0).getMaterial();

            var request = existingRequests.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(material))
                .findFirst()
                .orElseGet(MaterialRequest::new)
                .setMaterial(material)
                .setSupplier(material.getSupplier())
                .setIsCustomerSpecified(material.getIsCustomerSpecified())
                .setPurchaseOrder(order)
                .setPurpose(MaterialRequestPurpose.valueOf(order.getPurpose().name()))
                .setStyle(order.getStyle())
                .setCustomer(order.getCustomer())
                .setItems(requestItems);

            materialRequestRepository.save(request);
            invalidRequests.remove(request);
        }

        for (MaterialRequest request : invalidRequests) {
            removeInvalidMaterialRequest(request);
        }
    }

    public void requestFor(BulkMaterial bulkMaterial, BulkOrder order) {
        var bulkBom = bulkMaterial.getGroup().getBom();

        var allItems = order.getItems()
            .stream()
            .map(item -> createRequestItem(bulkMaterial, item))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .filter(MaterialRequestItem::isActive)
            .toList();

        if (allItems.isEmpty()) {
            var existingRequests = materialRequestRepository.findByBulkOrder_IdAndBulkMaterial_Id(order.getId(), bulkMaterial.getId());
            for (MaterialRequest request : existingRequests) {
                removeInvalidMaterialRequest(request);
            }
            refreshBulkBomPurchaseProgress(bulkBom);
            return;
        }

        var existingRequests = materialRequestRepository.findByBulkOrder_IdAndBulkMaterial_Id(order.getId(), bulkMaterial.getId());
        var itemGroup = allItems.stream().collect(Collectors.groupingBy(MaterialRequestItem::groupKey));
        var invalidRequests = new HashSet<>(existingRequests);

        for (var entry : itemGroup.entrySet()) {
            var items = entry.getValue();
            var material = items.get(0).getMaterial();

            var request = existingRequests.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(material))
                .findFirst()
                .orElseGet(MaterialRequest::new)
                .setItems(items)
                .setMaterial(material)
                .setSupplier(material.getSupplier())
                .setIsCustomerSpecified(bulkMaterial.isCustomerSpecified())
                .setBulkOrder(order)
                .setBulkBom(bulkMaterial.getBom())
                .setStyle(order.getStyle())
                .setCustomer(order.getCustomer())
                .setBulkMaterial(bulkMaterial)
                .setPurpose(MaterialRequestPurpose.PURCHASE_FOR_BULK);
            ;

            materialRequestRepository.save(request);
            invalidRequests.remove(request);
        }

        for (MaterialRequest request : invalidRequests) {
            removeInvalidMaterialRequest(request);
        }
        refreshBulkBomPurchaseProgress(bulkBom);
    }

    public void removeFor(MaterialPurchaseOrder order) {
        var requests = materialRequestRepository.findByPurchaseOrder_Id(order.getId());
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
    }

    public void removeFor(BulkOrder order) {
        var requests = materialRequestRepository.findByBulkOrder_Id(order.getId());
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
        if (order.getBom() != null) {
            refreshBulkBomPurchaseProgress(order.getBom());
        }
    }

    public void removeFor(BulkMaterial bulkMaterial) {
        var requests = materialRequestRepository.findByBulkMaterial_Id(bulkMaterial.getId());
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
        refreshBulkBomPurchaseProgress(bulkMaterial.getGroup().getBom());
    }

    public void createSchedule(MaterialPurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();
        AssertionUtils.must(request.isEffective(), "物料采购计划已作废，不允许创建采购计划");
        materialPurchaseScheduleRepository.save(purchaseSchedule);
        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);

        this.pendingPurchase(request);
    }

    public void deleteSchedule(MaterialPurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();
        AssertionUtils.must(!materialPurchaseShipmentRepository.existsByPurchaseScheduleId(purchaseSchedule.getId()), "已生成发货单，不可删除");
        AssertionUtils.must(!materialPurchaseReceiptItemRepository.existsByPurchaseId(purchaseSchedule.getId()), "已生成收料单，不可删除");
        AssertionUtils.must(!materialPurchaseReturnRepository.existsByPurchaseId(purchaseSchedule.getId()), "已生成退料单，不可删除");

        materialPurchaseScheduleRepository.delete(purchaseSchedule);

        var allPurchaseSchedules = materialPurchaseScheduleRepository.findByRequestId(request.getId());
        request.updateQuantity(allPurchaseSchedules);
        materialRequestRepository.save(request);

        if (request.isEmpty()) {
            removeInvalidMaterialRequest(request);
            return;
        }

        this.pendingPurchase(request);
    }

    public void completePurchase(MaterialRequest request) {
        request.completePurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var hasUnCompleted = materialRequestRepository.existsByBulkMaterial_IdAndIsCompleted(request.getBulkMaterial().getId(), false);
            if (!hasUnCompleted) {
                var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
                bomMaterial.setProgress(BulkMaterialProgress.COMPLETED);
                bulkMaterialRepository.save(bomMaterial);
            }
        }
        if (request.getBulkBom() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBom());
        }
    }

    public void pendingPurchase(MaterialRequest request) {
        request.pendingPurchase();
        materialRequestRepository.save(request);

        if (request.getBulkMaterial() != null) {
            var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterial().getId());
            var purchaseCount = materialPurchaseScheduleRepository.countByBulkMaterial_Id(bomMaterial.getId());
            var transferCount = materialTransferScheduleRepository.countByBulkMaterialId(bomMaterial.getId());
            if (purchaseCount > 0 || transferCount > 0) {
                bomMaterial.setProgress(BulkMaterialProgress.ONGOING);
            } else {
                bomMaterial.setProgress(BulkMaterialProgress.PENDING);
            }
            bulkMaterialRepository.save(bomMaterial);
        }
        if (request.getBulkBom() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBom());
        }
    }

    public void createTransferSchedule(MaterialTransferSchedule transfer) {
        var request = transfer.getRequest();
        //必须先执行,否则下面的allTransfers查询不到
        materialTransferScheduleRepository.save(transfer);
        var allTransfers = materialTransferScheduleRepository.findByRequestId(request.getId());
        request.updateTransferQuantity(allTransfers);
        materialRequestRepository.save(request);

        this.pendingPurchase(request);
    }

    public void deleteTransferSchedule(MaterialTransferSchedule transfer) {
        var request = transfer.getRequest();
        materialTransferScheduleRepository.delete(transfer);

        var allTransfers = materialTransferScheduleRepository.findByRequestId(request.getId());
        request.updateTransferQuantity(allTransfers);
        materialRequestRepository.save(request);

        if (request.isEmpty()) {
            removeInvalidMaterialRequest(request);
            return;
        }

        this.pendingPurchase(request);
    }

    private Optional<MaterialRequestItem> createRequestItem(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        if (!bulkMaterial.canGenerateMaterialRequest()) {
            return Optional.empty();
        }
        return this.getActuallyMaterial(bulkMaterial, bulkOrderItem).map(actuallyMaterial -> {
            var orderQuantity = bulkOrderItem.getTotalQuantity();
            if (orderQuantity == null || orderQuantity <= 0) {
                return null;
            }

            var materialConsumption = actuallyMaterial.consumption();
            var demandQty = materialConsumption.multiply(BigDecimal.valueOf(orderQuantity));
            if (demandQty.compareTo(BigDecimal.ZERO) <= 0) {
                return null;
            }

            return MaterialRequestItem
                .create(actuallyMaterial.material(), demandQty)
                .setSupplier(actuallyMaterial.material().getSupplier())
                .setBulkOrderItemId(bulkOrderItem.getId())
                .setConsumption(materialConsumption);
        });
    }

    public Optional<ActuallyMaterial> getActuallyMaterial(BulkMaterial bulkMaterial, BulkOrderItem bulkOrderItem) {
        var bom = bulkMaterial.getGroup();
        Material material;

        if (bulkMaterial.isSkuBased()) {
            var itemSku = bom.createSku(bulkOrderItem);
            if (itemSku.isEmpty()) {
                return Optional.empty();
            }
            var materialId = bulkMaterial.getMaterialBySku(itemSku.getCode());
            if (materialId.isEmpty()) {
                return Optional.empty();
            }
            material = materialRepository.require(materialId.get());
        } else {
            material = bulkMaterial.getMaterial();
        }

        if (material == null) {
            return Optional.empty();
        }

        var materialConsumption = bulkMaterial.getConsumptionBy(bulkOrderItem.getSize());

        var actuallyMaterial = new ActuallyMaterial(material, materialConsumption);
        return Optional.of(actuallyMaterial);
    }

    private MaterialRequestItem createRequestItem(MaterialPurchaseOrderItem item) {
        if (item.getMaterial() == null) {
            return null;
        }
        var demandQty = item.getQuantity();
        if (demandQty == null || demandQty.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        var material = item.getMaterial();
        return MaterialRequestItem
            .create(material, demandQty);
    }

    private void refreshBulkBomPurchaseProgress(BulkBom bulkBom) {
        List<MaterialRequest> requests = materialRequestRepository.findByBulkBom_Id(bulkBom.getId());
        long demandCount = requests.size();
        long completedCount = requests.stream().filter(MaterialRequest::getIsCompleted).count();
        bulkBom.setDemandQty(BigDecimal.valueOf(demandCount));
        bulkBom.setCompletedQty(BigDecimal.valueOf(completedCount));
        bulkBomRepository.save(bulkBom);
    }

    private void removeInvalidMaterialRequest(MaterialRequest request) {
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

    private static final List<DeliveryRequestStatus> SHIPPED_STATUSES = List.of(DeliveryRequestStatus.SHIPPED, DeliveryRequestStatus.DELIVERED);

    /**
     * 统计订舱下物料出运情况并回写采购计划（仅当委托状态为已出运/已送达时汇总，取消出运时按全局重算）
     */
    public void delivery(DeliveryBooking booking) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var shippedRequestIds = requests.stream()
            .filter(r -> SHIPPED_STATUSES.contains(r.getStatus()))
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        if (!shippedRequestIds.isEmpty()) {
            var allShipments = shippedRequestIds.stream()
                .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
                .toList();
            Map<Long, BigDecimal> scheduleIdToSum = allShipments.stream()
                .filter(s -> s.getPurchaseSchedule() != null && s.getPurchaseSchedule().getId() != null)
                .collect(Collectors.groupingBy(s -> s.getPurchaseSchedule().getId(),
                    Collectors.reducing(BigDecimal.ZERO, MaterialPurchaseShipment::getShipQuantity, BigDecimal::add)));
            for (var entry : scheduleIdToSum.entrySet()) {
                updateScheduleShipped(entry.getKey(), entry.getValue());
            }
        } else {
            var affectedScheduleIds = requests.stream()
                .map(DeliveryRequest::getId)
                .filter(Objects::nonNull)
                .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
                .map(s -> s.getPurchaseSchedule() != null ? s.getPurchaseSchedule().getId() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            for (Long scheduleId : affectedScheduleIds) {
                var sum = materialPurchaseShipmentRepository.sumShipQuantityByPurchaseScheduleIdAndDeliveryRequestStatusIn(scheduleId, SHIPPED_STATUSES);
                updateScheduleShipped(scheduleId, sum);
            }
        }
    }

    private void updateScheduleShipped(Long scheduleId, BigDecimal sum) {
        var schedule = materialPurchaseScheduleRepository.require(scheduleId);
        var qty = sum != null ? sum : BigDecimal.ZERO;
        schedule.setShippedQty(qty);
        schedule.setIsShipped(schedule.getPurchaseQuantity() != null && qty.compareTo(schedule.getPurchaseQuantity()) >= 0);
        materialPurchaseScheduleRepository.save(schedule);
    }

    public record ActuallyMaterial(Material material, BigDecimal consumption) {

    }

}
