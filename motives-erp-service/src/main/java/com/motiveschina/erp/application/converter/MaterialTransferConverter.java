package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderRepository;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.domain.sys.partner.CustomerRepository;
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
public class MaterialTransferConverter {

    private final InventoryTransferOrderRepository inventoryTransferOrderRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final FactoryRepository factoryRepository;
    private final ModelMapper modelMapper;

    public MaterialTransferDto toDto(MaterialTransfer transfer) {
        if (transfer == null) return null;
        var inventoryTransfer = Optional.ofNullable(transfer.getInventoryTransferOrderId()).flatMap(inventoryTransferOrderRepository::findById).orElse(null);
        var src = inventoryTransfer != null ? inventoryTransfer.getSourceLocation() : null;
        var tgt = inventoryTransfer != null ? inventoryTransfer.getTargetLocation() : null;
        var materialId = transfer.getMaterial() != null ? transfer.getMaterial().getId() : null;
        var supplierId = transfer.getSupplier() != null ? transfer.getSupplier().getId() : null;
        var customerId = transfer.getCustomer() != null ? transfer.getCustomer().getId() : null;
        var originalFactoryId = transfer.getOriginalFactory() != null ? transfer.getOriginalFactory().getId() : null;
        var receiveFactoryId = transfer.getReceiveFactory() != null ? transfer.getReceiveFactory().getId() : null;
        var srcFactoryId = src != null && src.getFactory() != null ? src.getFactory().getId() : null;
        var tgtFactoryId = tgt != null && tgt.getFactory() != null ? tgt.getFactory().getId() : null;
        return modelMapper.map(transfer, MaterialTransferDto.class)
            .setMaterial(Optional.ofNullable(materialId).flatMap(materialRepository::findById).map(m -> modelMapper.map(m, MaterialVo.class)).orElse(null))
            .setSupplier(Optional.ofNullable(supplierId).flatMap(supplierRepository::findById).map(s -> modelMapper.map(s, SupplierVo.class)).orElse(null))
            .setCustomer(Optional.ofNullable(customerId).flatMap(customerRepository::findById).map(c -> modelMapper.map(c, CustomerVo.class)).orElse(null))
            .setBulkOrder(Optional.ofNullable(transfer.getBulkOrderId()).flatMap(bulkOrderRepository::findById).map(o -> modelMapper.map(o, BulkOrderVo.class)).orElse(null))
            .setPreparation(Optional.ofNullable(transfer.getPurchaseOrderId()).flatMap(materialPurchaseOrderRepository::findById).map(o -> modelMapper.map(o, MaterialPurchaseOrderVo.class)).orElse(null))
            .setInventoryTransferOrderNo(inventoryTransfer != null && inventoryTransfer.getNo() != null ? inventoryTransfer.getNo().toString() : null)
            .setInventoryTransferOrderStatus(inventoryTransfer != null ? inventoryTransfer.getStatus() : null)
            .setInventorySourceFactory(Optional.ofNullable(srcFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setInventoryTargetFactory(Optional.ofNullable(tgtFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setLocationType(src != null ? src.getType() : null)
            .setTargetLocationType(tgt != null ? tgt.getType() : null)
            .setOriginalFactory(Optional.ofNullable(originalFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null))
            .setReceiveFactory(Optional.ofNullable(receiveFactoryId).flatMap(factoryRepository::findById).map(f -> modelMapper.map(f, FactoryVo.class)).orElse(null));
    }
}
