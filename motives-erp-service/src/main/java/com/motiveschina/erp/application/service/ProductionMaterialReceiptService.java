package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptItemDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReceiptQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchase;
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

    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final MaterialPurchaseRepository materialPurchaseRepository;
    private final ProductionMaterialReceiptRepository productionMaterialReceiptRepository;

    private final InventoryManager inventoryManager;
    private final MaterialManager materialManager;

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
                if (dto.getSupplierId() != null) {
                    newReceipt.setSupplier(supplierRepository.require(dto.getSupplierId()));
                }
                if (dto.getMaterialCategory() != null) {
                    newReceipt.setMaterialCategory(dto.getMaterialCategory());
                }
                return newReceipt;
            });

        if (dto.getFactoryId() != null) {
            receipt.setFactory(factoryRepository.require(dto.getFactoryId()));
        }

        if (dto.getSupplierId() != null) {
            receipt.setSupplier(supplierRepository.require(dto.getSupplierId()));
        }

        if (dto.getMaterialCategory() != null) {
            receipt.setMaterialCategory(dto.getMaterialCategory());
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
        materialManager.receive(receipt);
        return productionMaterialReceiptRepository.save(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt revoke(Long id) {
        var receipt = productionMaterialReceiptRepository.require(id);
        receipt.revoke();
        productionMaterialReceiptRepository.save(receipt);

        inventoryManager.cancelProductionMaterialReceipt(receipt);
        materialManager.receive(receipt);

        return receipt;
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchase> listAvailablePurchase(Long receiptId) {
        var receipt = productionMaterialReceiptRepository.require(receiptId);
        var receiveFactoryId = receipt.getFactory() != null ? receipt.getFactory().getId() : null;
        var supplierId = receipt.getSupplier() != null ? receipt.getSupplier().getId() : null;
        var materialCategory = receipt.getMaterialCategory();
        return materialPurchaseRepository.findAvailableForReceipt(receiveFactoryId, supplierId, materialCategory, MaterialPurchaseStatus.CONTRACT_EFFECTIVE);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReceipt addItemsFromPurchases(Long receiptId, List<Long> purchaseIds) {
        var receipt = productionMaterialReceiptRepository.require(receiptId);
        var existedPurchaseIds = CollectionUtils.emptyIfNull(receipt.getItems()).stream()
            .map(ProductionMaterialReceiptItem::getPurchaseId)
            .filter(Objects::nonNull)
            .toList();
        var purchases = materialPurchaseRepository.findAllById(purchaseIds);
        receipt.addItems(purchases);

        for (var s : purchases) {
            if (s == null || s.getId() == null || existedPurchaseIds.contains(s.getId())) {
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
