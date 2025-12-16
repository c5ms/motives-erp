package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseItemDto;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.domain.plan.material.MaterialPlan;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItem;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseItemConverter {

    private final MaterialPurchaseItemRepository materialPurchaseItemRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final MaterialPlanRepository materialPlanRepository;

    public Optional<MaterialPurchaseItemDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseItemRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseItemDto toDto(MaterialPurchaseItem item) {
        if (item == null) {
            return null;
        }

        var materialPurchaseDetailConverter = SpringUtil.getBean(MaterialPurchaseDetailConverter.class);

        // 根据materialPlanId查询MaterialPlan获取demandQty、acquiredQty、pendingQty
        java.math.BigDecimal demandQty = null;
        java.math.BigDecimal acquiredQty = null;
        java.math.BigDecimal pendingQty = null;
        if (item.getMaterialPlanId() != null) {
            try {
                Long materialPlanIdLong = Long.parseLong(item.getMaterialPlanId());
                Optional<MaterialPlan> materialPlanOpt = materialPlanRepository.findById(materialPlanIdLong);
                if (materialPlanOpt.isPresent()) {
                    MaterialPlan materialPlan = materialPlanOpt.get();
                    demandQty = materialPlan.getDemandQty();
                    acquiredQty = materialPlan.getAcquiredQty();
                    if (materialPlan.getQuantity() != null) {
                        pendingQty = materialPlan.getQuantity().getPendingQty();
                    }
                }
            } catch (NumberFormatException e) {
                // materialPlanId不是数字，忽略
            }
        }

        // 根据salesOrderId查询销售订单信息
        String salesOrderNo = null;
        String salesOrderCustomerOrderNo = null;
        String salesOrderStyleNo = null;
        if (item.getSalesOrderId() != null) {
            Optional<SalesOrder> salesOrderOpt = salesOrderRepository.findById(item.getSalesOrderId());
            if (salesOrderOpt.isPresent()) {
                SalesOrder salesOrder = salesOrderOpt.get();
                salesOrderNo = salesOrder.getNo() != null ? salesOrder.getNo().toString() : null;
                salesOrderCustomerOrderNo = salesOrder.getCustomerOrderNo();
                if (salesOrder.getCustomerOrderItemNo() != null && !salesOrder.getCustomerOrderItemNo().isEmpty()) {
                    salesOrderCustomerOrderNo = salesOrderCustomerOrderNo + "-" + salesOrder.getCustomerOrderItemNo();
                }
                salesOrderStyleNo = salesOrder.getStyleNo();
            }
        }

        return MaterialPurchaseItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .materialPlanId(item.getMaterialPlanId())
            .salesOrderId(item.getSalesOrderId())
            .materialCategory(item.getMaterialCategory())
            .demandQty(demandQty)
            .acquiredQty(acquiredQty)
            .pendingQty(pendingQty)
            .quantity(item.getQuantity())
            .materialPurchaseOrderId(item.getMaterialPurchaseOrder() != null ? item.getMaterialPurchaseOrder().getId() : null)
            .totalAmountWithTax(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTotalAmountWithTax() : null)
            .totalAmount(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTotalAmount() : null)
            .taxAmount(item.getMaterialPurchaseItemFee() != null ? item.getMaterialPurchaseItemFee().getTaxAmount() : null)
            .salesOrderNo(salesOrderNo)
            .salesOrderCustomerOrderNo(salesOrderCustomerOrderNo)
            .salesOrderStyleNo(salesOrderStyleNo)
            .details(item.getDetails() != null ? item.getDetails().stream().map(materialPurchaseDetailConverter::toDto).collect(Collectors.toList()) : null)
            .build();
    }
}

