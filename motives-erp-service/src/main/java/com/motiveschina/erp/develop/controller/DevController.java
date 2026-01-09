package com.motiveschina.erp.develop.controller;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.converter.BulkQuotationConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.dto.BulkQuotationItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.service.ProductionReportService;
import com.motiveschina.erp.application.service.ProductionScheduleService;
import com.motiveschina.erp.application.service.BulkQuotationService;
import com.motiveschina.erp.application.service.BulkOrderService;
import com.motiveschina.erp.develop.dto.CreateTestQuotationDto;
import com.motiveschina.erp.develop.dto.CreateTestQuotationItemDto;
import com.motiveschina.erp.develop.dto.CreateTestBulkOrderBudgetDto;
import com.motiveschina.erp.develop.dto.CreateTestBulkOrderDto;
import com.motiveschina.erp.develop.dto.CreateTestBulkOrderItemDto;
import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONUtil;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.order.BulkOrderRepository;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.plan.material.support.ContractPending;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

@RestController
@Tag(name = "开发测试接口", description = "开发测试用的临时接口")
@RequiredArgsConstructor
public class DevController {

    private final BulkQuotationService bulkQuotationService;
    private final BulkQuotationConverter bulkQuotationConverter;
    private final BulkOrderService bulkOrderService;
    private final BulkOrderConverter bulkOrderConverter;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportService productionReportService;
    private final ProductionScheduleService productionScheduleService;
    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;

    @Operation(summary = "测试接口", description = "测试接口")
    @GetMapping("dev.test")
    public List<ContractPending> test(){
       var pendings= SpringUtil.getBean(MaterialScheduleRepository.class).listContractPending();
      return pendings;
    }

    @Operation(summary = "创建测试报价单", description = "开发测试用，创建测试报价单")
    @PostMapping("dev.createTestQuotation")
    public BulkQuotationDto createTestQuotation(@Valid @RequestBody CreateTestQuotationDto dto) {
        var quotationDto = BulkQuotationDto.builder()
            .customerId(dto.getCustomerId())
            .styleNo(dto.getStyleNo())
            .season(dto.getSeason())
            .productName(dto.getProductName())
            .attachment(dto.getAttachment())
            .remark(dto.getRemark())
            .quotationRound(dto.getQuotationRound() != null ? dto.getQuotationRound() : 1)
            .items(convertQuotationItems(dto.getItems()))
            .build();

        var quotation = bulkQuotationService.save(quotationDto);
        return bulkQuotationConverter.toDto(quotation);
    }

