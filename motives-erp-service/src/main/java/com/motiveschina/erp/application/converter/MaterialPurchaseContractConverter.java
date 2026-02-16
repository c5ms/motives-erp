package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractDto;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.vo.ClauseVo;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.sys.clause.ClauseRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.file.SysFileRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractConverter {

    private final MaterialPurchaseContractItemConverter materialPurchaseContractItemConverter;
    private final MaterialPurchaseContractEntryConverter materialPurchaseContractEntryConverter;
    private final MaterialPurchaseContractSummaryConverter materialPurchaseContractSummaryConverter;
    private final MaterialPurchaseReceiverConverter materialPurchaseReceiverConverter;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final SysFileRepository sysFileRepository;
    private final ClauseRepository clauseRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseContractDto toSimpleDto(MaterialPurchaseContract contract) {
        return toDto(contract, false);
    }

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        return toDto(contract, true);
    }

    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract, boolean withDetail) {
        if (contract == null) return null;
        var supplierId = contract.getSupplier() != null ? contract.getSupplier().getId() : null;
        var customerId = contract.getCustomer() != null ? contract.getCustomer().getId() : null;
        var companyId = contract.getCompany() != null ? contract.getCompany().getId() : null;
        var clauseId = contract.getClause() != null ? contract.getClause().getId() : null;
        var contractFileId = contract.getContractFile() != null ? contract.getContractFile().getId() : null;
        var amt = contract.getAmount();
        var dto = modelMapper.map(contract, MaterialPurchaseContractDto.class)
            .setSupplierId(supplierId)
            .setCustomerId(customerId)
            .setContractFileId(contractFileId)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setContractFile(Optional.ofNullable(contract.getContractFile()).map(f -> modelMapper.map(f, SysFileDto.class)).orElse(null))
            .setCompany(Optional.ofNullable(companyId).flatMap(companyRepository::findById).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setClause(Optional.ofNullable(contract.getClause()).map(c -> modelMapper.map(c, ClauseVo.class)).orElse(null))
            .setCompanyId(companyId)
            .setClauseId(clauseId)
            .setTotalAmountWithTax(amt != null ? amt.getTotalAmountWithTax() : null)
            .setTotalAmount(amt != null ? amt.getTotalAmount() : null)
            .setTaxAmount(amt != null ? amt.getTaxAmount() : null);
        if (withDetail) {
            dto.setItems(contract.getItems() != null ? contract.getItems().stream().map(materialPurchaseContractItemConverter::toDto).toList() : Collections.emptyList())
                .setEntries(contract.getEntries() != null ? contract.getEntries().stream().map(materialPurchaseContractEntryConverter::toDto).toList() : Collections.emptyList())
                .setSummaries(contract.getSummaries() != null ? contract.getSummaries().stream().map(materialPurchaseContractSummaryConverter::toDto).toList() : Collections.emptyList())
                .setReceivers(contract.getReceivers() != null ? contract.getReceivers().stream().map(materialPurchaseReceiverConverter::toDto).toList() : Collections.emptyList());
        }
        return dto;
    }
}

