package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InventoryCollateOrderConverter;
import com.motiveschina.erp.application.model.dto.InventoryCollateOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryCollateOrderSaveItemDto;
import com.motiveschina.erp.application.model.query.InventoryCollateOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.inventory.*;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryCollateOrderService {

    private final InventoryCollateOrderRepository inventoryCollateOrderRepository;
    private final InventoryCollateOrderConverter inventoryCollateOrderConverter;
    private final InventoryManager inventoryManager;

    @Transactional(readOnly = true)
    public Page<InventoryCollateOrderDto> query(InventoryCollateOrderQuery query, Pageable pageable) {
        var spec =  Specifications.query(InventoryCollateOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) ->
                b.like(root.get(InventoryCollateOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) ->
                b.equal(root.get(InventoryCollateOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getPlanStartDateFrom()), (root, q, b) ->
                b.greaterThanOrEqualTo(root.get(InventoryCollateOrder.Fields.planStartDate), query.getPlanStartDateFrom()))
            .and(Objects.nonNull(query.getPlanStartDateTo()), (root, q, b) ->
                b.lessThanOrEqualTo(root.get(InventoryCollateOrder.Fields.planStartDate), query.getPlanStartDateTo()))
            .getSpec();
        return inventoryCollateOrderRepository.findAll(spec, pageable).map(inventoryCollateOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<InventoryCollateOrderDto> getById(Long id) {
        return inventoryCollateOrderConverter.toDto(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryCollateOrderDto save(InventoryCollateOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(inventoryCollateOrderRepository::require)
            .orElseGet(() -> InventoryCollateOrder.create(
                ServiceUtils.nextNo(DomainConstants.INVENTORY_COLLATE_ORDER),
                dto.getPlanStartDate(), dto.getPlanEndDate()));

        if (order.getStatus() == InventoryCollateOrderStatus.DRAFT) {
            order.setPlanStartDate(dto.getPlanStartDate());
            order.setPlanEndDate(dto.getPlanEndDate());
            order.setRemark(dto.getRemark());
        }
        var saved = inventoryCollateOrderRepository.save(order);
        return inventoryCollateOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = inventoryCollateOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == InventoryCollateOrderStatus.DRAFT, "只有草稿状态的盘点单才能删除");
        inventoryCollateOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryCollateOrderDto submit(Long id) {
        var order = inventoryCollateOrderRepository.require(id);
        order.submit();
        var saved = inventoryCollateOrderRepository.save(order);
        return inventoryCollateOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public InventoryCollateOrderDto completed(Long id) {
        var order = inventoryCollateOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == InventoryCollateOrderStatus.ONGOING, "只有盘点中状态的盘点单才能完成");
        inventoryManager.collateInventory(order);
        order.setStatus(InventoryCollateOrderStatus.COMPLETED);
        order.setActualEndDate(LocalDate.now());
        var saved = inventoryCollateOrderRepository.save(order);
        return inventoryCollateOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveItems(Long orderId, List<InventoryCollateOrderSaveItemDto> itemDtos) {
        var order = inventoryCollateOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == InventoryCollateOrderStatus.DRAFT || order.getStatus() == InventoryCollateOrderStatus.REFUSE, "只有草稿或审核拒绝状态才能维护明细");
        if (itemDtos == null) return;
        for (InventoryCollateOrderSaveItemDto dto : itemDtos) {
            var existing = dto.getItemId() != null ? order.findItem(dto.getItemId()) : Optional.<InventoryCollateOrderItem>empty();
            if (existing.isPresent()) {
                existing.get().setQuantity(dto.getQuantity());
            } else {
                var item = order.addItem(dto.getInventoryId());
                item.setQuantity(dto.getQuantity());
            }
        }
        inventoryCollateOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var order = inventoryCollateOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == InventoryCollateOrderStatus.DRAFT || order.getStatus() == InventoryCollateOrderStatus.REFUSE, "只有草稿或审核拒绝状态才能维护明细");
        order.removeItems(itemIds);
        inventoryCollateOrderRepository.save(order);
    }
}
