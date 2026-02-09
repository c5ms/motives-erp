package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentDeliveryStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrder;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderItem;
import com.motiveschina.erp.domain.logistics.order.DeliveryOrderStatus;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 物流协调：出运申请与货运单的关联、大货出运与货运单号的传递。
 */
@Component
@RequiredArgsConstructor
public class LogisticsManager {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;

    /**
     * 将多个出运申请加入货运单：为每个申请创建出运明细、标记申请已合并、将货运单号写入对应大货出运。
     */
    @Transactional(rollbackFor = Exception.class)
    public void addDeliveryRequestsToOrder(DeliveryOrder order, List<Long> deliveryRequestIds) {
        AssertionUtils.must(order.getStatus() == DeliveryOrderStatus.DRAFT, "只有草稿状态可添加出运申请");
        if (CollectionUtils.isEmpty(deliveryRequestIds)) {
            return;
        }
        var existingBulkShipmentIds = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .map(DeliveryOrderItem::getBulkShipmentId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        var existingRequestIds = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .map(DeliveryOrderItem::getDeliveryRequestId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        for (Long requestId : deliveryRequestIds) {
            if (requestId == null || existingRequestIds.contains(requestId)) {
                continue;
            }
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null || request.getStatus() != DeliveryRequestStatus.PENDING) {
                continue;
            }
            if (request.getBulkShipmentId() == null || existingBulkShipmentIds.contains(request.getBulkShipmentId())) {
                continue;
            }
            var shipment = bulkShipmentRepository.findById(request.getBulkShipmentId()).orElse(null);
            if (shipment == null || shipment.getCustomer() == null || order.getCustomer() == null
                || !Objects.equals(shipment.getCustomer().getId(), order.getCustomer().getId())) {
                continue;
            }
            var item = new DeliveryOrderItem();
            item.setDeliveryOrder(order);
            item.setBulkShipmentId(shipment.getId());
            item.setDeliveryRequestId(request.getId());
            item.setQuantity(shipment.getQuantity() != null ? shipment.getQuantity() : 0);
            item.setGrossWeight(shipment.getGrossWeight());
            item.setNetWeight(shipment.getNetWeight());
            order.getItems().add(item);
            request.assignTo(order.getId());
            shipment.setDeliveryOrderId(order.getId());
            shipment.setDeliveryStatus(BulkShipmentDeliveryStatus.ONGOING);
            deliveryRequestRepository.save(request);
            bulkShipmentRepository.save(shipment);
            existingBulkShipmentIds.add(shipment.getId());
            existingRequestIds.add(request.getId());
        }
    }

    /**
     * 出运明细移除时：若该明细来自出运申请，则解除申请与货运单的关联并清除大货出运上的货运单号。
     */
    @Transactional(rollbackFor = Exception.class)
    public void onDeliveryOrderItemRemoved(DeliveryOrderItem item) {
        if (item.getDeliveryRequestId() == null) {
            return;
        }
        deliveryRequestRepository.findById(item.getDeliveryRequestId()).ifPresent(req -> {
            req.unassign();
            deliveryRequestRepository.save(req);
        });
        if (item.getBulkShipmentId() != null) {
            bulkShipmentRepository.findById(item.getBulkShipmentId()).ifPresent(ship -> {
                ship.setDeliveryOrderId(null);
                ship.setDeliveryStatus(BulkShipmentDeliveryStatus.PENDING);
                bulkShipmentRepository.save(ship);
            });
        }
    }

    /**
     * 货运单删除或撤销时，解除其下所有出运申请及大货出运的关联。
     */
    @Transactional(rollbackFor = Exception.class)
    public void onDeliveryOrderDetached(Long deliveryOrderId) {
        if (deliveryOrderId == null) {
            return;
        }
        var requests = deliveryRequestRepository.findByDeliveryOrderId(deliveryOrderId);
        for (var req : requests) {
            req.unassign();
            deliveryRequestRepository.save(req);
            if (req.getBulkShipmentId() != null) {
                bulkShipmentRepository.findById(req.getBulkShipmentId()).ifPresent(ship -> {
                    ship.setDeliveryOrderId(null);
                    ship.setDeliveryStatus(BulkShipmentDeliveryStatus.PENDING);
                    bulkShipmentRepository.save(ship);
                });
            }
        }
    }
}
