package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemDto;
import com.motiveschina.erp.application.model.dto.ProductionContractItemFeeDto;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.domain.production.contract.ProductionContractItem;
import com.motiveschina.erp.domain.production.contract.ProductionContractItemFee;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor

public class ProductionContractConverter {

    private final FactoryRepository factoryRepository;
    private final CompanyRepository companyRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ModelMapper modelMapper;

    public ProductionContractDto toDto(ProductionContract contract) {
        if (contract == null) return null;
        var factoryId = contract.getFactory() != null ? contract.getFactory().getId() : null;
        var customerId = contract.getCustomer() != null ? contract.getCustomer().getId() : null;
        var companyId = contract.getCompany() != null ? contract.getCompany().getId() : null;
        var receivingFactoryId = contract.getReceivingFactory() != null ? contract.getReceivingFactory().getId() : null;
        return new ProductionContractDto()
            .setId(contract.getId())
            .setVersion(contract.getVersion())
            .setNo(contract.getNo())
            .setFactoryId(factoryId)
            .setFactory(Optional.ofNullable(factoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setContractFileId(contract.getContractFile() != null ? contract.getContractFile().getId() : null)
            .setContractFile(contract.getContractFile() != null ? modelMapper.map(contract.getContractFile(), SysFileDto.class) : null)
            .setStatus(contract.getStatus())
            .setTotalAmountWithTax(contract.getAmount() != null ? contract.getAmount().getTotalAmountWithTax() : null)
            .setTotalAmount(contract.getAmount() != null ? contract.getAmount().getTotalAmount() : null)
            .setTaxAmount(contract.getAmount() != null ? contract.getAmount().getTaxAmount() : null)
            .setExtraAmount(contract.getExtraAmount())
            .setProductAmount(contract.getProductAmount())
            .setCompanyId(companyId)
            .setCompany(Optional.ofNullable(companyId).flatMap(companyRepository::findById).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setClauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .setClause(contract.getClause() != null ? modelMapper.map(contract.getClause(), ClauseVo.class) : null)
            .setClauseContent(contract.getClauseContent())
            .setSigningPlace(contract.getSigningPlace())
            .setSigningDate(contract.getSigningDate())
            .setTaxRate(contract.getTaxRate())
            .setPaymentMethod(contract.getPaymentMethod())
            .setReceivingFactoryId(receivingFactoryId)
            .setReceivingFactory(Optional.ofNullable(receivingFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setPaymentCurrency(contract.getPaymentCurrency())
            .setPaymentTerm(contract.getPaymentTerm())
            .setTotalQuantity(contract.getTotalQuantity())
            .setItems(toItemDtos(contract.getItems()))
            .setCreateAt(contract.getCreateAt())
            .setUpdateAt(contract.getUpdateAt());
    }

    private List<ProductionContractItemDto> toItemDtos(List<ProductionContractItem> items) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        return items.stream().map(this::toItemDto).toList();
    }

    public ProductionContractItemDto toItemDto(ProductionContractItem item) {
        if (item == null) return null;
        return new ProductionContractItemDto()
            .setId(item.getId())
            .setVersion(item.getVersion())
            .setScheduleId(item.getScheduleId())
            .setBulkOrderId(item.getBulkOrderId())
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setUnitPrice(item.getUnitPrice())
            .setQuantity(item.getQuantity())
            .setTotalAmount(item.getTotalAmount())
            .setExtraAmount(item.getExtraAmount())
            .setSchedule(Optional.ofNullable(item.getScheduleId()).flatMap(productionScheduleRepository::findById).map(s -> modelMapper.map(s, ProductionScheduleVo.class)).orElse(null))
            .setFees(item.getFees() != null ? item.getFees().stream().map(this::toItemFeeDto).toList() : null);
    }

    public ProductionContractItemFeeDto toItemFeeDto(ProductionContractItemFee fee) {
        if (fee == null) return null;
        var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
        return new ProductionContractItemFeeDto()
            .setId(fee.getId())
            .setVersion(fee.getVersion())
            .setBulkOrderId(fee.getBulkOrderId())
            .setProductionContractId(fee.getProductionContractItem() != null && fee.getProductionContractItem().getContract() != null ? fee.getProductionContractItem().getContract().getId() : null)
            .setProductionContractItemId(fee.getProductionContractItem() != null ? fee.getProductionContractItem().getId() : null)
            .setFeeType(fee.getFeeType())
            .setAmount(fee.getAmount())
            .setRemark(fee.getRemark())
            .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .setBulkOrder(bulkOrderVo);
    }
}
