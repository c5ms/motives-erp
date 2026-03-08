package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.BulkTechnicConverter;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkTechnicDto;
import com.motiveschina.erp.application.model.query.BulkTechnicQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnic;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicRepository;
import com.motiveschina.erp.domain.bulk.technic.BulkTechnicStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
    private final StyleRepository styleRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkTechnicConverter bulkTechnicConverter;
    private final BulkOrderConverter bulkOrderConverter;

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnicDto save(BulkTechnicDto dto) {
        var bulkTechnic = Optional.ofNullable(dto.getId()).map(bulkTechnicRepository::require).orElseGet(BulkTechnic::new);

        bulkTechnic.setCustomer(customerRepository.require(dto.getCustomerId()));
        bulkTechnic.setStyle(styleRepository.require(dto.getStyleId()));
        bulkTechnic.setRemark(dto.getRemark());
        bulkTechnic.setDescription(dto.getDescription());
        bulkTechnic.setFiles(dto.getFileIds() != null ? dto.getFileIds() : new ArrayList<>());

        if (bulkTechnic.isNew()) {
            bulkTechnic.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_BULK_TECHNIC));
            bulkTechnic.setStatus(BulkTechnicStatus.DRAFT);
        }

        return bulkTechnicConverter.toDto(bulkTechnicRepository.save(bulkTechnic));
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnicDto saveFiles(Long id, List<Long> fileIds) {
        var bulkTechnic = bulkTechnicRepository.require(id);
        bulkTechnic.setFiles(fileIds != null ? fileIds : new ArrayList<>());
        return bulkTechnicConverter.toDto(bulkTechnicRepository.save(bulkTechnic));
    }


    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var bulkTechnic = bulkTechnicRepository.require(id);
        AssertionUtils.must(bulkTechnic.getStatus() == BulkTechnicStatus.DRAFT, "状态无效");
        bulkTechnicRepository.delete(bulkTechnic);
    }

    @Transactional(readOnly = true)
    public Page<BulkTechnicDto> query(BulkTechnicQuery query, Pageable pageable) {
        var spec = Specifications.query(BulkTechnic.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get("no").as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get("customer").get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get("style").get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
        return bulkTechnicRepository.findAll(spec, pageable).map(bulkTechnicConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnicDto submit(Long id) {
        var bulkTechnic = bulkTechnicRepository.require(id);
        AssertionUtils.must(bulkTechnic.getStatus() == BulkTechnicStatus.DRAFT, "状态无效");
        bulkTechnic.setStatus(BulkTechnicStatus.EFFECTIVE);
        bulkTechnicRepository.save(bulkTechnic);
        return bulkTechnicConverter.toDto(bulkTechnic);
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnicDto addOrders(Long bulkTechnicId, List<Long> orderIds) {
        bulkTechnicRepository.require(bulkTechnicId);
        var addedOrders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : addedOrders) {
            if (Objects.isNull(order.getTechnicId())) {
                order.setTechnicId(bulkTechnicId);
                bulkOrderRepository.save(order);
            }
        }
        return bulkTechnicConverter.toDto(bulkTechnicRepository.require(bulkTechnicId));
    }

    @Transactional(rollbackFor = Exception.class)
    public BulkTechnicDto removeOrders(Long bulkTechnicId, List<Long> orderIds) {
        var orders = bulkOrderRepository.findAllById(orderIds);
        for (BulkOrder order : orders) {
            if (Objects.equals(order.getTechnicId(), bulkTechnicId)) {
                order.setTechnicId(null);
                bulkOrderRepository.save(order);
            }
        }
        return bulkTechnicConverter.toDto(bulkTechnicRepository.require(bulkTechnicId));
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listAvailableOrders(Long bulkTechnicId) {
        var bulkTechnic = bulkTechnicRepository.require(bulkTechnicId);
        return bulkOrderRepository.findAvailableOrdersForTechnic(bulkTechnic.getCustomer().getId(), bulkTechnic.getStyle().getId(), List.of(BulkOrderStatus.EFFECTIVE))
            .stream()
            .map(bulkOrderConverter::toDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BulkOrderDto> listBoundOrders(Long bulkTechnicId) {
        bulkTechnicRepository.require(bulkTechnicId);
        return bulkOrderRepository.findByBulkTechnicId(bulkTechnicId).stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<BulkTechnicDto> getById(Long id) {
        return bulkTechnicRepository.findById(id).map(bulkTechnicConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<BulkTechnicDto> getByNo(com.motiveschina.erp.domain.shared.no.OrderNo no) {
        return bulkTechnicRepository.findByNo(no).map(bulkTechnicConverter::toDto);
    }

}
