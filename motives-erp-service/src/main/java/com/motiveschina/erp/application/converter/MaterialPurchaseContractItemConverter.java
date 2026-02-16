package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseContractItemFeeDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseContractItemVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractFee;
import com.motiveschina.erp.domain.material.contract.MaterialPurchaseContractItem;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaterialPurchaseContractItemConverter {

    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialRepository materialRepository;
    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    public MaterialPurchaseContractItemDto toDto(MaterialPurchaseContractItem item) {
        if (item == null) return null;
        var customerId = item.getCustomer() != null ? item.getCustomer().getId() : null;
        var receiverId = item.getReceiver() != null ? item.getReceiver().getId() : null;
        var amt = item.getAmount();
        return modelMapper.map(item, MaterialPurchaseContractItemDto.class)
            .setPurchaseContractId(item.getContract() != null ? item.getContract().getId() : null)
            .setScheduleId(item.getPurchaseId())
            .setMaterialPurchase(Optional.ofNullable(item.getPurchaseId()).flatMap(materialPurchaseRepository::findById).map(p -> modelMapper.map(p, MaterialPurchaseVo.class)).orElse(null))
            .setReceiver(Optional.ofNullable(receiverId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setMaterial(item.getMaterial() != null ? modelMapper.map(item.getMaterial(), MaterialVo.class) : null)
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPreparation(Optional.ofNullable(item.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setCustomerId(customerId)
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setTotalAmountWithTax(amt != null ? amt.getTotalAmountWithTax() : null)
            .setTotalAmount(amt != null ? amt.getTotalAmount() : null)
            .setTaxAmount(amt != null ? amt.getTaxAmount() : null)
            .setFees(item.getFees() != null ? item.getFees().stream().map(f -> toDto(f)).toList() : null);
    }

    public MaterialPurchaseContractItemVo toVo(MaterialPurchaseContractItem item) {
        if (item == null) return null;
        return modelMapper.map(item, MaterialPurchaseContractItemVo.class)
            .setPurchaseContractId(item.getContract() != null ? item.getContract().getId() : null)
            .setBulkOrder(Optional.ofNullable(item.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null));
    }

    public PurchaseContractItemFeeDto toDto(MaterialPurchaseContractFee fee) {
        if (fee == null) return null;
        var bulkOrderVo = Optional.ofNullable(fee.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null);
        return modelMapper.map(fee, PurchaseContractItemFeeDto.class)
            .setPurchaseContractId(fee.getContractItem() != null && fee.getContractItem().getContract() != null ? fee.getContractItem().getContract().getId() : null)
            .setPurchaseContractItemId(fee.getContractItem() != null ? fee.getContractItem().getId() : null)
            .setBulkOrderNo(bulkOrderVo != null && bulkOrderVo.getNo() != null ? bulkOrderVo.getNo().toString() : null)
            .setBulkOrder(bulkOrderVo);
    }

}

