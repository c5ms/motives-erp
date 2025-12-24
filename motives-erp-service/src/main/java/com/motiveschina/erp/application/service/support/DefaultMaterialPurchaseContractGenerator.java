package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractSummaryDto;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractSummary;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractSummaryRepository;
import lombok.RequiredArgsConstructor;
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
public class DefaultMaterialPurchaseContractGenerator implements MaterialPurchaseContractGenerator {

    private final FileManager fileManager;
    private final MaterialPurchaseDetailAggregator materialPurchaseDetailAggregator;
    private final MaterialPurchaseContractSummaryRepository materialPurchaseContractSummaryRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFile generateContract(MaterialPurchaseContract contract) throws IOException {
        var order = contract.getMaterialPurchaseOrder();
        saveContractSummaries(contract);
        var fileName = String.format("物料采购合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : (order.getNo() != null ? order.getNo().toString() : order.getId()));
        var directory = "/contract/purchase";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private void saveContractSummaries(MaterialPurchaseContract contract) {
        if (contract.getId() != null) {
            materialPurchaseContractSummaryRepository.deleteByContractId(contract.getId());
        }
        var order = contract.getMaterialPurchaseOrder();
        var taxRate = order != null ? order.getTaxRate() : null;
        var aggregatedDetails = materialPurchaseDetailAggregator.aggregateDetails(order);
        var summaries = aggregatedDetails.stream()
            .map(detail -> {
                var summary = new MaterialPurchaseContractSummary();
                summary.setMaterialPurchaseContract(contract);
                summary.setMaterialPurchaseOrder(order);
                if (detail.getSupplierMaterialId() != null) {
                    supplierMaterialRepository.findById(detail.getSupplierMaterialId()).ifPresent(summary::setSupplierMaterial);
                }
                summary.setPrice(detail.getPrice());
                summary.setQuantity(detail.getQuantity());
                summary.setUnitLabel(detail.getUnitLabel());
                summary.calculateFee(taxRate);
                return summary;
            })
            .toList();
        materialPurchaseContractSummaryRepository.saveAll(summaries);
    }

    private String buildContractContent(MaterialPurchaseContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contract.html");

        var aggregatedDetails = materialPurchaseDetailAggregator.aggregateDetails(contract.getMaterialPurchaseOrder());
        var order = contract.getMaterialPurchaseOrder();

        String currencyLabel = materialPurchaseDetailAggregator.getDictLabel(MaterialPurchaseDetailAggregator.DICTIONARY_CURRENCY, order.getCurrency());
        String paymentMethodLabel = materialPurchaseDetailAggregator.getDictLabel(MaterialPurchaseDetailAggregator.DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());

        BigDecimal totalQuantity = aggregatedDetails.stream()
            .map(MaterialPurchaseContractSummaryDto::getQuantity)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = aggregatedDetails.stream()
            .filter(detail -> detail.getQuantity() != null && detail.getPrice() != null)
            .map(detail -> detail.getQuantity().multiply(detail.getPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var otherFees = contract.getOtherFees() != null
            ? contract.getOtherFees().stream()
                .filter(fee -> fee.getStatus() == com.motiveschina.erp.domain.purchase.MaterialPurchaseOtherFeeStatus.EFFECTIVE)
                .map(fee -> {
                    java.util.Map<String, Object> feeMap = new java.util.HashMap<>();
                    feeMap.put("feeType", fee.getFeeType());
                    feeMap.put("feeTypeLabel", materialPurchaseDetailAggregator.getDictLabel(MaterialPurchaseDetailAggregator.DICTIONARY_FEE_TYPE, fee.getFeeType()));
                    feeMap.put("otherFee", fee.getOtherFee());
                    feeMap.put("otherFeeDesc", fee.getOtherFeeDesc());
                    return feeMap;
                })
                .toList()
            : java.util.Collections.emptyList();

        var contractFee = contract.getMaterialPurchaseOrderFee();
        BigDecimal totalAmountWithoutTax = contractFee != null && contractFee.getTotalAmount() != null ? contractFee.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal taxAmount = contractFee != null && contractFee.getTaxAmount() != null ? contractFee.getTaxAmount() : BigDecimal.ZERO;
        BigDecimal totalAmountWithTax = contractFee != null && contractFee.getTotalAmountWithTax() != null ? contractFee.getTotalAmountWithTax() : BigDecimal.ZERO;

        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("today", LocalDate.now());
        model.put("aggregatedDetails", aggregatedDetails);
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
        int jiao = decimalPart.multiply(BigDecimal.TEN).intValue();
        int fen = decimalPart.multiply(BigDecimal.valueOf(100)).remainder(BigDecimal.TEN).intValue();

        StringBuilder result = new StringBuilder();
        if (yuan > 0) {
            result.append(convertNumberToChinese(yuan)).append("元");
        } else {
            result.append("零元");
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
        String[] units = {"", "拾", "佰", "仟", "万", "拾", "佰", "仟", "亿", "拾", "佰", "仟"};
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
                    if (!result.isEmpty() && !result.toString().endsWith("万") && !result.toString().endsWith("亿")) {
                        result.append(units[unitIndex]);
                    }
                }
                needZero = true;
            }
        }
        return result.toString();
    }
}

