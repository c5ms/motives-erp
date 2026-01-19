package com.motiveschina.erp.application.converter;

import cn.hutool.extra.spring.SpringUtil;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.domain.production.contract.ProductionContractItem;
import com.motiveschina.erp.domain.production.contract.ProductionContractRepository;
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
        var factoryConverter = SpringUtil.getBean(FactoryConverter.class);
        var companyProfileConverter = SpringUtil.getBean(CompanyProfileConverter.class);
        var customerConverter = SpringUtil.getBean(CustomerConverter.class);
        var sysFileConverter = SpringUtil.getBean(SysFileConverter.class);
        var clauseConverter = SpringUtil.getBean(ClauseConverter.class);
        return ProductionContractDto.builder()
            .id(contract.getId())
            .version(contract.getVersion())
            .no(contract.getNo())
            .factoryId(contract.getFactory() != null ? contract.getFactory().getId() : null)
            .factory(factoryConverter.toVo(contract.getFactory() != null ? contract.getFactory().getId() : null).orElse(null))
            .customerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null)
            .customer(customerConverter.toVo(contract.getCustomer() != null ? contract.getCustomer().getId() : null).orElse(null))
            .contractFileId(contract.getContractFile() != null ? contract.getContractFile().getId() : null)
            .contractFile(sysFileConverter.toDto(contract.getContractFile()))
            .status(contract.getStatus())
            .totalAmountWithTax(contract.getAmount() != null ? contract.getAmount().getTotalAmountWithTax() : null)
            .totalAmount(contract.getAmount() != null ? contract.getAmount().getTotalAmount() : null)
            .taxAmount(contract.getAmount() != null ? contract.getAmount().getTaxAmount() : null)
            .extraAmount(contract.getExtraAmount())
            .productAmount(contract.getProductAmount())
            .companyProfileId(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null)
            .companyProfile(companyProfileConverter.toVo(contract.getCompanyProfile() != null ? contract.getCompanyProfile().getId() : null).orElse(null))
            .clauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .clause(clauseConverter.toVo(contract.getClause()))
            .clauseContent(contract.getClauseContent())
            .signingPlace(contract.getSigningPlace())
            .signingDate(contract.getSigningDate())
            .taxRate(contract.getTaxRate())
            .paymentMethod(contract.getPaymentMethod())
            .receivingFactoryId(contract.getReceivingFactory() != null ? contract.getReceivingFactory().getId() : null)
            .receivingFactory(factoryConverter.toVo(contract.getReceivingFactory() != null ? contract.getReceivingFactory().getId() : null).orElse(null))
            .paymentCurrency(contract.getPaymentCurrency())
            .paymentTerm(contract.getPaymentTerm())
            .totalQuantity(contract.getTotalQuantity())
            .items(toItemDtos(contract.getItems()))
            .createAt(contract.getCreateAt())
            .updateAt(contract.getUpdateAt())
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
        var bulkOrderConverter = SpringUtil.getBean(BulkOrderConverter.class);
        var productionScheduleConverter = SpringUtil.getBean(ProductionScheduleConverter.class);
        var productionContractItemConverter = SpringUtil.getBean(ProductionContractItemConverter.class);
        return ProductionContractItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .scheduleId(item.getScheduleId())
            .bulkOrderId(item.getBulkOrderId())
            .bulkOrder(bulkOrderConverter.toVo(item.getBulkOrderId()).orElse(null))
            .unitPrice(item.getUnitPrice())
            .quantity(item.getQuantity())
            .totalAmount(item.getTotalAmount())
            .extraAmount(item.getExtraAmount())
            .schedule(productionScheduleConverter.toVo(item.getScheduleId()).orElse(null))
            .fees(item.getFees() != null ? item.getFees().stream().map(productionContractItemConverter::toDto).collect(Collectors.toList()) : null)
            .build();
    }
}
