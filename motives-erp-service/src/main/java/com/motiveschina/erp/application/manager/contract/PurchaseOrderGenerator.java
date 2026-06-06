package com.motiveschina.erp.application.manager.contract;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.application.infra.FileManager;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.core.model.PurchasePurpose;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderFee;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseScheduleRepository;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Factory;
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
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PurchaseOrderGenerator {

    private final FileManager fileManager;
    private final DictionaryReader dictionaryReader;
    private final PurchaseScheduleRepository purchaseScheduleRepository;

    @Transactional(rollbackFor = Exception.class)
    public SysFile generateContract(PurchaseOrder contract) throws IOException {
        var fileName = String.format("采购合同-%s.html", contract.getNo().toString());
        var category = SystemConstants.FILE_CATEGORY_CONTRACT_PURCHASE;
        var bizId = contract.getId();
        var content = buildContractContent(contract);
        return fileManager.store(category, bizId, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(PurchaseOrder contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contractV2.html");

        var schedules = purchaseScheduleRepository.findWithAllDetailsByPurchaseOrder_Id(contract.getId());
        var viewModel = new PurchaseOrderViewModel(contract, schedules, dictionaryReader);
        Map<String, Object> model = new HashMap<>();
        model.put("model", viewModel);
        return template.render(model);
    }

    @Getter
    private static class PurchaseOrderViewModel {
        private final PurchaseOrder contract;
        private final LocalDate today;
        private final List<PurchaseOrderEntry> contractEntries;
        private final List<ItemFeeViewModel> itemFees;
        private final List<FactoryDeliveryDetailViewModel> factoryDeliveryDetails;
        private final BigDecimal totalQuantity;
        private final BigDecimal totalEntriesAmountWithTax;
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
        private final BigDecimal totalFeeAmount;
        private final String signingDateDisplay;
        private final DictionaryReader dictionaryReader;

        public PurchaseOrderViewModel(PurchaseOrder contract, List<PurchaseSchedule> schedules, DictionaryReader dictionaryReader) {
            this.contract = contract;
            this.dictionaryReader = dictionaryReader;
            this.today = LocalDate.now();

            this.contractEntries = contract.getEntries();
            this.itemFees = contract.getFees().stream()
                .map(contractFee -> new ItemFeeViewModel(contractFee, dictionaryReader))
                .toList();
            this.factoryDeliveryDetails = buildFactoryDeliveryDetails(schedules);

            this.totalQuantity = contractEntries.stream()
                .map(e -> e.getPurchaseQty() != null ? e.getPurchaseQty() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // 公式：货物明细含税金额总和（不含费用）
            this.totalEntriesAmountWithTax = contractEntries.stream()
                .map(e -> e.getContractAmount() != null ? e.getContractAmount().getTotalAmountWithTax() : BigDecimal.ZERO)
                .map(AmountUtil::roundMoney)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            var contractAmount = contract.getAmount();
            this.totalAmountWithoutTax = contractAmount.getTotalAmount() != null ? contractAmount.getTotalAmount() : BigDecimal.ZERO;
            this.taxAmount = contractAmount.getTaxAmount() != null ? contractAmount.getTaxAmount() : BigDecimal.ZERO;
            this.totalAmountWithTax = contractAmount.getTotalAmountWithTax() != null ? contractAmount.getTotalAmountWithTax() : BigDecimal.ZERO;

            this.totalFeeAmount = itemFees.stream()
                .map(fee -> AmountUtil.roundMoney(fee.getAmount() != null ? fee.getAmount() : BigDecimal.ZERO))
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

        private List<FactoryDeliveryDetailViewModel> buildFactoryDeliveryDetails(List<PurchaseSchedule> schedules) {
            if (schedules == null || schedules.isEmpty()) {
                return List.of();
            }
            return schedules.stream()
                // 规则：排除备料采购
                .filter(schedule -> schedule.getPurpose() != PurchasePurpose.PREPARE)
                // 规则：必须有BulkOrder
                .filter(schedule -> schedule.getBulkOrder() != null)
                // 规则：必须有物料
                .filter(schedule -> schedule.getMaterial() != null)
                .collect(Collectors.groupingBy(
                    schedule -> {
                        var factory = getFactory(schedule);
                        var material = schedule.getMaterial();
                        var color = material.getColor() != null ? material.getColor() : "";
                        var factoryKey = factory != null ? factory.getId().toString() : "待定";
                        return factoryKey + "_" + material.getId() + "_" + color;
                    },
                    Collectors.toList()
                ))
                .values()
                .stream()
                .map(group -> {
                    var first = group.get(0);
                    var factory = getFactory(first);
                    var material = first.getMaterial();
                    var totalQty = group.stream()
                        .map(s -> s.getPurchaseQuantity() != null ? s.getPurchaseQuantity() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new FactoryDeliveryDetailViewModel(factory, material, totalQty);
                })
                .sorted((a, b) -> {
                    var factoryCompare = a.getFactoryName().compareTo(b.getFactoryName());
                    if (factoryCompare != 0) return factoryCompare;
                    return a.getMaterialName().compareTo(b.getMaterialName());
                })
                .toList();
        }

        // 规则：优先使用生产工厂，生产工厂不存在再用排产工厂
        private Factory getFactory(PurchaseSchedule schedule) {
            var bulkOrder = schedule.getBulkOrder();
            if (bulkOrder == null) return null;

            // 规则：优先使用生产工厂
            if (bulkOrder.getProductionFactory() != null) {
                return bulkOrder.getProductionFactory();
            }

            // 规则：生产工厂不存在，使用排产工厂
            if (bulkOrder.getProductionSchedule() != null 
                && bulkOrder.getProductionSchedule().getFactory() != null) {
                return bulkOrder.getProductionSchedule().getFactory();
            }

            return null;
        }

    }

    @Getter
    private static class ItemFeeViewModel {
        private final String feeType;
        private final String feeTypeLabel;
        private final BigDecimal amount;
        private final String otherFeeDesc;

        ItemFeeViewModel(PurchaseOrderFee contractFee, DictionaryReader dictionaryReader) {
            this.feeType = contractFee.getFeeType();
            this.feeTypeLabel = getFeeTypeLabel(contractFee.getFeeType());
            this.amount = contractFee.getAmount();
            this.otherFeeDesc = contractFee.getRemark();
        }

        private static String getFeeTypeLabel(String feeType) {
            if (feeType == null || feeType.isEmpty()) return "-";
            try {
                return FeeType.valueOf(feeType).getLabel();
            } catch (IllegalArgumentException e) {
                return feeType;
            }
        }
    }

    @Getter
    private static class FactoryDeliveryDetailViewModel {
        private final String factoryName;
        private final String materialName;
        private final String materialColor;
        private final BigDecimal quantity;

        FactoryDeliveryDetailViewModel(com.motiveschina.erp.domain.sys.partner.Factory factory,
                                       com.motiveschina.erp.domain.sys.material.Material material,
                                       BigDecimal quantity) {
            this.factoryName = factory != null
                ? (factory.getName() != null ? factory.getName() : "-")
                : "待定";
            this.materialName = material.getInvoiceName() != null && !material.getInvoiceName().isEmpty()
                ? material.getInvoiceName()
                : (material.getCode() != null ? material.getCode() : "-");
            this.materialColor = material.getColor() != null ? material.getColor() : "-";
            this.quantity = quantity;
        }
    }

}
