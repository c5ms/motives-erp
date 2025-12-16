package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.production.ProductionMode;
import com.motiveschina.erp.domain.production.ProductionOrder;
import com.motiveschina.erp.domain.production.ProductionOrderRepository;
import com.motiveschina.erp.domain.production.ProductionOrderStatus;
import com.motiveschina.erp.domain.production.ProductionOrderType;
import com.motiveschina.erp.domain.shared.no.NoType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionOrderService {

    private final ProductionOrderRepository productionOrderRepository;
    private final FactoryRepository factoryRepository;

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
    public org.springframework.data.domain.Page<ProductionOrder> query(com.motiveschina.erp.application.model.query.ProductionOrderQuery query, org.springframework.data.domain.Pageable pageable) {
        var filter = com.motiveschina.erp.domain.production.ProductionOrderFilter.builder()
            .factoryId(query.getFactoryId())
            .status(query.getStatus())
            .type(query.getType())
            .productionMode(query.getProductionMode())
            .build();
        return productionOrderRepository.query(filter, pageable);
    }

}
