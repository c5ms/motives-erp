package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.application.service.manager.BulkManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequest;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.criteria.Subquery;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeliveryRequestService {

    private final DeliveryRequestRepository deliveryRequestRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final CustomerRepository customerRepository;
    private final BulkManager bulkManager;

    @Transactional(readOnly = true)
    public Page<DeliveryRequest> query(DeliveryRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(DeliveryRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(DeliveryRequest.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getInvoiceNo()), (root, q, b) -> {
                Subquery<Long> sq = q.subquery(Long.class);
                var bsRoot = sq.from(BulkShipment.class);
                sq.select(bsRoot.get("id"));
                sq.where(b.equal(bsRoot.get(BulkShipment.Fields.deliveryRequestId), root.get("id")),
                    b.like(bsRoot.get(BulkShipment.Fields.invoiceNo), "%" + query.getInvoiceNo() + "%"));
                return b.exists(sq);
            })
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.customer).get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getPortOfLoading()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfLoading), query.getPortOfLoading()))
            .and(StringUtils.isNotBlank(query.getPortOfDestination()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.portOfDestination), query.getPortOfDestination()))
            .and(Objects.nonNull(query.getShipDateFrom()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), query.getShipDateFrom()))
            .and(Objects.nonNull(query.getShipDateTo()), (root, q, b) -> b.lessThanOrEqualTo(root.get(DeliveryRequest.Fields.shipDate), query.getShipDateTo()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(DeliveryRequest.Fields.status), query.getStatus()))
            .getSpec();
        return deliveryRequestRepository.findAll(spec, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequest save(DeliveryRequestDto dto) {
        var request = Optional.ofNullable(dto.getId())
            .map(deliveryRequestRepository::require)
            .orElseGet(DeliveryRequest::new);

        if (request.isNew()) {
            AssertionUtils.must(dto.getCustomerId() != null, "客户必填");
            request.setCustomer(customerRepository.require(dto.getCustomerId()));
            request.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_DELIVERY_REQUEST));
            request.setGoodType(dto.getDeliveryType() != null ? dto.getDeliveryType() : DeliveryGoodType.BULK);
            request.setStatus(DeliveryRequestStatus.DRAFT);
        } else {
            AssertionUtils.must(request.getStatus() == DeliveryRequestStatus.DRAFT, "仅草稿可修改");
            request.setCustomer(dto.getCustomerId() != null ? customerRepository.require(dto.getCustomerId()) : null);
        }

        request.setShipDate(dto.getShipDate());
        request.setPortOfLoading(dto.getPortOfLoading());
        request.setPortOfDestination(dto.getPortOfDestination());
        request.setShipper(dto.getShipper());
        request.setConsignee(dto.getConsignee());
        request.setNotifier(dto.getNotifier());
        request.setLoadingContact(dto.getLoadingContact());
        request.setTotalQuantity(dto.getTotalQuantity());
        request.setTotalGrossWeight(dto.getTotalGrossWeight());
        request.setTotalNetWeight(dto.getTotalNetWeight());
        request.setTotalCarton(dto.getTotalCarton());
        request.setTotalVolume(dto.getTotalVolume());
        request.setTransportType(dto.getTransportType());
        request.setContainerType(dto.getContainerType());
        request.setContainerQuantity(dto.getContainerQuantity());
        request.setPackingDescription(dto.getPackingDescription());
        request.setRemark(dto.getRemark());
        return deliveryRequestRepository.save(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequest submit(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        request.submit();
        return deliveryRequestRepository.save(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        AssertionUtils.must(request.canDelete(), "仅草稿可删除");
        var shipments = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        for (var bulkShipment : shipments) {
            bulkShipment.cancelDelivery();
            bulkShipmentRepository.save(bulkShipment);
        }
        deliveryRequestRepository.delete(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequest revoke(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        request.revoke();
        return deliveryRequestRepository.save(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequest addBulks(Long requestId, List<Long> bulkShipmentIds) {
        var request = deliveryRequestRepository.require(requestId);
        var bulkShipments = bulkShipmentRepository.findAllById(bulkShipmentIds);
        for (var ship : bulkShipments) {
            ship.requestDelivery(requestId);
            bulkShipmentRepository.save(ship);
        }
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return request;
    }

    @Transactional(rollbackFor = Exception.class)
    public DeliveryRequest removeBulk(Long requestId, Long bulkShipmentId) {
        var request = deliveryRequestRepository.require(requestId);
        var bulkShipment = bulkShipmentRepository.require(bulkShipmentId);
        bulkShipment.cancelDelivery();
        bulkShipmentRepository.save(bulkShipment);
        var added = bulkShipmentRepository.findByDeliveryRequestId(requestId);
        request.update(added);
        return request;
    }

    @Transactional(readOnly = true)
    public List<BulkShipment> listBulks(Long requestId) {
        return bulkShipmentRepository.findByDeliveryRequestId(requestId);
    }

    @Transactional(readOnly = true)
    public List<BulkShipment> listAvailableBulkShipments(Long requestId) {
        var request = deliveryRequestRepository.require(requestId);
        return bulkShipmentRepository.findByCustomerAndStatus(request.getCustomer(), BulkShipmentStatus.DRAFT);
    }
}
