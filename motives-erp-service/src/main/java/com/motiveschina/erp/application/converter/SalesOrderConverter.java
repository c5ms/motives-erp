package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SalesOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.application.model.vo.QuotationItemVo;
import com.motiveschina.erp.domain.order.QuotationRepository;
import com.motiveschina.erp.application.model.dto.SalesOrderSampleDto;
import com.motiveschina.erp.domain.order.SalesOrder;
import com.motiveschina.erp.domain.order.SalesOrderBudget;
import com.motiveschina.erp.domain.order.SalesOrderItem;
import com.motiveschina.erp.domain.order.SalesOrderItemRepository;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SalesOrderConverter {

    private final SalesOrderRepository salesOrderRepository;
    private final SalesOrderItemRepository salesOrderItemRepository;
    private final QuotationRepository quotationRepository;

    public Optional<SalesOrderDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderRepository.findById(id).map(this::toDto);
    }

    public Optional<SalesOrderDto> toDtoByNo(String no) {
        if (no == null || no.isBlank()) {
            return Optional.empty();
        }
        try {
            var orderNo = com.motiveschina.erp.domain.shared.no.No.parse(no);
            return salesOrderRepository.findByNo(orderNo).map(this::toDto);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public SalesOrderDto toDto(SalesOrder salesOrder) {
        if (salesOrder == null) {
            return null;
        }
        var budget = ofNullable(salesOrder.getBudget())
            .map(this::toBudgetDto)
            .orElse(null);
        return SalesOrderDto.builder()
            .id(salesOrder.getId())
            .version(salesOrder.getVersion())
            .no(salesOrder.getNo())
            .orderDate(salesOrder.getOrderDate())
            .styleNo(salesOrder.getStyleNo())
            .styleDescription(salesOrder.getStyleDescription())
            .orderType(salesOrder.getOrderType())
            .customerOrderNo(salesOrder.getCustomerOrderNo())
            .customerOrderItemNo(salesOrder.getCustomerOrderItemNo())
            .budget(budget)
            .quotationStatus(salesOrder.getQuotationStatus())
            .budgetStatus(salesOrder.getBudgetStatus())
            .scheduleStatus(salesOrder.getScheduleStatus())
            .unitPrice(salesOrder.getUnitPrice())
            .deliveryDate(salesOrder.getDeliveryDate())
            .deliveryAddress(salesOrder.getDeliveryAddress())
            .image(salesOrder.getImage())
            .customerId(salesOrder.getCustomer() != null ? salesOrder.getCustomer().getId() : null)
            .customerName(salesOrder.getCustomer() != null ? salesOrder.getCustomer().getShortName() : null)
            .quotationId(salesOrder.getQuotationId())
            .quotationItemId(salesOrder.getQuotationItemId())
            .quotation(toQuotationItemVo(salesOrder.getQuotationId(), salesOrder.getQuotationItemId()))
            .planId(salesOrder.getPlanId())
            .productName(salesOrder.getProductName())
            .currency(salesOrder.getCurrency())
            .unit(salesOrder.getUnit())
            .sizes(salesOrder.getSizes())
            .colors(salesOrder.getColors())
            .totalQuantity(salesOrder.getTotalQuantity())
            .season(salesOrder.getSeason())
            .incoterms(salesOrder.getIncoterms())
            .paymentMethod(salesOrder.getPaymentMethod())
            .status(salesOrder.getStatus())
            .remark(salesOrder.getRemark())
            .items(toItemDtos(salesOrder.getItems()))
            .samples(toSampleDtos(salesOrder.getItems()))
            .createAt(salesOrder.getCreateAt())
            .updateAt(salesOrder.getUpdateAt())
            .build();
    }

    public SalesOrderBudgetDto toBudgetDto( SalesOrderBudget budget) {
        return SalesOrderBudgetDto.builder()
            .processingFee(budget.getProcessingFee())
            .materialFee(budget.getMaterialFee())
            .shippingFee(budget.getShippingFee())
            .managementFee(budget.getManagementFee())
            .otherFee(budget.getOtherFee())
            .totalFee(budget.getTotalFee())
            .unitPrice(budget.getUnitPrice())
            .gp(budget.getGp())
            .build();
    }

    private List<SalesOrderItemDto> toItemDtos(List<SalesOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .filter(item -> item.getType() == SalesOrderItemType.PRODUCT)
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public SalesOrderItemDto toItemDto(SalesOrderItem item) {
        if (item == null) {
            return null;
        }
        return SalesOrderItemDto.builder()
            .id(item.getId())
            .type(item.getType())
            .color(item.getColor())
            .colorEn(item.getColorEn())
            .colorCode(item.getColorCode())
            .size(item.getSize())
            .originalQuantity(item.getOriginalQuantity())
            .cuttingQuantity(item.getCuttingQuantity())
            .cuttingRate(item.getCuttingRate())
            .totalQuantity(item.getTotalQuantity())
            .remark(item.getRemark())
            .build();
    }

    private List<SalesOrderSampleDto> toSampleDtos(List<SalesOrderItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .filter(item -> item.getType() == SalesOrderItemType.SAMPLE)
            .map(this::toSampleDto)
            .collect(Collectors.toList());
    }

    public SalesOrderSampleDto toSampleDto(SalesOrderItem item) {
        if (item == null) {
            return null;
        }
        return SalesOrderSampleDto.builder()
            .id(item.getId())
            .type(item.getType())
            .name(item.getName())
            .deliveryTime(item.getDeliveryTime())
            .remark(item.getRemark())
            .color(item.getColor())
            .size(item.getSize())
            .originalQuantity(item.getOriginalQuantity())
            .isCharge(item.getIsCharge())
            .build();
    }

    public Optional<SalesOrderVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderRepository.findById(id).map(this::toVo);
    }

    public SalesOrderVo toVo(SalesOrder salesOrder) {
        if (salesOrder == null) {
            return null;
        }
        return SalesOrderVo.builder()
            .id(salesOrder.getId())
            .no(salesOrder.getNo())
            .customerOrderNo(salesOrder.getCustomerOrderNo())
            .customerOrderItemNo(salesOrder.getCustomerOrderItemNo())
            .styleNo(salesOrder.getStyleNo())
            .orderDate(salesOrder.getOrderDate())
            .deliveryDate(salesOrder.getDeliveryDate())
            .totalQuantity(salesOrder.getTotalQuantity())
            .unit(salesOrder.getUnit())
            .build();
    }

    public Optional<SalesOrderItemVo> toItemVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return salesOrderItemRepository.findById(id).map(this::toItemVo);
    }

    public SalesOrderItemVo toItemVo(SalesOrderItem item) {
        if (item == null) {
            return null;
        }
        return SalesOrderItemVo.builder()
            .id(item.getId())
            .color(item.getColor())
            .size(item.getSize())
            .totalQuantity(item.getTotalQuantity())
            .remark(item.getRemark())
            .build();
    }

    private QuotationItemVo toQuotationItemVo(Long quotationId, Long quotationItemId) {
        if (quotationId == null || quotationItemId == null) {
            return null;
        }
        return quotationRepository.findById(quotationId)
            .flatMap(quotation -> quotation.getItems().stream()
                .filter(item -> item.getId() != null && item.getId().equals(quotationItemId))
                .findFirst()
                .map(item -> QuotationItemVo.builder()
                    .id(item.getId())
                    .quotationNo(quotation.getNo() != null ? quotation.getNo().toString() : null)
                    .no(item.getNo())
                    .color(item.getColor())
                    .qty(item.getQty())
                    .unitCost(item.getUnitCost())
                    .unitPrice(item.getUnitPrice())
                    .gp(item.getGp())
                    .currency(item.getCurrency())
                    .isReturn(item.getIsReturn())
                    .incoterms(item.getIncoterms())
                    .remark(item.getRemark())
                    .build()))
            .orElse(null);
    }
}

