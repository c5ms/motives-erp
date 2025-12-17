package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.domain.production.ProductionContract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionContractConverter {

    public ProductionContractDto toDto(ProductionContract contract) {
        if (contract == null) {
            return null;
        }

        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);
        var sysFileConverter = SpringUtil.getBean(SysFileConverter.class);
        var clauseConverter = SpringUtil.getBean(ClauseConverter.class);

        return ProductionContractDto.builder()
            .id(contract.getId())
            .version(contract.getVersion())
            .no(contract.getNo())
            .contractFile(contract.getContractFile() != null ? sysFileConverter.toVo(contract.getContractFile()) : null)
            .status(contract.getStatus())
            .unitPrice(contract.getUnitPrice())
            .totalAmount(contract.getTotalAmount())
            .companyProfileId(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null)
            .companyProfile(companyProfileConverter.toVo(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null).orElse(null))
            .clauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .clause(contract.getClause() != null ? clauseConverter.toVo(contract.getClause()) : null)
            .clauseContent(contract.getClauseContent())
            .signingPlace(contract.getSigningPlace())
            .build();
    }
}
