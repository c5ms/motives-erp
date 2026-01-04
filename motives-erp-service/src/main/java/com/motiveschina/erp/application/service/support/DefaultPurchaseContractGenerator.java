package com.motiveschina.erp.application.service.support;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.converter.PurchaseContractEntryConverter;
import com.motiveschina.erp.application.model.dto.PurchaseContractEntryDto;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractGenerator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DefaultPurchaseContractGenerator implements PurchaseContractGenerator {

    private static final String DICTIONARY_CURRENCY = "Currency";
    private static final String DICTIONARY_PAYMENT_METHOD = "PaymentMethod";
    private static final String DICTIONARY_FEE_TYPE = "FeeType";
    private static final String DICTIONARY_INCOTERMS = "Incoterms";

    private final FileManager fileManager;
    private final BizDictRepository bizDictRepository;
    private final PurchaseContractEntryConverter purchaseContractEntryConverter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFile generateContract(PurchaseContract contract) throws IOException {
        var fileName = String.format("采购合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : contract.getId());
        var directory = "/contract/purchase";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(PurchaseContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contractV2.html");

        String currencyLabel = getDictLabel(DICTIONARY_CURRENCY, contract.getCurrency());
        String paymentMethodLabel = getDictLabel(DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());
        String incotermsLabel = getDictLabel(DICTIONARY_INCOTERMS, contract.getIncoterms());


        var contractEntries = contract.getEntries() != null
            ? contract.getEntries().stream()
            .map(purchaseContractEntryConverter::toDto)
            .filter(Objects::nonNull)
            .peek(summary -> {
                    if (summary.getSupplierMaterial() != null && summary.getSupplierMaterial().getUnit() != null) {
                        summary.setUnitLabel(getDictLabel(DICTIONARY_MATERIAL_UNIT, summary.getSupplierMaterial().getUnit()));
                    }
                })
                .toList()
            : java.util.Collections.<PurchaseContractEntryDto>emptyList();

        BigDecimal totalQuantity = contractEntries.stream()
            .map(entry -> entry.getQuantity() != null ? entry.getQuantity() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = contractEntries.stream()
            .map(entry -> entry.getTotalAmountWithTax() != null ? entry.getTotalAmountWithTax() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var itemFees = contract.getItems() != null
            ? contract.getItems().stream()
            .flatMap(item -> item.getFees() != null ? item.getFees().stream() : java.util.stream.Stream.empty())
            .map(fee -> {
                Map<String, Object> feeMap = new HashMap<>();
                feeMap.put("feeType", fee.getFeeType());
                feeMap.put("feeTypeLabel", getDictLabel(DICTIONARY_FEE_TYPE, fee.getFeeType()));
                feeMap.put("amount", fee.getAmount());
                feeMap.put("otherFeeDesc", fee.getRemark());
                return feeMap;
            })
            .toList()
            : java.util.Collections.emptyList();

        var contractFee = contract.getAmount();
        BigDecimal totalAmountWithoutTax = contractFee != null && contractFee.getTotalAmount() != null ? contractFee.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal taxAmount = contractFee != null && contractFee.getTaxAmount() != null ? contractFee.getTaxAmount() : BigDecimal.ZERO;
        BigDecimal totalAmountWithTax = contractFee != null && contractFee.getTotalAmountWithTax() != null ? contractFee.getTotalAmountWithTax() : BigDecimal.ZERO;


        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("today", LocalDate.now());
        model.put("currencyLabel", currencyLabel);
        model.put("paymentMethodLabel", paymentMethodLabel);
        model.put("incotermsLabel", incotermsLabel);
        model.put("contractEntries", contractEntries);
        model.put("totalQuantity", totalQuantity);
        model.put("totalAmount", totalAmount);
        model.put("itemFees", itemFees);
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
        return NumberChineseFormatter.format(amount.stripTrailingZeros(), true, true);
    }

}
