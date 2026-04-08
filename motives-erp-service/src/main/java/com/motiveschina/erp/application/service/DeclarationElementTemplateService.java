package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.DeclarationElementTemplateConverter;
import com.motiveschina.erp.application.model.command.DeclarationElementTemplateSaveCommand;
import com.motiveschina.erp.application.model.dto.DeclarationElementTemplateDto;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementTemplate;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementTemplateRepository;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementType;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.PageResult;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeclarationElementTemplateService {

    private final DeclarationElementTemplateRepository declarationElementTemplateRepository;
    private final StyleRepository styleRepository;
    private final MaterialRepository materialRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final DeclarationElementTemplateConverter declarationElementTemplateConverter;

    @Transactional(readOnly = true)
    public Optional<DeclarationElementTemplateDto> getById(Long id) {
        return declarationElementTemplateRepository.findById(id)
            .map(declarationElementTemplateConverter::toDto);
    }

    @Transactional(readOnly = true)
    public PageResult<DeclarationElementTemplateDto> query(DeclarationElementType type, String keyword, Pageable pageable) {
        Page<DeclarationElementTemplate> page;
        if (type == null && StringUtils.isBlank(keyword)) {
            page = declarationElementTemplateRepository.findAll(pageable);
        } else {
            page = declarationElementTemplateRepository.query(type, keyword, pageable);
        }
        return PageResult.of(
            page.getContent().stream().map(declarationElementTemplateConverter::toDto).toList(),
            page.getTotalElements()
        );
    }

    @Transactional(readOnly = true)
    public Optional<DeclarationElementTemplateDto> getLatestByStyle(Long styleId) {
        return declarationElementTemplateRepository.findFirstByStyle_IdOrderByCreateAtDesc(styleId)
            .map(declarationElementTemplateConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<DeclarationElementTemplateDto> getLatestByMaterial(Long materialId) {
        return declarationElementTemplateRepository.findFirstByMaterial_IdOrderByCreateAtDesc(materialId)
            .map(declarationElementTemplateConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public DeclarationElementTemplateDto save(DeclarationElementTemplateSaveCommand command) {
        AssertionUtils.must(command.getType() != null, "类型不能为空");
        if (command.getType() == DeclarationElementType.BULK) {
            AssertionUtils.must(command.getStyleId() != null, "款式不能为空");
        } else if (command.getType() == DeclarationElementType.MATERIAL) {
            AssertionUtils.must(command.getMaterialId() != null, "物料不能为空");
        }

        var template = Objects.nonNull(command.getId())
            ? declarationElementTemplateRepository.require(command.getId())
            : new DeclarationElementTemplate();

        template.setType(command.getType());
        template.setStyle(command.getType() == DeclarationElementType.BULK && command.getStyleId() != null
            ? styleRepository.require(command.getStyleId())
            : null);
        template.setMaterial(command.getType() == DeclarationElementType.MATERIAL && command.getMaterialId() != null
            ? materialRepository.require(command.getMaterialId())
            : null);
        template.setHsCode(command.getHsCode());
        template.setDeclarationName(command.getDeclarationName());
        template.setDeclarationElement(command.getDeclarationElement());
        template.setUnit(command.getUnit());
        template.setDomesticSource(command.getDomesticSource());
        template.setRemark(command.getRemark());

        declarationElementTemplateRepository.save(template);
        return declarationElementTemplateConverter.toDto(template);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var template = declarationElementTemplateRepository.require(id);
        declarationElementTemplateRepository.delete(template);
    }

    public String buildDefaultDeclarationElement(DeclarationElementType type, Long styleId, Long materialId) {
        if (type == DeclarationElementType.BULK && styleId != null) {
            var bulkOrder = bulkOrderRepository.findFirstByStyleIdOrderByCreateAtDesc(styleId).orElse(null);
            if (bulkOrder == null) return "";
            String composition = bulkOrder.getMainComposition() != null ? bulkOrder.getMainComposition() : "";
            String specification = bulkOrder.getMainFabric() != null ? bulkOrder.getMainFabric() : "";
            return buildDeclarationElement(composition, specification, "", "");
        }
        if (type == DeclarationElementType.MATERIAL && materialId != null) {
            var material = materialRepository.findById(materialId).orElse(null);
            if (material == null) return "";
            String composition = material.getComposition() != null ? material.getComposition() : "";
            String specification = material.getSpecification() != null ? material.getSpecification() : "";
            return buildDeclarationElement(composition, specification, "", "");
        }
        return "";
    }

    private String buildDeclarationElement(String composition, String specification, String model, String brand) {
        StringBuilder sb = new StringBuilder();
        sb.append("成份:").append(composition != null ? composition : "").append(";");
        sb.append("规格:").append(specification != null ? specification : "").append(";");
        sb.append("型号:").append(model != null ? model : "").append(";");
        sb.append("品牌:").append(brand != null ? brand : "");
        return sb.toString();
    }
}
