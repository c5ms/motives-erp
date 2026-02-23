package com.motiveschina.erp.application.converter;

import cn.hutool.core.bean.BeanUtil;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.DomainRoot;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor

public class MaterialPurchaseContractConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;

    // toQueryResult 通常用于列表查询，避免返回对象中包含多余字段
    public MaterialPurchaseContractDto toQueryResult(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = new MaterialPurchaseContractDto();
        BeanUtil.copyProperties(contract, dto,
            MaterialPurchaseContract.Fields.items,
            MaterialPurchaseContract.Fields.entries,
            MaterialPurchaseContract.Fields.summaries,
            MaterialPurchaseContract.Fields.receivers);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        enrichId(contract, dto);
        return dto;
    }

    // toDto 通常是用单个数据查询，返回对象中包含所有字段
    public MaterialPurchaseContractDto toDto(MaterialPurchaseContract contract) {
        if (contract == null) return null;

        var dto = BeanUtil.copyProperties(contract, MaterialPurchaseContractDto.class);
        BeanUtil.copyProperties(contract.getAmount(), dto);
        enrichId(contract, dto);
        dto.setItems(CollectionUtils.emptyIfNull(contract.getItems()).stream().map(item ->
            BeanUtil.copyProperties(item, MaterialPurchaseContractItemDto.class)
                .setPurchase(Optional.ofNullable(item.getPurchaseId()).flatMap(materialPurchaseRepository::findById).map(p -> BeanUtil.copyProperties(p, MaterialPurchaseVo.class)).orElse(null))
                .setPurchaseOrder(Optional.ofNullable(item.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> BeanUtil.copyProperties(o, MaterialPurchaseOrderVo.class)).orElse(null))
                .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(b -> BeanUtil.copyProperties(b, BulkOrderVo.class)).orElse(null))
        ).toList());
        dto.setEntries(CollectionUtils.emptyIfNull(contract.getEntries()).stream().map(entry ->
            BeanUtil.copyProperties(entry, MaterialPurchaseContractEntryDto.class)
                .setBulkOrder(Optional.ofNullable(entry.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(b -> BeanUtil.copyProperties(b, BulkOrderVo.class)).orElse(null))
                .setPurchaseOrder(Optional.ofNullable(entry.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> BeanUtil.copyProperties(o, MaterialPurchaseOrderVo.class)).orElse(null))
        ).toList());
        dto.setSummaries(CollectionUtils.emptyIfNull(contract.getSummaries()).stream().map(summary -> BeanUtil.copyProperties(summary, MaterialPurchaseContractSummaryDto.class)).toList());
        dto.setReceivers(CollectionUtils.emptyIfNull(contract.getReceivers()).stream().map(receiver ->
            BeanUtil.copyProperties(receiver, MaterialPurchaseReceiverDto.class)
                .setFactory(Optional.ofNullable(receiver.getFactoryId()).flatMap(factoryRepository::findById).map(f -> BeanUtil.copyProperties(f, FactoryVo.class)).orElse(null))
        ).toList());
        return dto;
    }

    public MaterialPurchaseContractFeeDto toDto(MaterialPurchaseContractFee fee) {
        if (fee == null) return null;
        return BeanUtil.copyProperties(fee, MaterialPurchaseContractFeeDto.class);
    }

    private void enrichId(MaterialPurchaseContract contract, MaterialPurchaseContractDto dto) {
        dto.setCompanyId(Optional.ofNullable(contract.getCompany()).map(DomainRoot::getId).orElse(null));
        dto.setSupplierId(Optional.ofNullable(contract.getSupplier()).map(DomainRoot::getId).orElse(null));
        dto.setClauseId(Optional.ofNullable(contract.getClause()).map(DomainRoot::getId).orElse(null));
        dto.setContractFileId(Optional.ofNullable(contract.getContractFile()).map(DomainRoot::getId).orElse(null));
    }

}
