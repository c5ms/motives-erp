package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractVo;
import com.motiveschina.erp.domain.purchase.MaterialPurchaseContract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractConverter {

    public MaterialPurchaseContractVo toVo(MaterialPurchaseContract contract) {
        if (contract == null) {
            return null;
        }
        return MaterialPurchaseContractVo.builder()
            .id(contract.getId())
            .no(contract.getNo())
            .customContractNo(contract.getCustomContractNo())
            .build();
    }

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        if (contract == null) {
            return null;
        }

        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);
        var clauseConverter = SpringUtil.getBean(ClauseConverter.class);
        var sysFileConverter = SpringUtil.getBean(SysFileConverter.class);

        return MaterialPurchaseContractDto.builder()
            .id(contract.getId())
            .version(contract.getVersion())
            .no(contract.getNo())
            .status(contract.getStatus())
            .contractFile(contract.getContractFile() != null ? sysFileConverter.toVo(contract.getContractFile()) : null)
            .companyProfileId(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null)
            .companyProfile(companyProfileConverter.toVo(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null).orElse(null))
            .clauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .clause(contract.getClause() != null ? clauseConverter.toVo(contract.getClause()) : null)
            .clauseContent(contract.getClauseContent())
            .signingPlace(contract.getSigningPlace())
            .customContractNo(contract.getCustomContractNo())
            .paymentMethod(contract.getPaymentMethod())
            .totalAmountWithTax(contract.getMaterialPurchaseOrderFee() != null ? contract.getMaterialPurchaseOrderFee().getTotalAmountWithTax() : null)
            .totalAmount(contract.getMaterialPurchaseOrderFee() != null ? contract.getMaterialPurchaseOrderFee().getTotalAmount() : null)
            .taxAmount(contract.getMaterialPurchaseOrderFee() != null ? contract.getMaterialPurchaseOrderFee().getTaxAmount() : null)
            .build();
    }
}

