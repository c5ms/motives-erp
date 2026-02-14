package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractSummaryDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractConverter {

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractItemConverter materialPurchaseContractItemConverter;
    private final MaterialPurchaseContractEntryConverter materialPurchaseContractEntryConverter;
    private final MaterialPurchaseContractSummaryConverter materialPurchaseContractSummaryConverter;
    private final MaterialPurchaseContractReceiveFactoryConverter materialPurchaseContractReceiveFactoryConverter;

    public Optional<MaterialPurchaseContractDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return materialPurchaseContractRepository.findById(id).map(this::toDto);
    }

    public MaterialPurchaseContractDto toSimpleDto(MaterialPurchaseContract contract) {
        return toDto(contract, false);
    }

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        return toDto(contract, true);
    }

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract, boolean withDetail) {
        if (contract == null) {
            return null;
        }

        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);
        var sysFileConverter = SpringUtil.getBean(SysFileConverter.class);
        var clauseConverter = SpringUtil.getBean(ClauseConverter.class);

        var builder = MaterialPurchaseContractDto.builder()
            .id(contract.getId())
            .version(contract.getVersion())
            .no(contract.getNo())
            .supplierId(contract.getSupplier() != null ? contract.getSupplier().getId() : null)
            .customerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null)
            .contractFileId(contract.getContractFile() != null ? contract.getContractFile().getId() : null)
            .supplier(supplierConverter.toVo(contract.getSupplier() != null ? contract.getSupplier().getId() : null).orElse(null))
            .customer(customerConverter.toVo(contract.getCustomer() != null ? contract.getCustomer().getId() : null).orElse(null))
            .contractFile(sysFileConverter.toDto(contract.getContractFile()))
            .companyProfile(companyProfileConverter.toVo(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null).orElse(null))
            .clause(clauseConverter.toVo(contract.getClause()))
            .status(contract.getStatus())
            .settlementStatus(contract.getSettlementStatus())
            .companyProfileId(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null)
            .clauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .clauseContent(contract.getClauseContent())
            .signingPlace(contract.getSigningPlace())
            .paymentMethod(contract.getPaymentMethod())
            .taxRate(contract.getTaxRate())
            .currency(contract.getCurrency())
            .materialCategory(contract.getMaterialCategory())
            .materialSource(contract.getMaterialSource())
            .purpose(contract.getPurpose())
            .contractTerm(contract.getContractTerm())
            .incoterms(contract.getIncoterms())
            .lightSource(contract.getLightSource())
            .totalAmountWithTax(contract.getAmount().getTotalAmountWithTax())
            .totalAmount(contract.getAmount().getTotalAmount())
            .taxAmount(contract.getAmount().getTaxAmount())
            .extraAmount(contract.getExtraAmount())
            .createAt(contract.getCreateAt())
            .updateAt(contract.getUpdateAt());

        if (withDetail) {
            List<MaterialPurchaseContractItemDto> items = contract.getItems() != null
                ? contract.getItems().stream().map(materialPurchaseContractItemConverter::toDto).toList()
                : Collections.emptyList();

            List<MaterialPurchaseContractEntryDto> entries = contract.getEntries() != null
                ? contract.getEntries().stream().map(materialPurchaseContractEntryConverter::toDto).toList()
                : Collections.emptyList();

            List<MaterialPurchaseContractSummaryDto> summaries = contract.getSummaries() != null
                ? contract.getSummaries().stream().map(materialPurchaseContractSummaryConverter::toDto).toList()
                : Collections.emptyList();

            List<PurchaseContractReceiveFactoryDto> receiveFactories = contract.getReceiveFactories() != null
                ? contract.getReceiveFactories().stream().map(materialPurchaseContractReceiveFactoryConverter::toDto).toList()
                : Collections.emptyList();

            builder.items(items)
                .entries(entries)
                .summaries(summaries)
                .receiveFactories(receiveFactories);
        }

        return builder.build();
    }
}

