package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialRepository;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrder;
import com.motiveschina.erp.domain.material.prepare.MaterialPrepOrderItem;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestItem;
import com.motiveschina.erp.domain.material.request.MaterialRequestPurpose;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceipt;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptItem;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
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
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialTransferRepository materialTransferRepository;
    private final ProductionMaterialReceiptRepository productionMaterialReceiptRepository;

    public void requestFor(MaterialPrepOrder preparation) {
        var customer = preparation.getCustomer();
        var styleNo = preparation.getStyleNo();
        var items = preparation.getItems();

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
        var existingRequests = materialRequestRepository.findByPreparationId(preparation.getId());
        var invalidRequests = new HashSet<>(existingRequests);

        for (var entry : itemGroup.entrySet()) {
            var requestItems = entry.getValue();
            var material = requestItems.get(0).getMaterial();

            var purpose = switch (preparation.getPurpose()) {
                case CUSTOMER_REQUIRED -> MaterialRequestPurpose.PREPARE_FOR_CUSTOMER;
                case INTERNAL_REQUIRED -> MaterialRequestPurpose.PREPARE_FOR_INTERNAL;
            };

            var request = existingRequests.stream()
                .filter(ep -> ep.getMaterial().hasTheSameId(material))
                .findFirst()
                .orElseGet(() -> MaterialRequest.create(material))
                .forMaterialPreparation(preparation.getId(), purpose)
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
            refreshBulkBomPurchaseProgress(bulkBom.getId());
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
        refreshBulkBomPurchaseProgress(bulkBom.getId());
    }

    public void removeFor(MaterialPrepOrder preparation) {
        var requests = materialRequestRepository.findByPreparationId(preparation.getId());
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
    }

    public void removeFor(BulkOrder order) {
        var requests = materialRequestRepository.findByBulkOrderId(order.getId());
        Long bulkBomId = order.getBomId();
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
        if (bulkBomId != null) {
            refreshBulkBomPurchaseProgress(bulkBomId);
        }
    }

    public void removeFor(BulkMaterial bulkMaterial) {
        var requests = materialRequestRepository.findByBulkMaterialId(bulkMaterial.getId());
        Long bulkBomId = bulkMaterial.getGroup().getBom().getId();
        for (MaterialRequest request : requests) {
            removeInvalidMaterialRequest(request);
        }
        refreshBulkBomPurchaseProgress(bulkBomId);
    }

    public void createSchedule(MaterialPurchase schedule) {
        var request = schedule.getRequest();
        AssertionUtils.must(request.isEffective(), "物料采购计划已作废，不允许创建采购计划");
        //save位置只有放在这里,下面查询汇算物料采购计划才能包含在内
        materialPurchaseRepository.save(schedule);
        var allSchedules = materialPurchaseRepository.findByRequestId(request.getId());
        request.updateQuantity(allSchedules);
        materialRequestRepository.save(request);

        this.pendingPurchase(request);
    }

    public void deleteSchedule(MaterialPurchase schedule) {
        var request = schedule.getRequest();
        materialPurchaseRepository.delete(schedule);

        var allSchedules = materialPurchaseRepository.findByRequestId(request.getId());
        request.updateQuantity(allSchedules);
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
                bomMaterial.completePurchase();
                bulkMaterialRepository.save(bomMaterial);
            }
        }
        if (request.getBulkBomId() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBomId());
        }
    }

    public void pendingPurchase(MaterialRequest request) {
        request.pendingPurchase();
        materialRequestRepository.save(request);

        if (null != request.getBulkMaterialId()) {
            var bomMaterial = bulkMaterialRepository.require(request.getBulkMaterialId());
            var purchaseCount = materialPurchaseRepository.countByBulkMaterialId(bomMaterial.getId());
            var transferCount = materialTransferRepository.countByBulkMaterialId(bomMaterial.getId());
            if (purchaseCount > 0 || transferCount > 0) {
                bomMaterial.toOngoing();
            } else {
                bomMaterial.toPending();
            }
            bulkMaterialRepository.save(bomMaterial);
        }
        if (request.getBulkBomId() != null) {
            refreshBulkBomPurchaseProgress(request.getBulkBomId());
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

    public void receive(ProductionMaterialReceipt receipt) {
        if (CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }
        var purchaseIds = receipt.getItems().stream()
            .map(ProductionMaterialReceiptItem::getPurchaseId)
            .distinct()
            .toList();
        var schedules = materialPurchaseRepository.findAllById(purchaseIds);
        for (var schedule : schedules) {
            var totalReceivedQty = productionMaterialReceiptRepository.sumReceivedQty(schedule.getId(), ProductionMaterialReceiptStatus.EFFECTIVE);
            schedule.updateReceivedQty(totalReceivedQty);
            materialPurchaseRepository.save(schedule);
        }
    }

    private MaterialRequestItem createRequestItem(MaterialPrepOrderItem item) {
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

    /**
     * 从数据库按条数统计该 BOM 下物料需求条数与已完成条数，更新到 BulkBom 的 demandQty、completedQty。
     */
    private void refreshBulkBomPurchaseProgress(Long bulkBomId) {
        List<MaterialRequest> requests = materialRequestRepository.findByBulkBomId(bulkBomId);
        long demandCount = requests.size();
        long completedCount = requests.stream().filter(MaterialRequest::isCompleted).count();
        BulkBom bulkBom = bulkBomRepository.require(bulkBomId);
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
