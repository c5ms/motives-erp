package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.UpdateProductionStockOrderMaterialActualCommand;
import com.motiveschina.erp.application.model.query.ProductionStockOrderQuery;
import com.motiveschina.erp.application.service.manager.BulkManager;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.ProductionStockOrderItemRebuilder;
import com.motiveschina.erp.domain.production.material.*;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleMaterialRemainStatus;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductionStockOrderService {

    private final ProductionStockOrderRepository productionStockOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionStockOrderItemRebuilder productionStockOrderItemRebuilder;
    private final InventoryManager inventoryManager;
    private final BulkManager bulkManager;

    @Transactional(readOnly = true)
    public Page<ProductionStockOrder> query(ProductionStockOrderQuery query, Pageable pageable) {
        var filter = ProductionStockOrderFilter.builder()
            .factoryId(query.getFactoryId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .status(query.getStatus())
            .build();
        return productionStockOrderRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionStockOrder> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return productionStockOrderRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionStockOrder batchUpdateMaterialActual(Long remainId, List<UpdateProductionStockOrderMaterialActualCommand> commands) {
        var remain = productionStockOrderRepository.require(remainId);
        AssertionUtils.must(remain.getStatus() == ProductionStockOrderStatus.PENDING || remain.getStatus() == ProductionStockOrderStatus.REVOKED, "核料单状态无效");
        if (CollectionUtils.isEmpty(commands)) {
            return remain;
        }
        for (var command : commands) {
            applyMaterialActual(remain, command);
        }
        return productionStockOrderRepository.save(remain);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionStockOrder submit(Long remainId) {
        var remain = productionStockOrderRepository.require(remainId);
        AssertionUtils.must(remain.getStatus() == ProductionStockOrderStatus.PENDING || remain.getStatus() == ProductionStockOrderStatus.REVOKED, "核料单状态无效");
        AssertionUtils.must(!CollectionUtils.isEmpty(remain.getItems()), "核料明细为空，不可提交");
        remain.submit();
        inventoryManager.initiateProductionStockOrder(remain);
        List<ProductionSchedule> updateSchedules = new ArrayList<>();
        remain.getRemainders().forEach(remainder -> {
            var schedule = remainder.getProductionSchedule();
            schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.EFFECTIVE);
            updateSchedules.add(schedule);
        });
        productionScheduleRepository.saveAll(updateSchedules);
//        inventoryManager.forwardFactoryMaterial(remain);
        var savedRemain = productionStockOrderRepository.save(remain);
        // 检查关联的出运单是否所有核料单都已提交
        bulkManager.updateBulkShipmentMaterialRemainStatus(savedRemain.getBulkShipmentId());
        return savedRemain;
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionStockOrder revoke(Long remainId) {
        var remain = productionStockOrderRepository.require(remainId);
        remain.revoke();
        inventoryManager.cancelProductionStockOrder(remain);
        List<ProductionSchedule> updateSchedules = new ArrayList<>();
        remain.getRemainders().forEach(remainder -> {
            var schedule = remainder.getProductionSchedule();
            schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.DRAFT);
            updateSchedules.add(schedule);
        });
        productionScheduleRepository.saveAll(updateSchedules);
        var savedRemain = productionStockOrderRepository.save(remain);
        bulkManager.onMaterialRemainRevoked(savedRemain.getBulkShipmentId());
        return savedRemain;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var remain = productionStockOrderRepository.require(id);
        AssertionUtils.must(remain.getStatus() == ProductionStockOrderStatus.PENDING || remain.getStatus() == ProductionStockOrderStatus.REVOKED, "只有待处理或已撤销状态的核料单可以删除");
        var schedules = CollectionUtils.emptyIfNull(remain.getRemainders()).stream()
            .map(ProductionStockOrderRemainder::getProductionSchedule)
            .filter(Objects::nonNull)
            .toList();
        if (!schedules.isEmpty()) {
            schedules.forEach(s -> s.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.PENDING));
            productionScheduleRepository.saveAll(schedules);
        }
        productionStockOrderRepository.delete(remain);
        bulkManager.onMaterialRemainDeleted(remain.getBulkShipmentId());
    }

    private void applyMaterialActual(ProductionStockOrder remain, UpdateProductionStockOrderMaterialActualCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        AssertionUtils.must(command.getMaterialId() != null, "物料不能为空");
        var materialId = command.getMaterialId();

        var items = CollectionUtils.emptyIfNull(remain.getItems()).stream()
            .filter(i -> i.getMaterial() != null && Objects.equals(i.getMaterial().getId(), materialId))
            .sorted(Comparator.comparing(ProductionStockOrderItem::getInventoryId))
            .toList();
        if (items.isEmpty()) {
            productionStockOrderItemRebuilder.rebuildItems(remain);
            items = CollectionUtils.emptyIfNull(remain.getItems()).stream()
                .filter(i -> i.getMaterial() != null && Objects.equals(i.getMaterial().getId(), materialId))
                .sorted(Comparator.comparing(ProductionStockOrderItem::getInventoryId))
                .toList();
        }
        AssertionUtils.must(!items.isEmpty(), "该物料没有核料明细");

        var rate = items.get(0).getMaterial() != null ? items.get(0).getMaterial().getConversionRate() : null;
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            rate = BigDecimal.ONE;
        }

        BigDecimal totalActualBase;
        if (command.getActualBaseUnitQty() != null) {
            totalActualBase = command.getActualBaseUnitQty();
        } else if (command.getActualPurchaseUnitQty() != null) {
            totalActualBase = command.getActualPurchaseUnitQty().multiply(rate);
        } else {
            totalActualBase = BigDecimal.ZERO;
        }
        AssertionUtils.must(totalActualBase.compareTo(BigDecimal.ZERO) >= 0, "实际库存数量不能为负数");

        var totalReceive = items.stream()
            .map(i -> i.getReceiveQty() != null ? i.getReceiveQty() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        AssertionUtils.must(totalActualBase.compareTo(totalReceive) <= 0, "实际库存数量不能大于当前库存数量");

        var remainingActual = totalActualBase;
        for (int i = items.size() - 1; i >= 0; i--) {
            var item = items.get(i);
            var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;
            var itemActual = remainingActual.compareTo(BigDecimal.ZERO) > 0
                ? (receiveQty.compareTo(remainingActual) <= 0 ? receiveQty : remainingActual)
                : BigDecimal.ZERO;
            item.updateActualBaseUnitQty(itemActual, rate);
            item.updateDescriptions(command.getBusinessDescription(), command.getFactoryDescription());
            remainingActual = remainingActual.subtract(itemActual);
        }
    }
}

