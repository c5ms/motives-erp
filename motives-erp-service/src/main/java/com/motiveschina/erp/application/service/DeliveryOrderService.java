package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.DeliveryOrderCreateCommand;
import com.motiveschina.erp.application.model.dto.DeliveryOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderItemDto;
import com.motiveschina.erp.application.model.query.DeliveryOrderQuery;
import com.motiveschina.erp.application.service.manager.LogisticsManager;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.*;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.shipment.TransportType;
import com.motiveschina.erp.domain.logistics.core.DeliveryType;
import com.motiveschina.erp.domain.logistics.order.*;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequest;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.logistics.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.shared.model.PartnerInfo;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryOrderService {

    private final DeliveryOrderRepository deliveryOrderRepository;
    private final CustomerRepository customerRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final LogisticsManager logisticsManager;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final ProductionManager productionManager;

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder create(DeliveryOrderCreateCommand command) {
        var order = new DeliveryOrder();
        order.setNo(ServiceUtils.nextNo(NoType.DELIVERY_ORDER));
        order.setCustomer(customerRepository.require(command.getCustomerId()));
        order.setDeliveryType(command.getDeliveryType() != null ? command.getDeliveryType() : DeliveryType.BULK);
        order.setInvoiceNos(List.of());
        order.setRemark(command.getRemark());
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder save(DeliveryOrderDto dto) {
        var order = Optional.ofNullable(dto.getId()).map(deliveryOrderRepository::require).orElseGet(DeliveryOrder::new);
        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.DELIVERY_ORDER));
        } else {
            AssertionUtils.must(order.getStatus() == null || order.getStatus() == DeliveryOrderStatus.DRAFT, "已生效的货运单不允许修改");
        }
        order.setCustomer(customerRepository.require(dto.getCustomerId()));
        order.setInvoiceNos(dto.getInvoiceNos());
        order.setDeliveryType(dto.getDeliveryType());
        order.setProductNameCn(dto.getProductNameCn());
        order.setProductNameEn(dto.getProductNameEn());
        order.setShipper(toPartnerInfo(dto.getShipper()));
        order.setConsignee(toPartnerInfo(dto.getConsignee()));
        order.setNotifier(toPartnerInfo(dto.getNotifier()));
        order.setOriginPort(dto.getOriginPort());
        order.setDestinationPort(dto.getDestinationPort());
        order.setQuantity(dto.getQuantity());
        order.setGrossWeight(dto.getGrossWeight());
        order.setArrivalDate(dto.getArrivalDate());
        order.setDepartureDate(dto.getDepartureDate());
        order.setBoxes(dto.getBoxes());
        order.setVolume(dto.getVolume());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setTransportType(dto.getTransportType());
        order.setIncoterms(dto.getIncoterms());
        order.setIsSplitDeclaration(dto.getIsSplitDeclaration());
        order.setIsCombinedBill(dto.getIsCombinedBill());
        order.setPackingDate(dto.getPackingDate());
        order.setPackingType(dto.getPackingType());
        order.setPackingQuantity(dto.getPackingQuantity());
        order.setPackingMethod(dto.getPackingMethod());
        order.setPackingPacking(dto.getPackingPacking());
        order.setLoadingContact(dto.getLoadingContact());
        order.setLoadingPhone(dto.getLoadingPhone());
        order.setCostBearer(dto.getCostBearer());
        order.setTotalAmount(dto.getTotalAmount());
        order.setCurrency(dto.getCurrency());
        order.setRemark(dto.getRemark());
        if (CollectionUtils.isNotEmpty(order.getItems())) {
            recalculateInvoiceNosFromItems(order);
            recalculateTotalAmountAndCurrencyFromItems(order);
        }
        return deliveryOrderRepository.save(order);
    }

    private void recalculateAggregatesFromItems(DeliveryOrder order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            order.setQuantity(0);
            order.setBoxes(0);
            order.setGrossWeight(BigDecimal.ZERO);
            order.setVolume(BigDecimal.ZERO);
            return;
        }
        order.setQuantity(order.getItems().stream().filter(i -> i.getQuantity() != null).mapToInt(DeliveryOrderItem::getQuantity).sum());
        order.setBoxes(order.getItems().stream().filter(i -> i.getBoxes() != null).mapToInt(DeliveryOrderItem::getBoxes).sum());
        order.setGrossWeight(order.getItems().stream().map(DeliveryOrderItem::getGrossWeight).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
        order.setVolume(order.getItems().stream().map(DeliveryOrderItem::getVolume).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
    }

    private void recalculateInvoiceNosFromItems(DeliveryOrder order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            order.setInvoiceNos(List.of());
            return;
        }
        List<String> list = order.getItems().stream()
            .map(DeliveryOrderItem::getBulkShipmentId)
            .filter(Objects::nonNull)
            .distinct()
            .map(bulkShipmentRepository::findById)
            .filter(Optional::isPresent)
            .map(opt -> opt.get().getInvoiceNo())
            .filter(no -> no != null && !no.isBlank())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        order.setInvoiceNos(list);
    }

    /**
     * 根据出运明细关联的大货出运单汇总币种与总金额：所有明细对应大货出运单须同币种，总金额为各出运单总金额之和。
     */
    private void recalculateTotalAmountAndCurrencyFromItems(DeliveryOrder order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            order.setTotalAmount(null);
            order.setCurrency(null);
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        String currency = null;
        for (var item : order.getItems()) {
            if (item.getBulkShipmentId() == null) {
                continue;
            }
            var shipmentOpt = bulkShipmentRepository.findById(item.getBulkShipmentId());
            if (shipmentOpt.isEmpty()) {
                continue;
            }
            var shipment = shipmentOpt.get();
            var itemCurrency = shipment.getCurrency();
            var itemAmount = shipment.getTotalAmount();
            if (itemCurrency != null && itemAmount != null) {
                AssertionUtils.must(currency == null || itemCurrency.equals(currency),
                    "出运明细中存在不同币种的大货出运单，无法汇总总金额");
                currency = itemCurrency;
                total = total.add(itemAmount);
            }
        }
        order.setCurrency(currency);
        order.setTotalAmount(total.compareTo(BigDecimal.ZERO) > 0 ? total : null);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder submit(Long id) {
        var order = deliveryOrderRepository.require(id);
        order.submit();
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder revoke(Long id) {
        var order = deliveryOrderRepository.require(id);
        order.revoke();
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder markBooked(Long id) {
        var order = deliveryOrderRepository.require(id);
        order.markBooked();
        productionManager.updateShipmentDeliveryStatus(order, BulkShipmentDeliveryStatus.BOOKED);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder markCargoReady(Long id) {
        var order = deliveryOrderRepository.require(id);
        order.markCargoReady();
        productionManager.updateShipmentDeliveryStatus(order, BulkShipmentDeliveryStatus.CARGO_READY);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder markShipped(Long id) {
        var order = deliveryOrderRepository.require(id);
        order.markShipped();
        productionManager.updateShipmentDeliveryStatus(order, BulkShipmentDeliveryStatus.SHIPPED);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder markDelivered(Long id) {
        var order = deliveryOrderRepository.require(id);
        order.markDelivered();
        productionManager.updateShipmentDeliveryStatus(order, BulkShipmentDeliveryStatus.DELIVERED);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryOrder> query(DeliveryOrderQuery query, Pageable pageable) {
        var filter = DeliveryOrderFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .destinationPort(query.getDestinationPort())
            .createAtStart(query.getCreateAtStart())
            .createAtEnd(query.getCreateAtEnd())
            .build();
        return deliveryOrderRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryOrder> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return deliveryOrderRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder addItem(Long orderId) {
        var order = deliveryOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == DeliveryOrderStatus.DRAFT, "只有草稿状态可添加明细");
        var item = new DeliveryOrderItem();
        item.setDeliveryOrder(order);
        item.setQuantity(0);
        order.getItems().add(item);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<BulkShipment> listAvailableBulkShipments(Long orderId) {
        var orderOpt = getById(orderId);
        if (orderOpt.isEmpty() || orderOpt.get().getCustomer() == null || orderOpt.get().getCustomer().getId() == null) {
            return List.of();
        }
        var order = orderOpt.get();
        var customerId = order.getCustomer().getId();
        var existingIds = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .map(DeliveryOrderItem::getBulkShipmentId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        var filter = BulkShipmentFilter.builder()
            .customerId(customerId)
            .status(BulkShipmentStatus.EFFECTIVE)
            .build();
        var all = bulkShipmentRepository.query(filter, org.springframework.data.domain.Sort.by("id"));
        return all.stream()
            .filter(s -> s.getId() != null && !existingIds.contains(s.getId()))
            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder addBulkShipments(Long orderId, List<Long> bulkShipmentIds) {
        var order = deliveryOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == DeliveryOrderStatus.DRAFT, "只有草稿状态可添加大货出运单");
        if (CollectionUtils.isEmpty(bulkShipmentIds)) {
            return order;
        }
        var existingIds = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .map(DeliveryOrderItem::getBulkShipmentId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        var targetIds = bulkShipmentIds.stream()
            .filter(Objects::nonNull)
            .filter(id -> !existingIds.contains(id))
            .distinct()
            .toList();
        if (targetIds.isEmpty()) {
            return order;
        }
        for (Long bulkShipmentId : targetIds) {
            var shipment = bulkShipmentRepository.findById(bulkShipmentId).orElse(null);
            if (shipment == null || shipment.getCustomer() == null || order.getCustomer() == null
                || !Objects.equals(shipment.getCustomer().getId(), order.getCustomer().getId())) {
                continue;
            }
            var item = new DeliveryOrderItem();
            item.setDeliveryOrder(order);
            item.setBulkShipmentId(shipment.getId());
            item.setQuantity(shipment.getQuantity() != null ? shipment.getQuantity() : 0);
            item.setGrossWeight(shipment.getGrossWeight());
            item.setNetWeight(shipment.getNetWeight());
            order.getItems().add(item);
        }
        recalculateAggregatesFromItems(order);
        recalculateInvoiceNosFromItems(order);
        recalculateTotalAmountAndCurrencyFromItems(order);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder removeItems(Long orderId, List<Long> itemIds) {
        var order = deliveryOrderRepository.require(orderId);
        if (CollectionUtils.isEmpty(itemIds) || CollectionUtils.isEmpty(order.getItems())) {
            return order;
        }
        var idSet = itemIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        for (var item : order.getItems()) {
            if (item.getId() != null && idSet.contains(item.getId())) {
                logisticsManager.onDeliveryOrderItemRemoved(item);
            }
        }
        order.getItems().removeIf(i -> i.getId() != null && idSet.contains(i.getId()));
        recalculateAggregatesFromItems(order);
        recalculateInvoiceNosFromItems(order);
        recalculateTotalAmountAndCurrencyFromItems(order);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder updateItems(Long orderId, List<DeliveryOrderItemDto> itemDtos) {
        var order = deliveryOrderRepository.require(orderId);
        if (CollectionUtils.isEmpty(itemDtos) || CollectionUtils.isEmpty(order.getItems())) {
            return order;
        }
        Map<Long, DeliveryOrderItem> itemMap = order.getItems().stream()
            .filter(i -> i.getId() != null)
            .collect(Collectors.toMap(DeliveryOrderItem::getId, i -> i, (a, b) -> a));
        for (var dto : itemDtos) {
            if (dto.getId() == null) continue;
            var item = itemMap.get(dto.getId());
            if (item == null) continue;
            if (dto.getQuantity() != null) item.setQuantity(dto.getQuantity());
            item.setGrossWeight(dto.getGrossWeight());
            item.setNetWeight(dto.getNetWeight());
            item.setBoxes(dto.getBoxes());
            item.setLength(dto.getLength());
            item.setWidth(dto.getWidth());
            item.setHeight(dto.getHeight());
            item.setVolume(dto.getVolume());
            item.setRemark(dto.getRemark());
        }
        recalculateAggregatesFromItems(order);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder updateBudgets(Long orderId, List<DeliveryOrderBudgetDto> budgetDtos) {
        var order = deliveryOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == DeliveryOrderStatus.DRAFT, "只有草稿状态可维护预计费用");
        if (CollectionUtils.isEmpty(budgetDtos)) {
            order.getBudgets().clear();
            return deliveryOrderRepository.save(order);
        }
        var existingMap = CollectionUtils.emptyIfNull(order.getBudgets()).stream()
            .filter(b -> b.getId() != null)
            .collect(Collectors.toMap(DeliveryOrderBudget::getId, b -> b, (a, b) -> a));
        order.getBudgets().clear();
        for (var dto : budgetDtos) {
            var budget = dto.getId() != null ? existingMap.get(dto.getId()) : null;
            if (budget == null) {
                budget = new DeliveryOrderBudget();
                budget.setDeliveryOrder(order);
                budget.setStatus(DeliveryOrderBudgetStatus.DRAFT);
            }
            budget.setFeeType(dto.getFeeType());
            budget.setCurrency(dto.getCurrency());
            budget.setExpectedAmount(dto.getExpectedAmount());
            budget.setRemark(dto.getRemark());
            order.getBudgets().add(budget);
        }
        return deliveryOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = deliveryOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "只有草稿状态的货运单可以删除");
        logisticsManager.onDeliveryOrderDetached(id);
        deliveryOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder addDeliveryRequests(Long orderId, List<Long> deliveryRequestIds) {
        var order = deliveryOrderRepository.require(orderId);
        logisticsManager.addDeliveryRequestsToOrder(order, deliveryRequestIds);
        recalculateAggregatesFromItems(order);
        recalculateInvoiceNosFromItems(order);
        recalculateTotalAmountAndCurrencyFromItems(order);
        return deliveryOrderRepository.save(order);
    }

    /**
     * 统一受理：校验所选出运申请均为待受理、同一客户、同一运输方式，新建货运单并将申请加入。
     */
    @Transactional(rollbackFor = Exception.class)
    public DeliveryOrder acceptDeliveryRequests(List<Long> deliveryRequestIds) {
        AssertionUtils.must(CollectionUtils.isNotEmpty(deliveryRequestIds), "请至少选择一个出运申请");
        var requests = deliveryRequestRepository.findAllById(deliveryRequestIds);
        AssertionUtils.must(requests.size() == deliveryRequestIds.size(), "部分出运申请不存在");
        for (var r : requests) {
            AssertionUtils.must(r.getStatus() == DeliveryRequestStatus.PENDING, "所选申请必须均为待受理状态");
            AssertionUtils.must(r.getBulkShipmentId() != null, "出运申请未关联大货出运单");
        }
        var shipmentIds = requests.stream().map(DeliveryRequest::getBulkShipmentId).filter(Objects::nonNull).distinct().toList();
        var shipments = bulkShipmentRepository.findAllById(shipmentIds);
        AssertionUtils.must(!shipments.isEmpty(), "未找到对应大货出运单");
        var first = shipments.get(0);
        AssertionUtils.must(first.getCustomer() != null && first.getCustomer().getId() != null, "大货出运单缺少客户");
        Long customerId = first.getCustomer().getId();
        TransportType transportType = first.getTransportType();
        for (var s : shipments) {
            AssertionUtils.must(s.getCustomer() != null && Objects.equals(s.getCustomer().getId(), customerId), "所选出运申请须为同一客户");
            AssertionUtils.must(Objects.equals(s.getTransportType(), transportType), "所选出运申请须为同一运输方式");
        }
        var order = new DeliveryOrder();
        order.setNo(ServiceUtils.nextNo(NoType.DELIVERY_ORDER));
        order.setCustomer(customerRepository.require(customerId));
        order.setDeliveryType(DeliveryType.BULK);
        order.setTransportType(transportType);
        order.setInvoiceNos(List.of());
        order = deliveryOrderRepository.save(order);
        logisticsManager.addDeliveryRequestsToOrder(order, deliveryRequestIds);
        recalculateAggregatesFromItems(order);
        recalculateInvoiceNosFromItems(order);
        recalculateTotalAmountAndCurrencyFromItems(order);
        return deliveryOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequest> listAvailableDeliveryRequests(Long orderId) {
        var orderOpt = getById(orderId);
        if (orderOpt.isEmpty() || orderOpt.get().getCustomer() == null) {
            return List.of();
        }
        var order = orderOpt.get();
        var customerId = order.getCustomer().getId();
        Set<Long> existingBulkShipmentIds = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .map(DeliveryOrderItem::getBulkShipmentId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        var pending = deliveryRequestRepository.findByStatus(DeliveryRequestStatus.PENDING, Sort.by("id"));
        return pending.stream()
            .filter(r -> r.getBulkShipmentId() != null && !existingBulkShipmentIds.contains(r.getBulkShipmentId()))
            .filter(r -> bulkShipmentRepository.findById(r.getBulkShipmentId())
                .filter(s -> s.getCustomer() != null && Objects.equals(s.getCustomer().getId(), customerId))
                .isPresent())
            .toList();
    }

    private PartnerInfo toPartnerInfo(DeliveryOrderDto.PartnerInfoDto dto) {
        if (dto == null) return null;
        var info = new PartnerInfo();
        info.setType(dto.getType());
        info.setId(dto.getId());
        info.setName(dto.getName());
        info.setPhone(dto.getPhone());
        info.setAddress(dto.getAddress());
        return info;
    }
}