    @Operation(summary = "创建测试订单", description = "开发测试用，创建测试订单")
    @PostMapping("dev.createTestBulkOrder")
    public BulkOrderDto createTestBulkOrder(@Valid @RequestBody CreateTestBulkOrderDto dto) {
        var bulkOrderDto = BulkOrderDto.builder()
            .customerId(dto.getCustomerId())
            .orderDate(dto.getOrderDate())
            .styleNo(dto.getStyleNo())
            .styleDescription(dto.getStyleDescription())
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
            .items(convertBulkOrderItems(dto.getItems()))
            .quotationId(dto.getQuotationId())
            .quotationItemId(dto.getQuotationItemId())
            .build();

        var bulkOrder = bulkOrderService.save(bulkOrderDto);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    private List<BulkQuotationItemDto> convertQuotationItems(List<CreateTestQuotationItemDto> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        var result = new ArrayList<BulkQuotationItemDto>();
        for (var item : items) {
            var itemDto = BulkQuotationItemDto.builder()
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

    private BulkOrderBudgetDto convertBudget(CreateTestBulkOrderBudgetDto budget) {
        if (budget == null) {
            return null;
        }
        return BulkOrderBudgetDto.builder()
            .processingFee(budget.getProcessingFee())
            .materialFee(budget.getMaterialFee())
            .shippingFee(budget.getShippingFee())
            .managementFee(budget.getManagementFee())
            .otherFee(budget.getOtherFee())
            .unitPrice(budget.getUnitPrice())
            .build();
    }

    private List<BulkOrderItemDto> convertBulkOrderItems(List<CreateTestBulkOrderItemDto> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        var result = new ArrayList<BulkOrderItemDto>();
        for (var item : items) {
            var itemDto = BulkOrderItemDto.builder()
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
            var bulkOrder = bulkOrderRepository.findById(plan.getBulkOrderId()).orElse(null);
            if (bulkOrder == null) {
                continue;
            }
            java.util.Map<Long, com.motiveschina.erp.domain.order.BulkOrderItem> bulkOrderItemMap = bulkOrder.getItems().stream()
                .collect(java.util.stream.Collectors.toMap(
                    com.motiveschina.erp.domain.order.BulkOrderItem::getId,
                    item -> item
                ));
            var planItem = plan.getItems().stream()
                .filter(item -> {
                    var pendingQty = (item.getQuantity().getDemand() - item.getQuantity().getProduced());
                    return pendingQty > 0;
                })
                .findFirst()
                .orElse(null);
            if (planItem == null) {
                continue;
            }
            var bulkOrderItem = bulkOrderItemMap.get(planItem.getBulkOrderItemId());
            if (bulkOrderItem == null) {
                continue;
            }
            var pendingQty = (planItem.getQuantity().getDemand() - planItem.getQuantity().getProduced());
            var offlineQuantity = pendingQty > 0 ? random.nextInt(Math.min(pendingQty, 50)) + 1 : 0;
            var onlineQuantity = offlineQuantity > 0 ? offlineQuantity + random.nextInt(10) : 0;
            var reportDto = ProductionReportDto.builder()
                .planId(planId)
                .reportDate(reportDate)
                .factoryId(factory.getId())
                .color(bulkOrderItem.getColor())
                .onlineQuantity(onlineQuantity)
                .offlineQuantity(offlineQuantity)
                .remark("随机生成的测试数据")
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
            var currency = currencies.get(random.nextInt(currencies.size()));
            var unitPrice = BigDecimal.valueOf(10 + random.nextDouble() * 50).setScale(2, java.math.RoundingMode.HALF_UP);
            var scheduleDto = ProductionScheduleDto.builder()
                .planId(planId)
                .factoryId(factory.getId())
                .deliveryDate(deliveryDate)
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

    @Operation(summary = "导入测试数据", description = "开发测试用，从 dev 目录导入所有 JSON 测试数据文件")
    @PostMapping("dev.importTestData")
    public String importTestData() {
        var userDir = new File(System.getProperty("user.dir"));
        File devDir;
        if (userDir.getName().equals("motives-erp-service")) {
            devDir = new File(userDir, "dev");
        } else {
            devDir = new File(userDir, "motives-erp-service/dev");
        }
        if (!devDir.exists() || !devDir.isDirectory()) {
            return "dev 目录不存在: " + devDir.getAbsolutePath();
        }
        var jsonFiles = FileUtil.loopFiles(devDir, file -> file.getName().endsWith(".json"));
        if (jsonFiles.isEmpty()) {
            return "dev 目录下没有找到 JSON 文件";
        }
        var random = new Random();
        var availableCustomerIds = Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L);
        var successCount = 0;
        var failCount = 0;
        var errors = new ArrayList<String>();
        for (var jsonFile : jsonFiles) {
            try {
                var jsonContent = FileUtil.readString(jsonFile, StandardCharsets.UTF_8);
                var jsonObject = JSONUtil.parseObj(jsonContent);
                if (jsonObject.containsKey("orderDate")) {
                    var dto = JSONUtil.toBean(jsonContent, CreateTestBulkOrderDto.class);
                    var customerId = availableCustomerIds.get(random.nextInt(availableCustomerIds.size()));
                    dto.setCustomerId(customerId);
                    bulkOrderService.save(convertToBulkOrderDto(dto));
                    successCount++;
                } else {
                    var dto = JSONUtil.toBean(jsonContent, CreateTestQuotationDto.class);
                    var customerId = availableCustomerIds.get(random.nextInt(availableCustomerIds.size()));
                    dto.setCustomerId(customerId);
                    bulkQuotationService.save(convertToQuotationDto(dto));
                    successCount++;
                }
            } catch (Exception e) {
                failCount++;
                errors.add(jsonFile.getName() + ": " + e.getMessage());
            }
        }
        var result = String.format("导入完成：成功 %d 个，失败 %d 个", successCount, failCount);
        if (!errors.isEmpty()) {
            result += "\n错误详情：\n" + String.join("\n", errors);
        }
        return result;
    }

    private BulkQuotationDto convertToQuotationDto(CreateTestQuotationDto dto) {
        return BulkQuotationDto.builder()
            .customerId(dto.getCustomerId())
            .styleNo(dto.getStyleNo())
            .season(dto.getSeason())
            .productName(dto.getProductName())
            .attachment(dto.getAttachment())
            .remark(dto.getRemark())
            .quotationRound(dto.getQuotationRound() != null ? dto.getQuotationRound() : 1)
            .items(convertQuotationItems(dto.getItems()))
            .build();
    }

    private BulkOrderDto convertToBulkOrderDto(CreateTestBulkOrderDto dto) {
        return BulkOrderDto.builder()
            .customerId(dto.getCustomerId())
            .orderDate(dto.getOrderDate())
            .styleNo(dto.getStyleNo())
            .styleDescription(dto.getStyleDescription())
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
            .items(convertBulkOrderItems(dto.getItems()))
            .quotationId(dto.getQuotationId())
            .quotationItemId(dto.getQuotationItemId())
            .build();
    }
}
