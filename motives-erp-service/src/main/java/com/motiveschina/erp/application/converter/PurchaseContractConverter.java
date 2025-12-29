package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractSummaryDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractRepository;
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
    private final PurchaseContractSummaryConverter purchaseContractSummaryConverter;

    public Optional<PurchaseContractDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return purchaseContractRepository.findById(id).map(this::toDto);
    }

    public PurchaseContractDto toDto(PurchaseContract contract) {
        if (contract == null) {
            return null;
        }

        var supplierConverter = SpringUtil.getBean(SupplierConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);
        var sysFileConverter = SpringUtil.getBean(SysFileConverter.class);
        var clauseConverter = SpringUtil.getBean(ClauseConverter.class);

        List<PurchaseContractItemDto> items = contract.getItems() != null
            ? contract.getItems().stream().map(purchaseContractItemConverter::toDto).toList()
            : Collections.emptyList();

        List<PurchaseContractSummaryDto> summaries = contract.getSummaries() != null
            ? contract.getSummaries().stream().map(purchaseContractSummaryConverter::toDto).toList()
            : Collections.emptyList();

        List<PurchaseContractItemFeeDto> itemFees = contract.getItems() != null
            ? contract.getItems().stream()
                .flatMap(item -> item.getFees() != null ? item.getFees().stream() : java.util.stream.Stream.empty())
                .map(purchaseContractItemConverter::toDto)
                .toList()
            : Collections.emptyList();

        return PurchaseContractDto.builder()
            .id(contract.getId())
            .version(contract.getVersion())
            .no(contract.getNo())
            .supplierId(contract.getSupplier() != null ? contract.getSupplier().getId() : null)
            .supplier(supplierConverter.toVo(contract.getSupplier() != null ? contract.getSupplier().getId() : null).orElse(null))
            .customerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null)
            .customer(customerConverter.toVo(contract.getCustomer() != null ? contract.getCustomer().getId() : null).orElse(null))
            .contractFileId(contract.getContractFile() != null ? contract.getContractFile().getId() : null)
            .contractFile(sysFileConverter.toDto(contract.getContractFile()))
            .status(contract.getStatus())
            .settlementStatus(contract.getSettlementStatus())
            .companyProfileId(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null)
            .companyProfile(companyProfileConverter.toVo(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null).orElse(null))
            .clauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .clause(clauseConverter.toVo(contract.getClause()))
            .clauseContent(contract.getClauseContent())
            .signingPlace(contract.getSigningPlace())
            .customContractNo(contract.getCustomContractNo())
            .paymentMethod(contract.getPaymentMethod())
            .taxRate(contract.getTaxRate())
            .currency(contract.getCurrency())
            .materialCategory(contract.getMaterialCategory())
            .purchaseType(contract.getPurchaseType())
            .purpose(contract.getPurpose())
            .contractTerm(contract.getContractTerm())
            .incoterms(contract.getIncoterms())
            .lightSource(contract.getLightSource())
            .totalAmountWithTax(contract.getAmount() != null ? contract.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(contract.getAmount() != null ? contract.getAmount().getTotalAmount() : null)
            .taxAmount(contract.getAmount() != null ? contract.getAmount().getTaxAmount() : null)
            .extraFeeAmount(contract.getExtraFeeAmount())
            .items(items)
            .summaries(summaries)
            .itemFees(itemFees)
            .createAt(contract.getCreateAt())
            .updateAt(contract.getUpdateAt())
            .build();
    }
}

