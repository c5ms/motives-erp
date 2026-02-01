package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionRequestDto;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import com.motiveschina.erp.domain.production.request.ProductionRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionRequestConverter {

    private final ProductionRequestRepository productionRequestRepository;

    public Optional<ProductionRequestDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return productionRequestRepository.findById(id).map(this::toDto);
    }

    public ProductionRequestDto toDto(ProductionRequest plan) {
        if (plan == null) {
            return null;
        }
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        return ProductionRequestDto.builder()
            .id(plan.getId())
            .version(plan.getVersion())
            .createAt(plan.getCreateAt())
            .updateAt(plan.getUpdateAt())
            .bulkOrderId(plan.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(plan.getBulkOrderId()).orElse(null))
            .customerId(plan.getCustomer() != null ? plan.getCustomer().getId() : null)
            .customer(customerConverter.toVo(plan.getCustomer() != null ? plan.getCustomer().getId() : null).orElse(null))
            .styleNo(plan.getStyleNo())
            .scheduleCompleted(plan.getScheduleCompleted())
            .productionCompleted(plan.getProductionCompleted())
            .demand(plan.getQuantity() != null ? plan.getQuantity().getDemand() : null)
            .scheduled(plan.getQuantity() != null ? plan.getQuantity().getScheduled() : null)
            .produced(plan.getQuantity() != null ? plan.getQuantity().getProduced() : null)
            .totalAmount(plan.getTotalAmount())
            .build();
    }
}
