package com.motiveschina.erp.develop.controller;

import com.motiveschina.erp.application.converter.QuotationConverter;
import com.motiveschina.erp.application.converter.SalesOrderConverter;
import com.motiveschina.erp.application.model.dto.QuotationDto;
import com.motiveschina.erp.application.model.dto.QuotationItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.service.QuotationService;
import com.motiveschina.erp.application.service.SalesOrderService;
import com.motiveschina.erp.develop.dto.CreateTestQuotationDto;
import com.motiveschina.erp.develop.dto.CreateTestQuotationItemDto;
import com.motiveschina.erp.develop.dto.CreateTestSalesOrderBudgetDto;
import com.motiveschina.erp.develop.dto.CreateTestSalesOrderDto;
import com.motiveschina.erp.develop.dto.CreateTestSalesOrderItemDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "开发测试接口", description = "开发测试用的临时接口")
@RequiredArgsConstructor
public class DevController {

    private final QuotationService quotationService;
    private final QuotationConverter quotationConverter;
    private final SalesOrderService salesOrderService;
    private final SalesOrderConverter salesOrderConverter;

    @Operation(summary = "创建测试报价单", description = "开发测试用，创建测试报价单")
    @PostMapping("dev.createTestQuotation")
    public QuotationDto createTestQuotation(@Valid @RequestBody CreateTestQuotationDto dto) {
        var quotationDto = QuotationDto.builder()
            .customerId(dto.getCustomerId())
            .styleNo(dto.getStyleNo())
            .season(dto.getSeason())
            .productName(dto.getProductName())
            .attachment(dto.getAttachment())
            .remark(dto.getRemark())
            .quotationRound(dto.getQuotationRound() != null ? dto.getQuotationRound() : 1)
            .items(convertQuotationItems(dto.getItems()))
            .build();

        var quotation = quotationService.save(quotationDto);
        return quotationConverter.toDto(quotation);
    }

    @Operation(summary = "创建测试订单", description = "开发测试用，创建测试订单")
    @PostMapping("dev.createTestSalesOrder")
    public SalesOrderDto createTestSalesOrder(@Valid @RequestBody CreateTestSalesOrderDto dto) {
        var salesOrderDto = SalesOrderDto.builder()
            .customerId(dto.getCustomerId())
            .orderDate(dto.getOrderDate())
            .styleNo(dto.getStyleNo())
            .styleDescription(dto.getStyleDescription())
            .orderType(dto.getOrderType())
            .customerOrderNo(dto.getCustomerOrderNo())
            .customerOrderItemNo(dto.getCustomerOrderItemNo())
            .budget(convertBudget(dto.getBudget()))
            .unitPrice(dto.getUnitPrice())
            .deliveryDate(dto.getDeliveryDate())
            .deliveryAddress(dto.getDeliveryAddress())
            .image(dto.getImage())
            .productName(dto.getProductName())
            .currency(dto.getCurrency())
            .unit(dto.getUnit())
            .sizes(dto.getSizes())
            .colors(dto.getColors())
            .season(dto.getSeason())
            .incoterms(dto.getIncoterms())
            .paymentMethod(dto.getPaymentMethod())
            .remark(dto.getRemark())
            .items(convertSalesOrderItems(dto.getItems()))
            .quotationId(dto.getQuotationId())
            .quotationItemId(dto.getQuotationItemId())
            .build();

        var salesOrder = salesOrderService.save(salesOrderDto);
        return salesOrderConverter.toDto(salesOrder);
    }

    private List<QuotationItemDto> convertQuotationItems(List<CreateTestQuotationItemDto> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        var result = new ArrayList<QuotationItemDto>();
        for (var item : items) {
            var itemDto = QuotationItemDto.builder()
                .color(item.getColor())
                .qty(item.getQty())
                .unitCost(item.getUnitCost())
                .unitPrice(item.getUnitPrice())
                .currency(item.getCurrency())
                .isReturn(item.getIsReturn() != null ? item.getIsReturn() : false)
                .incoterms(item.getIncoterms())
                .remark(item.getRemark())
                .build();
            result.add(itemDto);
        }
        return result;
    }

    private SalesOrderBudgetDto convertBudget(CreateTestSalesOrderBudgetDto budget) {
        if (budget == null) {
            return null;
        }
        return SalesOrderBudgetDto.builder()
            .processingFee(budget.getProcessingFee())
            .materialFee(budget.getMaterialFee())
            .shippingFee(budget.getShippingFee())
            .managementFee(budget.getManagementFee())
            .otherFee(budget.getOtherFee())
            .unitPrice(budget.getUnitPrice())
            .build();
    }

    private List<SalesOrderItemDto> convertSalesOrderItems(List<CreateTestSalesOrderItemDto> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        var result = new ArrayList<SalesOrderItemDto>();
        for (var item : items) {
            var itemDto = SalesOrderItemDto.builder()
                .color(item.getColor())
                .colorEn(item.getColorEn())
                .colorCode(item.getColorCode())
                .size(item.getSize())
                .originalQuantity(item.getOriginalQuantity())
                .cuttingQuantity(item.getCuttingQuantity())
                .remark(item.getRemark())
                .build();
            result.add(itemDto);
        }
        return result;
    }
}
