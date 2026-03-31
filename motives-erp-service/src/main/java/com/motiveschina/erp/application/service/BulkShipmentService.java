package com.motiveschina.erp.application.service;

import cn.hutool.core.util.BooleanUtil;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentItemDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.BulkShipmentQuery;
import com.motiveschina.erp.application.service.manager.BulkShipmentValidator;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItemRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BulkShipmentService {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionScheduleItemRepository productionScheduleItemRepository;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final BulkShipmentValidator bulkShipmentValidator;
    private final DeliveryRequestRepository deliveryRequestRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkShipmentDto save(BulkShipmentDto dto) {
        var shipment = Optional.ofNullable(dto.getId())
            .map(bulkShipmentRepository::require)
            .orElseGet(BulkShipment::new);

        if (shipment.isNew()) {
            var schedule = productionScheduleRepository.findById(dto.getProductionScheduleId()).orElseThrow(() -> BusinessException.of("排产不存在"));
            BulkOrder bulkOrder = schedule.getBulkOrder();

            shipment.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_SHIPMENT));
            shipment.setStyle(bulkOrder.getStyle());
            shipment.setCustomer(schedule.getCustomer());
            shipment.setEmlHead(schedule.getEmlHead());
            shipment.setEmlFactory(schedule.getEmlHead() != null ? schedule.getEmlHead().getFactory() : null);
            shipment.setBulkOrder(bulkOrder);
            shipment.setOutboundFactory(schedule.getFactory());
            shipment.setTakingFactory(bulkOrder.getTakingFactory());
            shipment.setProductionSchedule(schedule);

            if (dto.getPaymentMethod() == null && bulkOrder.getPaymentMethod() != null) {
                shipment.setPaymentMethod(bulkOrder.getPaymentMethod());
            }
            if (dto.getIncoterms() == null && bulkOrder.getIncoterms() != null) {
                shipment.setIncoterms(bulkOrder.getIncoterms());
            }

            var contract = schedule.getContract();
            if (contract != null) {
                shipment.setPaymentFactory(contract.getPaymentFactory());
                shipment.setSettlementCompany(contract.getCompany());
            }

            // 从订单明细自动带出尺码
            if (bulkOrder.getItems() != null) {
                for (BulkOrderItem orderItem : bulkOrder.getItems()) {
                    var shipmentItem = new BulkShipmentItem();
                    shipmentItem.setBulkShipment(shipment);
                    shipmentItem.setSize(orderItem.getSize());
                    shipmentItem.setColor(orderItem.getColor());
                    shipmentItem.setShipQuantity(0);
                    shipment.getItems().add(shipmentItem);
                }
            }
        } else {
            AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.DRAFT, "仅草稿状态可编辑");
            // 旧数据补全：若未持久化手册工厂但有关联手册，则从手册带出并持久化
            if (shipment.getEmlFactory() == null && shipment.getEmlHead() != null) {
                shipment.setEmlFactory(shipment.getEmlHead().getFactory());
            }
        }

        shipment.setInvoiceNo(dto.getInvoiceNo());
        shipment.setShipDate(dto.getShipDate());
        shipment.setPaymentMethod(dto.getPaymentMethod());
        shipment.setTransportType(dto.getTransportType());
        shipment.setIncoterms(dto.getIncoterms());
        shipment.setBrand(dto.getBrand());
        shipment.setInlandOrigin(dto.getInlandOrigin());
        shipment.setItemNo(dto.getItemNo());
        shipment.setStockedQuantity(dto.getStockedQuantity());
        shipment.setGrossWeight(dto.getGrossWeight());
        shipment.setNetWeight(dto.getNetWeight());
        shipment.setTotalVolume(dto.getTotalVolume());
        shipment.setHangingMethod(dto.getHangingMethod());
        shipment.setCartonType(dto.getCartonType());
        shipment.setCartonQuantity(dto.getCartonQuantity());
        shipment.setPacking(dto.getPacking());
        shipment.setRemark(dto.getRemark());

        boolean wasFinal = BooleanUtil.isTrue(dto.getIsFinal());
        shipment.setIsFinal(wasFinal);
        shipment.tidy();
        bulkShipmentRepository.save(shipment);

        BulkOrder order = shipment.getBulkOrder();
        if (wasFinal) {
            AssertionUtils.must(!bulkShipmentRepository.existsFinalByBulkOrderIdExcept(order.getId(), shipment.getId()), "该大货订单已有最后一次走货");
        }

        bulkOrderRepository.save(order);

        return bulkShipmentConverter.toDto(shipment);
    }

    @Transactional(readOnly = true)
    public Page<BulkShipmentDto> query(BulkShipmentQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkShipment.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> b.like(root.get("invoiceNo"), "%" + query.getInvoiceNo().trim() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(Objects.nonNull(query.getProductionScheduleId()), (root, q, b) -> b.equal(root.get("productionSchedule").get("id"), query.getProductionScheduleId()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.like(root.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getIsCost()), (root, q, b) -> b.equal(root.get("isCost"), query.getIsCost()))
            .getSpec();
        var page = bulkShipmentRepository.findAll(spec, pageable);
        return page.map(bulkShipmentConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listAvailableSchedules() {
        var schedules = productionScheduleRepository.findByStatus(ProductionScheduleStatus.CONTRACT_EFFECTIVE);
        return new ArrayList<>(schedules).stream().map(productionScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<BulkShipmentDto> getById(Long id) {
        return bulkShipmentRepository.findById(id).map(bulkShipmentConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BulkShipment shipment = bulkShipmentRepository.require(id);
        AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.DRAFT, "仅草稿状态可删除");
        bulkShipmentRepository.delete(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void ship(Long id) {
        BulkShipment shipment = bulkShipmentRepository.require(id);
        var schedule = shipment.getProductionSchedule();
        bulkShipmentValidator.validate(schedule);
        shipment.ship();
        bulkShipmentRepository.save(shipment);
        updateScheduleItemDeliveredQty(shipment, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        BulkShipment shipment = bulkShipmentRepository.require(id);
        Long deliveryRequestId = shipment.getDeliveryRequestId();
        shipment.revoke();
        bulkShipmentRepository.save(shipment);
        updateScheduleItemDeliveredQty(shipment, false);
        if (deliveryRequestId != null) {
            var request = deliveryRequestRepository.require(deliveryRequestId);
            var added = bulkShipmentRepository.findByDeliveryRequestId(deliveryRequestId);
            request.update(added);
            deliveryRequestRepository.save(request);
        }
    }

    private void updateScheduleItemDeliveredQty(BulkShipment shipment, boolean isAdd) {
        var scheduleId = shipment.getProductionSchedule() != null ? shipment.getProductionSchedule().getId() : null;
        if (scheduleId == null) return;

        for (BulkShipmentItem item : shipment.getItems()) {
            var scheduleItem = productionScheduleItemRepository
                .findByScheduleIdAndSizeAndColor(scheduleId, item.getSize(), item.getColor())
                .orElse(null);
            if (scheduleItem != null) {
                var currentQty = scheduleItem.getDeliveredQty() != null ? scheduleItem.getDeliveredQty() : 0;
                var shipQty = item.getShipQuantity() != null ? item.getShipQuantity() : 0;
                if (isAdd) {
                    scheduleItem.setDeliveredQty(currentQty + shipQty);
                } else {
                    scheduleItem.setDeliveredQty(Math.max(0, currentQty - shipQty));
                }
                productionScheduleItemRepository.save(scheduleItem);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public List<BulkShipmentItemDto> saveItems(Long shipmentId, List<BulkShipmentItemDto> itemDtos) {
        var shipment = bulkShipmentRepository.require(shipmentId);
        AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.DRAFT, "仅草稿状态可编辑明细");

        var saved = new ArrayList<BulkShipmentItemDto>();
        for (var itemDto : itemDtos) {
            var item = Optional.ofNullable(itemDto.getId())
                .flatMap(shipment::findItem)
                .orElseGet(() -> {
                    var newItem = new BulkShipmentItem();
                    newItem.setBulkShipment(shipment);
                    shipment.getItems().add(newItem);
                    return newItem;
                });

            item.setSize(itemDto.getSize());
            item.setColor(itemDto.getColor());
            item.setShipQuantity(itemDto.getShipQuantity());
            item.setRemark(itemDto.getRemark());
            saved.add(bulkShipmentConverter.toItemDto(item));
        }

        shipment.tidy();
        bulkShipmentRepository.save(shipment);
        return saved;
    }
}
