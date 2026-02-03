package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.command.UpdateFactoryMaterialRemainMaterialActualCommand;
import com.motiveschina.erp.application.model.query.FactoryMaterialRemainQuery;
import com.motiveschina.erp.application.service.manager.BulkManager;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.application.service.support.FactoryMaterialRemainItemRebuilder;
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
public class FactoryMaterialRemainService {

    private final FactoryMaterialRemainRepository factoryMaterialRemainRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final FactoryMaterialRemainItemRebuilder factoryMaterialRemainItemRebuilder;
    private final InventoryManager inventoryManager;
    private final BulkManager bulkManager;

    @Transactional(readOnly = true)
    public Page<FactoryMaterialRemain> query(FactoryMaterialRemainQuery query, Pageable pageable) {
        var filter = FactoryMaterialRemainFilter.builder()
            .factoryId(query.getFactoryId())
            .customerId(query.getCustomerId())
            .styleNo(query.getStyleNo())
            .status(query.getStatus())
            .build();
        return factoryMaterialRemainRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public Optional<FactoryMaterialRemain> getById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return factoryMaterialRemainRepository.findById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain batchUpdateMaterialActual(Long remainId, List<UpdateFactoryMaterialRemainMaterialActualCommand> commands) {
        var remain = factoryMaterialRemainRepository.require(remainId);
        AssertionUtils.must(remain.getStatus() == FactoryMaterialRemainStatus.PENDING || remain.getStatus() == FactoryMaterialRemainStatus.REVOKED, "核料单状态无效");
        if (CollectionUtils.isEmpty(commands)) {
            return remain;
        }
        for (var command : commands) {
            applyMaterialActual(remain, command);
        }
        return factoryMaterialRemainRepository.save(remain);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain submit(Long remainId) {
        var remain = factoryMaterialRemainRepository.require(remainId);
        AssertionUtils.must(remain.getStatus() == FactoryMaterialRemainStatus.PENDING || remain.getStatus() == FactoryMaterialRemainStatus.REVOKED, "核料单状态无效");
        AssertionUtils.must(!CollectionUtils.isEmpty(remain.getItems()), "核料明细为空，不可提交");
        remain.submit();
        inventoryManager.initiateFactoryMaterialRemain(remain);
        List<ProductionSchedule> updateSchedules = new ArrayList<>();
        remain.getRemainders().forEach(remainder -> {
            var schedule = remainder.getProductionSchedule();
            schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.EFFECTIVE);
            updateSchedules.add(schedule);
        });
        productionScheduleRepository.saveAll(updateSchedules);
//        inventoryManager.forwardFactoryMaterial(remain);
        var savedRemain = factoryMaterialRemainRepository.save(remain);
        // 检查关联的出运单是否所有核料单都已提交
        bulkManager.updateBulkShipmentMaterialRemainStatus(savedRemain.getBulkShipmentId());
        return savedRemain;
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain revoke(Long remainId) {
        var remain = factoryMaterialRemainRepository.require(remainId);
        remain.revoke();
        inventoryManager.cancelFactoryMaterialRemain(remain);
        List<ProductionSchedule> updateSchedules = new ArrayList<>();
        remain.getRemainders().forEach(remainder -> {
            var schedule = remainder.getProductionSchedule();
            schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.DRAFT);
            updateSchedules.add(schedule);
        });
        productionScheduleRepository.saveAll(updateSchedules);
        var savedRemain = factoryMaterialRemainRepository.save(remain);
        bulkManager.onMaterialRemainRevoked(savedRemain.getBulkShipmentId());
        return savedRemain;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var remain = factoryMaterialRemainRepository.require(id);
        AssertionUtils.must(remain.getStatus() == FactoryMaterialRemainStatus.PENDING || remain.getStatus() == FactoryMaterialRemainStatus.REVOKED, "只有待处理或已撤销状态的核料单可以删除");
        var schedules = CollectionUtils.emptyIfNull(remain.getRemainders()).stream()
            .map(FactoryMaterialRemainder::getProductionSchedule)
            .filter(Objects::nonNull)
            .toList();
        if (!schedules.isEmpty()) {
            schedules.forEach(s -> s.withMaterialRemainderStatus(ProductionScheduleMaterialRemainStatus.PENDING));
            productionScheduleRepository.saveAll(schedules);
        }
        factoryMaterialRemainRepository.delete(remain);
        bulkManager.onMaterialRemainDeleted(remain.getBulkShipmentId());
    }

    private void applyMaterialActual(FactoryMaterialRemain remain, UpdateFactoryMaterialRemainMaterialActualCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        AssertionUtils.must(command.getMaterialId() != null, "物料不能为空");
        var materialId = command.getMaterialId();

        var items = CollectionUtils.emptyIfNull(remain.getItems()).stream()
            .filter(i -> i.getMaterial() != null && Objects.equals(i.getMaterial().getId(), materialId))
            .sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId))
            .toList();
        if (items.isEmpty()) {
            factoryMaterialRemainItemRebuilder.rebuildItems(remain);
            items = CollectionUtils.emptyIfNull(remain.getItems()).stream()
                .filter(i -> i.getMaterial() != null && Objects.equals(i.getMaterial().getId(), materialId))
                .sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId))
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

