package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialProgress;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequest;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialManager {

    private final BulkBomRepository bulkBomRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialPurchaseScheduleRepository materialPurchaseScheduleRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;

    public void createSchedule(MaterialPurchaseSchedule purchaseSchedule) {
        var request = purchaseSchedule.getRequest();
        if (!request.isEffective()) {
            throw new IllegalStateException("物料采购计划已作废，不允许创建采购计划");
        }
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

    public void createTransferSchedule(MaterialTransferSchedule transfer) {
        var request = transfer.getRequest();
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

    public void completePurchase(MaterialRequest request) {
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

    private static final List<DeliveryRequestStatus> SHIPPED_STATUSES =
        List.of(DeliveryRequestStatus.SHIPPED, DeliveryRequestStatus.DELIVERED);

    public void delivery(DeliveryBooking booking) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        var shippedRequestIds = requests.stream()
            .filter(r -> SHIPPED_STATUSES.contains(r.getStatus()))
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();

        var affectedItemIds = shippedRequestIds.isEmpty()
            ? requests.stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
            .map(s -> s.getReceiptItem() != null ? s.getReceiptItem().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList()
            : shippedRequestIds.stream()
            .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
            .map(s -> s.getReceiptItem() != null ? s.getReceiptItem().getId() : null)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        if (!affectedItemIds.isEmpty()) {
            var items = receiptItemRepository.findAllById(affectedItemIds);
            items.forEach(item -> item.setIsShipped(true));
            receiptItemRepository.saveAll(items);
        }
    }

    private void refreshBulkBomPurchaseProgress(BulkBom bulkBom) {
        List<MaterialRequest> requests = materialRequestRepository.findByBulkBom_Id(bulkBom.getId());
        long demandCount = requests.size();
        long completedCount = requests.stream().filter(MaterialRequest::getIsCompleted).count();
        bulkBom.setDemandQty(java.math.BigDecimal.valueOf(demandCount));
        bulkBom.setCompletedQty(java.math.BigDecimal.valueOf(completedCount));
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
}