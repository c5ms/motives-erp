package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.model.query.ProductionOrderQuery;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.production.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionOrderService {

    private final ProductionOrderRepository productionOrderRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionPlanManager productionPlanManager;

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder save(ProductionOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(productionOrderRepository::require)
            .orElseGet(ProductionOrder::new);

        var factory = factoryRepository.require(dto.getFactoryId());
        order.setFactory(factory);

        if (order.isNew()) {
            order.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_ORDER));
            order.setStatus(ProductionOrderStatus.DRAFT);
            order.setProductionMode(Optional.ofNullable(dto.getProductionMode()).orElse(ProductionMode.OUTSOURCING));
            order.setType(Optional.ofNullable(dto.getType()).orElse(ProductionOrderType.SALES_ORDER));
        }

        order.setDeliveryDate(dto.getDeliveryDate());
        order.setRemark(dto.getRemark());

        if (dto.getUnitPrice() != null) {
            order.getFee().setUnitPrice(dto.getUnitPrice());
        }

        return productionOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<ProductionOrder> query(ProductionOrderQuery query, Pageable pageable) {
        var filter = ProductionOrderFilter.builder()
            .factoryId(query.getFactoryId())
            .status(query.getStatus())
            .type(query.getType())
            .productionMode(query.getProductionMode())
            .build();
        return productionOrderRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionOrder submit(Long id) {
        var order = productionOrderRepository.require(id);
        order.submit();
        productionOrderRepository.save(order);
        productionPlanManager.schedule(order);
        return order;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = productionOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == ProductionOrderStatus.DRAFT, ProductionOrder.INVALID_STATUS);
        productionOrderRepository.delete(order);
    }

}
