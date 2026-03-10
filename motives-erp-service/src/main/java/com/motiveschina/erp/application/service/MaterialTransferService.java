package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialTransferConverter;
import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.model.query.MaterialTransferQuery;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.manager.MaterialManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.material.transfer.MaterialTransferRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.style.StyleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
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
    private final StyleRepository styleRepository;

    private final MaterialTransferConverter materialTransferConverter;

    @Transactional(readOnly = true)
    public Page<MaterialTransferDto> query(MaterialTransferQuery query, Pageable pageable) {
        var spec = buildTransferSpec(query.getSupplierId(), query.getBulkOrderId(), query.getBulkOrderNo(),
            query.getDeliveryDateFrom(), query.getDeliveryDateTo(), query.getInventoryTransferOrderId(), null,
            query.getMaterialId(), query.getSourceFactoryId(), query.getTargetFactoryId());
        return materialTransferRepository.findAll(spec, pageable).map(materialTransferConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferDto> listByPlanId(Long planId) {
        return materialTransferRepository.findByRequestId(planId).stream()
            .map(materialTransferConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTransferDto saveTransfer(Long planId, MaterialTransferDto dto) {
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
            .setOriginalFactory(inventory.getLocation().getFactory())
            .setReceiveFactory(Optional.ofNullable(dto.getReceiveFactoryId()).map(factoryRepository::require).orElse(null));
        if (dto.getStyleId() != null) {
            var styleObj = styleRepository.require(dto.getStyleId());
            transfer.setStyle(styleObj);
        }
        transfer.setReceivedQty(transfer.getEffectiveQty());

        transfer.tidy();
        materialManager.createTransfer(transfer);

        inventoryManager.deductInventoryForTransfer(transfer, inventory.getId(), dto.getTransferQty());
        return materialTransferConverter.toDto(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTransfer(Long id) {
        var transfer = materialTransferRepository.require(id);
        AssertionUtils.must(transfer.getInventoryTransferOrderId() == null, "请先从调拨单移除调拨计划,在进行删除");
        inventoryManager.cancelInventoryForTransfer(transfer);
        materialManager.deleteTransfer(transfer);
    }

    @Transactional(readOnly = true)
    public Page<MaterialTransferDto> queryAvailableForTransferOrder(MaterialTransferQuery query, Pageable pageable) {
        var spec = buildTransferSpec(query.getSupplierId(), query.getBulkOrderId(), query.getBulkOrderNo(),
            query.getDeliveryDateFrom(), query.getDeliveryDateTo(), null, true,
            query.getMaterialId(), query.getSourceFactoryId(), query.getTargetFactoryId());
        return materialTransferRepository.findAll(spec, pageable).map(materialTransferConverter::toDto);
    }

    private org.springframework.data.jpa.domain.Specification<MaterialTransfer> buildTransferSpec(Long supplierId, Long bulkOrderId, String bulkOrderNo,
                                                                                                  java.time.LocalDate deliveryDateFrom, java.time.LocalDate deliveryDateTo, Long inventoryTransferOrderId, Boolean inventoryTransferOrderIdIsNull,
                                                                                                  Long materialId, Long sourceFactoryId, Long targetFactoryId) {
        return Specifications.query(MaterialTransfer.class)
            .and(Objects.nonNull(supplierId), (root, q, b) -> b.equal(root.get(MaterialTransfer.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(bulkOrderId), (root, q, b) -> b.equal(root.get(MaterialTransfer.Fields.bulkOrderId), bulkOrderId))
            .and(StringUtils.isNotBlank(bulkOrderNo), (root, q, b) -> {
                var bulkOrderSubquery = q.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(b.equal(bulkOrderRoot.get("id"), root.get(MaterialTransfer.Fields.bulkOrderId)));
                return b.like(bulkOrderSubquery, "%" + bulkOrderNo + "%");
            })
            .and(Objects.nonNull(deliveryDateFrom), (root, q, b) -> b.greaterThanOrEqualTo(root.get(MaterialTransfer.Fields.deliveryDate), deliveryDateFrom))
            .and(Objects.nonNull(deliveryDateTo), (root, q, b) -> b.lessThanOrEqualTo(root.get(MaterialTransfer.Fields.deliveryDate), deliveryDateTo))
            .and(Objects.nonNull(inventoryTransferOrderId), (root, q, b) -> b.equal(root.get(MaterialTransfer.Fields.inventoryTransferOrderId), inventoryTransferOrderId))
            .and(Boolean.TRUE.equals(inventoryTransferOrderIdIsNull), (root, q, b) -> b.isNull(root.get(MaterialTransfer.Fields.inventoryTransferOrderId)))
            .and(Objects.nonNull(materialId), (root, q, b) -> b.equal(root.get(MaterialTransfer.Fields.material).get("id"), materialId))
            .and(Objects.nonNull(sourceFactoryId), (root, q, b) -> b.equal(root.get(MaterialTransfer.Fields.originalFactory).get("id"), sourceFactoryId))
            .and(Objects.nonNull(targetFactoryId), (root, q, b) -> b.equal(root.get(MaterialTransfer.Fields.receiveFactory).get("id"), targetFactoryId))
            .getSpec();
    }

}
