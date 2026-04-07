package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.framework.dict.DictionaryReader;
import com.motiveschina.erp.framework.utils.AmountUtil;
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
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultMaterialPurchaseContractGenerator implements MaterialPurchaseContractGenerator {

    private final FileManager fileManager;
    private final DictionaryReader dictionaryReader;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFile generateContract(MaterialPurchaseContract contract) throws IOException {
        var fileName = String.format("采购合同-%s.html", contract.getNo().toString());
        var directory = "/contract/purchase";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(MaterialPurchaseContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contractV2.html");

        var viewModel = new MaterialPurchaseContractViewModel(contract, dictionaryReader);
        Map<String, Object> model = new HashMap<>();
        model.put("model", viewModel);
        return template.render(model);
    }

    @Getter
    private static class MaterialPurchaseContractViewModel {
        private final MaterialPurchaseContract contract;
        private final LocalDate today;
        private final List<MaterialPurchaseContractEntry> contractEntries;
        private final List<ItemFeeViewModel> itemFees;
        private final BigDecimal totalQuantity;
        private final BigDecimal totalAmountWithoutTax;
        private final BigDecimal taxAmount;
        private final BigDecimal totalAmountWithTax;
        private final String currencyLabel;
        private final String paymentMethodLabel;
        private final String incotermsLabel;
        private final String companyAddress;
        private final String companyPhone;
        private final String companyBankName;
        private final String companyBankAccount;
        private final String supplierAddress;
        private final String supplierPhone;
        private final String supplierBank;
        private final String supplierBankAccount;
        private final BigDecimal averageUnitPrice;
        private final BigDecimal totalFeeAmount;
        private final String signingDateDisplay;
        private final DictionaryReader dictionaryReader;

        public MaterialPurchaseContractViewModel(MaterialPurchaseContract contract, DictionaryReader dictionaryReader) {
            this.contract = contract;
            this.dictionaryReader = dictionaryReader;
            this.today = LocalDate.now();

            this.contractEntries = contract.getEntries();
            this.itemFees = contract.getFees().stream()
                .map(contractFee -> new ItemFeeViewModel(contractFee, dictionaryReader))
                .toList();

            this.totalQuantity = contractEntries.stream()
                .map(e -> e.getPurchaseQty() != null ? e.getPurchaseQty() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var contractAmount = contract.getAmount();
            this.totalAmountWithoutTax = contractAmount.getTotalAmount() != null ? contractAmount.getTotalAmount() : BigDecimal.ZERO;
            this.taxAmount = contractAmount.getTaxAmount() != null ? contractAmount.getTaxAmount() : BigDecimal.ZERO;
            this.totalAmountWithTax = contractAmount.getTotalAmountWithTax() != null ? contractAmount.getTotalAmountWithTax() : BigDecimal.ZERO;

            this.averageUnitPrice = totalQuantity.compareTo(BigDecimal.ZERO) > 0
                ? totalAmountWithTax.divide(totalQuantity, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            this.totalFeeAmount = itemFees.stream()
                .map(fee -> fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            this.currencyLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_CURRENCY, contract.getCurrency());
            this.paymentMethodLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_PAYMENT_METHOD, contract.getPaymentMethod());
            this.incotermsLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_INCOTERMS, contract.getIncoterms());

            var company = contract.getCompany();
            this.companyAddress = company != null ? company.getAddress() : null;
            this.companyPhone = company != null ? company.getPhone() : null;
            this.companyBankName = company != null ? company.getBankName() : null;
            this.companyBankAccount = company != null ? company.getBankAccount() : null;

            var supplier = contract.getSupplier();
            this.supplierAddress = supplier != null ? supplier.getAddress() : null;
            this.supplierPhone = supplier != null ? supplier.getPhone() : null;
            this.supplierBank = supplier != null ? supplier.getBank() : null;
            this.supplierBankAccount = supplier != null ? supplier.getBankAccount() : null;

            var signingDate = contract.getSigningDate();
            this.signingDateDisplay = signingDate != null
                ? String.format("%04d年%02d月%02d日", signingDate.getYear(), signingDate.getMonthValue(), signingDate.getDayOfMonth())
                : "____年____月____日";
        }

        public String getDictMaterialUnit() {
            return SystemConstants.DICTIONARY_MATERIAL_UNIT;
        }

        public String getTotalAmountWithoutTaxChinese() {
            return AmountUtil.formatChinese(totalAmountWithoutTax);
        }

        public String getTaxAmountChinese() {
            return AmountUtil.formatChinese(taxAmount);
        }

        public String getTotalAmountWithTaxChinese() {
            return AmountUtil.formatChinese(totalAmountWithTax);
        }

        public String translateDict(String dictionaryCode, String entryCode) {
            return dictionaryReader.getLabelIfExist(dictionaryCode, entryCode);
        }

    }

    @Getter
    private static class ItemFeeViewModel {
        private final String feeType;
        private final String feeTypeLabel;
        private final BigDecimal amount;
        private final String otherFeeDesc;

        ItemFeeViewModel(MaterialPurchaseContractFee contractFee, DictionaryReader dictionaryReader) {
            this.feeType = contractFee.getFeeType();
            this.feeTypeLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_FEE_TYPE, contractFee.getFeeType());
            this.amount = contractFee.getAmount();
            this.otherFeeDesc = contractFee.getRemark();
        }
    }

}