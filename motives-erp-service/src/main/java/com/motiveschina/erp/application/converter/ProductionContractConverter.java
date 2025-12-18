package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.domain.production.ProductionContract;
import com.motiveschina.erp.domain.production.ProductionContractItem;
import com.motiveschina.erp.domain.production.ProductionContractRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductionContractConverter {

    private final ProductionContractRepository productionContractRepository;
    private final FactoryConverter factoryConverter;
    private final CompanyProfileConverter companyProfileConverter;
    private final SalesOrderConverter salesOrderConverter;
    private final ProductionScheduleConverter productionScheduleConverter;

    public Optional<ProductionContractDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return productionContractRepository.findById(id).map(this::toDto);
    }

    public ProductionContractDto toDto(ProductionContract contract) {
        if (contract == null) {
            return null;
        }
        return ProductionContractDto.builder()
            .id(contract.getId())
            .version(contract.getVersion())
            .no(contract.getNo())
            .factoryId(contract.getFactory() != null ? contract.getFactory().getId() : null)
            .factory(factoryConverter.toVo(contract.getFactory() != null ? contract.getFactory().getId() : null).orElse(null))
            .contractFileId(contract.getContractFile() != null ? contract.getContractFile().getId() : null)
            .status(contract.getStatus())
            .totalAmount(contract.getTotalAmount())
            .companyProfileId(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null)
            .companyProfile(companyProfileConverter.toVo(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null).orElse(null))
            .clauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .clauseContent(contract.getClauseContent())
            .signingPlace(contract.getSigningPlace())
            .signingDate(contract.getSigningDate())
            .taxRate(contract.getTaxRate())
            .paymentMethod(contract.getPaymentMethod())
            .receivingFactoryId(contract.getReceivingFactory() != null ? contract.getReceivingFactory().getId() : null)
            .receivingFactory(factoryConverter.toVo(contract.getReceivingFactory() != null ? contract.getReceivingFactory().getId() : null).orElse(null))
            .paymentCurrency(contract.getPaymentCurrency())
            .totalQuantity(contract.getTotalQuantity())
            .items(toItemDtos(contract.getItems()))
            .build();
    }

    private List<ProductionContractItemDto> toItemDtos(List<ProductionContractItem> items) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        return items.stream()
            .map(this::toItemDto)
            .collect(Collectors.toList());
    }

    public ProductionContractItemDto toItemDto(ProductionContractItem item) {
        if (item == null) {
            return null;
        }
        return ProductionContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .scheduleId(item.getScheduleId())
            .salesOrderId(item.getSalesOrderId())
            .salesOrder(salesOrderConverter.toVo(item.getSalesOrderId()).orElse(null))
            .unitPrice(item.getUnitPrice())
            .currency(item.getCurrency())
            .quantity(item.getQuantity())
            .totalAmount(item.getTotalAmount())
            .schedule(productionScheduleConverter.toVo(item.getScheduleId()).orElse(null))
            .build();
    }
}
