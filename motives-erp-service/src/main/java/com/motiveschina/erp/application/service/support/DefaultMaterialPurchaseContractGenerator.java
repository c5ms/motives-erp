package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.domain.common.dictionary.BizDict;
import com.motiveschina.erp.domain.common.dictionary.BizDictRepository;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContractGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DefaultMaterialPurchaseContractGenerator implements MaterialPurchaseContractGenerator {

    private static final String DICTIONARY_MATERIAL_UNIT = "MaterialUnit";

    private final FileManager fileManager;
    private final BizDictRepository bizDictRepository;
    private final MaterialPurchaseDetailAggregator materialPurchaseDetailAggregator;

    @Override
    public SysFile generateContract(MaterialPurchaseContract contract) throws IOException {
        var order = contract.getMaterialPurchaseOrder();
        var fileName = String.format("物料采购合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : (order.getNo() != null ? order.getNo().toString() : order.getId()));
        var directory = "/contract/purchase";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(MaterialPurchaseContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("purchase/purchase-contract.html");

        Map<String, String> unitLabelMap = buildUnitLabelMap();
        var aggregatedDetails = materialPurchaseDetailAggregator.aggregateDetails(contract.getMaterialPurchaseOrder());

        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("today", LocalDate.now());
        model.put("unitLabelMap", unitLabelMap);
        model.put("aggregatedDetails", aggregatedDetails);
        return template.render(model);
    }

    private Map<String, String> buildUnitLabelMap() {
        return bizDictRepository.findByDictionary(DICTIONARY_MATERIAL_UNIT).stream()
            .filter(bizDict -> bizDict.getStatus() == BizDictStatus.ENABLED)
            .collect(Collectors.toMap(
                BizDict::getCode,
                bizDict -> bizDict.getLabel() != null && !bizDict.getLabel().trim().isEmpty() 
                    ? bizDict.getLabel() 
                    : bizDict.getCode(),
                (existing, replacement) -> existing
            ));
    }
}

