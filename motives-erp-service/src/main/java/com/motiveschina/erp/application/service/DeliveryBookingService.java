package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryBookingConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseShipmentConverter;
import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingStatus;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeliveryBookingService {

    private final DeliveryBookingRepository deliveryBookingRepository;
    private final CustomerRepository customerRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final ProductionManager productionManager;
    private final MaterialManager materialManager;
    private final SettlementManager settlementManager;
    private final DeliveryBookingConverter deliveryBookingConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final ForwarderRepository forwarderRepository;
    private final MaterialPurchaseShipmentConverter materialPurchaseShipmentConverter;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto create(DeliveryBookingCreateCommand command) {
        var booking = new DeliveryBooking();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        booking.setCustomer(customerRepository.require(command.getCustomerId()));
        booking.setGoodType(command.getGoodType() != null ? command.getGoodType() : DeliveryGoodType.BULK);
        booking.setTradeMode(command.getTradeMode() != null ? command.getTradeMode() : DeliveryTradeMode.EXPORT);
        booking.setRemark(null);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto save(DeliveryBookingDto dto) {
        var booking = Optional.ofNullable(dto.getId()).map(deliveryBookingRepository::require).orElseGet(DeliveryBooking::new);
        if (booking.isNew()) {
            booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        } else {
            AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "已生效的订舱不允许修改");
        }
        booking.setCustomer(customerRepository.require(dto.getCustomerId()));
        booking.setGoodType(dto.getGoodType());
        booking.setTradeMode(dto.getTradeMode());
        booking.setFeeAllocationMethod(dto.getFeeAllocationMethod());
        booking.setRemark(dto.getRemark());
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Page<DeliveryBookingDto> query(DeliveryBookingQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryBooking.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getGoodType()), (root, q, b) -> b.equal(root.get("goodType"), query.getGoodType()))
            .and(Objects.nonNull(query.getTradeMode()), (root, q, b) -> b.equal(root.get("tradeMode"), query.getTradeMode()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                var sub = q.subquery(Long.class);
                var subRoot = sub.from(DeliveryRequest.class);
                sub.select(subRoot.get("id"));
                sub.where(b.equal(subRoot.get("deliveryBookingId"), root.get("id")),
                    b.like(subRoot.get("invoiceNo"), "%" + query.getInvoiceNo().trim() + "%"));
                return b.exists(sub);
            })
            .and(StringUtils.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> {
                var subBulk = q.subquery(Long.class);
                var rootBulk = subBulk.from(BulkShipment.class);
                subBulk.select(rootBulk.get("id"));
                subBulk.where(b.equal(rootBulk.get("deliveryBookingId"), root.get("id")),
                    b.like(rootBulk.get("bulkOrder").get("no"), "%" + query.getBulkOrderNo().trim() + "%"));
                return b.exists(subBulk);
            })
            .getSpec();
        var page = deliveryBookingRepository.findAll(spec, pageable);
        return page.map(deliveryBookingConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto submit(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "货运单状态无效");
        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        settlementManager.generateDeliverySettlement(booking);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto revoke(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.EFFECTIVE, "货运单状态无效");
        booking.setStatus(DeliveryBookingStatus.DRAFT);
        settlementManager.invalidateDeliverySettlement(booking);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态的订舱可以删除");
        onBookingDetached(id);
        deliveryBookingRepository.delete(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto addDeliveryRequests(Long bookingId, List<Long> deliveryRequestIds) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可添加出运委托");
        if (CollectionUtils.isEmpty(deliveryRequestIds)) {
            return deliveryBookingConverter.toDto(deliveryBookingRepository.require(bookingId));
        }
        var existingRequestIds = deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        for (Long requestId : deliveryRequestIds) {
            if (requestId == null || existingRequestIds.contains(requestId)) continue;
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null || request.getStatus() != DeliveryRequestStatus.PENDING) continue;
            if (request.getCustomer() == null || booking.getCustomer() == null
                || !Objects.equals(request.getCustomer().getId(), booking.getCustomer().getId())) continue;
            AssertionUtils.must(Objects.equals(request.getGoodType(), booking.getGoodType()), "货物类型与订舱不一致");
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(requestId)) {
                ship.setDeliveryBookingId(bookingId);
                ship.setStatus(BulkShipmentStatus.ACCEPTED);
                bulkShipmentRepository.save(ship);
            }
            request.assignTo(bookingId);
            deliveryRequestRepository.save(request);
        }
        recalcAggregation(bookingId);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.findById(bookingId).orElseThrow());
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto removeDeliveryRequests(Long bookingId, List<Long> requestIds) {
        if (CollectionUtils.isEmpty(requestIds)) {
            return deliveryBookingConverter.toDto(deliveryBookingRepository.require(bookingId));
        }
        for (Long requestId : requestIds) {
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null || !Objects.equals(request.getDeliveryBookingId(), bookingId)) continue;
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(requestId)) {
                ship.setDeliveryBookingId(null);
                ship.setStatus(BulkShipmentStatus.REQUESTED);
                ship.setIsStocked(false);
                bulkShipmentRepository.save(ship);
            }
            request.unassign();
            deliveryRequestRepository.save(request);
        }
        recalcAggregation(bookingId);
        return deliveryBookingConverter.toDto(deliveryBookingRepository.require(bookingId));
    }

    private void onBookingDetached(Long bookingId) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        for (var req : requests) {
            var reqId = req.getId();
            if (reqId == null) continue;
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(reqId)) {
                ship.setDeliveryBookingId(null);
                ship.setStatus(BulkShipmentStatus.REQUESTED);
                bulkShipmentRepository.save(ship);
            }
            req.unassign();
            deliveryRequestRepository.save(req);
        }
    }

    private void recalcAggregation(Long bookingId) {
        var booking = deliveryBookingRepository.require(bookingId);
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        booking.updateFromRequests(requests);
        deliveryBookingRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto updateFees(Long bookingId, List<DeliveryBookingFeeDto> feeDtos) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可维护费用预计");
        if (CollectionUtils.isEmpty(feeDtos)) {
            booking.getFees().clear();
            return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
        }
        var existingMap = booking.getFees().stream()
            .filter(f -> f.getId() != null)
            .collect(java.util.stream.Collectors.toMap(DeliveryBookingFee::getId, f -> f, (a, b) -> a));
        booking.getFees().clear();
        for (var dto : feeDtos) {
            var fee = dto.getId() != null ? existingMap.get(dto.getId()) : null;
            if (fee == null) {
                fee = new DeliveryBookingFee();
                fee.setDeliveryBooking(booking);
            }
            fee.setForwarder(dto.getForwarderId() != null ? forwarderRepository.require(dto.getForwarderId()) : null);
            fee.setFeeType(dto.getFeeType());
            fee.setCurrency(dto.getCurrency());
            fee.setExpectedAmount(dto.getExpectedAmount());
            fee.setRemark(dto.getRemark());
            booking.getFees().add(fee);
        }
        return deliveryBookingConverter.toDto(deliveryBookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryBookingDto> getById(Long id) {
        return deliveryBookingRepository.findById(id).map(deliveryBookingConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestDto> listBoundDeliveryRequests(Long bookingId) {
        return deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(deliveryRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(Long bookingId) {
        var booking = deliveryBookingRepository.findById(bookingId).orElse(null);
        if (booking == null || booking.getCustomer() == null || booking.getGoodType() == null) return List.of();
        var goodType = booking.getGoodType();
        var requests = deliveryRequestRepository.findAvailableRequestsForBooking(booking.getCustomer().getId(), List.of(DeliveryRequestStatus.PENDING), goodType);
        return requests.stream()
            .filter(r -> {
                if (goodType == DeliveryGoodType.BULK) {
                    var bulks = bulkShipmentRepository.findByDeliveryRequestId(r.getId());
                    return !bulks.isEmpty() && bulks.stream().allMatch(b -> b.getStatus() == BulkShipmentStatus.REQUESTED);
                }
                if (goodType == DeliveryGoodType.MATERIAL) {
                    var materials = materialPurchaseShipmentRepository.findByDeliveryRequestId(r.getId());
                    return !materials.isEmpty();
                }
                return false;
            })
            .map(deliveryRequestConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentDto> listBulkShipments(Long bookingId) {
        return bulkShipmentRepository.findByDeliveryBookingId(bookingId).stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseShipmentDto> listMaterialShipments(Long bookingId) {
        var requestIds = deliveryRequestRepository.findByDeliveryBookingId(bookingId).stream()
            .map(DeliveryRequest::getId)
            .filter(Objects::nonNull)
            .toList();
        return requestIds.stream()
            .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
            .map(materialPurchaseShipmentConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markBooked(Long id, DeliveryBookingMarkBookedCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate bookedAt = command != null ? command.getBookedAt() : null;
        String bookingNo = command != null ? command.getBookingNo() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.EFFECTIVE, "货运单状态无效，仅已生效可标记已订舱");
        booking.setBookedAt(bookedAt != null ? bookedAt : LocalDate.now());
        booking.setBookingNo(bookingNo);
        booking.setBookingRemark(remark);
        booking.setStatus(DeliveryBookingStatus.BOOKED);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.BOOKED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.BOOKED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markCargoReady(Long id, DeliveryBookingMarkCargoReadyCommand command) {
        var booking = deliveryBookingRepository.require(id);
        if (booking.getGoodType() == DeliveryGoodType.MATERIAL) {
            var requestIds = deliveryRequestRepository.findByDeliveryBookingId(booking.getId()).stream()
                .map(DeliveryRequest::getId).filter(Objects::nonNull).toList();
            var materialShipments = requestIds.stream()
                .flatMap(rid -> materialPurchaseShipmentRepository.findByDeliveryRequestId(rid).stream())
                .toList();
            for (MaterialPurchaseShipment m : materialShipments) {
                AssertionUtils.must(Boolean.TRUE.equals(m.getIsStocked()), "有物料出运未到仓");
            }
        } else {
            var shipments = bulkShipmentRepository.findByDeliveryBookingId(booking.getId());
            for (BulkShipment shipment : shipments) {
                AssertionUtils.must(shipment.getIsStocked(), "有货物未到仓");
            }
        }
        LocalDate cargoReadyAt = command != null ? command.getCargoReadyAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.BOOKED, "货运单状态无效，仅已订舱可标记已齐货");
        booking.setCargoReadyAt(cargoReadyAt != null ? cargoReadyAt : LocalDate.now());
        booking.setCargoReadyRemark(remark);
        booking.setStatus(DeliveryBookingStatus.CARGO_READY);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.CARGO_READY);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.CARGO_READY);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markShipped(Long id, DeliveryBookingMarkShippedCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate shippedAt = command != null ? command.getShippedAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.CARGO_READY, "货运单状态无效，仅已齐货可标记已出运");
        booking.setShippedAt(shippedAt != null ? shippedAt : LocalDate.now());
        booking.setShippedRemark(remark);
        booking.setStatus(DeliveryBookingStatus.SHIPPED);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.SHIPPED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.SHIPPED);
        if (booking.getGoodType() == DeliveryGoodType.BULK) productionManager.delivery(booking);
        else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) materialManager.delivery(booking);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto markDelivered(Long id, DeliveryBookingMarkDeliveredCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate deliveredAt = command != null ? command.getDeliveredAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.SHIPPED, "货运单状态无效，仅已出运可标记已送达");
        booking.setDeliveredAt(deliveredAt != null ? deliveredAt : LocalDate.now());
        booking.setDeliveredRemark(remark);
        booking.setStatus(DeliveryBookingStatus.DELIVERED);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.COMPLETED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.DELIVERED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelBooked(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.BOOKED, "仅已订舱可取消订舱");
        booking.setBookedAt(null);
        booking.setBookingNo(null);
        booking.setBookingRemark(null);
        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.ACCEPTED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.ONGOING);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelCargoReady(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.CARGO_READY, "仅已齐货可取消齐货");
        booking.setCargoReadyAt(null);
        booking.setCargoReadyRemark(null);
        booking.setShippedAt(null);
        booking.setShippedRemark(null);
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.BOOKED);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.BOOKED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.BOOKED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelShipped(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.SHIPPED, "仅已出运可取消出运");
        booking.setShippedAt(null);
        booking.setShippedRemark(null);
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.CARGO_READY);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.CARGO_READY);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.CARGO_READY);
        if (booking.getGoodType() == DeliveryGoodType.BULK) productionManager.delivery(booking);
        else if (booking.getGoodType() == DeliveryGoodType.MATERIAL) materialManager.delivery(booking);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBookingDto cancelDelivered(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DELIVERED, "仅已送达可取消送达");
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.SHIPPED);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.SHIPPED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.SHIPPED);
        return deliveryBookingConverter.toDto(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markStocked(Long bulkShipmentId, Boolean isStocked) {
        var shipment = bulkShipmentRepository.require(bulkShipmentId);
        shipment.setIsStocked(isStocked);
        bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markMaterialShipmentStocked(Long materialPurchaseShipmentId, Boolean isStocked) {
        var shipment = materialPurchaseShipmentRepository.require(materialPurchaseShipmentId);
        shipment.setIsStocked(isStocked);
        materialPurchaseShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateBulkShipmentEmlItemNo(Long bulkShipmentId, Long emlHeadId, Integer emlItemNo) {
        var shipment = bulkShipmentRepository.require(bulkShipmentId);
        shipment.setEmlHead(emlHeadId != null ? sasNptsEmlHeadRepository.require(emlHeadId) : null);
        shipment.setEmlItemNo(emlItemNo);
        bulkShipmentRepository.save(shipment);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialShipmentEmlItemNo(Long materialPurchaseShipmentId, Long emlHeadId, Integer emlItemNo, String splitLabel) {
        var shipment = materialPurchaseShipmentRepository.require(materialPurchaseShipmentId);
        shipment.setEmlHead(emlHeadId != null ? sasNptsEmlHeadRepository.require(emlHeadId) : null);
        shipment.setEmlItemNo(emlItemNo);
        shipment.setSplitLabel(splitLabel);
        materialPurchaseShipmentRepository.save(shipment);
    }
}
