package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.query.BulkTechnicQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnic;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicFilter;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicRepository;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicStatus;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BulkTechnicService {

    private final BulkTechnicRepository bulkTechnicRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnic save(BulkTechnicDto dto) {
        var bulkTechnic = Optional.ofNullable(dto.getId()).map(bulkTechnicRepository::require).orElseGet(BulkTechnic::new);

        bulkTechnic.setCustomer(customerRepository.require(dto.getCustomerId()));
        bulkTechnic.setStyleNo(dto.getStyleNo());
        bulkTechnic.setRemark(dto.getRemark());
        bulkTechnic.setDescription(dto.getDescription());
        bulkTechnic.setFiles(dto.getFileIds() != null ? dto.getFileIds() : new ArrayList<>());

        if (bulkTechnic.isNew()) {
            bulkTechnic.setNo(ServiceUtils.nextNo(NoType.TECHNIC_MANUAL));
            bulkTechnic.setStatus(BulkTechnicStatus.DRAFT);
        }

        return bulkTechnicRepository.save(bulkTechnic);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnic saveFiles(Long id, List<Long> fileIds) {
        var bulkTechnic = bulkTechnicRepository.require(id);
        bulkTechnic.setFiles(fileIds != null ? fileIds : new ArrayList<>());
        return bulkTechnicRepository.save(bulkTechnic);
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bulkTechnic = bulkTechnicRepository.require(id);
        AssertionUtils.must(bulkTechnic.getStatus() == BulkTechnicStatus.DRAFT, "状态无效");
        bulkTechnicRepository.delete(bulkTechnic);
    }

    @Transactional(readOnly = true)
    public Page<BulkTechnic> query(BulkTechnicQuery query, Pageable pageable) {
        var filter = BulkTechnicFilter.builder()
            .no(query.getNo())
            .styleNo(query.getStyleNo())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return bulkTechnicRepository.findAll(filter.toSpec(), pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnic submit(Long id) {
        var bulkTechnic = bulkTechnicRepository.require(id);
        AssertionUtils.must(bulkTechnic.getStatus() == BulkTechnicStatus.DRAFT, "状态无效");
        bulkTechnic.setStatus(BulkTechnicStatus.EFFECTIVE);
        bulkTechnicRepository.save(bulkTechnic);
        return bulkTechnic;
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnic addOrders(Long bulkTechnicId, List<Long> orderIds) {
        bulkTechnicRepository.require(bulkTechnicId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : addedOrders) {
            if (Objects.isNull(order.getTechnicId())) {
                order.setTechnicId(bulkTechnicId);
                bulkOrderRepository.save(order);
            }
        }
        return bulkTechnicRepository.require(bulkTechnicId);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnic removeOrders(Long bulkTechnicId, List<Long> orderIds) {
        var orders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : orders) {
            if (Objects.equals(order.getTechnicId(), bulkTechnicId)) {
                order.setTechnicId(null);
                bulkOrderRepository.save(order);
            }
        }
        return bulkTechnicRepository.require(bulkTechnicId);
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listAvailableOrders(Long bulkTechnicId) {
        var bulkTechnic = bulkTechnicRepository.require(bulkTechnicId);
        return bulkOrderRepository.findOrdersForCustomer(bulkTechnic.getCustomer().getId(), bulkTechnic.getStyleNo(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .filter(bulkOrder -> Objects.isNull(bulkOrder.getTechnicId()))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listBoundOrders(Long bulkTechnicId) {
        bulkTechnicRepository.require(bulkTechnicId);
        return bulkOrderRepository.findByBulkTechnicId(bulkTechnicId);
    }

}
