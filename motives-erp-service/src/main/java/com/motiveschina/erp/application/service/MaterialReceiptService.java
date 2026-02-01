package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptItemDto;
import com.motiveschina.erp.application.model.query.MaterialReceiptQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.material.receipt.*;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseFilter;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialReceiptService {

    private final MaterialReceiptRepository materialReceiptRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final MaterialReceiptItemRepository materialReceiptItemRepository;
    private final InventoryManager inventoryManager;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public Page<MaterialReceipt> query(MaterialReceiptQuery query, Pageable pageable) {
        var filter = MaterialReceiptFilter.builder()
            .type(query.getType())
            .factoryId(query.getFactoryId())
            .no(query.getNo())
            .receiveDateStart(query.getReceiveDateStart())
            .receiveDateEnd(query.getReceiveDateEnd())
            .status(query.getStatus())
            .build();
        return materialReceiptRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceipt save(MaterialReceiptDto dto) {
        var receipt = Optional.ofNullable(dto.getId())
            .map(materialReceiptRepository::require)
            .orElseGet(() -> {
                var newReceipt = MaterialReceipt.create(dto.getType(), dto.getReceiveDate());
                newReceipt.setNo(ServiceUtils.nextNo(NoType.MATERIAL_RECEIPT));
                if (dto.getType() == MaterialReceiptType.FACTORY && dto.getFactoryId() != null) {
                    var factory = factoryRepository.require(dto.getFactoryId());
                    newReceipt.setFactory(factory);
                }
                return newReceipt;
            });


        if (dto.getFactoryId() != null && dto.getType() == MaterialReceiptType.FACTORY) {
            var factory = factoryRepository.require(dto.getFactoryId());
            receipt.setFactory(factory);
        }

        if (dto.getReceiveAddress() != null) {
            receipt.setReceiveAddress(dto.getReceiveAddress());
        }

        if (dto.getReceiver() != null) {
            receipt.setReceiver(dto.getReceiver());
        }

        if (dto.getRemark() != null) {
            receipt.setRemark(dto.getRemark());
        }

        return materialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = materialReceiptRepository.require(id);
        AssertionUtils.must(receipt.canDelete(), "只有草稿或撤销状态的收料单可以删除");
        materialReceiptRepository.delete(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceipt submit(Long id) {
        var receipt = materialReceiptRepository.require(id);
        receipt.submit();
        inventoryManager.confirmMaterialReceipt(receipt);
        updateScheduleReceivedQty(receipt);
        return materialReceiptRepository.save(receipt);
    }

    private void updateScheduleReceivedQty(MaterialReceipt receipt) {
        if (CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }
        var scheduleIds = receipt.getItems().stream()
            .map(MaterialReceiptItem::getPurchaseId)
            .distinct()
            .toList();
        var schedules = materialPurchaseRepository.findAllById(scheduleIds);
        for (var schedule : schedules) {
            var effectiveItems = materialReceiptItemRepository.findEffectiveByPurchaseId(schedule.getId());
            var totalReceivedQty = effectiveItems.stream()
                .map(MaterialReceiptItem::getReceiveQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            schedule.updateReceivedQty(totalReceivedQty);
            materialPurchaseRepository.save(schedule);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceipt revoke(Long id) {
        var receipt = materialReceiptRepository.require(id);
        receipt.revoke();
        var inventoryList = inventoryRepository.findByMaterialReceiptInventory(com.motiveschina.erp.domain.inventory.InventorySource.PURCHASE, com.motiveschina.erp.domain.inventory.InventoryType.BULK_MATERIAL, receipt.getId());
        inventoryList.forEach(inventory -> inventoryManager.cancelMaterialReceipt(receipt));
        updateScheduleReceivedQty(receipt);
        return materialReceiptRepository.save(receipt);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchase> queryAvailableSchedules(Long receiptId) {
        var receipt = materialReceiptRepository.require(receiptId);
        if (receipt.getType() == MaterialReceiptType.FACTORY && receipt.getFactory() != null) {
            return materialPurchaseRepository.findByReceiveFactoryIdAndStatus(receipt.getFactory().getId(), MaterialPurchaseStatus.CONTRACT_EFFECTIVE);
        }
        var filter = MaterialPurchaseFilter.builder().status(MaterialPurchaseStatus.CONTRACT_EFFECTIVE).build();
        return materialPurchaseRepository.query(filter, org.springframework.data.domain.Pageable.unpaged()).getContent();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceipt addItemsFromSchedules(Long receiptId, List<Long> scheduleIds) {
        var receipt = materialReceiptRepository.require(receiptId);
        var existedScheduleIds = CollectionUtils.emptyIfNull(receipt.getItems()).stream()
            .map(MaterialReceiptItem::getPurchaseId)
            .filter(Objects::nonNull)
            .toList();
        var schedules = materialPurchaseRepository.findAllById(scheduleIds);
        receipt.addItems(schedules);

        for (var s : schedules) {
            if (s == null || s.getId() == null || existedScheduleIds.contains(s.getId())) {
                continue;
            }
            var scheduleQty = s.getScheduleQty() != null ? s.getScheduleQty() : BigDecimal.ZERO;
            var rate = s.getMaterial() != null && s.getMaterial().getConversionRate() != null ? s.getMaterial().getConversionRate() : BigDecimal.ONE;
            if (rate.compareTo(BigDecimal.ZERO) <= 0) {
                rate = BigDecimal.ONE;
            }
            var baseReceiveQty = scheduleQty.multiply(rate);
            receipt.getItems().stream()
                .filter(i -> Objects.equals(i.getPurchaseId(), s.getId()))
                .findFirst()
                .ifPresent(i -> i.setReceiveQty(baseReceiveQty));
        }
        return materialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceipt removeItem(Long receiptId, Long itemId) {
        var receipt = materialReceiptRepository.require(receiptId);
        receipt.removeItem(itemId);
        return materialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialReceipt updateItems(Long receiptId, List<MaterialReceiptItemDto> itemDtos) {
        var receipt = materialReceiptRepository.require(receiptId);
        if (!CollectionUtils.isEmpty(itemDtos)) {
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
        return materialReceiptRepository.save(receipt);
    }

}
