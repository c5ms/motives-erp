package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.production.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.ProductionContract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultProductionContractGenerator implements ProductionContractGenerator {

    private final FileManager fileManager;

    @Override
    public SysFile generateContract(ProductionContract contract) throws IOException {
        var order = contract.getProductionOrder();
        var fileName = String.format("生产加工合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : (order.getNo() != null ? order.getNo().toString() : order.getId()));
        var directory = "/contract/production";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(ProductionContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("production/production-contract.html");

        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("today", LocalDate.now());
        return template.render(model);
    }
}

