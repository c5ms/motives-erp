package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.ShipmentOrderCreateCommand;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderItemDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentFilter;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.logistics.order.ShipmentOrderCategory;
import com.motiveschina.erp.domain.logistics.order.ShipmentOrder;
import com.motiveschina.erp.domain.logistics.order.ShipmentOrderFilter;
import com.motiveschina.erp.domain.logistics.order.ShipmentOrderItem;
import com.motiveschina.erp.domain.logistics.order.ShipmentOrderRepository;
import com.motiveschina.erp.domain.logistics.order.ShipmentOrderStatus;
import com.motiveschina.erp.domain.shared.model.PartnerInfo;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShipmentOrderService {

    private final ShipmentOrderRepository shipmentOrderRepository;
    private final CustomerRepository customerRepository;
    private final BulkShipmentRepository bulkShipmentRepository;

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder create(ShipmentOrderCreateCommand command) {
        var order = new ShipmentOrder();
        order.setNo(ServiceUtils.nextNo(NoType.SHIPMENT_ORDER));
        order.setCustomer(customerRepository.require(command.getCustomerId()));
        order.setCategory(command.getCategory() != null ? command.getCategory() : ShipmentOrderCategory.BULK);
        order.setInvoiceNos(List.of());
        order.setRemark(command.getRemark());
        return shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder save(ShipmentOrderDto dto) {
        var order = Optional.ofNullable(dto.getId()).map(shipmentOrderRepository::require).orElseGet(ShipmentOrder::new);
        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.SHIPMENT_ORDER));
        } else {
            AssertionUtils.must(order.getStatus() == null || order.getStatus() == ShipmentOrderStatus.DRAFT, "已生效的出运委托不允许修改");
        }
        order.setCustomer(customerRepository.require(dto.getCustomerId()));
        order.setInvoiceNos(dto.getInvoiceNos());
        order.setCategory(dto.getCategory());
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
        return shipmentOrderRepository.save(order);
    }

    private void recalculateAggregatesFromItems(ShipmentOrder order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            order.setQuantity(0);
            order.setBoxes(0);
            order.setGrossWeight(BigDecimal.ZERO);
            order.setVolume(BigDecimal.ZERO);
            return;
        }
        order.setQuantity(order.getItems().stream().filter(i -> i.getQuantity() != null).mapToInt(ShipmentOrderItem::getQuantity).sum());
        order.setBoxes(order.getItems().stream().filter(i -> i.getBoxes() != null).mapToInt(ShipmentOrderItem::getBoxes).sum());
        order.setGrossWeight(order.getItems().stream().map(ShipmentOrderItem::getGrossWeight).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
        order.setVolume(order.getItems().stream().map(ShipmentOrderItem::getVolume).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
    }

    private void recalculateInvoiceNosFromItems(ShipmentOrder order) {
        if (CollectionUtils.isEmpty(order.getItems())) {
            order.setInvoiceNos(List.of());
            return;
        }
        List<String> list = order.getItems().stream()
            .map(ShipmentOrderItem::getBulkShipmentId)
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
     * 根据走货明细关联的大货出运单汇总币种与总金额：所有明细对应大货出运单须同币种，总金额为各出运单总金额之和。
     */
    private void recalculateTotalAmountAndCurrencyFromItems(ShipmentOrder order) {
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
                    "走货明细中存在不同币种的大货出运单，无法汇总总金额");
                currency = itemCurrency;
                total = total.add(itemAmount);
            }
        }
        order.setCurrency(currency);
        order.setTotalAmount(total.compareTo(BigDecimal.ZERO) > 0 ? total : null);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder submit(Long id) {
        var order = shipmentOrderRepository.require(id);
        order.submit();
        return shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder revoke(Long id) {
        var order = shipmentOrderRepository.require(id);
        order.revoke();
        return shipmentOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<ShipmentOrder> query(ShipmentOrderQuery query, Pageable pageable) {
        var filter = ShipmentOrderFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .destinationPort(query.getDestinationPort())
            .createAtStart(query.getCreateAtStart())
            .createAtEnd(query.getCreateAtEnd())
            .build();
        return shipmentOrderRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<ShipmentOrder> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return shipmentOrderRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder addItem(Long orderId) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "只有草稿状态可添加明细");
        var item = new ShipmentOrderItem();
        item.setShipmentOrder(order);
        item.setQuantity(0);
        order.getItems().add(item);
        return shipmentOrderRepository.save(order);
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
            .map(ShipmentOrderItem::getBulkShipmentId)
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
    public ShipmentOrder addBulkShipments(Long orderId, List<Long> bulkShipmentIds) {
        var order = shipmentOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == ShipmentOrderStatus.DRAFT, "只有草稿状态可添加大货出运单");
        if (CollectionUtils.isEmpty(bulkShipmentIds)) {
            return order;
        }
        var existingIds = CollectionUtils.emptyIfNull(order.getItems()).stream()
            .map(ShipmentOrderItem::getBulkShipmentId)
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
            var item = new ShipmentOrderItem();
            item.setShipmentOrder(order);
            item.setBulkShipmentId(shipment.getId());
            item.setQuantity(shipment.getQuantity() != null ? shipment.getQuantity() : 0);
            item.setGrossWeight(shipment.getGrossWeight());
            item.setNetWeight(shipment.getNetWeight());
            order.getItems().add(item);
        }
        recalculateAggregatesFromItems(order);
        recalculateInvoiceNosFromItems(order);
        recalculateTotalAmountAndCurrencyFromItems(order);
        return shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder removeItems(Long orderId, List<Long> itemIds) {
        var order = shipmentOrderRepository.require(orderId);
        if (CollectionUtils.isEmpty(itemIds) || CollectionUtils.isEmpty(order.getItems())) {
            return order;
        }
        var idSet = itemIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        order.getItems().removeIf(i -> i.getId() != null && idSet.contains(i.getId()));
        recalculateAggregatesFromItems(order);
        recalculateInvoiceNosFromItems(order);
        recalculateTotalAmountAndCurrencyFromItems(order);
        return shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public ShipmentOrder updateItems(Long orderId, List<ShipmentOrderItemDto> itemDtos) {
        var order = shipmentOrderRepository.require(orderId);
        if (CollectionUtils.isEmpty(itemDtos) || CollectionUtils.isEmpty(order.getItems())) {
            return order;
        }
        Map<Long, ShipmentOrderItem> itemMap = order.getItems().stream()
            .filter(i -> i.getId() != null)
            .collect(Collectors.toMap(ShipmentOrderItem::getId, i -> i, (a, b) -> a));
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
        return shipmentOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = shipmentOrderRepository.require(id);
        AssertionUtils.must(order.canDelete(), "只有草稿状态的出运委托可以删除");
        shipmentOrderRepository.delete(order);
    }

    private PartnerInfo toPartnerInfo(ShipmentOrderDto.PartnerInfoDto dto) {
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
