package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.PurchaseContractDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractSummaryDto;
import com.motiveschina.erp.application.model.dto.PurchaseOtherFeeDto;
import com.motiveschina.erp.domain.purchasev2.PurchaseContract;
import com.motiveschina.erp.domain.purchasev2.PurchaseContractRepository;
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
    private final PurchaseOtherFeeConverter purchaseOtherFeeConverter;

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

        List<PurchaseOtherFeeDto> otherFees = contract.getOtherFees() != null
            ? contract.getOtherFees().stream().map(purchaseOtherFeeConverter::toDto).toList()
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
            .totalAmountWithTax(contract.getPurchaseFee() != null ? contract.getPurchaseFee().getTotalAmountWithTax() : null)
            .totalAmount(contract.getPurchaseFee() != null ? contract.getPurchaseFee().getTotalAmount() : null)
            .taxAmount(contract.getPurchaseFee() != null ? contract.getPurchaseFee().getTaxAmount() : null)
            .items(items)
            .summaries(summaries)
            .otherFees(otherFees)
            .createAt(contract.getCreateAt())
            .updateAt(contract.getUpdateAt())
            .build();
    }
}

