package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainderDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialRemainderQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderFilter;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainder;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderFilter;
import com.motiveschina.erp.domain.production.material.FactoryMaterialRemainderRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FactoryMaterialRemainderService {

    private final FactoryMaterialRemainderRepository factoryMaterialRemainderRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final InventoryManager inventoryManager;

    @Transactional(readOnly = true)
    public Page<FactoryMaterialRemainder> query(FactoryMaterialRemainderQuery query, Pageable pageable) {
        var bulkOrderIds = findBulkOrderIds(query);
        if (bulkOrderIds.isEmpty()) {
            return org.springframework.data.domain.Page.empty(pageable);
        }

        var filter = FactoryMaterialRemainderFilter.builder()
            .factoryId(query.getFactoryId())
            .bulkOrderIds(bulkOrderIds)
            .status(query.getStatus())
            .build();

        return factoryMaterialRemainderRepository.query(filter, pageable);
    }

    private List<Long> findBulkOrderIds(FactoryMaterialRemainderQuery query) {
        if (StringUtils.isBlank(query.getStyleNo())
            && StringUtils.isBlank(query.getOrderNo())
            && StringUtils.isBlank(query.getCustomerOrderNo())) {
            return Collections.emptyList();
        }

        var bulkOrderFilter = BulkOrderFilter.builder()
            .styleNo(query.getStyleNo())
            .no(query.getOrderNo())
            .customerOrderNo(query.getCustomerOrderNo())
            .build();

        var bulkOrders = bulkOrderRepository.query(bulkOrderFilter);
        return bulkOrders.stream()
            .map(BulkOrder::getId)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FactoryMaterialRemainder> queryAll(FactoryMaterialRemainderQuery query) {
        var bulkOrderIds = findBulkOrderIds(query);
        if (bulkOrderIds.isEmpty()) {
            return Collections.emptyList();
        }

        var filter = FactoryMaterialRemainderFilter.builder()
            .factoryId(query.getFactoryId())
            .bulkOrderIds(bulkOrderIds)
            .status(query.getStatus())
            .build();

        return factoryMaterialRemainderRepository.query(filter);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<FactoryMaterialRemainder> batchUpdate(List<FactoryMaterialRemainderDto> dtos) {
        var remainders = new java.util.ArrayList<FactoryMaterialRemainder>();
        for (var dto : dtos) {
            var remainder = factoryMaterialRemainderRepository.require(dto.getId());
            if (dto.getBusinessDescription() != null) {
                remainder.withBusinessDescription(dto.getBusinessDescription());
            }
            if (dto.getFactoryDescription() != null) {
                remainder.withFactoryDescription(dto.getFactoryDescription());
            }
            if (dto.getActualBaseUnitQty() != null) {
                remainder.withActualBaseUnitQty(dto.getActualBaseUnitQty());
            }
            if (dto.getActualPurchaseUnitQty() != null) {
                remainder.withActualPurchaseUnitQty(dto.getActualPurchaseUnitQty());
            }
            remainders.add(remainder);
        }
        return factoryMaterialRemainderRepository.saveAll(remainders);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<FactoryMaterialRemainder> batchSubmit(List<Long> ids) {
        var remainders = factoryMaterialRemainderRepository.findAllById(ids);
        remainders.forEach(FactoryMaterialRemainder::submit);
        inventoryManager.initiateFactoryMaterialRemainders(remainders);
        return factoryMaterialRemainderRepository.saveAll(remainders);
    }
}
