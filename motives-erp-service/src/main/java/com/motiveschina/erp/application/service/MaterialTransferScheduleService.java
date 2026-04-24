package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialTransferScheduleConverter;
import com.motiveschina.erp.application.converter.ProductionMaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialTransferScheduleQuery;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleStatus;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequestRepository;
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
public class MaterialTransferScheduleService {

    private final MaterialRequestRepository materialRequestRepository;
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final ProductionMaterialRequestRepository productionMaterialRequestRepository;
    private final FactoryRepository factoryRepository;
    private final StyleRepository styleRepository;

    private final MaterialTransferScheduleConverter materialTransferScheduleConverter;
    private final ProductionMaterialRequestConverter productionMaterialRequestConverter;
    private final StockRepository stockRepository;
    private final StockManager stockManager;

    @Transactional(readOnly = true)
    public Page<MaterialTransferScheduleDto> query(MaterialTransferScheduleQuery query, Pageable pageable) {
        var spec = buildTransferSpec(query.getSupplierId(), query.getBulkOrderId(), query.getBulkOrderNo(),
            query.getMaterialId(), query.getSourceFactoryId(), query.getTargetFactoryId(), query.getTransferStatus(), null);
        return materialTransferScheduleRepository.findAll(spec, pageable).map(materialTransferScheduleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferScheduleDto> listByPlanId(Long planId) {
        return materialTransferScheduleRepository.findByRequestId(planId).stream()
            .map(materialTransferScheduleConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public MaterialTransferScheduleDto saveSchedule(Long planId, MaterialTransferScheduleDto dto) {
        AssertionUtils.must(dto.getStockId() != null, "请选择库存（v2）进行调拨");
        return saveTransferFromStock(planId, dto);
    }

    private MaterialTransferScheduleDto saveTransferFromStock(Long planId, MaterialTransferScheduleDto dto) {
        var plan = materialRequestRepository.require(planId);
        Stock stock = stockRepository.require(dto.getStockId());
        var material = stock.getMaterial();
        var unitPrice = stock.getUnitPrice() != null ? stock.getUnitPrice() : java.math.BigDecimal.ZERO;

        var receiveFactory = Optional.ofNullable(dto.getReceiveFactoryId()).map(factoryRepository::require).orElse(null);
        var transfer = Optional.ofNullable(dto.getId())
            .flatMap(materialTransferScheduleRepository::findById)
            .orElseGet(() -> MaterialTransferSchedule.create(plan, unitPrice))
            .setMaterial(material)
            .setRemark(dto.getRemark())
            .setTransferQty(dto.getTransferQty())
            .setStockId(dto.getStockId())
            .setOriginalFactory(stock.getFactory())
            .setReceiveFactory(receiveFactory);
        if (dto.getStyleId() != null) {
            var styleObj = styleRepository.require(dto.getStyleId());
            transfer.setStyle(styleObj);
        }

        transfer.tidy();

        materialTransferScheduleRepository.save(transfer);
        var request = transfer.getRequest();
        var allTransfers = materialTransferScheduleRepository.findByRequestId(request.getId());
        request.updateTransferQuantity(allTransfers);
        materialRequestRepository.save(request);

        stockManager.lockForTransfer(transfer);
        transfer.setTransferStatus(MaterialTransferScheduleStatus.ORDER_PENDING);
        materialTransferScheduleRepository.save(transfer);

        return materialTransferScheduleConverter.toDto(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var transfer = materialTransferScheduleRepository.require(id);
        AssertionUtils.must(transfer.getTransferStatus() != MaterialTransferScheduleStatus.ORDER_EFFECTIVE, "已收料的调拨计划不能删除");
        AssertionUtils.must(transfer.getStockTransferOrder() == null, "请先从调拨单移除调拨计划，再删除");

        stockManager.unlockTransfer(transfer);
        if (transfer.getStockId() != null) {
            stockManager.cancelTransfer(transfer);
        }

        var request = transfer.getRequest();
        materialTransferScheduleRepository.delete(transfer);

        var allTransfers = materialTransferScheduleRepository.findByRequestId(request.getId());
        request.updateTransferQuantity(allTransfers);
        materialRequestRepository.save(request);

        if (request.isEmpty()) {
            removeInvalidMaterialRequest(request);
        }
    }

    private void removeInvalidMaterialRequest(com.motiveschina.erp.domain.material.request.MaterialRequest request) {
        if (request.isNew()) {
            return;
        }
        if (request.hasPurchaseAny()) {
            request.clear();
            materialRequestRepository.save(request);
        } else {
            materialRequestRepository.delete(request);
        }
    }

    @Transactional(readOnly = true)
    public Page<MaterialTransferScheduleDto> queryAvailableForTransferOrder(MaterialTransferScheduleQuery query, Pageable pageable) {
        var spec = buildTransferSpec(query.getSupplierId(), query.getBulkOrderId(), query.getBulkOrderNo(),
            query.getMaterialId(), query.getSourceFactoryId(), query.getTargetFactoryId(), query.getTransferStatus(), true);
        return materialTransferScheduleRepository.findAll(spec, pageable).map(materialTransferScheduleConverter::toDto);
    }

private org.springframework.data.jpa.domain.Specification<MaterialTransferSchedule> buildTransferSpec(Long supplierId, Long bulkOrderId, String bulkOrderNo,
                                                                                                    Long materialId, Long sourceFactoryId, Long targetFactoryId,
                                                                                                    MaterialTransferScheduleStatus transferStatus,
                                                                                                    Boolean stockTransferOrderIdIsNull) {
        return Specifications.query(MaterialTransferSchedule.class)
            .and(Objects.nonNull(supplierId), (root, q, b) -> b.equal(root.get(MaterialTransferSchedule.Fields.supplier).get("id"), supplierId))
            .and(Objects.nonNull(bulkOrderId), (root, q, b) -> b.equal(root.get(MaterialTransferSchedule.Fields.bulkOrderId), bulkOrderId))
            .and(StringUtils.isNotBlank(bulkOrderNo), (root, q, b) -> {
                var bulkOrderSubquery = q.subquery(String.class);
                var bulkOrderRoot = bulkOrderSubquery.from(BulkOrder.class);
                bulkOrderSubquery.select(bulkOrderRoot.get("no").as(String.class))
                    .where(b.equal(bulkOrderRoot.get("id"), root.get(MaterialTransferSchedule.Fields.bulkOrderId)));
                return b.like(bulkOrderSubquery, "%" + bulkOrderNo + "%");
            })
            .and(Boolean.TRUE.equals(stockTransferOrderIdIsNull), (root, q, b) -> b.isNull(root.get(MaterialTransferSchedule.Fields.stockTransferOrder)))
            .and(Objects.nonNull(materialId), (root, q, b) -> b.equal(root.get(MaterialTransferSchedule.Fields.material).get("id"), materialId))
            .and(Objects.nonNull(sourceFactoryId), (root, q, b) -> b.equal(root.get(MaterialTransferSchedule.Fields.originalFactory).get("id"), sourceFactoryId))
            .and(Objects.nonNull(targetFactoryId), (root, q, b) -> b.equal(root.get(MaterialTransferSchedule.Fields.receiveFactory).get("id"), targetFactoryId))
            .and(Objects.nonNull(transferStatus), (root, q, b) -> b.equal(root.get(MaterialTransferSchedule.Fields.transferStatus), transferStatus))
            .getSpec();
    }

    /**
     * 查询调拨计划可关联的产线物料需求
     * 场景：调拨单确认时选择产线物料需求
     * 流程：从调拨计划提取条件（工厂+物料+订单）→ 查询匹配的 PMR
     */
    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> queryAvailableProductionMaterialRequests(Long scheduleId) {
        var schedule = materialTransferScheduleRepository.require(scheduleId);

        Long factoryId = schedule.getReceiveFactory() != null ? schedule.getReceiveFactory().getId() : null;
        Long bulkMaterialId = schedule.getBulkMaterialId();
        Long bulkOrderId = schedule.getBulkOrderId();

        if (factoryId == null || bulkMaterialId == null || bulkOrderId == null) {
            return List.of();
        }

        var requests = productionMaterialRequestRepository.findByFactoryIdAndBulkMaterialIdAndBulkOrderId(
            factoryId, bulkMaterialId, bulkOrderId);
        return productionMaterialRequestConverter.toDtoList(requests);
    }

    /**
     * 查询调拨计划可分配的产线物料需求
     * 场景：调拨单分配产线时按BOM物料锁定范围
     * 条件：同一 BOM 物料 + 同一大货订单（不限制工厂）
     */
    @Transactional(readOnly = true)
    public List<ProductionMaterialRequestDto> queryAvailableForAllocation(Long scheduleId) {
        var schedule = materialTransferScheduleRepository.require(scheduleId);

        Long bulkMaterialId = schedule.getBulkMaterialId();
        Long bulkOrderId = schedule.getBulkOrderId();

        if (bulkMaterialId == null || bulkOrderId == null) {
            return List.of();
        }

        var requests = productionMaterialRequestRepository.findByBulkMaterialIdAndBulkOrderId(bulkMaterialId, bulkOrderId);
        return productionMaterialRequestConverter.toDtoList(requests);
    }

    /**
     * 更新调拨计划的产线物料需求
     * 场景：调拨单分配产线时使用
     * 流程：校验状态 → 校验匹配 → 更新产线需求 → 同步收料工厂 → 保存
     */
    @Transactional(rollbackFor = Exception.class)
    public MaterialTransferScheduleDto updateProductionMaterialRequest(Long scheduleId, Long pmrId) {
        var schedule = materialTransferScheduleRepository.require(scheduleId);
        AssertionUtils.must(schedule.getStockTransferOrder() != null, "调拨计划未关联调拨单");
        AssertionUtils.must(schedule.getTransferStatus() == MaterialTransferScheduleStatus.ORDER_DRAFT,
            "只有草稿状态的调拨单可编辑产线需求");

        var pmr = productionMaterialRequestRepository.require(pmrId);

        AssertionUtils.must(
            Objects.equals(schedule.getBulkMaterialId(), pmr.getBulkMaterial().getId()),
            "产线物料需求的BOM物料不匹配");
        AssertionUtils.must(
            Objects.equals(schedule.getBulkOrderId(), pmr.getBulkOrder().getId()),
            "产线物料需求的订单不匹配");

        schedule.setProductionMaterialRequest(pmr);
        schedule.setReceiveFactory(pmr.getFactory());

        return materialTransferScheduleConverter.toDto(materialTransferScheduleRepository.save(schedule));
    }

}
