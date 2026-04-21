package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialTransferScheduleConverter;
import com.motiveschina.erp.application.converter.StockTransferOrderConverter;
import com.motiveschina.erp.application.model.command.StockTransferOrderConfirmCommand;
import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.dto.StockTransferOrderDto;
import com.motiveschina.erp.application.model.query.StockTransferOrderQuery;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrder;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrderRepository;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrderStatus;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleStatus;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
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
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockTransferOrderService {

    private final StockTransferOrderRepository stockTransferOrderRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final FactoryRepository factoryRepository;
    private final StockTransferOrderConverter stockTransferOrderConverter;
    private final MaterialTransferScheduleConverter materialTransferScheduleConverter;
    private final StockManager stockManager;

    @Transactional(readOnly = true)
    public Page<StockTransferOrderDto> query(StockTransferOrderQuery query, Pageable pageable) {
        var spec = Specifications.query(StockTransferOrder.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(StockTransferOrder.Fields.no).as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(StockTransferOrder.Fields.status), query.getStatus()))
            .getSpec();
        return stockTransferOrderRepository.findAll(spec, pageable).map(stockTransferOrderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<StockTransferOrderDto> getById(Long id) {
        return stockTransferOrderRepository.findById(id).map(stockTransferOrderConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public StockTransferOrderDto save(StockTransferOrderDto dto) {
        if (dto.getId() == null) {
            AssertionUtils.must(dto.getOriginalFactoryId() != null, "创建调拨单时调出工厂必填");
            AssertionUtils.must(dto.getReceiveFactoryId() != null, "创建调拨单时调入工厂必填");
        }
        StockTransferOrder order = Optional.ofNullable(dto.getId())
            .map(stockTransferOrderRepository::require)
            .orElseGet(() -> stockTransferOrderRepository.save(StockTransferOrder.create(ServiceUtils.nextNo(DomainConstants.BIZ_STOCK_TRANSFER_ORDER))));
        order.setRemark(dto.getRemark());
        order.setOriginalFactory(dto.getOriginalFactoryId() != null ? factoryRepository.require(dto.getOriginalFactoryId()) : null);
        order.setReceiveFactory(dto.getReceiveFactoryId() != null ? factoryRepository.require(dto.getReceiveFactoryId()) : null);
        return stockTransferOrderConverter.toDto(stockTransferOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var order = stockTransferOrderRepository.require(id);
        AssertionUtils.must(order.getStatus() == StockTransferOrderStatus.DRAFT || order.getStatus() == StockTransferOrderStatus.REVOKED,
            "只有草稿或已撤销状态的调拨单才能删除");
        var schedules = materialTransferScheduleRepository.findByStockTransferOrder_Id(order.getId());
        schedules.forEach(s -> s.setStockTransferOrder(null));
        materialTransferScheduleRepository.saveAll(schedules);
        stockTransferOrderRepository.delete(order);
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferScheduleDto> listSchedules(Long orderId) {
        var order = stockTransferOrderRepository.require(orderId);
        var schedules = materialTransferScheduleRepository.findByStockTransferOrder_Id(order.getId());
        return schedules.stream().map(materialTransferScheduleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferScheduleDto> queryAvailableSchedules(Long orderId) {
        var order = stockTransferOrderRepository.require(orderId);
        AssertionUtils.must(order.getOriginalFactory() != null && order.getReceiveFactory() != null, "请先设置调拨单的调出工厂和调入工厂");
        var schedules = materialTransferScheduleRepository.findByStockTransferOrderIsNullAndOriginalFactory_IdAndReceiveFactory_Id(
            order.getOriginalFactory().getId(), order.getReceiveFactory().getId());
        return schedules.stream().map(materialTransferScheduleConverter::toDto).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public StockTransferOrderDto addItemsFromSchedules(Long orderId, List<Long> scheduleIds) {
        var order = stockTransferOrderRepository.require(orderId);
        AssertionUtils.must(order.getOriginalFactory() != null && order.getReceiveFactory() != null, "请先设置调拨单的调出工厂和调入工厂");
        var schedules = materialTransferScheduleRepository.findAllById(scheduleIds);
        Long orderOutId = order.getOriginalFactory().getId();
        Long orderInId = order.getReceiveFactory().getId();
        for (var s : schedules) {
            AssertionUtils.must(s.getOriginalFactory() != null && s.getOriginalFactory().getId().equals(orderOutId), "调拨计划的调出工厂必须与调拨单一致");
            AssertionUtils.must(s.getReceiveFactory() != null && s.getReceiveFactory().getId().equals(orderInId), "调拨计划的调入工厂必须与调拨单一致");
        }
        schedules.forEach(s -> {
            s.setStockTransferOrder(order);
            s.setTransferStatus(MaterialTransferScheduleStatus.ORDER_DRAFT);
        });
        materialTransferScheduleRepository.saveAll(schedules);
        return stockTransferOrderConverter.toDto(stockTransferOrderRepository.save(order));
    }

    @Transactional(rollbackFor = Exception.class)
    public StockTransferOrderDto removeItem(Long orderId, Long scheduleId) {
        var order = stockTransferOrderRepository.require(orderId);
        var schedule = materialTransferScheduleRepository.require(scheduleId);
        AssertionUtils.must(schedule.getStockTransferOrder() != null && schedule.getStockTransferOrder().getId().equals(orderId), "该调拨计划不属于本调拨单");
        schedule.setStockTransferOrder(null);
        schedule.setTransferStatus(MaterialTransferScheduleStatus.ORDER_PENDING);
        materialTransferScheduleRepository.save(schedule);
        return stockTransferOrderConverter.toDto(order);
    }

    /**
     * 提交调拨单：关联产线物料需求、扣减源库存、置为生效
     * 场景：调拨单确认时执行
     * 流程：校验状态 → 关联产线物料需求 → 执行出入库 → 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public StockTransferOrderDto confirm(Long orderId, StockTransferOrderConfirmCommand command) {
        var order = stockTransferOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == StockTransferOrderStatus.DRAFT || order.getStatus() == StockTransferOrderStatus.REVOKED, "只有草稿或已撤销状态的调拨单才能提交");
        var schedules = materialTransferScheduleRepository.findByStockTransferOrder_Id(orderId);
        AssertionUtils.must(!schedules.isEmpty(), "请先添加调拨明细再提交");

        AssertionUtils.must(command != null && command.getScheduleAllocations() != null && !command.getScheduleAllocations().isEmpty(), "调拨单确认必须指定产线物料需求");

        var scheduleMap = schedules.stream()
            .collect(Collectors.toMap(MaterialTransferSchedule::getId, Function.identity()));

        for (var allocation : command.getScheduleAllocations()) {
            AssertionUtils.must(allocation.getScheduleId() != null && allocation.getProductionMaterialRequestId() != null, "产线物料需求分配信息不完整");
            var schedule = scheduleMap.get(allocation.getScheduleId());
            AssertionUtils.must(schedule != null, "调拨计划不存在：scheduleId=" + allocation.getScheduleId());
            var pmr = productionMaterialRequestRepository.findById(allocation.getProductionMaterialRequestId()).orElse(null);
            AssertionUtils.must(pmr != null, "产线物料需求不存在：pmrId=" + allocation.getProductionMaterialRequestId());
            schedule.setProductionMaterialRequest(pmr);
        }

        materialTransferScheduleRepository.saveAll(schedules);

        stockManager.confirmStockTransferOrder(order);

        schedules.forEach(s -> s.setTransferStatus(MaterialTransferScheduleStatus.ORDER_EFFECTIVE));
        materialTransferScheduleRepository.saveAll(schedules);

        order.setStatus(StockTransferOrderStatus.EFFECTIVE);
        stockTransferOrderRepository.save(order);

        return stockTransferOrderConverter.toDto(order);
    }

    /**
     * 撤销调拨单：回滚库存、回滚产线物料需求、置为已撤销
     * 场景：调拨单撤销时执行
     * 流程：回滚出入库和产线物料需求 → 更新状态
     */
    @Transactional(rollbackFor = Exception.class)
    public StockTransferOrderDto revoke(Long orderId) {
        var order = stockTransferOrderRepository.require(orderId);
        AssertionUtils.must(order.getStatus() == StockTransferOrderStatus.EFFECTIVE, "只有生效状态的调拨单才能撤销");

        stockManager.cancelStockTransferOrder(order);

        order.setStatus(StockTransferOrderStatus.REVOKED);
        stockTransferOrderRepository.save(order);
        return stockTransferOrderConverter.toDto(order);
    }
}
