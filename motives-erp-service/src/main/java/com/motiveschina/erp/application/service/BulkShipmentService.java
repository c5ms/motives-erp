package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.BulkShipmentCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.query.BulkShipmentQuery;
import com.motiveschina.erp.application.service.manager.BulkManager;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.shipment.*;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemain;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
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
public class BulkShipmentService {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final CustomerRepository customerRepository;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryMaterialRemainRepository factoryMaterialRemainRepository;
    private final BulkManager bulkManager;
    private final ProductionManager productionManager;

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment create(BulkShipmentCreateCommand command) {
        var shipment = new BulkShipment();
        shipment.setNo(ServiceUtils.nextNo(NoType.BULK_SHIPMENT));
        shipment.setCustomer(customerRepository.require(command.getCustomerId()));
        shipment.setInvoiceNo(command.getInvoiceNo());
        shipment.setRemark(command.getRemark());
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment save(BulkShipmentDto dto) {
        var shipment = Optional.ofNullable(dto.getId()).map(bulkShipmentRepository::require).orElseGet(BulkShipment::new);
        if (shipment.isNew()) {
            shipment.setNo(ServiceUtils.nextNo(NoType.BULK_SHIPMENT));
        } else {
            AssertionUtils.must(shipment.getStatus() == null || shipment.getStatus() == BulkShipmentStatus.DRAFT, "已生效的出运单不允许修改");
        }
        shipment.setCustomer(customerRepository.require(dto.getCustomerId()));
        shipment.setInvoiceNo(dto.getInvoiceNo());
        shipment.setCategory(dto.getCategory());
        shipment.setProductNameCn(dto.getProductNameCn());
        shipment.setProductNameEn(dto.getProductNameEn());
        shipment.setShipper(toPartnerInfo(dto.getShipper()));
        shipment.setConsignee(toPartnerInfo(dto.getConsignee()));
        shipment.setNotifier(toPartnerInfo(dto.getNotifier()));
        shipment.setOriginPort(dto.getOriginPort());
        shipment.setDestinationPort(dto.getDestinationPort());
        shipment.setQuantity(dto.getQuantity());
        shipment.setGrossWeight(dto.getGrossWeight());
        shipment.setArrivalDate(dto.getArrivalDate());
        shipment.setDepartureDate(dto.getDepartureDate());
        shipment.setTotalBoxes(dto.getTotalBoxes());
        shipment.setVolume(dto.getVolume());
        shipment.setPaymentMethod(dto.getPaymentMethod());
        shipment.setTransportType(dto.getTransportType());
        shipment.setIncoterms(dto.getIncoterms());
        shipment.setIsSplitDeclaration(dto.getIsSplitDeclaration());
        shipment.setIsCombinedBill(dto.getIsCombinedBill());
        shipment.setPackingDate(dto.getPackingDate());
        shipment.setPackingType(dto.getPackingType());
        shipment.setPackingQuantity(dto.getPackingQuantity());
        shipment.setPackingMethod(dto.getPackingMethod());
        shipment.setPackingPacking(dto.getPackingPacking());
        shipment.setLoadingContact(dto.getLoadingContact());
        shipment.setLoadingPhone(dto.getLoadingPhone());
        shipment.setCostBearer(dto.getCostBearer());
        shipment.setRemark(dto.getRemark());
        recalculateTotalAmountAndCurrency(shipment);
        return bulkShipmentRepository.save(shipment);
    }

    /**
     * 根据出运明细汇总：总件数、总箱数、体积、毛重。
     * 凡变更出运明细（增/删/改）后应调用此方法，保证主单汇总与明细一致。
     */
    private void recalculateAggregatesFromItems(BulkShipment shipment) {
        if (CollectionUtils.isEmpty(shipment.getItems())) {
            shipment.setQuantity(0);
            shipment.setTotalBoxes(0);
            shipment.setVolume(BigDecimal.ZERO);
            shipment.setGrossWeight(BigDecimal.ZERO);
            return;
        }
        shipment.setTotalBoxes(shipment.getItems().stream().filter(i -> i.getBoxes() != null).mapToInt(BulkShipmentItem::getBoxes).sum());
        shipment.setVolume(shipment.getItems().stream().map(BulkShipmentItem::getVolume).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
        shipment.setQuantity(shipment.getItems().stream().filter(i -> i.getQuantity() != null).mapToInt(BulkShipmentItem::getQuantity).sum());
        shipment.setGrossWeight(shipment.getItems().stream().map(BulkShipmentItem::getGrossWeight).filter(Objects::nonNull).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
    }

    private void recalculateTotalAmountAndCurrency(BulkShipment shipment) {
        if (CollectionUtils.isEmpty(shipment.getItems())) {
            shipment.setTotalAmount(null);
            shipment.setCurrency(null);
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        String currency = null;
        for (var item : shipment.getItems()) {
            var order = item.getBulkOrder();
            if (order == null || order.getUnitPrice() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                continue;
            }
            AssertionUtils.must(currency == null || (order.getCurrency() != null && order.getCurrency().equals(currency)),
                "出运明细中存在不同币种，无法计算总金额");
            currency = order.getCurrency();
            total = total.add(order.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        shipment.setTotalAmount(total);
        shipment.setCurrency(currency);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment submit(Long id) {
        var shipment = bulkShipmentRepository.require(id);
        shipment.submit();
        bulkManager.submitBulkShipment(shipment);
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment revoke(Long id) {
        var shipment = bulkShipmentRepository.require(id);
        AssertionUtils.must(
            shipment.getMaterialRemainStatus() == null || shipment.getMaterialRemainStatus() == BulkShipmentMaterialRemainStatus.PENDING,
            "大货出运单处于核料中或核料完成，不可撤销");
        shipment.revoke();
        bulkManager.revokeBulkShipment(shipment);
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(readOnly = true)
    public Page<BulkShipment> query(BulkShipmentQuery query, Pageable pageable) {
        var filter = BulkShipmentFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .invoiceNo(query.getInvoiceNo())
            .destinationPort(query.getDestinationPort())
            .createAtStart(query.getCreateAtStart())
            .createAtEnd(query.getCreateAtEnd())
            .build();
        return bulkShipmentRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<BulkShipment> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return bulkShipmentRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<ProductionSchedule> listAvailableSchedules(Long shipmentId) {
        var shipmentOpt = getById(shipmentId);
        if (shipmentOpt.isEmpty()) {
            return List.of();
        }
        var shipment = shipmentOpt.get();
        if (shipment.getCustomer() == null || shipment.getCustomer().getId() == null) {
            return List.of();
        }

        var orders = bulkOrderRepository.findOrdersForCustomer(
            shipment.getCustomer().getId(),
            null,
            List.of(BulkOrderStatus.EFFECTIVE)
        );
        var bulkOrderIds = orders.stream().map(BulkOrder::getId).filter(Objects::nonNull).toList();
        if (bulkOrderIds.isEmpty()) {
            return List.of();
        }

        var existingScheduleIds = CollectionUtils.emptyIfNull(shipment.getItems()).stream()
            .map(BulkShipmentItem::getProductionScheduleId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        var productionSchedules = productionScheduleRepository.findAllInBulkOrdersWithDetails(bulkOrderIds);
        var result = productionSchedules.stream()
            .filter(schedule -> schedule != null && schedule.getId() != null)
            .filter(schedule -> !schedule.isCompleted())
            .filter(schedule -> schedule.getCustomer() != null && Objects.equals(schedule.getCustomer().getId(), shipment.getCustomer().getId()))
            .filter(schedule -> !existingScheduleIds.contains(schedule.getId()))
            .collect(Collectors.toList());
        if (shipment.getCurrency() != null && !result.isEmpty()) {
            var scheduleOrderIds = result.stream().map(ProductionSchedule::getBulkOrderId).filter(Objects::nonNull).distinct().toList();
            var ordersForCurrency = bulkOrderRepository.findAllById(scheduleOrderIds);
            var orderCurrencyMap = ordersForCurrency.stream().collect(Collectors.toMap(BulkOrder::getId, BulkOrder::getCurrency, (a, b) -> a));
            result = result.stream()
                .filter(s -> shipment.getCurrency().equals(orderCurrencyMap.get(s.getBulkOrderId())))
                .toList();
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment addProductionSchedules(Long shipmentId, List<Long> scheduleIds) {
        var shipment = bulkShipmentRepository.require(shipmentId);
        if (CollectionUtils.isEmpty(scheduleIds)) {
            return shipment;
        }

        var existingScheduleIds = CollectionUtils.emptyIfNull(shipment.getItems()).stream()
            .map(BulkShipmentItem::getProductionScheduleId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        var targetIds = scheduleIds.stream()
            .filter(Objects::nonNull)
            .filter(id -> !existingScheduleIds.contains(id))
            .distinct()
            .toList();
        if (targetIds.isEmpty()) {
            return shipment;
        }

        String requiredCurrency = shipment.getCurrency();
        List<ProductionSchedule> schedules = productionScheduleRepository.findAllById(targetIds);
        for (var schedule : schedules) {
            if (schedule == null || schedule.getId() == null) {
                continue;
            }
            AssertionUtils.must(schedule.isCompleted(), "排产未完成，不可添加");
            AssertionUtils.must(schedule.getCustomer() != null && shipment.getCustomer() != null
                    && Objects.equals(schedule.getCustomer().getId(), shipment.getCustomer().getId()),
                "排产客户不匹配，不可添加");
            AssertionUtils.must(schedule.getBulkOrderId() != null, "排产未关联大货订单，不可添加");
            var order = bulkOrderRepository.require(schedule.getBulkOrderId());
            AssertionUtils.must(requiredCurrency == null || (order.getCurrency() != null && order.getCurrency().equals(requiredCurrency)),
                "添加的排产与出运单币种不一致，无法添加");
            if (requiredCurrency == null) {
                requiredCurrency = order.getCurrency();
            }

            var item = new BulkShipmentItem();
            item.setBulkShipment(shipment);
            item.setBulkOrder(order);
            item.setFactory(schedule.getFactory());
            item.setProductionScheduleId(schedule.getId());
            // 出运数量初始值 = 排产数量 - 已出运数量
            int scheduleQty = schedule.getQuantity() != null ? schedule.getQuantity() : 0;
            int deliveredQty = schedule.getDeliveredQty() != null ? schedule.getDeliveredQty() : 0;
            item.setQuantity(Math.max(0, scheduleQty - deliveredQty));
            shipment.getItems().add(item);
        }
        recalculateAggregatesFromItems(shipment);
        recalculateTotalAmountAndCurrency(shipment);
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment removeProductionSchedules(Long shipmentId, List<Long> scheduleIds) {
        var shipment = bulkShipmentRepository.require(shipmentId);
        if (CollectionUtils.isEmpty(scheduleIds) || CollectionUtils.isEmpty(shipment.getItems())) {
            return shipment;
        }
        var removeIds = scheduleIds.stream()
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toSet());
        if (removeIds.isEmpty()) {
            return shipment;
        }
        shipment.getItems().removeIf(item ->
            item != null && item.getProductionScheduleId() != null && removeIds.contains(item.getProductionScheduleId()));
        recalculateAggregatesFromItems(shipment);
        recalculateTotalAmountAndCurrency(shipment);
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment updateItems(Long shipmentId, List<BulkShipmentItemDto> itemDtos) {
        var shipment = bulkShipmentRepository.require(shipmentId);
        if (CollectionUtils.isEmpty(itemDtos) || CollectionUtils.isEmpty(shipment.getItems())) {
            return shipment;
        }
        Map<Long, BulkShipmentItem> itemMap = shipment.getItems().stream()
            .filter(i -> i.getId() != null)
            .collect(Collectors.toMap(BulkShipmentItem::getId, i -> i, (a, b) -> a));
        for (var dto : itemDtos) {
            if (dto.getId() == null) {
                continue;
            }
            var item = itemMap.get(dto.getId());
            if (item == null) {
                continue;
            }
            if (dto.getQuantity() != null) {
                item.setQuantity(dto.getQuantity());
            }
            item.setTrademark(dto.getTrademark());
            item.setGrossWeight(dto.getGrossWeight());
            item.setNetWeight(dto.getNetWeight());
            item.setBoxes(dto.getBoxes());
            item.setLength(dto.getLength());
            item.setWidth(dto.getWidth());
            item.setHeight(dto.getHeight());
            item.setVolume(dto.getVolume());
            item.setRemark(dto.getRemark());
        }
        recalculateAggregatesFromItems(shipment);
        recalculateTotalAmountAndCurrency(shipment);
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var shipment = bulkShipmentRepository.require(id);
        AssertionUtils.must(shipment.canDelete(), "只有草稿状态的出运单可以删除");
        bulkShipmentRepository.delete(shipment);
    }

    /**
     * 从出运单创建生产核料单（委托 ProductionManager.generateMaterialRemains）
     * 按客户+工厂+款号分组，相同客户+工厂+款号的出运明细合并为一个核料单；核料排产以出运明细为主，理论消耗按出运数量计算。
     */
    @Transactional(rollbackFor = Exception.class)
    public List<FactoryMaterialRemain> createMaterialRemains(Long shipmentId) {
        var shipment = bulkShipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getMaterialRemainStatus() == BulkShipmentMaterialRemainStatus.PENDING,
            "出运单已创建核料单，不可重复创建");
        List<FactoryMaterialRemain> createdRemains = productionManager.generateMaterialRemains(shipment);
        shipment.setMaterialRemainStatus(BulkShipmentMaterialRemainStatus.PROCESSING);
        bulkShipmentRepository.save(shipment);
        return createdRemains;
    }

    private PartnerInfo toPartnerInfo(BulkShipmentDto.PartnerInfoDto dto) {
        if (dto == null) {
            return null;
        }
        var info = new PartnerInfo();
        info.setType(dto.getType());
        info.setId(dto.getId());
        info.setName(dto.getName());
        info.setPhone(dto.getPhone());
        info.setAddress(dto.getAddress());
        return info;
    }
}
