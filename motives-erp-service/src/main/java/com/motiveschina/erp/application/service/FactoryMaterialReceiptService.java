package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReceiptItemDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialReceiptQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.inventory.InventoryCtx;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.plan.material.MaterialSchedule;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleStatus;
import com.motiveschina.erp.domain.production.*;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FactoryMaterialReceiptService {

    private final FactoryMaterialReceiptRepository factoryMaterialReceiptRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final InventoryManager inventoryManager;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public Page<FactoryMaterialReceipt> query(FactoryMaterialReceiptQuery query, Pageable pageable) {
        var filter = FactoryMaterialReceiptFilter.builder()
            .factoryId(query.getFactoryId())
            .no(query.getNo())
            .receiptDateStart(query.getReceiptDateStart())
            .receiptDateEnd(query.getReceiptDateEnd())
            .status(query.getStatus())
            .build();
        return factoryMaterialReceiptRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReceipt save(FactoryMaterialReceiptDto dto) {
        var receipt = Optional.ofNullable(dto.getId())
            .map(factoryMaterialReceiptRepository::require)
            .orElseGet(() -> {
                var factory = factoryRepository.require(dto.getFactoryId());
                var newReceipt = FactoryMaterialReceipt.create(factory, dto.getReceiptDate());
                newReceipt.setNo(ServiceUtils.nextNo(NoType.FACTORY_MATERIAL_RECEIPT));
                return newReceipt;
            });

        if (dto.getReceiver() != null) {
            receipt.setReceiver(dto.getReceiver());
        }

        if (dto.getRemark() != null) {
            receipt.setRemark(dto.getRemark());
        }

        return factoryMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = factoryMaterialReceiptRepository.require(id);
        AssertionUtils.must(receipt.canDelete(), "只有草稿或撤销状态的收料单可以删除");
        factoryMaterialReceiptRepository.delete(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReceipt submit(Long id) {
        var receipt = factoryMaterialReceiptRepository.require(id);
        receipt.submit();
        inventoryManager.confirmFactoryMaterialReceipt(receipt);
        return factoryMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReceipt revoke(Long id) {
        var receipt = factoryMaterialReceiptRepository.require(id);
        receipt.revoke();
        var inventoryList = inventoryRepository.findAllByCtx_FactoryMaterialReceiptId(receipt.getId());
        inventoryList.forEach(inventory -> inventoryManager.cancelFactoryMaterialReceipt(receipt));
        return factoryMaterialReceiptRepository.save(receipt);
    }

    @Transactional(readOnly = true)
    public List<MaterialSchedule> queryAvailableSchedules(Long receiptId) {
        var receipt = factoryMaterialReceiptRepository.require(receiptId);
        return materialScheduleRepository.findByReceiveFactoryIdAndStatus(receipt.getFactory().getId(), MaterialScheduleStatus.CONTRACT_EFFECTIVE);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReceipt addItemsFromSchedules(Long receiptId, List<Long> scheduleIds) {
        var receipt = factoryMaterialReceiptRepository.require(receiptId);
        var schedules = materialScheduleRepository.findAllById(scheduleIds);
        receipt.addItemsFromSchedules(schedules);
        return factoryMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReceipt removeItem(Long receiptId, Long itemId) {
        var receipt = factoryMaterialReceiptRepository.require(receiptId);
        receipt.removeItem(itemId);
        return factoryMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialReceipt updateItems(Long receiptId, List<FactoryMaterialReceiptItemDto> itemDtos) {
        var receipt = factoryMaterialReceiptRepository.require(receiptId);
        updateItems(receipt, itemDtos);
        return factoryMaterialReceiptRepository.save(receipt);
    }

    public void updateItems(FactoryMaterialReceipt receipt, List<FactoryMaterialReceiptItemDto> itemDtos) {
        AssertionUtils.must(receipt.getStatus() == FactoryMaterialReceiptStatus.DRAFT || receipt.getStatus() == FactoryMaterialReceiptStatus.REVOKED, "工厂收料单状态无效");
        if (CollectionUtils.isEmpty(itemDtos)) {
            return;
        }
        for (var itemDto : itemDtos) {
            if (itemDto.getId() == null) {
                continue;
            }
            receipt.getItems().stream()
                .filter(item -> Objects.equals(item.getId(), itemDto.getId()))
                .findFirst()
                .ifPresent(item -> {
                    if (itemDto.getReceiveQty() != null) {
                        item.setReceiveQty(itemDto.getReceiveQty());
                    }
                    if (itemDto.getRemark() != null) {
                        item.setRemark(itemDto.getRemark());
                    }
                });
        }
    }
}
