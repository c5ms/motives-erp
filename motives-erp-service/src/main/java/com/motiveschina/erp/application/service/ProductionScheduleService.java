package com.motiveschina.erp.application.service;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.converter.ProductionMaterialRequestConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleItemDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.domain.bulk.order.BulkOrderItemRepository;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.customs.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.material.receive.MaterialBatchRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductionScheduleService {

    private final FactoryRepository factoryRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final ProductionMaterialRequestConverter productionMaterialRequestConverter;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final BulkOrderItemRepository bulkOrderItemRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;
    private final ProductionManager productionManager;
    private final ProductionReportRepository productionReportRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final MaterialBatchRepository materialBatchRepository;

    @Transactional(readOnly = true)
    public Page<ProductionScheduleDto> query(ProductionScheduleQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionSchedule.class)
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getCustomerId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.customer).get("id"), query.getCustomerId()))
            .and(Objects.nonNull(query.getStyleId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.style).get("id"), query.getStyleId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.bulkOrder).get("id"), query.getBulkOrderId()))
            .and(StrUtil.isNotBlank(query.getBulkOrderNo()), (root, q, b) -> b.like(root.get(ProductionSchedule.Fields.bulkOrder).get("no").as(String.class), "%" + query.getBulkOrderNo() + "%"))
            .and(StrUtil.isNotBlank(query.getPo()), (root, q, b) -> b.like(root.get(ProductionSchedule.Fields.bulkOrder).get("po"), "%" + query.getPo() + "%"))
            .and(Objects.nonNull(query.getContractId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.contract).get("id"), query.getContractId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.status), query.getStatus()))
            .and(Objects.nonNull(query.getRegion()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.region), query.getRegion()))
            .getSpec();
        var page = productionScheduleRepository.findAll(spec, pageable);
        return page.map(productionScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(ProductionScheduleDto dto) {
        AssertionUtils.must(dto.getId() != null, "排产 ID 不能为空");

        var schedule = productionScheduleRepository.require(dto.getId());
        AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.DRAFT,
            "只有草稿状态的排产可以编辑");
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING,
            "该排产已进入核料流程，不允许修改");

        var factory = factoryRepository.require(dto.getFactoryId());
        schedule.setFactory(factory);
        schedule.setRegion(factory.getIsOversea() ? Region.OVERSEAS : Region.DOMESTIC);
        schedule.setDeliveryDate(dto.getDeliveryDate());
        schedule.setUnitPrice(dto.getUnitPrice());
        schedule.setCurrency(dto.getCurrency());
        schedule.setEmlHead(Optional.ofNullable(dto.getEmlHeadId()).map(sasNptsEmlHeadRepository::require).orElse(null));

        var itemDtos = dto.getItems();
        if (itemDtos != null) {
            if (itemDtos.isEmpty()) {
                productionMaterialRequestRepository.deleteByProductionSchedule_Id(schedule.getId());
                schedule.getItems().clear();
            } else {
                var orderId = Optional.ofNullable(schedule.getBulkOrder())
                    .orElseThrow(() -> new IllegalArgumentException("排产未关联订单"))
                    .getId();

                Set<Long> dtoBulkOrderItemIds = itemDtos.stream()
                    .map(ProductionScheduleItemDto::getBulkOrderItemId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

                schedule.getItems().stream()
                    .filter(item -> item.getBulkOrderItem() != null && !dtoBulkOrderItemIds.contains(item.getBulkOrderItem().getId()))
                    .toList()
                    .forEach(item -> {
                        productionMaterialRequestRepository.deleteItemsByProductionScheduleItemId(item.getId());
                        schedule.getItems().remove(item);
                    });

                for (var itemDto : itemDtos) {
                    var orderItem = bulkOrderItemRepository.require(itemDto.getBulkOrderItemId());
                    AssertionUtils.must(Objects.equals(orderItem.getBulkOrder().getId(), orderId), "订单明细不属于该排产订单");

                    var existingItem = schedule.findItemByBulkOrderItemId(itemDto.getBulkOrderItemId());
                    if (existingItem.isPresent()) {
                        existingItem.get().setScheduleQty(itemDto.getScheduleQty() != null ? itemDto.getScheduleQty() : 0);
                    } else {
                        var newItem = new ProductionScheduleItem();
                        newItem.setProductionSchedule(schedule);
                        newItem.setBulkOrderItem(orderItem);
                        newItem.setScheduleQty(itemDto.getScheduleQty() != null ? itemDto.getScheduleQty() : 0);
                        schedule.addItem(newItem);
                    }
                }
            }
        }

        schedule.tidy();
        productionScheduleRepository.save(schedule);

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder != null) {
            bulkOrder.setProductionStatus(CompleteStatus.COMPLETED);
            bulkOrderRepository.save(bulkOrder);
            productionManager.syncOrderScheduleProgress(bulkOrder);
        }

        return productionScheduleConverter.toDto(schedule);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionScheduleDto> getById(Long id) {
        return productionScheduleRepository.findById(id).map(productionScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto updateScheduleProductionInfo(Long id, UpdateScheduleProductionInfoCommand command) {
        var schedule = productionScheduleRepository.require(id);
        schedule.setActualCuttingDate(command.getActualCuttingDate());
        schedule.setMaterialReadyDate(command.getMaterialReadyDate());
        schedule.setMaterialReleaseDate(command.getMaterialReleaseDate());
        schedule.setProductionStartDate(command.getProductionStartDate());
        schedule.setFirstWeekCapacity(command.getFirstWeekCapacity());
        schedule.setSecondWeekCapacity(command.getSecondWeekCapacity());
        productionScheduleRepository.save(schedule);
        return productionScheduleConverter.toDto(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto cancelSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);

        // 校验物料需求是否被采购收货单引用
        var materialRequests = productionMaterialRequestRepository.findByProductionSchedule_Id(schedule.getId());
        for (var request : materialRequests) {
            AssertionUtils.must(!materialBatchRepository.existsByProductionMaterialRequestId(request.getId()), "物料需求已被采购收货单引用，不允许取消排产。请先处理采购收货单");
        }

        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已进入核料流程，不允许取消");

        productionMaterialRequestRepository.deleteByProductionSchedule_Id(schedule.getId());

        schedule.setFactory(null);
        schedule.setDeliveryDate(null);
        schedule.setUnitPrice(null);
        schedule.setCurrency(null);
        schedule.getItems().clear();
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder != null) {
            bulkOrder.setProductionStatus(CompleteStatus.PENDING);
            bulkOrderRepository.save(bulkOrder);
        }

        return productionScheduleConverter.toDto(schedule);
    }

    /**
     * 删除排产
     *
     * 业务规则：
     * 1. 仅 DRAFT 或 EFFECTIVE 状态可删除
     * 2. 无核料记录、无生产记录、无发货记录、无合同关联
     * 3. 禁止删除订单的最后一个排产（必须保留至少一个）
     *
     * 删除后处理：
     * - 删除关联的物料需求
     * - 物理删除排产记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);

        AssertionUtils.must(schedule.getStatus() == ProductionScheduleStatus.DRAFT || schedule.getStatus() == ProductionScheduleStatus.EFFECTIVE, "只有草稿或生效状态的排产可以删除");

        // 校验物料需求是否被采购收货单引用
        var materialRequests = productionMaterialRequestRepository.findByProductionSchedule_Id(schedule.getId());
        for (var request : materialRequests) {
            AssertionUtils.must(!materialBatchRepository.existsByProductionMaterialRequestId(request.getId()), "物料需求已被采购收货单引用，不允许删除排产。请先处理采购收货单");
        }

        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "已进入核料流程的排产不允许删除");
        AssertionUtils.must(schedule.getContract() == null, "已签合同的排产不允许删除，请先解除合同关联");
        AssertionUtils.must(productionReportRepository.findBySchedule_Id(schedule.getId()).isEmpty(), "有生产记录的排产不允许删除");
        AssertionUtils.must(!bulkShipmentRepository.existsByProductionScheduleId(schedule.getId()), "有发货记录的排产不允许删除");

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder != null) {
            var scheduleCount = productionScheduleRepository.countByBulkOrderId(bulkOrder.getId());
            AssertionUtils.must(scheduleCount > 1, "该订单仅剩此排产，无法删除。如需清空排产信息，请使用取消功能");
        }

        productionMaterialRequestRepository.deleteByProductionSchedule_Id(schedule.getId());
        productionScheduleRepository.delete(schedule);
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listByBulkOrderId(Long bulkOrderId) {
        var schedules = productionScheduleRepository.findByBulkOrderId(bulkOrderId);
        return schedules.stream().map(productionScheduleConverter::toDto).toList();
    }

    /**
     * 创建空白排产（拆分快捷入口）
     *
     * 业务规则：
     * 1. 仅 DRAFT 状态允许拆分（防止绕过调厂审批）
     * 2. 创建空白排产，继承订单信息，状态为 DRAFT，数量为 0
     * 3. 用户后续通过"编辑"按钮填写排产信息
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto createEmptySchedule(Long scheduleId) {
        var newSchedule = productionManager.createEmptySchedule(scheduleId);
        return productionScheduleConverter.toDto(newSchedule);
    }

    /**
     * 提交排产
     *
     * 业务规则：
     * 1. 只有 DRAFT 状态可以提交
     * 2. 必填字段校验：工厂、交期、单价、数量 > 0
     * 3. 状态变更：DRAFT → EFFECTIVE
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto submit(Long scheduleId) {
        productionManager.submitSchedule(scheduleId);
        return productionScheduleRepository.findById(scheduleId)
            .map(productionScheduleConverter::toDto)
            .orElseThrow(() -> new IllegalArgumentException("排产不存在"));
    }

    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> listMaterialRequests(Long scheduleId) {
        var requests = productionMaterialRequestRepository.findByProductionSchedule_Id(scheduleId);
        return productionMaterialRequestConverter.toDtoList(requests);
    }

}
