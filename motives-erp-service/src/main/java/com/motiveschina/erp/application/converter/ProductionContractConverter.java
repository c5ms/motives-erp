package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.dto.SysFileDto;
import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.application.actions.ProductionContractAction;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionContractConverter {

    private final ModelMapper modelMapper;
    private final BulkOrderRepository bulkOrderRepository;
    private final ActionManager actionManager;

    public ProductionContractDto toDto(ProductionContract contract) {
        if (contract == null) return null;
        return new ProductionContractDto()
            .setId(contract.getId())
            .setVersion(contract.getVersion())
            .setNo(contract.getNo())
            .setProductionFactoryId(contract.getProductionFactory() != null ? contract.getProductionFactory().getId() : null)
            .setProductionFactory(Optional.ofNullable(contract.getProductionFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setCustomerId(contract.getCustomer() != null ? contract.getCustomer().getId() : null)
            .setCustomer(Optional.ofNullable(contract.getCustomer()).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setContractFileId(contract.getContractFile() != null ? contract.getContractFile().getId() : null)
            .setContractFile(contract.getContractFile() != null ? modelMapper.map(contract.getContractFile(), SysFileDto.class) : null)
            .setStatus(contract.getStatus())
            .setTotalAmountWithTax(contract.getAmount() != null ? contract.getAmount().getTotalAmountWithTax() : null)
            .setTotalAmount(contract.getAmount() != null ? contract.getAmount().getTotalAmount() : null)
            .setTaxAmount(contract.getAmount() != null ? contract.getAmount().getTaxAmount() : null)
            .setExtraAmount(contract.getExtraAmount())
            .setProductAmount(contract.getProductAmount())
            .setCompanyId(contract.getCompany() != null ? contract.getCompany().getId() : null)
            .setCompany(Optional.ofNullable(contract.getCompany()).map(c -> modelMapper.map(c, CompanyVo.class)).orElse(null))
            .setClauseId(contract.getClause() != null ? contract.getClause().getId() : null)
            .setClause(contract.getClause() != null ? modelMapper.map(contract.getClause(), ClauseVo.class) : null)
            .setClauseContent(contract.getClauseContent())
            .setSigningPlace(contract.getSigningPlace())
            .setSigningDate(contract.getSigningDate())
            .setTaxRate(contract.getTaxRate())
            .setPaymentMethod(contract.getPaymentMethod())
            .setPaymentFactoryId(contract.getPaymentFactory() != null ? contract.getPaymentFactory().getId() : null)
            .setPaymentFactory(Optional.ofNullable(contract.getPaymentFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setPaymentCurrency(contract.getPaymentCurrency())
            .setPaymentTerm(contract.getPaymentTerm())
            .setTotalQuantity(contract.getTotalQuantity())
            .setCreateAt(contract.getCreateAt())
            .setUpdateAt(contract.getUpdateAt())
            .setAction(actionManager.getPermission(contract, ProductionContractAction.class));
    }

    public ProductionContractFeeDto toDto(ProductionContractFee fee) {
        if (fee == null) return null;
        var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
        return new ProductionContractFeeDto()
            .setId(fee.getId())
            .setVersion(fee.getVersion())
            .setBulkOrderId(fee.getBulkOrderId())
            .setContractId(fee.getProductionSchedule() != null && fee.getProductionSchedule().getContract() != null ? fee.getProductionSchedule().getContract().getId() : null)
            .setScheduleId(fee.getProductionSchedule() != null ? fee.getProductionSchedule().getId() : null)
            .setFeeType(fee.getFeeType())
            .setAmount(fee.getAmount())
            .setRemark(fee.getRemark())
            .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .setBulkOrder(bulkOrderVo);
    }
}
