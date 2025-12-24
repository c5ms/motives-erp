package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.PurchaseDeliveryNotesDto;
import com.motiveschina.erp.domain.common.material.SupplierMaterialRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryNotesStatus;
import com.motiveschina.erp.domain.purchase.MaterialDeliveryProgress;
import com.motiveschina.erp.domain.purchasev2.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PurchaseDeliveryNotesService {

    private final PurchaseDeliveryNotesRepository purchaseDeliveryNotesRepository;
    private final PurchaseContractRepository purchaseContractRepository;
    private final PurchaseContractItemRepository purchaseContractItemRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierMaterialRepository supplierMaterialRepository;

    @Transactional(rollbackFor = Exception.class)
    public PurchaseDeliveryNotes save(PurchaseDeliveryNotesDto dto) {
        var notes = Optional.ofNullable(dto.getId())
            .map(purchaseDeliveryNotesRepository::require)
            .orElseGet(PurchaseDeliveryNotes::new);

        var contract = purchaseContractRepository.require(dto.getPurchaseContractId());
        notes.setPurchaseContract(contract);
        if (notes.getId() == null && dto.getNo() == null) {
            notes.init();
        } else {
            notes.setNo(dto.getNo());
        }
        notes.setDestinationType(Optional.ofNullable(dto.getDestinationType()).orElse(com.motiveschina.erp.domain.purchase.MaterialDeliveryDestinationType.FACTORY));
        notes.setFactory(factoryRepository.require(dto.getFactoryId()));
        notes.setConsignee(dto.getConsignee());
        notes.setDeliveryDate(dto.getDeliveryDate());
        notes.setAddress(dto.getAddress());
        notes.setTel(dto.getTel());
        notes.setContact(dto.getContact());
        notes.setRemark(dto.getRemark());
        notes.setDeliveryProgress(Optional.ofNullable(dto.getDeliveryProgress()).orElse(MaterialDeliveryProgress.NOT_SENT));
        notes.setStatus(Optional.ofNullable(dto.getStatus()).orElse(MaterialDeliveryNotesStatus.DRAFT));

        final var savedNotes = purchaseDeliveryNotesRepository.save(notes);

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            savedNotes.setItems(Optional.ofNullable(savedNotes.getItems()).orElseGet(ArrayList::new));

            for (com.motiveschina.erp.application.model.dto.PurchaseDeliveryNotesItemDto itemDto : dto.getItems()) {
                var item = Optional.ofNullable(itemDto.getId())
                    .flatMap(id -> savedNotes.getItems().stream().filter(i -> {
                        assert i.getId() != null;
                        return i.getId().equals(id);
                    }).findFirst())
                    .orElseGet(() -> {
                        var newItem = new PurchaseDeliveryNotesItem();
                        newItem.setPurchaseDeliveryNotes(savedNotes);
                        savedNotes.getItems().add(newItem);
                        return newItem;
                    });

                var contractItem = purchaseContractItemRepository.require(itemDto.getPurchaseContractItemId());
                AssertionUtils.must(contractItem.getPurchaseContract().getId().equals(contract.getId()), PurchaseContractItem.INVALID_STATUS.message("合同项目必须属于该采购合同"));
                item.setPurchaseContractItem(contractItem);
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

        return purchaseDeliveryNotesRepository.save(savedNotes);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var notes = purchaseDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "只有草稿状态的送货通知单可以物理删除"));
        purchaseDeliveryNotesRepository.delete(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseDeliveryNotes submit(Long id) {
        var notes = purchaseDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.DRAFT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "只有草稿状态的送货通知单可以提交"));
        notes.setStatus(MaterialDeliveryNotesStatus.EFFECTIVE);
        return purchaseDeliveryNotesRepository.save(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseDeliveryNotes markSent(Long id) {
        var notes = purchaseDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.EFFECTIVE, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "只有生效状态的送货通知单可以标记已发出"));
        AssertionUtils.must(notes.getStatus() != MaterialDeliveryNotesStatus.CANCELLED, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "作废状态的送货通知单不能进行操作"));
        notes.setDeliveryProgress(MaterialDeliveryProgress.SENT);
        return purchaseDeliveryNotesRepository.save(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseDeliveryNotes markReceived(Long id) {
        var notes = purchaseDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() != MaterialDeliveryNotesStatus.CANCELLED, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "作废状态的送货通知单不能进行操作"));
        AssertionUtils.must(notes.getDeliveryProgress() == MaterialDeliveryProgress.SENT, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "只有已发出状态的送货通知单可以标记已收货"));
        notes.setDeliveryProgress(MaterialDeliveryProgress.RECEIVED);
        return purchaseDeliveryNotesRepository.save(notes);
    }

    @Transactional(rollbackFor = Exception.class)
    public PurchaseDeliveryNotes cancel(Long id) {
        var notes = purchaseDeliveryNotesRepository.require(id);
        AssertionUtils.must(notes.getStatus() == MaterialDeliveryNotesStatus.EFFECTIVE, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "只有生效状态的送货通知单可以作废"));
        AssertionUtils.must(notes.getDeliveryProgress() != MaterialDeliveryProgress.RECEIVED, com.motiveschina.erp.framework.core.SimpleErrorCode.of("INVALID_STATUS", "已签收的送货通知单不能作废"));
        notes.setStatus(MaterialDeliveryNotesStatus.CANCELLED);
        return purchaseDeliveryNotesRepository.save(notes);
    }

    @Transactional(readOnly = true)
    public List<PurchaseDeliveryNotes> listByContractId(Long contractId) {
        return purchaseDeliveryNotesRepository.findByContractId(contractId);
    }
}

