package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.material.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderItem;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.receive.*;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
    private final MaterialTransferRepository materialTransferRepository;
    public void requestFor(MaterialPurchaseOrder order) {
        var customer = order.getCustomer();
        var styleNo = order.getStyleNo();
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

        var itemGroup = allItems.stream().collect(Collectors.groupingBy(MaterialRequestItem::buildGroupKey));
        var existingRequests = materialRequestRepository.findByPurchaseOrderId(order.getId());
        var invalidRequests = new HashSet<>(existingRequests);

        for (var entry : itemGroup.entrySet()) {
            var requestItems = entry.getValue();
            var material = requestItems.get(0).getMaterial();

            var purpose = MaterialRequestPurpose.valueOf(order.getPurpose().name());

            var request = existingRequests.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(material))
                .findFirst()
                .orElseGet(() -> MaterialRequest.create(material))
                .forPurchaseOrder(order.getId(), purpose)
                .setStyle(styleNo)
                .setCustomer(customer)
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
        var customer = bulkBom.getCustomer();
        var styleNo = bulkBom.getStyleNo();

        var allItems = order.getItems()
            .stream()
            .map(item -> createRequestItem(bulkMaterial, item))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .filter(MaterialRequestItem::isActive)
            .toList();

        if (allItems.isEmpty()) {
            var existingRequests = materialRequestRepository.findByBulkOrderIdAndBulkMaterialId(order.getId(), bulkMaterial.getId());
            for (MaterialRequest request : existingRequests) {
                removeInvalidMaterialRequest(request);
            }
            refreshBulkBomPurchaseProgress(bulkBom);
            return;
        }

        var existingRequests = materialRequestRepository.findByBulkOrderIdAndBulkMaterialId(order.getId(), bulkMaterial.getId());
        var itemGroup = allItems.stream().collect(Collectors.groupingBy(MaterialRequestItem::buildGroupKey));
        var invalidRequests = new HashSet<>(existingRequests);

        for (var entry : itemGroup.entrySet()) {
            var items = entry.getValue();
            var bomMaterial = items.get(0).getMaterial();

            var request = existingRequests.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(bomMaterial))
                .findFirst()
                .orElseGet(() -> MaterialRequest.create(bomMaterial))
                .forBulkOrder(order.getId(), bulkMaterial.getBom().getId(), bulkMaterial.getId())
                .setStyle(styleNo)
                .setCustomer(customer)
                .setItems(items);

            materialRequestRepository.save(request);
            invalidRequests.remove(request);
        }

        for (MaterialRequest request : invalidRequests) {
            removeInvalidMaterialRequest(request);
        }
        refreshBulkBomPurchaseProgress(bulkBom);
    }

    public void removeFor(MaterialPurchaseOrder order) {
        var requests = materialRequestRepository.findByPurchaseOrderId(order.getId());
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
    }

    public void removeFor(BulkOrder order) {
        var requests = materialRequestRepository.findByBulkOrderId(order.getId());
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
        if (order.getBom() != null) {
            refreshBulkBomPurchaseProgress(order.getBom());
        }
    }

    public void removeFor(BulkMaterial bulkMaterial) {
        var requests = materialRequestRepository.findByBulkMaterialId(bulkMaterial.getId());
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

        if (null != request.getBulkMaterialId()) {
            var hasUnCompleted = materialRequestRepository.existsByBulkMaterialIdAndIsCompleted(request.getBulkMaterialId(), false);
            if (!hasUnCompleted) {
                var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterialId());
                bomMaterial.setProgress(BulkMaterialProgress.COMPLETED);
                bulkMaterialRepository.save(bomMaterial);
            }
        }
        if (request.getBulkBomId() != null) {
            var bulkBom = bulkBomRepository.require(request.getBulkBomId());
            refreshBulkBomPurchaseProgress(bulkBom);
        }
    }

    public void pendingPurchase(MaterialRequest request) {
        request.pendingPurchase();
        materialRequestRepository.save(request);

        if (null != request.getBulkMaterialId()) {
            var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterialId());
            var purchaseCount = materialPurchaseScheduleRepository.countByBulkMaterialId(bomMaterial.getId());
            var transferCount = materialTransferRepository.countByBulkMaterialId(bomMaterial.getId());
            if (purchaseCount > 0 || transferCount > 0) {
                bomMaterial.setProgress(BulkMaterialProgress.ONGOING);
            } else {
                bomMaterial.setProgress(BulkMaterialProgress.PENDING);
            }
            bulkMaterialRepository.save(bomMaterial);
        }
        if (request.getBulkBomId() != null) {
            var bulkBom = bulkBomRepository.require(request.getBulkBomId());
            refreshBulkBomPurchaseProgress(bulkBom);
        }
    }

    public void createTransfer(MaterialTransfer transfer) {
        var request = transfer.getRequest();
        //必须先执行,否则下面的allTransfers查询不到
        materialTransferRepository.save(transfer);
        var allTransfers = materialTransferRepository.findByRequestId(request.getId());
        request.updateTransferQuantity(allTransfers);
        materialRequestRepository.save(request);

        this.pendingPurchase(request);
    }

    public void deleteTransfer(MaterialTransfer transfer) {
        var request = transfer.getRequest();
        materialTransferRepository.delete(transfer);

        var allTransfers = materialTransferRepository.findByRequestId(request.getId());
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
        List<MaterialRequest> requests = materialRequestRepository.findByBulkBomId(bulkBom.getId());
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

    public record ActuallyMaterial(Material material, BigDecimal consumption) {

    }

}
