package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.purchase.plan.*;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialTransferService {

    private final MaterialPlanRepository materialPlanRepository;
    private final MaterialTransferRepository materialTransferRepository;
    private final MaterialPlanManager materialPlanManager;
    private final FactoryRepository factoryRepository;
    private final InventoryManager inventoryManager;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public List<MaterialTransfer> listByPlanId(Long planId) {
        return materialTransferRepository.findByPlanId(planId);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTransfer saveTransfer(Long planId, MaterialTransferDto dto) {
        var plan = materialPlanRepository.require(planId);

        var inventory = inventoryRepository.require(dto.getInventoryId());
        var material = inventory.getUnit().getMaterial();

        var transfer = Optional.ofNullable(dto.getId())
            .flatMap(materialTransferRepository::findById)
            .orElseGet(() -> MaterialTransfer.create(plan, dto.getDeliveryDate()))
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

        inventoryManager.deductInventoryForTransfer(inventory.getId(), dto.getTransferQty());

        materialPlanManager.createTransfer(transfer);
        return transfer;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTransfer(Long id) {
        var transfer = materialTransferRepository.require(id);

        inventoryManager.cancelInventoryForTransfer(transfer);

        materialPlanManager.deleteTransfer(transfer);
    }

}
