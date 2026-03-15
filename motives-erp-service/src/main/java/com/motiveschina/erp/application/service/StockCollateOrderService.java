package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.StockCollateOrderConverter;
import com.motiveschina.erp.application.model.dto.StockCollateOrderDto;
import com.motiveschina.erp.application.model.dto.StockCollateOrderSaveItemDto;
import com.motiveschina.erp.application.model.query.StockCollateOrderQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrder;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderItem;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderRepository;
import com.motiveschina.erp.domain.inventory.collate.StockCollateOrderStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.application.service.manager.StockManager;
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
public class StockCollateOrderService {

    private final StockCollateOrderRepository stockCollateOrderRepository;
    private final StockCollateOrderConverter stockCollateOrderConverter;
    private final StockManager stockManager;

    @Transactional(readOnly = true)
    public Page<StockCollateOrderDto> query(StockCollateOrderQuery query, Pageable pageable) {
        var spec =  Specifications.query(StockCollateOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) ->
                b.like(root.get(StockCollateOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) ->
                b.equal(root.get(StockCollateOrder.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getPlanStartDateFrom()), (root, q, b) ->
                b.greaterThanOrEqualTo(root.get(StockCollateOrder.Fields.planStartDate), query.getPlanStartDateFrom()))
            .and(Objects.nonNull(query.getPlanStartDateTo()), (root, q, b) ->
                b.lessThanOrEqualTo(root.get(StockCollateOrder.Fields.planStartDate), query.getPlanStartDateTo()))
            .getSpec();
        return stockCollateOrderRepository.findAll(spec, pageable).map(stockCollateOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<StockCollateOrderDto> getById(Long id) {
        return stockCollateOrderConverter.toDto(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public StockCollateOrderDto save(StockCollateOrderDto dto) {
        var order = Optional.ofNullable(dto.getId())
            .map(stockCollateOrderRepository::require)
            .orElseGet(() -> StockCollateOrder.create(
                ServiceUtils.nextNo(DomainConstants.INVENTORY_COLLATE_ORDER),
                dto.getPlanStartDate(), dto.getPlanEndDate()));

        if (order.getStatus() == StockCollateOrderStatus.DRAFT) {
            order.setPlanStartDate(dto.getPlanStartDate());
            order.setPlanEndDate(dto.getPlanEndDate());
            order.setRemark(dto.getRemark());
        }
        var saved = stockCollateOrderRepository.save(order);
        return stockCollateOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = stockCollateOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == StockCollateOrderStatus.DRAFT, "只有草稿状态的盘点单才能删除");
        stockCollateOrderRepository.delete(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public StockCollateOrderDto submit(Long id) {
        var order = stockCollateOrderRepository.require(id);
        order.submit();
        var saved = stockCollateOrderRepository.save(order);
        return stockCollateOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public StockCollateOrderDto completed(Long id) {
        var order = stockCollateOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == StockCollateOrderStatus.ONGOING, "只有盘点中状态的盘点单才能完成");
        stockManager.collateInventory(order);
        order.setStatus(StockCollateOrderStatus.COMPLETED);
        order.setActualEndDate(LocalDate.now());
        var saved = stockCollateOrderRepository.save(order);
        return stockCollateOrderConverter.toDto(saved);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveItems(Long orderId, List<StockCollateOrderSaveItemDto> itemDtos) {
        var order = stockCollateOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == StockCollateOrderStatus.DRAFT || order.getStatus() == StockCollateOrderStatus.REFUSE, "只有草稿或审核拒绝状态才能维护明细");
        if (itemDtos == null) return;
        for (StockCollateOrderSaveItemDto dto : itemDtos) {
            var existing = dto.getItemId() != null ? order.findItem(dto.getItemId()) : Optional.<StockCollateOrderItem>empty();
            if (existing.isPresent()) {
                existing.get().setQuantity(dto.getQuantity());
                if (dto.getStockId() != null) existing.get().setStockId(dto.getStockId());
            } else {
                AssertionUtils.must(dto.getStockId() != null, "新增明细必须选择库存(Stock)");
                var item = order.addItem(dto.getStockId());
                item.setQuantity(dto.getQuantity());
            }
        }
        stockCollateOrderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(Long orderId, List<Long> itemIds) {
        var order = stockCollateOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == StockCollateOrderStatus.DRAFT || order.getStatus() == StockCollateOrderStatus.REFUSE, "只有草稿或审核拒绝状态才能维护明细");
        order.removeItems(itemIds);
        stockCollateOrderRepository.save(order);
    }
}
