package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionManager {

    private final BulkOrderRepository bulkOrderRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;
    private final ProductionContractGenerator productionContractGenerator;

    public void request(BulkOrder order) {
        if (!order.isEffective()) {
            return;
        }
        if (productionScheduleRepository.existsByBulkOrderId(order.getId())) {
            return;
        }
        var schedule = ProductionSchedule.create(order);
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        order.setProductionStatus(CompleteStatus.PENDING);
        bulkOrderRepository.save(order);
    }

    public void report(ProductionReport report) {
        productionReportRepository.save(report);

        var schedule = report.getSchedule();
        var allReports = productionReportRepository.findByScheduleId(schedule.getId());
        schedule.updateProducedQuantity(allReports);
        productionScheduleRepository.save(schedule);
    }

    public void deleteReport(ProductionReport report) {
        productionReportRepository.delete(report);

        var schedule = report.getSchedule();
        var allReports = productionReportRepository.findByScheduleId(schedule.getId());
        schedule.updateProducedQuantity(allReports);
        productionScheduleRepository.save(schedule);
    }

    public void delivery(DeliveryBooking booking) {
        for (BulkShipment bulkShipment : bulkShipmentRepository.findByDeliveryBookingId(booking.getId())) {
            var scheduleRef = bulkShipment.getProductionSchedule();
            if (scheduleRef == null) {
                continue;
            }
            var schedule = productionScheduleRepository.require(scheduleRef.getId());

            var totalDelivered = bulkShipmentRepository.sumQuantityByProductionScheduleIdAndStatus(
                schedule.getId(), BulkShipmentStatus.EFFECTIVE);
            schedule.setDeliveredQty(totalDelivered);

            var hasAnyShipment = totalDelivered != null && totalDelivered > 0;
            var hasFinalShipment = bulkShipmentRepository.existsByProductionScheduleIdAndStatus(
                schedule.getId(), BulkShipmentStatus.EFFECTIVE);

            schedule.setDeliveryStatus(CompleteStatus.PENDING);
            if (hasAnyShipment) {
                schedule.setDeliveryStatus(CompleteStatus.ONGOING);
            }

            var bulkOrder = schedule.getBulkOrder();
            bulkOrder.setStatus(BulkOrderStatus.EFFECTIVE);
            if (hasFinalShipment) {
                schedule.setDeliveryStatus(CompleteStatus.COMPLETED);
                bulkOrder.setStatus(BulkOrderStatus.DELIVERED);
                bulkOrderRepository.save(bulkOrder);
            }

            productionScheduleRepository.save(schedule);
        }
    }

    public void generateContractFileIfPossible(ProductionContract contract) throws Exception {
        if (contract.getClause() != null ||
            (contract.getClauseContent() != null && !contract.getClauseContent().isBlank())) {
            var sysFile = productionContractGenerator.generateContract(contract);
            contract.setContractFile(sysFile);
        }
    }

    public void confirmMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        refreshRequestReceivedQty(receipt);
    }

    public void cancelMaterialPurchaseReceipt(MaterialPurchaseReceipt receipt) {
        refreshRequestReceivedQty(receipt);
    }

    private void refreshRequestReceivedQty(MaterialPurchaseReceipt receipt) {
        if (receipt == null || receipt.getItems() == null || receipt.getItems().isEmpty()) {
            return;
        }
        var requests = receipt.getItems().stream()
            .map(item -> item.getProductionMaterialRequest())
            .filter(request -> request != null && request.getId() != null)
            .distinct()
            .toList();
        for (var request : requests) {
            var receivedQty = receiptItemRepository.findByProductionMaterialRequestId(request.getId()).stream()
                .filter(item -> item.getReceipt().getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE)
                .map(item -> item.getReceiveQty() != null ? item.getReceiveQty() : java.math.BigDecimal.ZERO)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            request.setReceivedQty(receivedQty);
            productionMaterialRequestRepository.save(request);
        }
    }
}