package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.model.query.MaterialTransferQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferFilter;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialTransferService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialTransferRepository materialTransferRepository;
    private final MaterialManager materialManager;
    private final FactoryRepository factoryRepository;
    private final InventoryManager inventoryManager;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public Page<MaterialTransfer> query(MaterialTransferQuery query, Pageable pageable) {
        var filter = MaterialTransferFilter.builder()
            .supplierId(query.getSupplierId())
            .bulkOrderId(query.getBulkOrderId())
            .bulkOrderNo(query.getBulkOrderNo())
            .deliveryDateFrom(query.getDeliveryDateFrom())
            .deliveryDateTo(query.getDeliveryDateTo())
            .inventoryTransferOrderId(query.getInventoryTransferOrderId())
            .materialId(query.getMaterialId())
            .sourceFactoryId(query.getSourceFactoryId())
            .targetFactoryId(query.getTargetFactoryId())
            .build();
        return materialTransferRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<MaterialTransfer> listByPlanId(Long planId) {
        return materialTransferRepository.findByRequestId(planId);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTransfer saveTransfer(Long planId, MaterialTransferDto dto) {
        var plan = materialRequestRepository.require(planId);

        var inventory = inventoryRepository.require(dto.getInventoryId());
        var material = inventory.getUnit().getMaterial();
        var unitPrice = inventory.getUnit().getUnitPrice();

        var transfer = Optional.ofNullable(dto.getId())
            .flatMap(materialTransferRepository::findById)
            .orElseGet(() -> MaterialTransfer.create(plan, unitPrice, dto.getDeliveryDate()))
            .setMaterial(material)
            .setRemark(dto.getRemark())
            .setTransferQty(dto.getTransferQty())
            .setInventoryId(dto.getInventoryId())
            .setOriginalFactory(inventory.getLocation().getFactory());
        transfer.setReceivedQty(transfer.getEffectiveQty());

        if (null != dto.getReceiveFactoryId()) {
            var factory = factoryRepository.require(dto.getReceiveFactoryId());
            transfer.setReceiveFactory(factory);
        }

        materialManager.createTransfer(transfer);

        inventoryManager.deductInventoryForTransfer(transfer, inventory.getId(), dto.getTransferQty());
        return transfer;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTransfer(Long id) {
        var transfer = materialTransferRepository.require(id);
        AssertionUtils.must(transfer.getInventoryTransferOrderId()!=null , "请先从调拨单移除调拨计划,在进行删除");
        //库存退回
        inventoryManager.cancelInventoryForTransfer(transfer);
        //删除计划
        materialManager.deleteTransfer(transfer);
    }

    @Transactional(readOnly = true)
    public Page<MaterialTransfer> queryAvailableForTransferOrder(MaterialTransferQuery query, Pageable pageable) {
        var filter = MaterialTransferFilter.builder()
            .supplierId(query.getSupplierId())
            .bulkOrderId(query.getBulkOrderId())
            .bulkOrderNo(query.getBulkOrderNo())
            .deliveryDateFrom(query.getDeliveryDateFrom())
            .deliveryDateTo(query.getDeliveryDateTo())
            .materialId(query.getMaterialId())
            .sourceFactoryId(query.getSourceFactoryId())
            .targetFactoryId(query.getTargetFactoryId())
            .inventoryTransferOrderIdIsNull(true)
            .build();
        return materialTransferRepository.query(filter, pageable);
    }

}
