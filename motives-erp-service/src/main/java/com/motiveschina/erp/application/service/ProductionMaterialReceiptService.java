package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptItemDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReceiptQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseFilter;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseStatus;
import com.motiveschina.erp.domain.production.material.*;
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
public class ProductionMaterialReceiptService {

    private final ProductionMaterialReceiptRepository productionMaterialReceiptRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final ProductionMaterialReceiptItemRepository productionMaterialReceiptItemRepository;
    private final InventoryManager inventoryManager;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public Page<ProductionMaterialReceipt> query(ProductionMaterialReceiptQuery query, Pageable pageable) {
        var filter = ProductionMaterialReceiptFilter.builder()
            .factoryId(query.getFactoryId())
            .no(query.getNo())
            .receiveDateStart(query.getReceiveDateStart())
            .receiveDateEnd(query.getReceiveDateEnd())
            .status(query.getStatus())
            .build();
        return productionMaterialReceiptRepository.query(filter, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt save(ProductionMaterialReceiptDto dto) {
        var receipt = Optional.ofNullable(dto.getId())
            .map(productionMaterialReceiptRepository::require)
            .orElseGet(() -> {
                var newReceipt = ProductionMaterialReceipt.create(dto.getReceiveDate());
                newReceipt.setNo(ServiceUtils.nextNo(NoType.PRODUCTION_MATERIAL_RECEIPT));
                if (dto.getFactoryId() != null) {
                    newReceipt.setFactory(factoryRepository.require(dto.getFactoryId()));
                }
                return newReceipt;
            });

        if (dto.getFactoryId() != null) {
            receipt.setFactory(factoryRepository.require(dto.getFactoryId()));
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

        return productionMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var receipt = productionMaterialReceiptRepository.require(id);
        AssertionUtils.must(receipt.canDelete(), "只有草稿或撤销状态的收料单可以删除");
        productionMaterialReceiptRepository.delete(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt submit(Long id) {
        var receipt = productionMaterialReceiptRepository.require(id);
        receipt.submit();
        inventoryManager.confirmProductionMaterialReceipt(receipt);
        updateScheduleReceivedQty(receipt);
        return productionMaterialReceiptRepository.save(receipt);
    }

    private void updateScheduleReceivedQty(ProductionMaterialReceipt receipt) {
        if (CollectionUtils.isEmpty(receipt.getItems())) {
            return;
        }
        var scheduleIds = receipt.getItems().stream()
            .map(ProductionMaterialReceiptItem::getPurchaseId)
            .distinct()
            .toList();
        var schedules = materialPurchaseRepository.findAllById(scheduleIds);
        for (var schedule : schedules) {
            var effectiveItems = productionMaterialReceiptItemRepository.findEffectiveByPurchaseId(schedule.getId());
            var totalReceivedQty = effectiveItems.stream()
                .map(ProductionMaterialReceiptItem::getReceiveQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            schedule.updateReceivedQty(totalReceivedQty);
            materialPurchaseRepository.save(schedule);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt revoke(Long id) {
        var receipt = productionMaterialReceiptRepository.require(id);
        receipt.revoke();
        var inventoryList = inventoryRepository.findByProductionMaterialReceiptInventory(com.motiveschina.erp.domain.inventory.InventorySource.PURCHASE, com.motiveschina.erp.domain.inventory.InventoryType.BULK_MATERIAL, receipt.getId());
        inventoryList.forEach(inventory -> inventoryManager.cancelProductionMaterialReceipt(receipt));
        updateScheduleReceivedQty(receipt);
        return productionMaterialReceiptRepository.save(receipt);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchase> queryAvailableSchedules(Long receiptId) {
        var receipt = productionMaterialReceiptRepository.require(receiptId);
        if (receipt.getFactory() != null) {
            return materialPurchaseRepository.findByReceiveFactoryIdAndStatus(receipt.getFactory().getId(), MaterialPurchaseStatus.CONTRACT_EFFECTIVE);
        }
        var filter = MaterialPurchaseFilter.builder().status(MaterialPurchaseStatus.CONTRACT_EFFECTIVE).build();
        return materialPurchaseRepository.query(filter, org.springframework.data.domain.Pageable.unpaged()).getContent();
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt addItemsFromSchedules(Long receiptId, List<Long> scheduleIds) {
        var receipt = productionMaterialReceiptRepository.require(receiptId);
        var existedScheduleIds = CollectionUtils.emptyIfNull(receipt.getItems()).stream()
            .map(ProductionMaterialReceiptItem::getPurchaseId)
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
        return productionMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt removeItem(Long receiptId, Long itemId) {
        var receipt = productionMaterialReceiptRepository.require(receiptId);
        receipt.removeItem(itemId);
        return productionMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt updateItems(Long receiptId, List<ProductionMaterialReceiptItemDto> itemDtos) {
        var receipt = productionMaterialReceiptRepository.require(receiptId);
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
        return productionMaterialReceiptRepository.save(receipt);
    }

}
