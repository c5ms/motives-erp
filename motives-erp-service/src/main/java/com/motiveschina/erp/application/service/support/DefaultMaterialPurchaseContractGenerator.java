package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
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
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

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

        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("today", LocalDate.now());
        model.put("aggregatedDetails", aggregatedDetails);
        model.put("currencyLabel", currencyLabel);
        model.put("paymentMethodLabel", paymentMethodLabel);
        return template.render(model);
    }
}

