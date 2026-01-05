package com.motiveschina.erp.application.service.support;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.BulkOrder;
import com.motiveschina.erp.domain.order.BulkOrderRepository;
import com.motiveschina.erp.domain.order.BulkPlan;
import com.motiveschina.erp.domain.order.BulkPlanRepository;
import com.motiveschina.erp.domain.plan.production.ProductionSchedule;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.ProductionContract;
import com.motiveschina.erp.domain.production.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.ProductionContractItem;
import com.motiveschina.erp.domain.production.ProductionContractItemFee;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DefaultProductionContractGenerator implements ProductionContractGenerator {

    private static final String DICTIONARY_CURRENCY = "Currency";
    private static final String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    private static final String DICTIONARY_FEE_TYPE = "FeeType";

    private final FileManager fileManager;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final BizDictRepository bizDictRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkPlanRepository bulkPlanRepository;

    @Override
    public SysFile generateContract(ProductionContract contract) throws IOException {
        var fileName = String.format("生产加工合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : contract.getId());
        var directory = "/contract/production";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(ProductionContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("production/production-contract.html");

        var itemViews = new ArrayList<Map<String, Object>>();
        BigDecimal totalAmountWithExtra = BigDecimal.ZERO;
        int totalQuantity = 0;
        
        Map<Long, ProductionSchedule> scheduleMap = new HashMap<>();
        Map<Long, BulkOrder> bulkOrderMap = new HashMap<>();
        Map<Long, BulkPlan> bulkPlanMap = new HashMap<>();
        
        if (contract.getItems() != null && !contract.getItems().isEmpty()) {
            var scheduleIds = contract.getItems().stream()
                .map(ProductionContractItem::getScheduleId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            if (!scheduleIds.isEmpty()) {
                var schedules = productionScheduleRepository.findAllById(scheduleIds);
                scheduleMap = schedules.stream().collect(Collectors.toMap(ProductionSchedule::getId, s -> s));
            }
            
            var bulkOrderIds = contract.getItems().stream()
                .map(ProductionContractItem::getBulkOrderId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            if (!bulkOrderIds.isEmpty()) {
                var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
                bulkOrderMap = bulkOrders.stream().collect(Collectors.toMap(BulkOrder::getId, o -> o));
                
                var bulkPlanIds = bulkOrders.stream()
                    .map(BulkOrder::getBulkPlanId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
                if (!bulkPlanIds.isEmpty()) {
                    var bulkPlans = bulkPlanRepository.findAllById(bulkPlanIds);
                    bulkPlanMap = bulkPlans.stream().collect(Collectors.toMap(BulkPlan::getId, p -> p));
                }
            }
        }
        
        if (contract.getItems() != null) {
            int rowIndex = 1;
            for (ProductionContractItem item : contract.getItems()) {
                var schedule = scheduleMap.get(item.getScheduleId());
                if (schedule == null) {
                    continue;
                }
                var plan = schedule.getPlan();
                var bulkOrder = bulkOrderMap.get(item.getBulkOrderId());

                BulkPlan bulkPlan = null;
                if (bulkOrder != null && bulkOrder.getBulkPlanId() != null) {
                    bulkPlan = bulkPlanMap.get(bulkOrder.getBulkPlanId());
                }

                var fabricMaterial = bulkPlan != null && bulkPlan.getMaterials() != null
                    ? bulkPlan.getMaterials().stream()
                        .filter(m -> m.getCategory() == MaterialCategory.FABRIC && m.getMaterial() != null)
                        .findFirst()
                        .orElse(null)
                    : null;

                var unitPrice = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;
                var taxRate = contract.getTaxRate() != null ? contract.getTaxRate() : BigDecimal.ZERO;
                var unitPriceWithoutTax = taxRate.compareTo(BigDecimal.ZERO) > 0
                    ? unitPrice.divide(BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)), 8, RoundingMode.HALF_UP)
                    : unitPrice;

                var totalAmount = item.getTotalAmount() != null ? item.getTotalAmount() : BigDecimal.ZERO;
                var extraAmount = item.getExtraAmount() != null ? item.getExtraAmount() : BigDecimal.ZERO;
                var totalAmountWithFee = totalAmount.add(extraAmount);
                totalAmountWithExtra = totalAmountWithExtra.add(totalAmountWithFee);
                totalQuantity += item.getQuantity() != null ? item.getQuantity() : 0;

                var itemView = new HashMap<String, Object>();
                itemView.put("rowNo", rowIndex++);
                itemView.put("item", item);
                itemView.put("schedule", schedule);
                itemView.put("plan", plan);
                itemView.put("bulkOrder", bulkOrder);
                itemView.put("styleNo", plan.getStyleNo());
                itemView.put("customer", plan.getCustomer());
                itemView.put("deliveryDate", schedule.getDeliveryDate());
                itemView.put("quantity", item.getQuantity());
                itemView.put("unitPrice", unitPrice);
                itemView.put("unitPriceWithoutTax", unitPriceWithoutTax);
                itemView.put("currency", contract.getPaymentCurrency());
                itemView.put("totalAmount", totalAmount);
                itemView.put("extraAmount", extraAmount);
                itemView.put("totalAmountWithFee", totalAmountWithFee);
                itemView.put("orderNo", bulkOrder != null && bulkOrder.getNo() != null ? bulkOrder.getNo().toString() : null);
                itemView.put("customerOrderNo", bulkOrder != null ? bulkOrder.getCustomerOrderNo() : null);
                itemView.put("season", bulkOrder != null ? bulkOrder.getSeason() : null);
                itemView.put("productName", bulkOrder != null && StringUtils.isNotBlank(bulkOrder.getProductName()) ? bulkOrder.getProductName() : null);
                itemView.put("fabricNo", fabricMaterial != null && fabricMaterial.getMaterial() != null ? fabricMaterial.getMaterial().getSupplierProductNo() : null);
                itemView.put("fabricComposition", fabricMaterial != null && fabricMaterial.getMaterial() != null ? fabricMaterial.getMaterial().getComposition() : null);
                itemViews.add(itemView);
            }
        }

        String currencyLabel = getDictLabel(DICTIONARY_CURRENCY, contract.getPaymentCurrency());
        String paymentMethodLabel = getDictLabel(DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());

        var itemFees = contract.getItems() != null
            ? contract.getItems().stream()
            .flatMap(item -> item.getFees() != null ? item.getFees().stream() : java.util.stream.Stream.empty())
            .collect(Collectors.groupingBy(
                fee -> fee.getFeeType() != null ? fee.getFeeType() : "",
                Collectors.collectingAndThen(
                    Collectors.toList(),
                    fees -> {
                        BigDecimal totalAmount = fees.stream()
                            .map(fee -> fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                        String remark = fees.stream()
                            .map(ProductionContractItemFee::getRemark)
                            .filter(StringUtils::isNotBlank)
                            .findFirst()
                            .orElse(null);
                        Map<String, Object> feeMap = new HashMap<>();
                        feeMap.put("amount", totalAmount);
                        feeMap.put("remark", remark);
                        return feeMap;
                    }
                )
            ))
            .entrySet().stream()
            .map(entry -> {
                Map<String, Object> feeMap = new HashMap<>();
                feeMap.put("feeType", entry.getKey());
                feeMap.put("feeTypeLabel", getDictLabel(DICTIONARY_FEE_TYPE, entry.getKey()));
                feeMap.put("amount", entry.getValue().get("amount"));
                feeMap.put("otherFeeDesc", entry.getValue().get("remark"));
                return feeMap;
            })
            .toList()
            : java.util.Collections.emptyList();

        var taxRate = contract.getTaxRate() != null ? contract.getTaxRate() : BigDecimal.ZERO;
        BigDecimal totalAmountWithoutTax = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;
        BigDecimal totalAmountWithTax = totalAmountWithExtra;

        if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
            totalAmountWithoutTax = totalAmountWithTax.divide(
                BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)),
                8, RoundingMode.HALF_UP
            ).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            taxAmount = totalAmountWithTax.subtract(totalAmountWithoutTax)
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            totalAmountWithoutTax = totalAmountWithTax;
        }

        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("items", itemViews);
        model.put("today", LocalDate.now());
        model.put("currencyLabel", currencyLabel);
        model.put("paymentMethodLabel", paymentMethodLabel);
        model.put("itemFees", itemFees);
        model.put("totalQuantity", totalQuantity);
        model.put("totalAmountWithExtra", totalAmountWithExtra);
        model.put("totalAmountWithoutTax", totalAmountWithoutTax);
        model.put("taxAmount", taxAmount);
        model.put("totalAmountWithTax", totalAmountWithTax);
        model.put("totalAmountWithoutTaxChinese", convertToChinese(totalAmountWithoutTax));
        model.put("taxAmountChinese", convertToChinese(taxAmount));
        model.put("totalAmountWithTaxChinese", convertToChinese(totalAmountWithTax));
        return template.render(model);
    }

    private String getDictLabel(String dictionary, String code) {
        if (StringUtils.isBlank(code)) {
            return "-";
        }

        try {
            return bizDictRepository.findByDictionaryAndCode(dictionary, code)
                .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
                .map(bizDict -> StringUtils.isNotBlank(bizDict.getLabel()) ? bizDict.getLabel() : code)
                .orElse(code);
        } catch (Exception e) {
            return code;
        }
    }

    private String convertToChinese(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return "零元整";
        }
        var scaledAmount = amount.setScale(2, RoundingMode.HALF_UP);
        return NumberChineseFormatter.format(scaledAmount.stripTrailingZeros(), true, true);
    }
}

