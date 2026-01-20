package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryMaterialRemainDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialRemainQuery;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryRepository;
import com.motiveschina.erp.domain.inventory.InventoryStatus;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderFilter;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.material.*;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleMaterialRemainderStatus;
import com.motiveschina.erp.domain.production.plan.ProductionSchedule;
import com.motiveschina.erp.domain.production.plan.ProductionScheduleRepository;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlan;
import com.motiveschina.erp.domain.purchase.plan.MaterialPlanRepository;
import com.motiveschina.erp.application.model.command.UpdateFactoryMaterialRemainMaterialActualCommand;
import com.motiveschina.erp.application.service.manager.InventoryManager;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FactoryMaterialRemainService {

    private final FactoryMaterialRemainRepository factoryMaterialRemainRepository;
    private final FactoryRepository factoryRepository;
    private final CustomerRepository customerRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final InventoryRepository inventoryRepository;
    private final MaterialPlanRepository materialPlanRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final InventoryManager inventoryManager;

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain create(FactoryMaterialRemainDto dto) {
        var factory = factoryRepository.require(dto.getFactoryId());
        var customer = customerRepository.require(dto.getCustomerId());
        var remain = FactoryMaterialRemain.create(factory, customer, dto.getStyleNo()).withRemark(dto.getRemark());
        return factoryMaterialRemainRepository.save(remain);
    }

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

    @Transactional(readOnly = true)
    public List<ProductionSchedule> listAvailableSchedules(Long remainId) {
        var remainOpt = getById(remainId);
        if (remainOpt.isEmpty()) {
            return List.of();
        }
        var remain = remainOpt.get();

        var bulkOrderFilter = BulkOrderFilter.builder()
            .styleNo(remain.getStyleNo())
            .customerId(remain.getCustomer() != null ? remain.getCustomer().getId() : null)
            .build();
        var orders = bulkOrderRepository.query(bulkOrderFilter);
        var bulkOrderIds = orders.stream().map(BulkOrder::getId).filter(Objects::nonNull).toList();
        if (bulkOrderIds.isEmpty() || remain.getFactory() == null) {
            return List.of();
        }

        var excludeIds = CollectionUtils.emptyIfNull(remain.getRemainders()).stream()
            .map(FactoryMaterialRemainder::getProductionSchedule)
            .filter(Objects::nonNull)
            .map(ProductionSchedule::getId)
            .filter(Objects::nonNull)
            .toList();

        return productionScheduleRepository.findAvailableForRemain(
            bulkOrderIds,
            remain.getFactory().getId(),
            ProductionScheduleMaterialRemainderStatus.PENDING,
            excludeIds.isEmpty() ? null : excludeIds
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain addProductionSchedules(Long remainId, List<Long> scheduleIds) {
        var remain = factoryMaterialRemainRepository.require(remainId);
        AssertionUtils.must(remain.getStatus() == FactoryMaterialRemainStatus.PENDING, "核料单已提交，不可操作");
        if (CollectionUtils.isEmpty(scheduleIds)) {
            return remain;
        }
        for (Long scheduleId : scheduleIds) {
            if (scheduleId == null) {
                continue;
            }
            if (remain.hasProductionSchedule(scheduleId)) {
                continue;
            }
            var schedule = productionScheduleRepository.require(scheduleId);
            AssertionUtils.must(schedule.isCompleted(), "排产未完成，不可添加");
            AssertionUtils.must(schedule.getMaterialRemainderStatus() == ProductionScheduleMaterialRemainderStatus.PENDING, "排产已核料或核料中，不可添加");
            AssertionUtils.must(Objects.equals(schedule.getFactory().getId(), remain.getFactory().getId()), "排产工厂不匹配，不可添加");
            AssertionUtils.must(Objects.equals(schedule.getCustomer().getId(), remain.getCustomer().getId()), "排产客户不匹配，不可添加");
            remain.addProductionSchedule(schedule);
            schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainderStatus.DRAFT);
            productionScheduleRepository.save(schedule);
        }
        rebuildItems(remain);
        return factoryMaterialRemainRepository.save(remain);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain removeProductionSchedules(Long remainId, List<Long> scheduleIds) {
        var remain = factoryMaterialRemainRepository.require(remainId);
        AssertionUtils.must(remain.getStatus() == FactoryMaterialRemainStatus.PENDING, "核料单已提交，不可操作");
        if (CollectionUtils.isEmpty(scheduleIds) || CollectionUtils.isEmpty(remain.getRemainders())) {
            return remain;
        }

        var removeIds = scheduleIds.stream().filter(Objects::nonNull).toList();
        if (removeIds.isEmpty()) {
            return remain;
        }

        var removedAny = false;
        var remainders = new ArrayList<>(CollectionUtils.emptyIfNull(remain.getRemainders()));
        for (var it = remainders.iterator(); it.hasNext(); ) {
            var r = it.next();
            var schedule = r != null ? r.getProductionSchedule() : null;
            if (schedule == null || schedule.getId() == null) {
                continue;
            }
            if (!removeIds.contains(schedule.getId())) {
                continue;
            }
            schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainderStatus.PENDING);
            productionScheduleRepository.save(schedule);
            it.remove();
            removedAny = true;
        }
        if (!removedAny) {
            return remain;
        }

        remain.getRemainders().clear();
        remain.getRemainders().addAll(remainders);
        rebuildItems(remain);
        return factoryMaterialRemainRepository.save(remain);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain updateMaterialActual(Long remainId, UpdateFactoryMaterialRemainMaterialActualCommand command) {
        var remain = factoryMaterialRemainRepository.require(remainId);
        applyMaterialActual(remain, command);
        return factoryMaterialRemainRepository.save(remain);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryMaterialRemain batchUpdateMaterialActual(Long remainId, List<UpdateFactoryMaterialRemainMaterialActualCommand> commands) {
        var remain = factoryMaterialRemainRepository.require(remainId);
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
        AssertionUtils.must(remain.getStatus() == FactoryMaterialRemainStatus.PENDING, "核料单已提交");
        AssertionUtils.must(!CollectionUtils.isEmpty(remain.getItems()), "核料明细为空，不可提交");
        AssertionUtils.must(remain.getItems().stream().allMatch(i -> i.getActualBaseUnitQty() != null), "存在未录入实际库存数量的明细，不可提交");

        inventoryManager.initiateFactoryMaterialRemain(List.of(remain));
        remain.submit();

        for (var r : CollectionUtils.emptyIfNull(remain.getRemainders())) {
            r.complete();
            var schedule = r.getProductionSchedule();
            if (schedule != null) {
                schedule.withMaterialRemainderStatus(ProductionScheduleMaterialRemainderStatus.EFFECTIVE);
                productionScheduleRepository.save(schedule);
            }
        }
        return factoryMaterialRemainRepository.save(remain);
    }

    private void rebuildItems(FactoryMaterialRemain remain) {
        var existingByInventoryId = CollectionUtils.emptyIfNull(remain.getItems()).stream()
            .filter(i -> i.getInventoryId() != null)
            .collect(java.util.stream.Collectors.toMap(FactoryMaterialRemainderItem::getInventoryId, i -> i, (a, b) -> a));

        var schedules = CollectionUtils.emptyIfNull(remain.getRemainders()).stream()
            .map(FactoryMaterialRemainder::getProductionSchedule)
            .filter(Objects::nonNull)
            .toList();
        if (schedules.isEmpty()) {
            remain.resetItems(Collections.emptyList());
            return;
        }

        var inventories = new ArrayList<com.motiveschina.erp.domain.inventory.Inventory>();
        for (var schedule : schedules) {
            inventories.addAll(inventoryRepository.findBulkMaterial(schedule.getBulkOrderId(), remain.getFactory().getId(), InventoryStatus.NORMAL));
        }
        if (inventories.isEmpty()) {
            remain.resetItems(Collections.emptyList());
            return;
        }

        var itemMap = new HashMap<Long, FactoryMaterialRemainderItem>();
        for (var inv : inventories) {
            if (inv == null || inv.getId() == null || inv.getUnit() == null || inv.getUnit().getMaterial() == null) {
                continue;
            }
            var existed = existingByInventoryId.get(inv.getId());
            if (existed != null) {
                existed.updateReceiveQty(inv.getQuantity().getTotalQty());
                itemMap.put(inv.getId(), existed);
                continue;
            }
            itemMap.put(inv.getId(), FactoryMaterialRemainderItem.create(remain, inv));
        }

        var items = itemMap.values().stream().sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId)).toList();

        var totalConsumeByMaterialId = new HashMap<Long, BigDecimal>();
        for (var schedule : schedules) {
            var qty = BigDecimal.valueOf(schedule.getQuantity() != null ? schedule.getQuantity() : 0);
            var plans = materialPlanRepository.findByBulkOrderId(schedule.getBulkOrderId());
            if (plans == null || plans.isEmpty()) {
                continue;
            }
            for (MaterialPlan plan : plans) {
                if (plan.getMaterial() == null || plan.getMaterial().getId() == null) {
                    continue;
                }
                var materialId = plan.getMaterial().getId();
                var consumption = plan.getItems() != null && !plan.getItems().isEmpty() && plan.getItems().get(0).getMaterialConsumption() != null
                    ? plan.getItems().get(0).getMaterialConsumption()
                    : BigDecimal.ZERO;
                var consume = qty.multiply(consumption);
                totalConsumeByMaterialId.merge(materialId, consume, BigDecimal::add);
            }
        }

        var itemsByMaterialId = items.stream().collect(Collectors.groupingBy(i -> i.getMaterial().getId()));
        for (var entry : itemsByMaterialId.entrySet()) {
            var materialId = entry.getKey();
            var materialItems = entry.getValue().stream().sorted(Comparator.comparing(FactoryMaterialRemainderItem::getInventoryId)).toList();
            var remainingConsume = totalConsumeByMaterialId.getOrDefault(materialId, BigDecimal.ZERO);
            for (var item : materialItems) {
                var receiveQty = item.getReceiveQty() != null ? item.getReceiveQty() : BigDecimal.ZERO;
                var consumeQty = remainingConsume.compareTo(BigDecimal.ZERO) > 0
                    ? (receiveQty.compareTo(remainingConsume) <= 0 ? receiveQty : remainingConsume)
                    : BigDecimal.ZERO;
                item.updateConsumeQty(consumeQty);
                remainingConsume = remainingConsume.subtract(consumeQty);
            }
        }

        remain.resetItems(items);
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
            rebuildItems(remain);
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

