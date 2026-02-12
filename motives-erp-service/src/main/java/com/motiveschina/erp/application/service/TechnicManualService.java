package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.TechnicManualDto;
import com.motiveschina.erp.application.model.query.TechnicManualQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.production.technic.TechnicManual;
import com.motiveschina.erp.domain.production.technic.TechnicManualFilter;
import com.motiveschina.erp.domain.production.technic.TechnicManualRepository;
import com.motiveschina.erp.domain.production.technic.TechnicManualStatus;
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
public class TechnicManualService {

    private final TechnicManualRepository technicManualRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;

    @Transactional(rollbackFor = Exception.class)
    public TechnicManual save(TechnicManualDto dto) {
        var technicManual = Optional.ofNullable(dto.getId()).map(technicManualRepository::require).orElseGet(TechnicManual::new);

        technicManual.setCustomer(customerRepository.require(dto.getCustomerId()));
        technicManual.setStyleNo(dto.getStyleNo());
        technicManual.setRemark(dto.getRemark());
        technicManual.setDescription(dto.getDescription());
        technicManual.setFiles(dto.getFileIds() != null ? dto.getFileIds() : new ArrayList<>());

        if (technicManual.isNew()) {
            technicManual.setNo(ServiceUtils.nextNo(NoType.TECHNIC_MANUAL));
            technicManual.setStatus(TechnicManualStatus.DRAFT);
        }

        return technicManualRepository.save(technicManual);
    }

    @Transactional(rollbackFor = Exception.class)
    public TechnicManual saveFiles(Long id, List<Long> fileIds) {
        var technicManual = technicManualRepository.require(id);
        technicManual.setFiles(fileIds != null ? fileIds : new ArrayList<>());
        return technicManualRepository.save(technicManual);
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var technicManual = technicManualRepository.require(id);
        AssertionUtils.must(technicManual.getStatus() == TechnicManualStatus.DRAFT, "状态无效");
        technicManualRepository.delete(technicManual);
    }

    @Transactional(readOnly = true)
    public Page<TechnicManual> query(TechnicManualQuery query, Pageable pageable) {
        var filter = TechnicManualFilter.builder()
            .no(query.getNo())
            .styleNo(query.getStyleNo())
            .customerId(query.getCustomerId())
            .status(query.getStatus())
            .build();
        return technicManualRepository.findAll(filter.toSpec(), pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public TechnicManual submit(Long id) {
        var technicManual = technicManualRepository.require(id);
        AssertionUtils.must(technicManual.getStatus() == TechnicManualStatus.DRAFT, "状态无效");
        technicManual.setStatus(TechnicManualStatus.EFFECTIVE);
        technicManualRepository.save(technicManual);
        return technicManual;
    }

    @Transactional(rollbackFor = Exception.class)
    public TechnicManual addOrders(Long technicManualId, List<Long> orderIds) {
        technicManualRepository.require(technicManualId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : addedOrders) {
            if (Objects.isNull(order.getTechnicId())) {
                order.setTechnicId(technicManualId);
                bulkOrderRepository.save(order);
            }
        }
        return technicManualRepository.require(technicManualId);
    }

    @Transactional(rollbackFor = Exception.class)
    public TechnicManual removeOrders(Long technicManualId, List<Long> orderIds) {
        var orders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : orders) {
            if (Objects.equals(order.getTechnicId(), technicManualId)) {
                order.setTechnicId(null);
                bulkOrderRepository.save(order);
            }
        }
        return technicManualRepository.require(technicManualId);
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listAvailableOrders(Long technicManualId) {
        var technicManual = technicManualRepository.require(technicManualId);
        return bulkOrderRepository.findOrdersForCustomer(technicManual.getCustomer().getId(), technicManual.getStyleNo(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .filter(bulkOrder -> Objects.isNull(bulkOrder.getTechnicId()))
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BulkOrder> listBoundOrders(Long technicManualId) {
        technicManualRepository.require(technicManualId);
        return bulkOrderRepository.findByTechnicManualId(technicManualId);
    }

}
