package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.application.service.infrastructure.FileManager;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.ProductionContract;
import com.motiveschina.erp.domain.production.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.ProductionContractItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DefaultProductionContractGenerator implements ProductionContractGenerator {

    private final FileManager fileManager;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Override
    public SysFile generateContract(ProductionContract contract) throws IOException {
        var fileName = String.format("生产加工合同-%s.html", contract.getNo() != null ? contract.getNo().toString() : contract.getId());
        var directory = "/contract/production";
        var content = buildContractContent(contract);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(ProductionContract contract) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("production/production-contract.html");

        var itemViews = new ArrayList<Map<String, Object>>();
        if (contract.getItems() != null) {
            for (ProductionContractItem item : contract.getItems()) {
                var schedule = productionScheduleRepository.require(item.getScheduleId());
                var plan = schedule.getPlan();
                var itemView = new HashMap<String, Object>();
                itemView.put("item", item);
                itemView.put("schedule", schedule);
                itemView.put("plan", plan);
                itemView.put("styleNo", plan.getStyleNo());
                itemView.put("customer", plan.getCustomer());
                itemView.put("deliveryDate", schedule.getDeliveryDate());
                itemView.put("quantity", item.getQuantity());
                itemView.put("unitPrice", item.getUnitPrice());
                itemView.put("currency", item.getCurrency());
                itemView.put("totalAmount", item.getTotalAmount());
                itemViews.add(itemView);
            }
        }

        Map<String, Object> model = new HashMap<>();
        model.put("contract", contract);
        model.put("items", itemViews);
        model.put("today", LocalDate.now());
        return template.render(model);
    }
}

