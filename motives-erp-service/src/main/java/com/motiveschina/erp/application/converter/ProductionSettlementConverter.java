package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.actions.ProductionSettlementAction;
import com.motiveschina.erp.application.model.dto.ProductionContractFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFee;
import com.motiveschina.erp.domain.production.schedule.ProductionContractFeeRepository;
import com.motiveschina.erp.domain.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.settlement.ProductionSettlementFeeRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionSettlementConverter {

    private final BulkShipmentConverter shipmentConverter;
    private final ProductionSettlementFeeConverter feeConverter;
    private final BulkShipmentRepository shipmentRepository;
    private final ProductionSettlementFeeRepository feeRepository;
    private final ProductionContractFeeRepository contractFeeRepository;
    private final ActionManager actionManager;

    public ProductionSettlementDto toQueryResult(ProductionSettlement entity) {
        if (entity == null) return null;
        var dto = BeanUtil.copyProperties(entity, ProductionSettlementDto.class,
            ProductionSettlement.Fields.contract,
            ProductionSettlement.Fields.productionFactory,
            ProductionSettlement.Fields.customer,
            ProductionSettlement.Fields.company,
            ProductionSettlement.Fields.paymentFactory,
            ProductionSettlement.Fields.settlementFees);

        dto.setContractId(entity.getContract() != null ? entity.getContract().getId() : null);
        dto.setContract(entity.getContract() != null
            ? BeanUtil.copyProperties(entity.getContract(), ProductionContractVo.class)
            : null);

        dto.setProductionFactoryId(Optional.ofNullable(entity.getProductionFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setProductionFactory(Optional.ofNullable(entity.getProductionFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setCustomerId(Optional.ofNullable(entity.getCustomer())
            .map(DomainRoot::getId).orElse(null));
        dto.setCustomer(Optional.ofNullable(entity.getCustomer())
            .map(c -> BeanUtil.copyProperties(c, CustomerVo.class)).orElse(null));

        dto.setCompanyId(Optional.ofNullable(entity.getCompany())
            .map(DomainRoot::getId).orElse(null));
        dto.setCompany(Optional.ofNullable(entity.getCompany())
            .map(c -> BeanUtil.copyProperties(c, CompanyVo.class)).orElse(null));

        dto.setPaymentFactoryId(Optional.ofNullable(entity.getPaymentFactory())
            .map(DomainRoot::getId).orElse(null));
        dto.setPaymentFactory(Optional.ofNullable(entity.getPaymentFactory())
            .map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null));

        dto.setAction(actionManager.getPermission(entity, ProductionSettlementAction.class));

        return dto;
    }

    public ProductionSettlementDto toDto(ProductionSettlement entity) {
        if (entity == null) {
            return null;
        }
        return toDtoWithContractFees(entity, loadContractFees(entity));
    }

    public ProductionSettlementDto toDtoWithContractFees(ProductionSettlement entity, List<ProductionContractFee> contractFees) {
        var dto = toQueryResult(entity);

        var shipments = shipmentRepository.findBySettlementId(entity.getId());
        if (CollUtil.isNotEmpty(shipments)) {
            dto.setShipments(shipments.stream().map(shipmentConverter::toDto).toList());
        } else {
            dto.setShipments(Collections.emptyList());
        }

        var fees = feeRepository.findBySettlementId(entity.getId());
        if (CollUtil.isNotEmpty(fees)) {
            dto.setSettlementFees(fees.stream().map(feeConverter::toDto).toList());
        } else {
            dto.setSettlementFees(Collections.emptyList());
        }

        if (CollUtil.isNotEmpty(contractFees)) {
            dto.setContractFees(contractFees.stream().map(this::toContractFeeDto).toList());
        } else {
            dto.setContractFees(Collections.emptyList());
        }

        return dto;
    }

    private List<ProductionContractFee> loadContractFees(ProductionSettlement entity) {
        if (entity == null || entity.getContract() == null) {
            return Collections.emptyList();
        }
        return contractFeeRepository.findByScheduleContractId(entity.getContract().getId());
    }

    private ProductionContractFeeDto toContractFeeDto(ProductionContractFee entity) {
        var dto = new ProductionContractFeeDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setScheduleId(entity.getSchedule() != null ? entity.getSchedule().getId() : null);
        dto.setFeeType(entity.getFeeType());
        dto.setAmount(entity.getAmount());
        dto.setRemark(entity.getRemark());
        dto.setIsSettled(entity.getIsSettled());
        return dto;
    }
}
