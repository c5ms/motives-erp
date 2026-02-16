package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.InventoryTransferOrderDto;
import com.motiveschina.erp.application.model.query.InventoryTransferOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryLocationType;
import com.motiveschina.erp.domain.inventory.InventorySourceLocation;
import com.motiveschina.erp.domain.inventory.InventoryTargetLocation;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrder;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderItem;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderRepository;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderStatus;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import org.apache.commons.lang3.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryTransferOrderService {

    private final InventoryTransferOrderRepository inventoryTransferOrderRepository;
    private final InventoryRepository inventoryRepository;
    private final FactoryRepository factoryRepository;
    private final MaterialTransferRepository materialTransferRepository;
    private final InventoryManager inventoryManager;

    @Transactional(readOnly = true)
    public Page<InventoryTransferOrder> query(InventoryTransferOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(InventoryTransferOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(InventoryTransferOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (root, q, b) -> b.like(root.get(InventoryTransferOrder.Fields.styleNo), "%" + query.getStyleNo() + "%"))
            .and(Objects.nonNull(query.getType()), (root, q, b) -> b.equal(root.get(InventoryTransferOrder.Fields.type), query.getType()))
            .and(Objects.nonNull(query.getSourceFactoryId()), (root, q, b) -> b.equal(root.get(InventoryTransferOrder.Fields.sourceLocation).get("factory").get("id"), query.getSourceFactoryId()))
            .and(Objects.nonNull(query.getTargetFactoryId()), (root, q, b) -> b.equal(root.get(InventoryTransferOrder.Fields.targetLocation).get("factory").get("id"), query.getTargetFactoryId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(InventoryTransferOrder.Fields.status), query.getStatus()))
            .getSpec();
        return inventoryTransferOrderRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<InventoryTransferOrder> getById(Long id) {
        return inventoryTransferOrderRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferOrder save(InventoryTransferOrderDto dto) {
        var transfer = Optional.ofNullable(dto.getId()).map(inventoryTransferOrderRepository::require).orElseGet(() -> InventoryTransferOrder.create(ServiceUtils.nextNo(DomainConstants.BIZ_INVENTORY_TRANSFER_ORDER)));

        transfer.setType(dto.getType());
        transfer.setStyleNo(dto.getStyleNo());
        transfer.setRemark(dto.getRemark());

        if (InventoryLocationType.FACTORY == dto.getSourceLocationType()) {
            var sourceFactory = factoryRepository.require(dto.getSourceFactoryId());
            transfer.setSourceLocation(InventorySourceLocation.factory(sourceFactory));
        }

        var targetFactory = factoryRepository.require(dto.getTargetFactoryId());
        transfer.setTargetLocation(InventoryTargetLocation.factory(targetFactory));

        return inventoryTransferOrderRepository.save(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var transfer = inventoryTransferOrderRepository.require(id);
        AssertionUtils.must(transfer.getStatus() == InventoryTransferOrderStatus.DRAFT, "只有草稿状态的调拨单才能删除");

        var materialTransfers = materialTransferRepository.findAllByInventoryTransferOrderId(id);
        //解除绑定物料调拨计划
        materialTransfers.forEach(materialTransfer -> materialTransfer.setInventoryTransferOrderId(null));
        materialTransferRepository.saveAll(materialTransfers);

        // 删除调拨单
        inventoryTransferOrderRepository.delete(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferOrder submit(Long id) {
        var transfer = inventoryTransferOrderRepository.require(id);
        transfer.submit();
        return inventoryTransferOrderRepository.save(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferOrder completed(Long id) {
        var transfer = inventoryTransferOrderRepository.require(id);
        AssertionUtils.must(transfer.getStatus() == InventoryTransferOrderStatus.ONGOING, "只有执行中状态的调拨单才能完成");

        //确认收料
        var materialTransfers = materialTransferRepository.findAllByInventoryTransferOrderId(id);
        for (MaterialTransfer mt : materialTransfers) {
            mt.setReceivedQty(mt.getTransferQty());
            materialTransferRepository.save(mt);
        }
        //完成库存调拨,生成新目标地的库存
        inventoryManager.completeInventoryForTransfer(transfer);

        transfer.setStatus(InventoryTransferOrderStatus.COMPLETED);
        return inventoryTransferOrderRepository.save(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<InventoryTransferOrderItem> saveItems(Long transferId, List<Long> materialTransferIds) {
        var transfer = inventoryTransferOrderRepository.require(transferId);
        transfer.checkEditable();

        var saved = new ArrayList<InventoryTransferOrderItem>();

        var materialTransfers = materialTransferRepository.findAllById(materialTransferIds);
        for (MaterialTransfer materialTransfer : materialTransfers) {
            var item = transfer.createNewItem();
            item.setMaterialTransferId(materialTransfer.getId());
            item.setSupplier(materialTransfer.getSupplier());
            item.setMaterial(materialTransfer.getMaterial());
            item.setUnitPrice(materialTransfer.getUnitPrice());
            item.setBulkOrderId(materialTransfer.getBulkOrderId());
            item.setBulkMaterialId(materialTransfer.getBulkMaterialId());
            item.setPurchaseOrderId(materialTransfer.getPurchaseOrderId());
            item.setCustomer(materialTransfer.getCustomer());
            item.setStyleNo(materialTransfer.getStyleNo());
            item.setSourceInventoryId(materialTransfer.getInventoryId());
            item.setQuantity(materialTransfer.getTransferQty());

            materialTransfer.setInventoryTransferOrderId(transferId);
            saved.add(item);
        }
        inventoryTransferOrderRepository.save(transfer);
        //调拨单ID绑定到物料调拨计划
        materialTransferRepository.saveAll(materialTransfers);
        return saved;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long transferId, List<Long> itemIds) {
        var transfer = inventoryTransferOrderRepository.require(transferId);
        transfer.checkEditable();

        // 从要删除的items中获取materialTransferId列表
        var materialTransferIds = transfer.getItem().stream()
            .filter(item -> itemIds.contains(item.getId()))
            .map(InventoryTransferOrderItem::getMaterialTransferId)
            .toList();

        // 只解除这些items对应的物料调拨计划的绑定
        if (!materialTransferIds.isEmpty()) {
            var materialTransfers = materialTransferRepository.findAllById(materialTransferIds);
            materialTransfers.forEach(materialTransfer -> materialTransfer.setInventoryTransferOrderId(null));
            materialTransferRepository.saveAll(materialTransfers);
        }

        transfer.removeItems(itemIds);
        inventoryTransferOrderRepository.save(transfer);
    }
}
