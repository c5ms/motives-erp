package com.motiveschina.erp.application.service.support;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.bom.BulkPlan;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanRepository;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.domain.production.contract.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.contract.ProductionContractItem;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.plan.ProductionPlan;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DefaultProductionContractGenerator implements ProductionContractGenerator {

    private final FileManager fileManager;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final DictionaryReader dictionaryReader;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkPlanRepository bulkPlanRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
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

        var viewModel = new ProductionContractViewModel(contract, dictionaryReader, productionScheduleRepository, bulkOrderRepository, bulkPlanRepository);
        Map<String, Object> model = new HashMap<>();
        model.put("model", viewModel);
        return template.render(model);
    }

    @Getter
    private static class ProductionContractViewModel {
        private final ProductionContract contract;
        private final DictionaryReader dictionaryReader;
        private final LocalDate today;
        private final List<ItemViewModel> items;
        private final List<ItemFeeViewModel> itemFees;
        private final int totalQuantity;
        private final BigDecimal totalAmountWithExtra;
        private final BigDecimal totalAmountWithoutTax;
        private final BigDecimal taxAmount;
        private final BigDecimal totalAmountWithTax;

        public ProductionContractViewModel(ProductionContract contract, DictionaryReader dictionaryReader,
                                          ProductionScheduleRepository productionScheduleRepository,
                                          BulkOrderRepository bulkOrderRepository,
                                          BulkPlanRepository bulkPlanRepository) {
            this.contract = contract;
            this.dictionaryReader = dictionaryReader;
            this.today = LocalDate.now();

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

            var itemViewList = new ArrayList<ItemViewModel>();
            BigDecimal totalAmountWithExtraSum = BigDecimal.ZERO;
            int totalQuantitySum = 0;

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
                    totalAmountWithExtraSum = totalAmountWithExtraSum.add(totalAmountWithFee);
                    totalQuantitySum += item.getQuantity() != null ? item.getQuantity() : 0;

                    itemViewList.add(new ItemViewModel(rowIndex++, item, schedule, plan, bulkOrder, bulkPlan, fabricMaterial,
                        unitPrice, unitPriceWithoutTax, totalAmount, extraAmount, totalAmountWithFee, contract.getPaymentCurrency()));
                }
            }

            this.items = itemViewList;
            this.totalQuantity = totalQuantitySum;
            this.totalAmountWithExtra = totalAmountWithExtraSum;

            var taxRate = contract.getTaxRate() != null ? contract.getTaxRate() : BigDecimal.ZERO;
            BigDecimal totalAmountWithoutTaxValue;
            BigDecimal taxAmountValue;
            BigDecimal totalAmountWithTaxValue = totalAmountWithExtra;

            if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                totalAmountWithoutTaxValue = totalAmountWithTaxValue.divide(
                    BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)),
                    8, RoundingMode.HALF_UP
                ).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                taxAmountValue = totalAmountWithTaxValue.subtract(totalAmountWithoutTaxValue)
                    .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            } else {
                totalAmountWithoutTaxValue = totalAmountWithTaxValue;
                taxAmountValue = BigDecimal.ZERO;
            }

            this.totalAmountWithoutTax = totalAmountWithoutTaxValue;
            this.taxAmount = taxAmountValue;
            this.totalAmountWithTax = totalAmountWithTaxValue;

            this.itemFees = contract.getItems() != null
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
                    .map(entry -> new ItemFeeViewModel(entry.getKey(), entry.getValue(), dictionaryReader))
                    .toList()
                : java.util.Collections.emptyList();
        }

        public String getCurrencyLabel() {
            return dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_CURRENCY, contract.getPaymentCurrency());
        }

        public String getPaymentMethodLabel() {
            return dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());
        }

        public String getTotalAmountWithoutTaxChinese() {
            return convertToChinese(totalAmountWithoutTax);
        }

        public String getTaxAmountChinese() {
            return convertToChinese(taxAmount);
        }

        public String getTotalAmountWithTaxChinese() {
            return convertToChinese(totalAmountWithTax);
        }

        public String translateDict(String dictionaryCode, String entryCode) {
            return dictionaryReader.getLabelIfExist(dictionaryCode, entryCode);
        }

        private String convertToChinese(BigDecimal amount) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
                return "零元整";
            }
            var scaledAmount = amount.setScale(2, RoundingMode.HALF_UP);
            return NumberChineseFormatter.format(scaledAmount.stripTrailingZeros(), true, true);
        }
    }

    @Getter
    private static class ItemViewModel {
        private final int rowNo;
        private final ProductionContractItem item;
        private final ProductionSchedule schedule;
        private final ProductionPlan plan;
        private final BulkOrder bulkOrder;
        private final BulkPlan bulkPlan;
        private final String styleNo;
        private final Customer customer;
        private final LocalDate deliveryDate;
        private final Integer quantity;
        private final BigDecimal unitPrice;
        private final BigDecimal unitPriceWithoutTax;
        private final String currency;
        private final BigDecimal totalAmount;
        private final BigDecimal extraAmount;
        private final BigDecimal totalAmountWithFee;
        private final String orderNo;
        private final String customerOrderNo;
        private final String season;
        private final String productName;
        private final String fabricNo;
        private final String fabricComposition;

        public ItemViewModel(int rowNo, ProductionContractItem item, ProductionSchedule schedule,
                             ProductionPlan plan, BulkOrder bulkOrder,
                             BulkPlan bulkPlan, BulkMaterial fabricMaterial,
                             BigDecimal unitPrice, BigDecimal unitPriceWithoutTax, BigDecimal totalAmount,
                             BigDecimal extraAmount, BigDecimal totalAmountWithFee, String currency) {
            this.rowNo = rowNo;
            this.item = item;
            this.schedule = schedule;
            this.plan = plan;
            this.bulkOrder = bulkOrder;
            this.bulkPlan = bulkPlan;
            this.styleNo = plan != null ? plan.getStyleNo() : null;
            this.customer = plan != null ? plan.getCustomer() : null;
            this.deliveryDate = schedule != null ? schedule.getDeliveryDate() : null;
            this.quantity = item.getQuantity();
            this.unitPrice = unitPrice;
            this.unitPriceWithoutTax = unitPriceWithoutTax;
            this.currency = currency;
            this.totalAmount = totalAmount;
            this.extraAmount = extraAmount;
            this.totalAmountWithFee = totalAmountWithFee;
            this.orderNo = bulkOrder != null && bulkOrder.getNo() != null ? bulkOrder.getNo().toString() : null;
            this.customerOrderNo = bulkOrder != null ? bulkOrder.getCustomerOrderNo() : null;
            this.season = bulkOrder != null ? bulkOrder.getSeason() : null;
            this.productName = bulkOrder != null && StringUtils.isNotBlank(bulkOrder.getProductName()) ? bulkOrder.getProductName() : null;
            this.fabricNo = fabricMaterial != null && fabricMaterial.getMaterial() != null ? fabricMaterial.getMaterial().getSupplierMaterialNo() : null;
            this.fabricComposition = fabricMaterial != null && fabricMaterial.getMaterial() != null ? fabricMaterial.getMaterial().getComposition() : null;
        }
    }

    @Getter
    private static class ItemFeeViewModel {
        private final String feeType;
        private final String feeTypeLabel;
        private final BigDecimal amount;
        private final String otherFeeDesc;

        public ItemFeeViewModel(String feeType, Map<String, Object> feeData, DictionaryReader dictionaryReader) {
            this.feeType = feeType;
            this.feeTypeLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_FEE_TYPE, feeType);
            this.amount = (BigDecimal) feeData.get("amount");
            this.otherFeeDesc = (String) feeData.get("remark");
        }
    }
}

