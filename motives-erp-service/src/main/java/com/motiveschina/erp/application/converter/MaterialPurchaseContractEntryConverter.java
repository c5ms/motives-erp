package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractEntry;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractEntryConverter {

    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseContractEntryDto toDto(MaterialPurchaseContractEntry entry) {
        if (entry == null) return null;
        var materialVo = Optional.ofNullable(entry.getMaterial()).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null);
        var supplierId = entry.getSupplier() != null ? entry.getSupplier().getId() : null;
        var receiveFactoryId = entry.getReceiveFactory() != null ? entry.getReceiveFactory().getId() : null;
        var amt = entry.getAmount();
        return modelMapper.map(entry, MaterialPurchaseContractEntryDto.class)
            .setMaterial(materialVo)
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setColor(materialVo != null ? materialVo.getColor() : null)
            .setTotalAmountWithTax(amt != null ? amt.getTotalAmountWithTax() : null)
            .setTotalAmount(amt != null ? amt.getTotalAmount() : null)
            .setTaxAmount(amt != null ? amt.getTaxAmount() : null)
            .setBulkOrder(Optional.ofNullable(entry.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPreparation(Optional.ofNullable(entry.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setReceiveFactory(Optional.ofNullable(receiveFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    }
}

