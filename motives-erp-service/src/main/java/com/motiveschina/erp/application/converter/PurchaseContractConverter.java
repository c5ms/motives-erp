package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractReceiveFactoryDto;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContract;
import com.motiveschina.erp.domain.purchase.contract.PurchaseContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PurchaseContractConverter {

    private final PurchaseContractRepository purchaseContractRepository;
    private final PurchaseContractItemConverter purchaseContractItemConverter;
    private final PurchaseContractEntryConverter purchaseContractEntryConverter;
    private final PurchaseContractReceiveFactoryConverter purchaseContractReceiveFactoryConverter;

    public Optional<PurchaseContractDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return purchaseContractRepository.findById(id).map(this::toDto);
    }

    public PurchaseContractDto toSimpleDto(PurchaseContract contract) {
        return toDto(contract, false);
    }

    public PurchaseContractDto toDto(PurchaseContract contract) {
        return toDto(contract, true);
    }

    public PurchaseContractDto toDto(PurchaseContract contract, boolean withDetail) {
        if (contract == null) {
            return null;
        }

        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);
        var sysFileConverter = SpringUtil.getBean(SysFileConverter.class);
        var clauseConverter = SpringUtil.getBean(ClauseConverter.class);

        var builder = PurchaseContractDto.builder()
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
            .totalAmountWithTax(contract.getAmount() != null ? contract.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(contract.getAmount() != null ? contract.getAmount().getTotalAmount() : null)
            .taxAmount(contract.getAmount() != null ? contract.getAmount().getTaxAmount() : null)
            .extraAmount(contract.getExtraAmount())
            .createAt(contract.getCreateAt())
            .updateAt(contract.getUpdateAt());

        if (withDetail) {
            List<PurchaseContractItemDto> items = contract.getItems() != null
                ? contract.getItems().stream().map(purchaseContractItemConverter::toDto).toList()
                : Collections.emptyList();

            List<PurchaseContractEntryDto> entries = contract.getEntries() != null
                ? contract.getEntries().stream().map(purchaseContractEntryConverter::toDto).toList()
                : Collections.emptyList();

            List<PurchaseContractReceiveFactoryDto> receiveFactories = contract.getReceiveFactories() != null
                ? contract.getReceiveFactories().stream().map(purchaseContractReceiveFactoryConverter::toDto).toList()
                : Collections.emptyList();

            builder.items(items)
                .entries(entries)
                .receiveFactories(receiveFactories);
        }

        return builder.build();
    }
}

