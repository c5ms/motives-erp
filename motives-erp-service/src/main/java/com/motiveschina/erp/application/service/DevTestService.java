package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.QuotationDto;
import com.motiveschina.erp.application.model.dto.QuotationItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.service.support.MaterialPlanManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.order.QuotationRepository;
import com.motiveschina.erp.domain.order.SalesOrderItemType;
import com.motiveschina.erp.domain.order.SalesOrderRepository;
import com.motiveschina.erp.domain.order.SalesOrderType;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanRepository;
import com.motiveschina.erp.domain.plan.delivery.DeliveryRequirement;
import com.motiveschina.erp.domain.plan.material.MaterialPlanRepository;
import com.motiveschina.erp.domain.plan.material.MaterialRequirement;
import com.motiveschina.erp.domain.plan.production.ProductionPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionRequirement;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DevTestService {

    private final MaterialPlanManager materialPlanManager;
    private final MaterialPlanRepository materialPlanRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final DeliveryPlanRepository deliveryPlanRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final QuotationService quotationService;
    private final QuotationRepository quotationRepository;
    private final SalesOrderService salesOrderService;
    private final SalesOrderRepository salesOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialPurchaseItemRepository materialPurchaseItemRepository;
    private final MaterialPurchaseDetailRepository materialPurchaseDetailRepository;

    @Transactional(rollbackFor = Exception.class)
    public String randomFulfill(Long planId) {
        var plan = materialPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "物料计划不存在";
        }

        var requirements = plan.getRequirements();
        if (requirements == null || requirements.isEmpty()) {
            return "该物料计划没有物料需求";
        }

        var availableRequirements = requirements.stream()
            .filter(req -> req.isPendingAny() && req.isActive())
            .collect(Collectors.toList());

        if (availableRequirements.isEmpty()) {
            return "没有待满足的物料需求";
        }

        var random = new Random();
        var fulfillCount = Math.min(availableRequirements.size(), random.nextInt(availableRequirements.size()) + 1);
        var selectedRequirements = new ArrayList<MaterialRequirement>();

        for (int i = 0; i < fulfillCount; i++) {
            var index = random.nextInt(availableRequirements.size());
            selectedRequirements.add(availableRequirements.remove(index));
        }

        var suppliers = supplierRepository.findAll();
        if (suppliers.isEmpty()) {
            return "系统中没有供应商，无法创建采购单";
        }

        var supplier = suppliers.get(random.nextInt(suppliers.size()));
        var material = plan.getMaterial();
        var materialCategory = material != null && material.getCategory() != null ? material.getCategory() : MaterialCategory.FABRIC;

        var purchaseOrder = new MaterialPurchaseOrder();
        purchaseOrder.setSupplier(supplier);
        purchaseOrder.setDeliveryDate(LocalDate.now().plusDays(30));
        purchaseOrder.setStyleNo(plan.getStyleNo() != null ? plan.getStyleNo() : "TEST");
        purchaseOrder.setCustomer(plan.getCustomer());
        purchaseOrder.setTaxRate(BigDecimal.ZERO);
        purchaseOrder.setCurrency("CNY");
        purchaseOrder.setPurchaseType(PurchaseType.AUTONOMOUS_DEVELOPMENT);
        purchaseOrder.setMaterialCategory(materialCategory);
        purchaseOrder.setPurpose(PurchasePurpose.PRODUCTION);
        purchaseOrder.setRemark("开发测试随机满足");
        purchaseOrder.setNo(ServiceUtils.nextNo(NoType.PURCHASE_ORDER));
        purchaseOrder.setStatus(MaterialPurchaseOrderStatus.DRAFT);
        purchaseOrder.setContractStatus(MaterialPurchaseContractStatus.DRAFT);
        purchaseOrder = materialPurchaseOrderRepository.save(purchaseOrder);

        var result = new StringBuilder();
        result.append("随机满足了 ").append(selectedRequirements.size()).append(" 个物料需求：\n");

        for (var requirement : selectedRequirements) {
            var pendingQty = requirement.getQuantity().getPendingQty();
            if (pendingQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            var pendingQtyInt = pendingQty.intValue();
            var overflowQty = 2 + random.nextInt(5);
            var fulfillQtyInt = pendingQtyInt + overflowQty;
            var fulfillQty = BigDecimal.valueOf(fulfillQtyInt);

            var purchaseItem = new MaterialPurchaseItem();
            purchaseItem.setMaterialPurchaseOrder(purchaseOrder);
            purchaseItem.setMaterialPlanId(plan.getId());
            purchaseItem.setSalesOrderId(requirement.getSalesOrderId());
            purchaseItem.setMaterialCategory(materialCategory);
            purchaseItem.setQuantity(fulfillQty);
            purchaseOrder.getItems().add(purchaseItem);
            purchaseItem = materialPurchaseItemRepository.save(purchaseItem);


            var purchaseDetail = new MaterialPurchaseDetail();
            purchaseDetail.setMaterialPurchaseItem(purchaseItem);
            purchaseDetail.setMaterialRequirementId(requirement.getId());
            purchaseDetail.setSalesOrderId(requirement.getSalesOrderId());
            purchaseDetail.setSalesOrderItemId(requirement.getSalesOrderItemId());
            purchaseDetail.setMaterial(material);
            purchaseDetail.setQuantity(fulfillQty);
            purchaseDetail.setPrice(BigDecimal.ZERO);
            purchaseItem.getDetails().add(purchaseDetail);
            materialPurchaseDetailRepository.save(purchaseDetail);

            purchaseItem.calculateFromDetails(purchaseOrder.getTaxRate());
            materialPurchaseItemRepository.save(purchaseItem);

            result.append(String.format("- 物料: %s, 需求ID: %d, 满足数量: %s\n",
                plan.getMaterial() != null && plan.getMaterial().getName() != null ? plan.getMaterial().getName() : "未知",
                requirement.getId(),
                fulfillQty));
        }

        materialPlanManager.fulfill(purchaseOrder);

        result.append(String.format("\n采购单号: %s\n", purchaseOrder.getNo()));

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomSchedule(Long planId) {
        var plan = productionPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "生产计划不存在";
        }

        var items = plan.getItems();
        if (items == null || items.isEmpty()) {
            return "该生产计划没有生产需求";
        }

        var availableItems = items.stream()
            .filter(item -> item.getProgress().getSchedulePending() > 0)
            .collect(Collectors.toList());

        if (availableItems.isEmpty()) {
            return "没有待排产的需求";
        }

        var random = new Random();
        var scheduleCount = Math.min(availableItems.size(), random.nextInt(availableItems.size()) + 1);
        var selectedItems = new ArrayList<ProductionRequirement>();

        for (int i = 0; i < scheduleCount; i++) {
            var index = random.nextInt(availableItems.size());
            selectedItems.add(availableItems.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机排产了 ").append(selectedItems.size()).append(" 个任务：\n");

        for (var item : selectedItems) {
            var schedulePending = item.getProgress().getSchedulePending();
            var overflowQty = 10 + random.nextInt(11);
            var scheduleQtyInt = schedulePending + overflowQty;
            var scheduleQty = BigDecimal.valueOf(scheduleQtyInt);

            var schedule = ProductionSchedule.productionOrder(
                item,
                0L,
                0L,
                0L,
                scheduleQty
            );
            item.schedule(schedule);

            result.append(String.format("- 任务ID: %d,  排产数量: %s\n",
                item.getId(),
                scheduleQty));
        }

        plan.tidyQty();
        productionPlanRepository.save(plan);

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomReport(Long planId) {
        var plan = productionPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "生产计划不存在";
        }

        var items = plan.getItems();
        if (items == null || items.isEmpty()) {
            return "该生产计划没有生产需求";
        }

        var availableItems = items.stream()
            .filter(item -> item.getProgress().getProductionPending() > 0)
            .collect(Collectors.toList());

        if (availableItems.isEmpty()) {
            return "没有待报工的需求";
        }

        var random = new Random();
        var reportCount = Math.min(availableItems.size(), random.nextInt(availableItems.size()) + 1);
        var selectedItems = new ArrayList<ProductionRequirement>();

        for (int i = 0; i < reportCount; i++) {
            var index = random.nextInt(availableItems.size());
            selectedItems.add(availableItems.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机报工了 ").append(selectedItems.size()).append(" 个任务：\n");

        for (var item : selectedItems) {
            var productionPending = item.getProgress().getProductionPending();
            var overflowQty = 10 + random.nextInt(11);
            var reportQtyInt = productionPending + overflowQty;
            var reportQty = BigDecimal.valueOf(reportQtyInt);

            var reportDate = LocalDate.now().minusDays(random.nextInt(7));
            item.report(reportQty, reportDate);

            result.append(String.format("- 任务ID: %d,  报工数量: %s, 报工日期: %s\n",
                item.getId(),
                reportQty,
                reportDate));
        }

        plan.tidyQty();
        productionPlanRepository.save(plan);

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomDeliverySchedule(Long planId) {
        var plan = deliveryPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return "出货计划不存在";
        }

        var items = plan.getItems();
        if (items == null || items.isEmpty()) {
            return "该出货计划没有出货需求";
        }

        var availableItems = items.stream()
            .filter(item -> item.getProgress().getDeliveryPending() > 0)
            .collect(Collectors.toList());

        if (availableItems.isEmpty()) {
            return "没有待出货的需求";
        }

        var random = new Random();
        var scheduleCount = Math.min(availableItems.size(), random.nextInt(availableItems.size()) + 1);
        var selectedItems = new ArrayList<DeliveryRequirement>();

        for (int i = 0; i < scheduleCount; i++) {
            var index = random.nextInt(availableItems.size());
            selectedItems.add(availableItems.remove(index));
        }

        var result = new StringBuilder();
        result.append("随机出货了 ").append(selectedItems.size()).append(" 个任务：\n");

        for (var item : selectedItems) {
            var deliveryPending = item.getProgress().getDeliveryPending();
            var overflowQty = 10 + random.nextInt(11);
            var deliveryQtyInt = deliveryPending + overflowQty;
            var deliveryQty = BigDecimal.valueOf(deliveryQtyInt);

            item.schedule(deliveryQty);

            result.append(String.format("- 任务ID: %d,  出货数量: %s\n",
                item.getId(),
                deliveryQty));
        }

        plan.tidyQty();
        deliveryPlanRepository.save(plan);

        return result.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public String randomCreateSalesOrders(Integer count) {
        var customers = customerRepository.findAll();
        if (CollectionUtils.isEmpty(customers)) {
            return "系统中没有客户，无法创建订单";
        }

        var random = new Random();
        var result = new StringBuilder();
        result.append("随机创建了 ").append(count).append(" 个大货订单（含报价单）：\n\n");

        var colors = Arrays.asList("红色", "蓝色", "绿色", "黄色", "黑色", "白色", "灰色", "紫色");
        var sizes = Arrays.asList("S", "M", "L", "XL", "XXL");
        var seasons = Arrays.asList("春季", "夏季", "秋季", "冬季");
        var currencies = Arrays.asList("CNY", "USD", "EUR");
        var incoterms = Arrays.asList("FOB", "CIF", "EXW", "DDP");
        var paymentMethods = Arrays.asList("TT", "LC", "DP");

        var styleNoPool = new ArrayList<String>();
        var poolSize = Math.max(3, count / 3);
        for (int k = 0; k < poolSize; k++) {
            styleNoPool.add("STYLE" + (1000 + random.nextInt(9000)));
        }

        for (int i = 0; i < count; i++) {
            var customer = customers.get(random.nextInt(customers.size()));
            var orderDate = LocalDate.now().minusDays(random.nextInt(30));
            var deliveryDate = orderDate.plusDays(30 + random.nextInt(60));
            var styleNo = random.nextDouble() < 0.6 && !styleNoPool.isEmpty()
                ? styleNoPool.get(random.nextInt(styleNoPool.size()))
                : "STYLE" + (1000 + random.nextInt(9000));
            var customerOrderNo = "CUO-" + (10000 + random.nextInt(90000));

            var quotationDto = QuotationDto.builder()
                .customerId(customer.getId())
                .season(seasons.get(random.nextInt(seasons.size())))
                .styleNo(styleNo)
                .productName("测试产品-" + (i + 1))
                .remark("随机生成的报价单")
                .items(new ArrayList<>())
                .build();

            var quotationItemCount = 1 + random.nextInt(3);
            for (int j = 0; j < quotationItemCount; j++) {
                var color = colors.get(random.nextInt(colors.size()));
                var qty = 100 + random.nextInt(900);
                var unitCost = BigDecimal.valueOf(50 + random.nextDouble() * 50).setScale(2, RoundingMode.HALF_UP);
                var unitPrice = unitCost.multiply(BigDecimal.valueOf(1.2 + random.nextDouble() * 0.3)).setScale(2, RoundingMode.HALF_UP);

                var quotationItem = QuotationItemDto.builder()
                    .color(color)
                    .qty(qty)
                    .unitCost(unitCost)
                    .unitPrice(unitPrice)
                    .currency(currencies.get(random.nextInt(currencies.size())))
                    .isReturn(random.nextBoolean())
                    .incoterms(incoterms.get(random.nextInt(incoterms.size())))
                    .remark("报价项-" + (j + 1))
                    .build();
                quotationDto.getItems().add(quotationItem);
            }

            var quotation = quotationService.save(quotationDto);
            quotationService.submit(quotation.getId());

            var quotationItem = quotation.getItems().get(0);
            var salesOrderDto = SalesOrderDto.builder()
                .customerId(customer.getId())
                .orderDate(orderDate)
                .styleNo(styleNo)
                .styleDescription("随机生成的订单-" + (i + 1))
                .orderType(random.nextBoolean() ? SalesOrderType.DOMESTIC : SalesOrderType.FOREIGN)
                .customerOrderNo(customerOrderNo)
                .customerOrderItemNo("ITEM-" + (1 + random.nextInt(5)))
                .unitPrice(quotationItem.getUnitPrice())
                .deliveryDate(deliveryDate)
                .deliveryAddress("测试地址-" + (i + 1))
                .productName("测试产品-" + (i + 1))
                .currency(quotationItem.getCurrency())
                .unit("件")
                .season(quotationDto.getSeason())
                .incoterms(quotationItem.getIncoterms())
                .paymentMethod(paymentMethods.get(random.nextInt(paymentMethods.size())))
                .remark("随机生成的大货订单")
                .quotationId(quotation.getId())
                .quotationItemId(quotationItem.getId())
                .items(new ArrayList<>())
                .build();

            var orderItemCount = 1 + random.nextInt(5);
            for (int j = 0; j < orderItemCount; j++) {
                var color = colors.get(random.nextInt(colors.size()));
                var size = sizes.get(random.nextInt(sizes.size()));
                var originalQty = 50 + random.nextInt(200);
                var cuttingQty = random.nextInt(20);

                var orderItem = SalesOrderItemDto.builder()
                    .type(SalesOrderItemType.PRODUCT)
                    .color(color)
                    .colorEn(color.toUpperCase())
                    .colorCode("C" + (100 + random.nextInt(900)))
                    .size(size)
                    .originalQuantity(originalQty)
                    .cuttingQuantity(cuttingQty)
                    .remark("订单项-" + (j + 1))
                    .build();
                salesOrderDto.getItems().add(orderItem);
            }

            var salesOrder = salesOrderService.save(salesOrderDto);

            var savedQuotation = quotationRepository.require(quotation.getId());
            savedQuotation.findItem(quotationItem.getId()).ifPresent(salesOrder::applyQuotation);
            salesOrderRepository.save(salesOrder);

            salesOrderService.submit(salesOrder.getId());

            result.append(String.format("- 订单号: %s, 客户: %s, 款号: %s, 报价单: %s, 订单项数: %d\n",
                salesOrder.getNo(),
                customer.getName(),
                styleNo,
                quotation.getNo(),
                salesOrderDto.getItems().size()));
        }

        return result.toString();
    }
}
