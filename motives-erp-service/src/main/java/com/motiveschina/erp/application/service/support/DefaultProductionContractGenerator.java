package com.motiveschina.erp.application.service.support;

import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import cn.hutool.extra.template.engine.thymeleaf.ThymeleafEngine;
import com.motiveschina.erp.domain.common.file.SysFile;
import com.motiveschina.erp.domain.production.ProductionContractGenerator;
import com.motiveschina.erp.domain.production.ProductionOrder;
import com.motiveschina.erp.domain.production.ProductionOrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class DefaultProductionContractGenerator implements ProductionContractGenerator {

    private final FileManager fileManager;

    @Override
    public SysFile generateContract(ProductionOrder order) throws IOException {
        var fileName = String.format("生产加工合同-%s.html", order.getNo() != null ? order.getNo().toString() : order.getId());
        var directory = "/contract/production";
        var content = buildContractContent(order);
        return fileManager.createFile(directory, fileName, content.getBytes(StandardCharsets.UTF_8));
    }

    private String buildContractContent(ProductionOrder order) {
        TemplateConfig config = new TemplateConfig("templates", TemplateConfig.ResourceMode.CLASSPATH);
        config.setCustomEngine(ThymeleafEngine.class);
        TemplateEngine engine = TemplateUtil.createEngine(config);
        Template template = engine.getTemplate("production/production-contract.html");

        Map<String, Object> model = new HashMap<>();
        model.put("order", order);
        model.put("today", LocalDate.now());
        model.put("contractNo", order.getNo() != null ? order.getNo().toString() : String.valueOf(order.getId()));
        model.put("customerName", order.getCustomer() != null ? order.getCustomer().getName() : "-");
        model.put("factoryName", order.getFactory() != null ? order.getFactory().getName() : "-");
        model.put("styleNo", order.getStyleNo());
        model.put("deliveryDate", order.getDeliveryDate());
        model.put("signingPlace", order.getSigningPlace());
        model.put("unitPrice", order.getFee() != null ? order.getFee().getUnitPrice() : null);
        model.put("totalAmount", order.getFee() != null ? order.getFee().getTotalAmount() : null);
        model.put("clauseContent", order.getClauseContent());

        BigDecimal totalQuantity = order.getItems() == null ? BigDecimal.ZERO :
            order.getItems().stream()
                .filter(Objects::nonNull)
                .flatMap(item -> item.getDetails() != null ? item.getDetails().stream() : Stream.empty())
                .filter(Objects::nonNull)
                .map(ProductionOrderDetail::getQuantity)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.put("totalQuantity", totalQuantity);

        return template.render(model);
    }
}

