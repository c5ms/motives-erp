package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnItemDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseReturnQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturn;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.NotFoundException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialPurchaseReturnService {

    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;
    private final MaterialPurchaseReceiptRepository materialPurchaseReceiptRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;

    private final InventoryManager inventoryManager;
    private final MaterialManager materialManager;

    @Transactional(readOnly = true)
    public Page<MaterialPurchaseReturn> query(MaterialPurchaseReturnQuery query, Pageable pageable) {
        var spec = Specifications.query(MaterialPurchaseReturn.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(MaterialPurchaseReturn.Fields.no), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getReturnDateStart()), (root, q, b) -> b.greaterThanOrEqualTo(root.get(MaterialPurchaseReturn.Fields.returnDate), query.getReturnDateStart()))
            .and(Objects.nonNull(query.getReturnDateEnd()), (root, q, b) -> b.lessThanOrEqualTo(root.get(MaterialPurchaseReturn.Fields.returnDate), query.getReturnDateEnd()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(MaterialPurchaseReturn.Fields.status), query.getStatus()))
            .getSpec();
        return materialPurchaseReturnRepository.findAll(spec, pageable);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReturn save(MaterialPurchaseReturnDto dto) {
        var materialPurchaseReturn = Optional.ofNullable(dto.getId())
            .map(materialPurchaseReturnRepository::require)
            .orElseGet(() -> createNew(dto));

        if (materialPurchaseReturn.isNew()) {
            AssertionUtils.must(dto.getReceiptId() != null, "创建退料单时必须指定收料单");
            var receipt = materialPurchaseReceiptRepository.require(dto.getReceiptId());
            AssertionUtils.must(receipt.getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE, "只能选择已生效的收料单");
            materialPurchaseReturn.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_MATERIAL_PURCHASE_RETURN));
            materialPurchaseReturn.setReceiptId(receipt.getId());
            materialPurchaseReturn.setSupplier(receipt.getSupplier());
            materialPurchaseReturn.setMaterialCategory(receipt.getMaterialCategory());
        }

        materialPurchaseReturn.setReturnDate(dto.getReturnDate());
        materialPurchaseReturn.setReason(dto.getReason());
        materialPurchaseReturn.setRemark(dto.getRemark());

        return materialPurchaseReturnRepository.save(materialPurchaseReturn);
    }

    private MaterialPurchaseReturn createNew(MaterialPurchaseReturnDto dto) {
        AssertionUtils.must(dto.getReturnDate() != null, "退料日期必填");
        AssertionUtils.must(dto.getReason() != null && !dto.getReason().isBlank(), "退料原因必填");
        return MaterialPurchaseReturn.create(dto.getReturnDate(), dto.getReason());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var materialPurchaseReturn = materialPurchaseReturnRepository.require(id);
        AssertionUtils.must(materialPurchaseReturn.canDelete(), "只有草稿或撤销状态的退料单可以删除");
        materialPurchaseReturnRepository.delete(materialPurchaseReturn);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReturn submit(Long id) {
        var materialPurchaseReturn = materialPurchaseReturnRepository.require(id);
        materialPurchaseReturn.submit();
        materialPurchaseReturnRepository.save(materialPurchaseReturn);

        for (MaterialPurchaseReturnItem returnItem : materialPurchaseReturn.getItems()) {
            var receiptItem = materialPurchaseReceiptItemRepository.require(returnItem.getReceiptItemId());
            var returnedQty = materialPurchaseReturnRepository.sumReturnedQtyByReceiptItemId(returnItem.getReceiptItemId(), MaterialPurchaseReturnStatus.EFFECTIVE);
            receiptItem.setReturnedQty(returnedQty);
            materialPurchaseReceiptItemRepository.save(receiptItem);
        }

        inventoryManager.confirmMaterialPurchaseReturn(materialPurchaseReturn);
        materialManager.returnMaterial(materialPurchaseReturn);
        return materialPurchaseReturn;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReturn revoke(Long id) {
        var materialPurchaseReturn = materialPurchaseReturnRepository.require(id);
        materialPurchaseReturn.revoke();
        materialPurchaseReturnRepository.save(materialPurchaseReturn);
        for (MaterialPurchaseReturnItem returnItem : materialPurchaseReturn.getItems()) {
            var receiptItem = materialPurchaseReceiptItemRepository.require(returnItem.getReceiptItemId());
            var returnedQty = materialPurchaseReturnRepository.sumReturnedQtyByReceiptItemId(returnItem.getReceiptItemId(), MaterialPurchaseReturnStatus.EFFECTIVE);
            receiptItem.setReturnedQty(returnedQty);
            materialPurchaseReceiptItemRepository.save(receiptItem);
        }
        inventoryManager.cancelMaterialPurchaseReturn(materialPurchaseReturn);
        materialManager.returnMaterial(materialPurchaseReturn);
        return materialPurchaseReturn;
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseReceipt> listEffectiveReceipts() {
        var spec = Specifications.query(MaterialPurchaseReceipt.class)
            .and((root, q, b) -> b.equal(root.get(MaterialPurchaseReceipt.Fields.status), MaterialPurchaseReceiptStatus.EFFECTIVE))
            .getSpec();
        return materialPurchaseReceiptRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "receiveDate"));
    }

    @Transactional(readOnly = true)
    public MaterialPurchaseReceipt getReceiptWithItems(Long receiptId) {
        return materialPurchaseReceiptRepository.require(receiptId);
    }

    @Transactional(readOnly = true)
    public List<MaterialPurchaseReceiptItem> listReturnableReceiptItems(Long returnId) {
        var theReturn = materialPurchaseReturnRepository.require(returnId);
        var theReceipt = materialPurchaseReceiptRepository.require(theReturn.getReceiptId());
        AssertionUtils.must(theReceipt.getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE, "只能选择已生效的收料单");
        var items = theReceipt.getItems();
        var existing = theReturn.getItems().stream().map(MaterialPurchaseReturnItem::getReceiptItemId).filter(Objects::nonNull).toList();
        if (!existing.isEmpty()) {
            var excludeIds = new HashSet<>(existing);
            items = items.stream().filter(i -> !excludeIds.contains(i.getId())).toList();
        }
        return items;
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReturn addItemsFromReceiptItems(Long returnId, List<MaterialPurchaseReturnItemDto> itemDtos) {
        var materialPurchaseReturn = materialPurchaseReturnRepository.require(returnId);
        if (CollectionUtils.isEmpty(itemDtos)) {
            return materialPurchaseReturn;
        }
        for (var itemDto : itemDtos) {
            if (itemDto.getReceiptItemId() == null || itemDto.getReturnQty() == null || itemDto.getReturnQty().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var receiptItem = materialPurchaseReceiptItemRepository.findById(itemDto.getReceiptItemId()).orElse(null);
            AssertionUtils.must(receiptItem != null, "收料单条目不存在");
            AssertionUtils.must(receiptItem.getReceipt().getStatus() == MaterialPurchaseReceiptStatus.EFFECTIVE, "收料单未生效");
            var receiveQty = receiptItem.getReceiveQty() != null ? receiptItem.getReceiveQty() : BigDecimal.ZERO;
            var returnedQty = materialPurchaseReturnRepository.sumReturnedQtyByReceiptItemId(receiptItem.getId(), MaterialPurchaseReturnStatus.EFFECTIVE);
            var returnableQty = receiveQty.subtract(returnedQty);
            AssertionUtils.must(itemDto.getReturnQty().compareTo(returnableQty) <= 0, "退料数量不能超过可退数量");
            var existing = materialPurchaseReturn.getItems().stream()
                .filter(i -> Objects.equals(i.getReceiptItemId(), receiptItem.getId()))
                .findFirst();
            if (existing.isEmpty()) {
                var item = MaterialPurchaseReturnItem.create(materialPurchaseReturn, receiptItem, itemDto.getReturnQty());
                materialPurchaseReturn.addItem(item);
            } else {
                var newTotal = existing.get().getReturnQty().add(itemDto.getReturnQty());
                AssertionUtils.must(newTotal.compareTo(returnableQty) <= 0, "退料数量不能超过可退数量");
                existing.get().setReturnQty(newTotal);
            }
        }
        return materialPurchaseReturnRepository.save(materialPurchaseReturn);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReturn removeItem(Long returnId, Long itemId) {
        var materialPurchaseReturn = materialPurchaseReturnRepository.require(returnId);
        materialPurchaseReturn.removeItem(itemId);
        return materialPurchaseReturnRepository.save(materialPurchaseReturn);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseReturn updateItems(Long returnId, List<MaterialPurchaseReturnItemDto> itemDtos) {
        var materialPurchaseReturn = materialPurchaseReturnRepository.require(returnId);
        if (!CollectionUtils.isEmpty(itemDtos)) {
            for (var itemDto : itemDtos) {
                if (itemDto.getId() == null) {
                    continue;
                }
                materialPurchaseReturn.getItems().stream()
                    .filter(item -> Objects.equals(item.getId(), itemDto.getId()))
                    .findFirst()
                    .ifPresent(item -> {
                        if (itemDto.getReturnQty() != null) {
                            item.setReturnQty(itemDto.getReturnQty());
                        }
                    });
            }
        }
        return materialPurchaseReturnRepository.save(materialPurchaseReturn);
    }

}
