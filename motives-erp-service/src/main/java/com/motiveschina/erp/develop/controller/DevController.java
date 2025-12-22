package com.motiveschina.erp.develop.controller;

import com.motiveschina.erp.application.converter.QuotationConverter;
import com.motiveschina.erp.application.converter.SalesOrderConverter;
import com.motiveschina.erp.application.model.dto.QuotationDto;
import com.motiveschina.erp.application.model.dto.QuotationItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.dto.ProductionReportItemDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.service.ProductionReportService;
import com.motiveschina.erp.application.service.ProductionScheduleService;
import com.motiveschina.erp.application.service.QuotationService;
import com.motiveschina.erp.application.service.SalesOrderService;
import com.motiveschina.erp.develop.dto.CreateTestQuotationDto;
import com.motiveschina.erp.develop.dto.CreateTestQuotationItemDto;
import com.motiveschina.erp.develop.dto.CreateTestSalesOrderBudgetDto;
import com.motiveschina.erp.develop.dto.CreateTestSalesOrderDto;
import com.motiveschina.erp.develop.dto.CreateTestSalesOrderItemDto;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@Tag(name = "开发测试接口", description = "开发测试用的临时接口")
@RequiredArgsConstructor
public class DevController {

    private final QuotationService quotationService;
    private final QuotationConverter quotationConverter;
    private final SalesOrderService salesOrderService;
    private final SalesOrderConverter salesOrderConverter;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportService productionReportService;
    private final ProductionScheduleService productionScheduleService;
    private final FactoryRepository factoryRepository;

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

    @Operation(summary = "随机填日报", description = "开发测试用，为指定生产计划随机生成日报数据")
    @PostMapping("dev.randomFillProductionReports")
    public void randomFillProductionReports(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanRepository.require(planId);
        var schedules = productionScheduleRepository.findByPlanId(planId);
        if (schedules.isEmpty()) {
            return;
        }
        var random = new Random();
        var today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            var reportDate = today.minusDays(i);
            var schedule = schedules.get(random.nextInt(schedules.size()));
            var factory = schedule.getFactory();
            var reportDto = ProductionReportDto.builder()
                .planId(planId)
                .reportDate(reportDate)
                .factoryId(factory.getId())
                .remark("随机生成的测试数据")
                .items(plan.getItems().stream().map(planItem -> {
                    var pendingQty = (planItem.getQuantity().getDemand() - planItem.getQuantity().getProduced());
                    var quantity = pendingQty > 0 ? random.nextInt(Math.min(pendingQty, 50)) + 1 : 0;
                    var defectiveQuantity = quantity > 0 ? random.nextInt(Math.min(quantity / 10 + 1, 5)) : 0;
                    return ProductionReportItemDto.builder()
                        .planItemId(planItem.getId())
                        .quantity(quantity)
                        .defectiveQuantity(defectiveQuantity)
                        .build();
                }).filter(item -> item.getQuantity() > 0).toList())
                .build();
            productionReportService.save(reportDto);
        }
    }

    @Operation(summary = "随机排产", description = "开发测试用，为指定生产计划随机生成排产数据")
    @PostMapping("dev.randomFillProductionSchedules")
    public void randomFillProductionSchedules(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanRepository.require(planId);
        var factories = productionScheduleRepository.findFactoryIdsByPlanId(planId);
        if (factories.isEmpty()) {
            var allFactories = factoryRepository.findAll();
            if (allFactories.isEmpty()) {
                return;
            }
            factories = allFactories;
        }
        var random = new Random();
        var currencies = List.of("CNY", "USD", "EUR");
        var today = LocalDate.now();
        var usedFactoryIndices = new java.util.HashSet<Integer>();
        var targetCount = 4;
        for (int i = 0; i < targetCount; i++) {
            var factoryIndex = random.nextInt(factories.size());
            if (factories.size() >= targetCount) {
                while (usedFactoryIndices.contains(factoryIndex)) {
                    factoryIndex = random.nextInt(factories.size());
                }
                usedFactoryIndices.add(factoryIndex);
            }
            var factory = factories.get(factoryIndex);
            var deliveryDate = today.plusDays(30 + random.nextInt(60));
            var fabricArrivalDate = deliveryDate.minusDays(7 + random.nextInt(14));
            var currency = currencies.get(random.nextInt(currencies.size()));
            var unitPrice = BigDecimal.valueOf(10 + random.nextDouble() * 50).setScale(2, java.math.RoundingMode.HALF_UP);
            var scheduleDto = ProductionScheduleDto.builder()
                .planId(planId)
                .factoryId(factory.getId())
                .deliveryDate(deliveryDate)
                .fabricArrivalDate(fabricArrivalDate)
                .currency(currency)
                .unitPrice(unitPrice)
                .items(plan.getItems().stream().map(planItem -> {
                    var pendingQty = (planItem.getQuantity().getDemand() - planItem.getQuantity().getScheduled());
                    var quantity = pendingQty > 0 ? random.nextInt(Math.min(pendingQty, 100)) + 1 : 0;
                    return ProductionScheduleItemDto.builder()
                        .planItemId(planItem.getId())
                        .quantity(quantity)
                        .build();
                }).filter(item -> item.getQuantity() > 0).toList())
                .build();
            productionScheduleService.saveSchedule(planId, scheduleDto);
        }
    }
}
