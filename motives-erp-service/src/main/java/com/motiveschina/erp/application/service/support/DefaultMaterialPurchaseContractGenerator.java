package com.motiveschina.erp.application.service.support;

import cn.hutool.core.convert.NumberChineseFormatter;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.config.SystemConstants;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.sys.file.SysFile;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractGenerator;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseReceiver;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 采购合同 HTML 生成器。
 * <p>
 * 设计说明：
 * <ul>
 *   <li><b>ViewModel 作为代理（Proxy）</b>：模板层不直接依赖 Converter 或 DTO，由 MaterialPurchaseContractViewModel
 *       代理领域实体，向模板暴露领域对象。模板直接使用 contract、entries、receivers 等领域实体，避免应用层 DTO 侵入展示逻辑。</li>
 *   <li><b>最小化转换</b>：仅当领域模型与模板需求存在差异时做薄封装（如 ReceiverProxy 补全 factory 关联、
 *       ItemFeeViewModel 补全字典标签），其余直接透传领域实体。</li>
 *   <li><b>单一职责</b>：Generator 只负责「根据合同生成文件」，ViewModel 只负责「为模板提供可访问的数据视图」。</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class DefaultMaterialPurchaseContractGenerator implements MaterialPurchaseContractGenerator {

    private final FileManager fileManager;
    private final DictionaryReader dictionaryReader;
    private final FactoryRepository factoryRepository;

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

        var viewModel = new MaterialPurchaseContractViewModel(contract, dictionaryReader, factoryRepository);
        Map<String, Object> model = new HashMap<>();
        model.put("model", viewModel);
        return template.render(model);
    }

    /**
     * 采购合同模板视图模型。
     * <p>
     * 采用 <b>代理模式（Proxy）</b>：不将领域实体转换为 DTO，而是直接向模板暴露领域对象。
     * 模板通过 model.contract、model.contractEntries、model.receivers 等访问领域数据，
     * ViewModel 仅负责：① 提供聚合后的计算字段（如 totalQuantity、金额大写）；② 对需补全信息的子对象做薄封装（ReceiverProxy、ItemFeeViewModel）。
     */
    @Getter
    private static class MaterialPurchaseContractViewModel {
        private final MaterialPurchaseContract contract;
        private final DictionaryReader dictionaryReader;
        private final LocalDate today;
        private final List<MaterialPurchaseContractEntry> contractEntries;
        private final List<ReceiverProxy> receivers;
        private final List<ItemFeeViewModel> itemFees;
        private final BigDecimal totalQuantity;
        private final BigDecimal totalAmountWithoutTax;
        private final BigDecimal taxAmount;
        private final BigDecimal totalAmountWithTax;

        public MaterialPurchaseContractViewModel(MaterialPurchaseContract contract, DictionaryReader dictionaryReader, FactoryRepository factoryRepository) {
            this.contract = contract;
            this.dictionaryReader = dictionaryReader;
            this.today = LocalDate.now();

            this.contractEntries = contract.getEntries();
            this.receivers = contract.getReceivers().stream()
                .map(r -> new ReceiverProxy(r, factoryRepository))
                .toList();
            this.itemFees = contract.getItems() != null
                ? contract.getItems().stream()
                    .flatMap(item -> item.getFees() != null ? item.getFees().stream() : Stream.empty())
                    .map(fee -> new ItemFeeViewModel(fee, dictionaryReader))
                    .toList()
                : List.of();

            this.totalQuantity = contractEntries.stream()
                .map(e -> e.getQuantity() != null ? e.getQuantity() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            var contractAmount = contract.getAmount();
            this.totalAmountWithoutTax = contractAmount.getTotalAmount() != null ? contractAmount.getTotalAmount() : BigDecimal.ZERO;
            this.taxAmount = contractAmount.getTaxAmount() != null ? contractAmount.getTaxAmount() : BigDecimal.ZERO;
            this.totalAmountWithTax = contractAmount.getTotalAmountWithTax() != null ? contractAmount.getTotalAmountWithTax() : BigDecimal.ZERO;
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

    /**
     * 收料方代理：MaterialPurchaseReceiver 为值对象，仅存 factoryId，模板需要 factory.shortName。
     * 通过 <b>延迟加载</b> 按 factoryId 查询 Factory 实体，使模板可统一使用 receiver.factory 访问。
     */
    @Getter
    private static class ReceiverProxy {
        private final MaterialPurchaseReceiver receiver;
        private final Factory factory;

        ReceiverProxy(MaterialPurchaseReceiver receiver, FactoryRepository factoryRepository) {
            this.receiver = receiver;
            this.factory = receiver != null && receiver.getFactoryId() != null
                ? factoryRepository.findById(receiver.getFactoryId()).orElse(null)
                : null;
        }

        public String getContactName() {
            return receiver != null ? receiver.getContactName() : null;
        }

        public String getContactPhone() {
            return receiver != null ? receiver.getContactPhone() : null;
        }

        public String getAddress() {
            return receiver != null ? receiver.getAddress() : null;
        }

        public String getRemark() {
            return receiver != null ? receiver.getRemark() : null;
        }
    }

    /**
     * 合同其他费用视图：领域实体 MaterialPurchaseContractFee 仅存 feeType 编码，
     * 模板需要 feeTypeLabel。此处做 <b>展示层补全</b>，将字典编码转为可读标签。
     */
    @Getter
    private static class ItemFeeViewModel {
        private final String feeType;
        private final String feeTypeLabel;
        private final BigDecimal amount;
        private final String otherFeeDesc;

        ItemFeeViewModel(MaterialPurchaseContractFee fee, DictionaryReader dictionaryReader) {
            this.feeType = fee.getFeeType();
            this.feeTypeLabel = dictionaryReader.getLabelIfExist(SystemConstants.DICTIONARY_FEE_TYPE, fee.getFeeType());
            this.amount = fee.getAmount();
            this.otherFeeDesc = fee.getRemark();
        }
    }

}
