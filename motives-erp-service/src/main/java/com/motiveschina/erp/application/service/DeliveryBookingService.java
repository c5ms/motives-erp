package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingFee;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingStatus;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private final ForwarderRepository forwarderRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final ProductionManager productionManager;

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking create(DeliveryBookingCreateCommand command) {
        var booking = new DeliveryBooking();
        booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        booking.setCustomer(customerRepository.require(command.getCustomerId()));
        booking.setGoodType(command.getGoodType() != null ? command.getGoodType() : DeliveryGoodType.BULK);
        booking.setRemark(null);
        return deliveryBookingRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking save(DeliveryBookingDto dto) {
        var booking = Optional.ofNullable(dto.getId()).map(deliveryBookingRepository::require).orElseGet(DeliveryBooking::new);
        if (booking.isNew()) {
            booking.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_BOOKING));
        } else {
            AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "已生效的订舱不允许修改");
        }
        booking.setCustomer(customerRepository.require(dto.getCustomerId()));
        booking.setGoodType(dto.getGoodType());
        booking.setFeeAllocationMethod(dto.getFeeAllocationMethod());
        booking.setForwarder(dto.getForwarderId() != null ? forwarderRepository.require(dto.getForwarderId()) : null);
        booking.setRemark(dto.getRemark());
        return deliveryBookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Page<DeliveryBooking> query(DeliveryBookingQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryBooking.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo().trim() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getCreateAtStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get("createAt"), query.getCreateAtStart().atStartOfDay()))
            .and(Objects.nonNull(query.getCreateAtEnd()), (root, q, b) -> b.lessThan(root.get("createAt"), query.getCreateAtEnd().plusDays(1).atStartOfDay()))
            .getSpec();
        return deliveryBookingRepository.findAll(spec, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking submit(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "货运单状态无效");
        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        return deliveryBookingRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking revoke(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.EFFECTIVE, "货运单状态无效");
        booking.setStatus(DeliveryBookingStatus.DRAFT);
        return deliveryBookingRepository.save(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态的订舱可以删除");
        onBookingDetached(id);
        deliveryBookingRepository.delete(booking);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking addDeliveryRequests(Long bookingId, List<Long> deliveryRequestIds) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可添加出运委托");
        if (CollectionUtils.isEmpty(deliveryRequestIds)) {
            return deliveryBookingRepository.require(bookingId);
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
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(requestId)) {
                ship.setDeliveryBookingId(bookingId);
                bulkShipmentRepository.save(ship);
            }
            request.assignTo(bookingId);
            deliveryRequestRepository.save(request);
        }
        recalcAggregation(bookingId);
        return deliveryBookingRepository.findById(bookingId).orElseThrow();
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking removeDeliveryRequests(Long bookingId, List<Long> requestIds) {
        if (CollectionUtils.isEmpty(requestIds)) {
            return deliveryBookingRepository.require(bookingId);
        }
        for (Long requestId : requestIds) {
            var request = deliveryRequestRepository.findById(requestId).orElse(null);
            if (request == null || !Objects.equals(request.getDeliveryBookingId(), bookingId)) continue;
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(requestId)) {
                ship.setDeliveryBookingId(null);
                bulkShipmentRepository.save(ship);
            }
            request.unassign();
            deliveryRequestRepository.save(request);
        }
        recalcAggregation(bookingId);
        return deliveryBookingRepository.require(bookingId);
    }

    private void onBookingDetached(Long bookingId) {
        var requests = deliveryRequestRepository.findByDeliveryBookingId(bookingId);
        for (var req : requests) {
            var reqId = req.getId();
            if (reqId == null) continue;
            for (var ship : bulkShipmentRepository.findByDeliveryRequestId(reqId)) {
                ship.setDeliveryBookingId(null);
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
    public DeliveryBooking updateFees(Long bookingId, List<DeliveryBookingFeeDto> feeDtos) {
        var booking = deliveryBookingRepository.require(bookingId);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DRAFT, "只有草稿状态可维护费用预计");
        if (CollectionUtils.isEmpty(feeDtos)) {
            booking.getFees().clear();
            return deliveryBookingRepository.save(booking);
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
            fee.setFeeType(dto.getFeeType());
            fee.setExpectedAmount(dto.getExpectedAmount());
            fee.setRemark(dto.getRemark());
            booking.getFees().add(fee);
        }
        return deliveryBookingRepository.save(booking);
    }

    @Transactional(readOnly = true)
    public Optional<DeliveryBooking> getById(Long id) {
        return deliveryBookingRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequest> listBoundDeliveryRequests(Long bookingId) {
        return deliveryRequestRepository.findByDeliveryBookingId(bookingId);
    }

    @Transactional(readOnly = true)
    public List<DeliveryRequest> listAvailableDeliveryRequests(Long bookingId) {
        var booking = getById(bookingId).orElse(null);
        if (booking == null || booking.getCustomer() == null) return List.of();
        return deliveryRequestRepository.findByStatusAndCustomerIdAndDeliveryBookingIdIsNull(
            DeliveryRequestStatus.PENDING, booking.getCustomer().getId(), Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public List<BulkShipment> listBulkShipments(Long bookingId) {
        return bulkShipmentRepository.findByDeliveryBookingId(bookingId);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking markBooked(Long id, DeliveryBookingMarkBookedCommand command) {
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
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking markCargoReady(Long id, DeliveryBookingMarkCargoReadyCommand command) {
        var booking = deliveryBookingRepository.require(id);
        LocalDate cargoReadyAt = command != null ? command.getCargoReadyAt() : null;
        String remark = command != null ? command.getRemark() : null;
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.BOOKED, "货运单状态无效，仅已订舱可标记已齐货");
        booking.setCargoReadyAt(cargoReadyAt != null ? cargoReadyAt : LocalDate.now());
        booking.setCargoReadyRemark(remark);
        booking.setStatus(DeliveryBookingStatus.CARGO_READY);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.CARGO_READY);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.CARGO_READY);
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking markShipped(Long id, DeliveryBookingMarkShippedCommand command) {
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
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking markDelivered(Long id, DeliveryBookingMarkDeliveredCommand command) {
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
        productionManager.delivery(booking);
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking cancelBooked(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.BOOKED, "仅已订舱可取消订舱");
        booking.setBookedAt(null);
        booking.setBookingNo(null);
        booking.setBookingRemark(null);
        booking.setStatus(DeliveryBookingStatus.EFFECTIVE);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.REQUESTED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.ONGOING);
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking cancelCargoReady(Long id) {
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
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking cancelShipped(Long id) {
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
        return booking;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryBooking cancelDelivered(Long id) {
        var booking = deliveryBookingRepository.require(id);
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.DELIVERED, "仅已送达可取消送达");
        booking.setDeliveredAt(null);
        booking.setDeliveredRemark(null);
        booking.setStatus(DeliveryBookingStatus.SHIPPED);
        deliveryBookingRepository.save(booking);
        bulkShipmentRepository.updateStatusByDeliveryBookingId(booking.getId(), BulkShipmentStatus.SHIPPED);
        deliveryRequestRepository.updateStatusByDeliveryBookingId(booking.getId(), DeliveryRequestStatus.SHIPPED);
        productionManager.delivery(booking);
        return booking;
    }
}
