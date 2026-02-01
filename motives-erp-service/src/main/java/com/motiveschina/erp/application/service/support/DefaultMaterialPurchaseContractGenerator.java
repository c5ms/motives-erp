package com.motiveschina.erp.application.service.support;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.application.converter.MaterialPurchaseContractEntryConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseContractReceiveFactoryConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractItemFee;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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
public class DefaultMaterialPurchaseContractGenerator implements MaterialPurchaseContractGenerator {

    private final FileManager fileManager;
    private final DictionaryReader dictionaryReader;
    private final MaterialPurchaseContractEntryConverter materialPurchaseContractEntryConverter;
    private final MaterialPurchaseContractReceiveFactoryConverter materialPurchaseContractReceiveFactoryConverter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFile generateContract(MaterialPurchaseContract contract) throws IOException {
        var fileName = String.format("采购合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : contract.getId());
        var directory = "/contract/purchase";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(MaterialPurchaseContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contractV2.html");

        var viewModel = new MaterialPurchaseContractViewModel(contract, dictionaryReader, materialPurchaseContractEntryConverter, materialPurchaseContractReceiveFactoryConverter);
        Map<String, Object> model = new HashMap<>();
        model.put("model", viewModel);
        return template.render(model);
    }

    @Getter
    private static class MaterialPurchaseContractViewModel {
        private final MaterialPurchaseContract contract;
        private final DictionaryReader dictionaryReader;
        private final LocalDate today;
        private final java.util.List<MaterialPurchaseContractEntryDto> contractEntries;
        private final java.util.List<PurchaseContractReceiveFactoryDto> receiveFactories;
        private final java.util.List<ItemFeeViewModel> itemFees;
        private final BigDecimal totalQuantity;
        private final BigDecimal totalAmountWithoutTax;
        private final BigDecimal taxAmount;
        private final BigDecimal totalAmountWithTax;

        public MaterialPurchaseContractViewModel(MaterialPurchaseContract contract, DictionaryReader dictionaryReader, MaterialPurchaseContractEntryConverter materialPurchaseContractEntryConverter, MaterialPurchaseContractReceiveFactoryConverter materialPurchaseContractReceiveFactoryConverter) {
            this.contract = contract;
            this.dictionaryReader = dictionaryReader;
            this.today = LocalDate.now();

            this.contractEntries = contract.getEntries() != null
                ? contract.getEntries().stream()
                .map(materialPurchaseContractEntryConverter::toDto)
                .filter(Objects::nonNull)
                .toList()
                : java.util.Collections.emptyList();

            this.receiveFactories = contract.getReceiveFactories() != null
                ? contract.getReceiveFactories().stream()
                .map(materialPurchaseContractReceiveFactoryConverter::toDto)
                .filter(Objects::nonNull)
                .toList()
                : java.util.Collections.emptyList();

            this.totalQuantity = contractEntries.stream()
                .map(entry -> entry.getQuantity() != null ? entry.getQuantity() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            this.itemFees = contract.getItems() != null
                ? contract.getItems().stream()
                .flatMap(item -> item.getFees() != null ? item.getFees().stream() : java.util.stream.Stream.empty())
                .map(fee -> new ItemFeeViewModel(fee, dictionaryReader))
                .toList()
                : java.util.Collections.emptyList();

            var contractAmount = contract.getAmount();
            this.totalAmountWithoutTax = contractAmount != null && contractAmount.getTotalAmount() != null ? contractAmount.getTotalAmount() : BigDecimal.ZERO;
            this.taxAmount = contractAmount != null && contractAmount.getTaxAmount() != null ? contractAmount.getTaxAmount() : BigDecimal.ZERO;
            this.totalAmountWithTax = contractAmount != null && contractAmount.getTotalAmountWithTax() != null ? contractAmount.getTotalAmountWithTax() : BigDecimal.ZERO;
        }

        public String getDictMaterialUnit() {
            return SystemConstants.DICTIONARY_MATERIAL_UNIT;
        }

        public String getCurrencyLabel() {
            return dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_CURRENCY, contract.getCurrency());
        }

        public String getPaymentMethodLabel() {
            return dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());
        }

        public String getIncotermsLabel() {
            return dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_INCOTERMS, contract.getIncoterms());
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
    private static class ItemFeeViewModel {
        private final String feeType;
        private final String feeTypeLabel;
        private final BigDecimal amount;
        private final String otherFeeDesc;

        public ItemFeeViewModel(MaterialPurchaseContractItemFee fee, DictionaryReader dictionaryReader) {
            this.feeType = fee.getFeeType();
            this.feeTypeLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_FEE_TYPE, fee.getFeeType());
            this.amount = fee.getAmount();
            this.otherFeeDesc = fee.getRemark();
        }

    }

}
