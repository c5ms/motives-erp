package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.converter.PurchaseContractSummaryConverter;
import com.motiveschina.erp.application.model.dto.PurchaseContractSummaryDto;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.purchasev2.PurchaseContract;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractGenerator;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractSummary;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractSummaryRepository;
import com.motiveschina.erp.domain.purchasev2.PurchaseOtherFeeStatus;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DefaultMaterialPurchaseContractGeneratorV2 implements PurchaseContractGenerator {

    private final FileManager fileManager;
    private final MaterialScheduleItemAggregator materialScheduleItemAggregator;
    private final PurchaseContractSummaryRepository purchaseContractSummaryRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFile generateContract(PurchaseContract contract) throws IOException {
        saveContractSummaries(contract);
        var fileName = String.format("采购合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : contract.getId());
        var directory = "/contract/purchase";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private void saveContractSummaries(PurchaseContract contract) {
        if (contract.getId() != null) {
            purchaseContractSummaryRepository.deleteByContractId(contract.getId());
        }

        var summaryDtos = materialScheduleItemAggregator.aggregateItems(contract);
        if (CollectionUtils.isEmpty(summaryDtos)) {
            return;
        }

        var summaries = summaryDtos.stream()
            .map(dto -> {
                var summary = new PurchaseContractSummary();
                summary.setPurchaseContract(contract);
                if (dto.getSupplierMaterialId() != null) {
                    supplierMaterialRepository.findById(dto.getSupplierMaterialId()).ifPresent(summary::setSupplierMaterial);
                }
                summary.setPrice(dto.getPrice());
                summary.setQuantity(dto.getQuantity());
                summary.setUnitLabel(dto.getUnitLabel());
                summary.calculateFee(contract.getTaxRate());
                return summary;
            })
            .toList();
        purchaseContractSummaryRepository.saveAll(summaries);
    }

    private String buildContractContent(PurchaseContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contractV2.html");

        String currencyLabel = materialScheduleItemAggregator.getDictLabel(MaterialScheduleItemAggregator.DICTIONARY_CURRENCY, contract.getCurrency());
        String paymentMethodLabel = materialScheduleItemAggregator.getDictLabel(MaterialScheduleItemAggregator.DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());

        var purchaseContractSummaryConverter = SpringUtil.getBean(PurchaseContractSummaryConverter.class);
        var contractSummaries = contract.getContractSummaryList() != null
            ? contract.getContractSummaryList().stream()
                .map(purchaseContractSummaryConverter::toDto)
                .filter(Objects::nonNull)
                .toList()
            : java.util.Collections.<PurchaseContractSummaryDto>emptyList();

        BigDecimal totalQuantity = contractSummaries.stream()
            .map(PurchaseContractSummaryDto::getQuantity)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = contractSummaries.stream()
            .filter(summary -> summary.getQuantity() != null && summary.getPrice() != null)
            .map(summary -> summary.getQuantity().multiply(summary.getPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var otherFees = contract.getOtherFees() != null
            ? contract.getOtherFees().stream()
                .filter(fee -> fee.getStatus() == PurchaseOtherFeeStatus.EFFECTIVE)
                .map(fee -> {
                    Map<String, Object> feeMap = new HashMap<>();
                    feeMap.put("feeType", fee.getFeeType());
                    feeMap.put("feeTypeLabel", materialScheduleItemAggregator.getDictLabel(MaterialScheduleItemAggregator.DICTIONARY_FEE_TYPE, fee.getFeeType()));
                    feeMap.put("otherFee", fee.getOtherFee());
                    feeMap.put("otherFeeDesc", fee.getOtherFeeDesc());
                    return feeMap;
                })
                .toList()
            : java.util.Collections.emptyList();

        var contractFee = contract.getPurchaseFee();
        BigDecimal totalAmountWithoutTax = contractFee != null && contractFee.getTotalAmount() != null ? contractFee.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal taxAmount = contractFee != null && contractFee.getTaxAmount() != null ? contractFee.getTaxAmount() : BigDecimal.ZERO;
        BigDecimal totalAmountWithTax = contractFee != null && contractFee.getTotalAmountWithTax() != null ? contractFee.getTotalAmountWithTax() : BigDecimal.ZERO;


        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("today", LocalDate.now());
        model.put("currencyLabel", currencyLabel);
        model.put("paymentMethodLabel", paymentMethodLabel);
        model.put("totalQuantity", totalQuantity);
        model.put("totalAmount", totalAmount);
        model.put("otherFees", otherFees);
        model.put("totalAmountWithoutTax", totalAmountWithoutTax);
        model.put("taxAmount", taxAmount);
        model.put("totalAmountWithTax", totalAmountWithTax);
        model.put("totalAmountWithoutTaxChinese", convertToChinese(totalAmountWithoutTax));
        model.put("taxAmountChinese", convertToChinese(taxAmount));
        model.put("totalAmountWithTaxChinese", convertToChinese(totalAmountWithTax));
        return template.render(model);
    }

    private String convertToChinese(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) {
            return "零元整";
        }
        long yuan = amount.longValue();
        BigDecimal decimalPart = amount.subtract(BigDecimal.valueOf(yuan));
        int jiao = decimalPart.multiply(BigDecimal.TEN).setScale(0, java.math.RoundingMode.HALF_UP).intValue();
        int fen = decimalPart.multiply(BigDecimal.valueOf(100)).setScale(0, java.math.RoundingMode.HALF_UP).remainder(BigDecimal.TEN).intValue();

        StringBuilder result = new StringBuilder();
        if (yuan > 0) {
            result.append(convertNumberToChinese(yuan)).append("元");
        }
        if (jiao > 0) {
            result.append(convertNumberToChinese(jiao)).append("角");
        } else if (yuan > 0 && fen > 0) {
            result.append("零");
        }
        if (fen > 0) {
            result.append(convertNumberToChinese(fen)).append("分");
        } else if (yuan > 0 || jiao > 0) {
            result.append("整");
        }
        return result.toString();
    }

    private String convertNumberToChinese(long number) {
        if (number == 0) {
            return "零";
        }
        String[] units = {"", "拾", "佰", "仟", "万", "拾", "佰", "仟", "亿"};
        String[] digits = {"零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖"};
        String numStr = String.valueOf(number);
        StringBuilder result = new StringBuilder();
        int len = numStr.length();
        boolean needZero = false;
        for (int i = 0; i < len; i++) {
            int digit = numStr.charAt(i) - '0';
            int unitIndex = len - i - 1;
            if (digit != 0) {
                if (needZero) {
                    result.append("零");
                    needZero = false;
                }
                result.append(digits[digit]);
                if (unitIndex > 0 && unitIndex < units.length) {
                    result.append(units[unitIndex]);
                }
            } else {
                if (unitIndex == 4 || unitIndex == 8) {
                    if (!result.isEmpty() && !result.toString().endsWith("零") && !result.toString().endsWith("万") && !result.toString().endsWith("亿")) {
                        result.append(units[unitIndex]);
                    }
                }
                needZero = true;
            }
        }
        return result.toString();
    }
}
