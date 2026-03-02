package com.motiveschina.erp.application.service.support;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.bulk.material.BulkBom;
import com.motiveschina.erp.domain.bulk.material.BulkBomRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.request.ProductionRequest;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Customer;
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
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DefaultProductionContractGenerator implements ProductionContractGenerator {

    private final FileManager fileManager;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final DictionaryReader dictionaryReader;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkBomRepository bulkBomRepository;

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

        var viewModel = new ProductionContractViewModel(contract, dictionaryReader, productionScheduleRepository, bulkOrderRepository);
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
                                           BulkOrderRepository bulkOrderRepository) {
            this.contract = contract;
            this.dictionaryReader = dictionaryReader;
            this.today = LocalDate.now();

            var schedules = productionScheduleRepository.findByContractId(contract.getId());

            Map<Long, ProductionSchedule> scheduleMap = schedules.stream()
                .collect(Collectors.toMap(ProductionSchedule::getId, s -> s));
            
            Map<Long, BulkOrder> bulkOrderMap = new HashMap<>();
            var bulkOrderIds = schedules.stream()
                .map(ProductionSchedule::getBulkOrderId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
            if (!bulkOrderIds.isEmpty()) {
                var bulkOrders = bulkOrderRepository.findAllById(bulkOrderIds);
                bulkOrderMap = bulkOrders.stream().collect(Collectors.toMap(BulkOrder::getId, o -> o));
            }

            var itemViewList = new ArrayList<ItemViewModel>();
            BigDecimal totalAmountWithExtraSum = BigDecimal.ZERO;
            int totalQuantitySum = 0;
            int rowIndex = 1;

            for (ProductionSchedule schedule : schedules) {
                var plan = schedule.getRequest();
                var bulkOrder = bulkOrderMap.get(schedule.getBulkOrderId());

                BulkBom bulkBom = bulkOrder != null ? bulkOrder.getBom() : null;

                var unitPrice = schedule.getUnitPrice() != null ? schedule.getUnitPrice() : BigDecimal.ZERO;
                var taxRate = contract.getTaxRate() != null ? contract.getTaxRate() : BigDecimal.ZERO;
                var unitPriceWithoutTax = taxRate.compareTo(BigDecimal.ZERO) > 0
                    ? unitPrice.divide(BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)), 8, RoundingMode.HALF_UP)
                    : unitPrice;

                var totalAmount = schedule.getProductionAmount() != null ? schedule.getProductionAmount() : BigDecimal.ZERO;
                var extraAmount = schedule.getExtraAmount() != null ? schedule.getExtraAmount() : BigDecimal.ZERO;
                var totalAmountWithFee = totalAmount.add(extraAmount);
                totalAmountWithExtraSum = totalAmountWithExtraSum.add(totalAmountWithFee);
                totalQuantitySum += schedule.getQuantity() != null ? schedule.getQuantity() : 0;

                itemViewList.add(new ItemViewModel(rowIndex++, schedule, plan, bulkOrder, bulkBom,
                    unitPrice, unitPriceWithoutTax, totalAmount, extraAmount, totalAmountWithFee, contract.getPaymentCurrency()));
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

            this.itemFees = schedules.stream()
                .flatMap(schedule -> schedule.getFees() != null ? schedule.getFees().stream() : java.util.stream.Stream.empty())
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
                                .map(ProductionContractFee::getRemark)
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
                .toList();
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
        private final ProductionSchedule schedule;
        private final ProductionRequest plan;
        private final BulkOrder bulkOrder;
        private final BulkBom bulkBom;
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
        private final String po;
        private final String productName;

        public ItemViewModel(int rowNo, ProductionSchedule schedule,
                             ProductionRequest plan, BulkOrder bulkOrder,
                             BulkBom bulkBom,
                             BigDecimal unitPrice, BigDecimal unitPriceWithoutTax, BigDecimal totalAmount,
                             BigDecimal extraAmount, BigDecimal totalAmountWithFee, String currency) {
            this.rowNo = rowNo;
            this.schedule = schedule;
            this.plan = plan;
            this.bulkOrder = bulkOrder;
            this.bulkBom = bulkBom;
            this.styleNo = bulkOrder != null && bulkOrder.getStyle() != null ? bulkOrder.getStyle().getStyleNo() : null;
            this.customer = plan != null ? plan.getCustomer() : null;
            this.deliveryDate = schedule != null ? schedule.getDeliveryDate() : null;
            this.quantity = schedule.getQuantity();
            this.unitPrice = unitPrice;
            this.unitPriceWithoutTax = unitPriceWithoutTax;
            this.currency = currency;
            this.totalAmount = totalAmount;
            this.extraAmount = extraAmount;
            this.totalAmountWithFee = totalAmountWithFee;
            this.orderNo = bulkOrder != null && bulkOrder.getNo() != null ? bulkOrder.getNo().toString() : null;
            this.po = bulkOrder != null ? bulkOrder.getPo() : null;
            var style = bulkOrder != null ? bulkOrder.getStyle() : null;
            this.productName = style != null ? (StringUtils.isNotBlank(style.getStyleName()) ? style.getStyleName() : style.getStyleNo()) : null;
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

