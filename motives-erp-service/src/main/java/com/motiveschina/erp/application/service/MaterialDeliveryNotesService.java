package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.MaterialDeliveryNotesDto;
import com.motiveschina.erp.application.model.dto.MaterialDeliveryNotesItemDto;
import com.motiveschina.erp.application.model.query.MaterialDeliveryNotesQuery;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.purchase.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaterialDeliveryNotesService {

    private final MaterialDeliveryNotesRepository materialDeliveryNotesRepository;
    private final MaterialPurchaseOrderRepository materialPurchaseOrderRepository;
    private final MaterialPurchaseItemRepository materialPurchaseItemRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;

    @Transactional(rollbackFor = Exception.class)
    public MaterialDeliveryNotes save(MaterialDeliveryNotesDto dto) {
        var notes = Optional.ofNullable(dto.getId())
            .map(materialDeliveryNotesRepository::require)
            .orElseGet(MaterialDeliveryNotes::new);

        var order = materialPurchaseOrderRepository.require(dto.getMaterialPurchaseOrderId());
        notes.setMaterialPurchaseOrder(order);
        if (notes.getId() == null && dto.getNo() == null) {
            notes.init();
        } else {
            notes.setNo(dto.getNo());
        }
        notes.setDestinationType(Optional.ofNullable(dto.getDestinationType()).orElse(MaterialDeliveryDestinationType.FACTORY));
        notes.setFactory(factoryRepository.require(dto.getFactoryId()));
        notes.setConsignee(dto.getConsignee());
        notes.setDeliveryDate(dto.getDeliveryDate());
        notes.setAddress(dto.getAddress());
        notes.setTel(dto.getTel());
        notes.setContact(dto.getContact());
        notes.setRemark(dto.getRemark());
        notes.setDeliveryProgress(Optional.ofNullable(dto.getDeliveryProgress()).orElse(MaterialDeliveryProgress.NOT_SENT));
        notes.setStatus(Optional.ofNullable(dto.getStatus()).orElse(MaterialDeliveryNotesStatus.DRAFT));

        final var savedNotes = materialDeliveryNotesRepository.save(notes);

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            savedNotes.setItems(Optional.ofNullable(savedNotes.getItems()).orElseGet(ArrayList::new));
            
            for (MaterialDeliveryNotesItemDto itemDto : dto.getItems()) {
                var item = Optional.ofNullable(itemDto.getId())
                    .flatMap(id -> savedNotes.getItems().stream().filter(i -> {
                        assert i.getId() != null;
                        return i.getId().equals(id);
                    }).findFirst())
                    .orElseGet(() -> {
                        var newItem = new MaterialDeliveryNotesItem();
                        newItem.setMaterialDeliveryNotes(savedNotes);
                        savedNotes.getItems().add(newItem);
                        return newItem;
                    });

                var purchaseItem = materialPurchaseItemRepository.require(itemDto.getMaterialPurchaseItemId());
                AssertionUtils.must(purchaseItem.getMaterialPurchaseOrder().getId().equals(order.getId()), MaterialPurchaseItem.INVALID_STATUS.message("采购项目必须属于该采购单"));
                item.setMaterialPurchaseItem(purchaseItem);
                item.setSupplierMaterial(itemDto.getSupplierMaterialId() != null ? supplierMaterialRepository.require(itemDto.getSupplierMaterialId()) : null);
                item.setSupplierProductNo(itemDto.getSupplierProductNo());
                item.setColor(itemDto.getColor());
                item.setSpecification(itemDto.getSpecification());
                item.setComposition(itemDto.getComposition());
                item.setBaseQty(Optional.ofNullable(itemDto.getBaseQty()).orElse(java.math.BigDecimal.ZERO));
                item.setQty(itemDto.getQty());
                item.setConversionRate(Optional.ofNullable(itemDto.getConversionRate()).orElse(java.math.BigDecimal.ONE));
                item.setRemark(itemDto.getRemark());
            }
        }

        return materialDeliveryNotesRepository.save(savedNotes);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var notes = materialDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.DRAFT, MaterialDeliveryNotes.INVALID_STATUS.message("只有草稿状态的送货通知单可以物理删除"));
        materialDeliveryNotesRepository.delete(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDeliveryNotes submit(Long id) {
        var notes = materialDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.DRAFT, MaterialDeliveryNotes.INVALID_STATUS.message("只有草稿状态的送货通知单可以提交"));
        notes.setStatus(MaterialDeliveryNotesStatus.EFFECTIVE);
        return materialDeliveryNotesRepository.save(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDeliveryNotes markSent(Long id) {
        var notes = materialDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.EFFECTIVE, MaterialDeliveryNotes.INVALID_STATUS.message("只有生效状态的送货通知单可以标记已发出"));
        AssertionUtils.must(notes.getStatus() != MaterialDeliveryNotesStatus.CANCELLED, MaterialDeliveryNotes.INVALID_STATUS.message("作废状态的送货通知单不能进行操作"));
        notes.setDeliveryProgress(MaterialDeliveryProgress.SENT);
        return materialDeliveryNotesRepository.save(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDeliveryNotes markReceived(Long id) {
        var notes = materialDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() != MaterialDeliveryNotesStatus.CANCELLED, MaterialDeliveryNotes.INVALID_STATUS.message("作废状态的送货通知单不能进行操作"));
        AssertionUtils.must(notes.getDeliveryProgress() == MaterialDeliveryProgress.SENT, MaterialDeliveryNotes.INVALID_STATUS.message("只有已发出状态的送货通知单可以标记已收货"));
        notes.setDeliveryProgress(MaterialDeliveryProgress.RECEIVED);
        return materialDeliveryNotesRepository.save(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialDeliveryNotes cancel(Long id) {
        var notes = materialDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.EFFECTIVE, MaterialDeliveryNotes.INVALID_STATUS.message("只有生效状态的送货通知单可以作废"));
        AssertionUtils.must(notes.getDeliveryProgress() != MaterialDeliveryProgress.RECEIVED, MaterialDeliveryNotes.INVALID_STATUS.message("已签收的送货通知单不能作废"));
        notes.setStatus(MaterialDeliveryNotesStatus.CANCELLED);
        return materialDeliveryNotesRepository.save(notes);
    }

    @Transactional(readOnly = true)
    public Page<MaterialDeliveryNotes> query(MaterialDeliveryNotesQuery query, Pageable pageable) {
        var filter = MaterialDeliveryNotesFilter.builder()
            .materialPurchaseOrderId(query.getMaterialPurchaseOrderId())
            .status(query.getStatus())
            .deliveryProgress(query.getDeliveryProgress())
            .build();
        return materialDeliveryNotesRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<MaterialDeliveryNotes> listByOrderId(Long orderId) {
        var filter = MaterialDeliveryNotesFilter.builder()
            .materialPurchaseOrderId(orderId)
            .build();
        return materialDeliveryNotesRepository.query(filter, Sort.by(Sort.Direction.DESC, "id"));
    }
}

