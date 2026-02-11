package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.query.BulkShipmentQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentFilter;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentStatus;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BulkShipmentService {

    private final BulkShipmentRepository bulkShipmentRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final CustomerRepository customerRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkShipment save(BulkShipmentDto dto) {
        var shipment = Optional.ofNullable(dto.getId())
            .map(bulkShipmentRepository::require)
            .orElseGet(BulkShipment::new);

        if (shipment.isNew()) {
            AssertionUtils.must(dto.getProductionScheduleId() != null, "请选择排产");
            var schedule = productionScheduleRepository.findById(dto.getProductionScheduleId())
                .orElseThrow(() -> BusinessException.of("排产不存在"));
            AssertionUtils.must(!schedule.isCompleted(), "该排产已完成，不可创建走货计划");
            AssertionUtils.must(schedule.getBulkOrderId() != null, "排产未关联大货订单");
            AssertionUtils.must(schedule.getCustomer() != null, "排产未关联客户");

            shipment.setNo(ServiceUtils.nextNo(NoType.BULK_SHIPMENT));
            shipment.setCustomer(schedule.getCustomer());
            shipment.setBulkOrder(bulkOrderRepository.require(schedule.getBulkOrderId()));
            shipment.setFactory(schedule.getFactory());
            shipment.setProductionScheduleId(schedule.getId());
        } else {
            AssertionUtils.must(shipment.getStatus() == BulkShipmentStatus.DRAFT, "仅计划中的走货计划可修改");
        }

        shipment.setInvoiceNo(dto.getInvoiceNo());
        shipment.setShipDate(dto.getShipDate());
        shipment.setPaymentMethod(dto.getPaymentMethod());
        shipment.setTransportType(dto.getTransportType());
        shipment.setIncoterms(dto.getIncoterms());
        shipment.setQuantity(dto.getQuantity());
        shipment.setGrossWeight(dto.getGrossWeight());
        shipment.setNetWeight(dto.getNetWeight());
        shipment.setTotalVolume(dto.getTotalVolume());
        shipment.setHangingMethod(dto.getHangingMethod());
        shipment.setCartonType(dto.getCartonType());
        shipment.setCartonQuantity(dto.getCartonQuantity());
        shipment.setPacking(dto.getPacking());
        shipment.setRemark(dto.getRemark());
        shipment.tidy();
        return bulkShipmentRepository.save(shipment);
    }

    @Transactional(readOnly = true)
    public Page<BulkShipment> query(BulkShipmentQuery query, Pageable pageable) {
        BulkShipmentFilter filter = BulkShipmentFilter.builder()
            .no(query.getNo())
            .customerId(query.getCustomerId())
            .invoiceNo(query.getInvoiceNo())
            .status(query.getStatus())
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
    public List<ProductionSchedule> listSchedulesForCreate(Long customerId) {
        if (customerId == null) {
            return new ArrayList<>();
        }
        Customer customer = customerRepository.require(customerId);
        List<ProductionSchedule> schedules = productionScheduleRepository.findByCustomer(customer);
        return schedules.stream()
            .filter(s -> !s.isCompleted())
            .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BulkShipment shipment = bulkShipmentRepository.require(id);
        AssertionUtils.must(shipment.canDelete(), "仅计划中的走货计划可删除");
        bulkShipmentRepository.delete(shipment);
    }
}
