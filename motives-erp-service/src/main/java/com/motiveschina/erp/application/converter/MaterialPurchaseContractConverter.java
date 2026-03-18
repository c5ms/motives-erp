package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.application.actions.MaterialPurchaseContractAction;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseFee;
import com.motiveschina.erp.domain.shared.model.ContractAmount;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import com.motiveschina.erp.framework.core.action.ActionManager;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final ModelMapper modelMapper;
    private final ActionManager actionManager;

    // toQueryResult 通常用于列表查询，避免返回对象中包含多余字段
    public MaterialPurchaseContractDto toQueryResult(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = new MaterialPurchaseContractDto();
        BeanUtil.copyProperties(contract, dto,
            MaterialPurchaseContract.Fields.entries,
            MaterialPurchaseContract.Fields.receivers);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        dto.setCompanyId(Optional.ofNullable(contract.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(contract.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setClauseId(Optional.ofNullable(contract.getClause()).map(DomainRoot::getId).orElse(null));
        dto.setContractFileId(Optional.ofNullable(contract.getContractFile()).map(DomainRoot::getId).orElse(null));
        dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));
        return dto;
    }

    // toDto 通常是用单个数据查询，返回对象中包含所有字段
    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = modelMapper.map(contract, MaterialPurchaseContractDto.class);
        dto.setAction(actionManager.getPermission(contract, MaterialPurchaseContractAction.class));
        dto.setEntries(CollectionUtils.emptyIfNull(contract.getEntries()).stream().map(this::toEntryDto).toList());
        dto.setReceivers(CollectionUtils.emptyIfNull(contract.getReceivers()).stream().map(receiver ->
            modelMapper.map(receiver, MaterialPurchaseReceiverDto.class)
                .setFactory(Optional.ofNullable(receiver.getFactoryId()).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
        ).toList());
        return dto;
    }

    private MaterialPurchaseContractEntryDto toEntryDto(MaterialPurchaseContractEntry entry) {
        var dto = modelMapper.map(entry, MaterialPurchaseContractEntryDto.class);

        dto.setStyleId(entry.getStyle() != null ? entry.getStyle().getId() : null);
        dto.setStyle(Optional.ofNullable(entry.getStyle()).map(s -> modelMapper.map(s, StyleVo.class)).orElse(null));
        dto.setPurchaseContractId(Optional.ofNullable(entry.getContract()).map(DomainRoot::getId).orElse(null));
        dto.setReceiveFactory(Optional.ofNullable(entry.getReceiveFactory()).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
        dto.setTotalAmountWithTax(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTotalAmountWithTax).orElse(null));
        dto.setTotalAmount(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTotalAmount).orElse(null));
        dto.setTaxAmount(Optional.ofNullable(entry.getContractAmount()).map(ContractAmount::getTaxAmount).orElse(null));
        dto.setBulkOrder(Optional.ofNullable(entry.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(b -> modelMapper.map(b, BulkOrderVo.class)).orElse(null));
        dto.setPurchaseOrder(Optional.ofNullable(entry.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> BeanUtil.copyProperties(o, MaterialPurchaseOrderVo.class)).orElse(null));
        return dto;
    }

    public MaterialPurchaseFeeDto toDto(MaterialPurchaseFee purchaseFee) {
        if (purchaseFee == null) return null;
        var dto = modelMapper.map(purchaseFee, MaterialPurchaseFeeDto.class);
        var schedule = purchaseFee.getPurchaseSchedule();
        if (schedule != null) {
            dto.setPurchaseId(schedule.getId());
            dto.setCurrency(schedule.getCurrency());
            var contract = schedule.getContract();
            if (contract != null) {
                dto.setPurchaseContractId(contract.getId());
                dto.setPurchaseContractNo(contract.getNo() != null ? contract.getNo().toString() : null);
            }
        }
        return dto;
    }

}
