package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.MaterialTransferConverter;
import com.motiveschina.erp.application.model.dto.MaterialTransferDto;
import com.motiveschina.erp.application.model.query.MaterialTransferQuery;
import com.motiveschina.erp.application.service.manager.StockManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.inventory.stock.Stock;
import com.motiveschina.erp.domain.inventory.stock.StockRepository;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleRepository;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferScheduleStatus;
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
    private final MaterialTransferScheduleRepository materialTransferScheduleRepository;
    private final FactoryRepository factoryRepository;
    private final StyleRepository styleRepository;

    private final MaterialTransferConverter materialTransferConverter;
    private final StockRepository stockRepository;
    private final StockManager stockManager;

    @Transactional(readOnly = true)
    public Page<MaterialTransferDto> query(MaterialTransferQuery query, Pageable pageable) {
        var spec = buildTransferSpec(query.getSupplierId(), query.getBulkOrderId(), query.getBulkOrderNo(),
            query.getMaterialId(), query.getSourceFactoryId(), query.getTargetFactoryId(), null);
        return materialTransferScheduleRepository.findAll(spec, pageable).map(materialTransferConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialTransferDto> listByPlanId(Long planId) {
        return materialTransferScheduleRepository.findByRequestId(planId).stream()
            .map(materialTransferConverter::toDto)
            .toList();
    }

    /**
     * 保存调拨计划。流程：同厂（调出=调入）则保存时立即完成调拨并扣减库存；
     * 跨厂则仅保存为待入调拨单，需通过调拨单确认后扣减并完成。
     */
    @Transactional(rollbackFor = Exception.class)
    public MaterialTransferDto saveTransfer(Long planId, MaterialTransferDto dto) {
        AssertionUtils.must(dto.getStockId() != null, "请选择库存（v2）进行调拨");
        return saveTransferFromStock(planId, dto);
    }

    /**
     * 使用库存 v2（Stock）创建/更新调拨计划。
     * 同厂（调出工厂=收料工厂）：保存时立即扣减源库存并置为已收料；
     * 跨厂：仅保存为待入调拨单，由调拨单确认后扣减并完成。
     */
    private MaterialTransferDto saveTransferFromStock(Long planId, MaterialTransferDto dto) {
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

        boolean sameFactory = transfer.getOriginalFactory() != null && receiveFactory != null
            && transfer.getOriginalFactory().getId().equals(receiveFactory.getId());
        if (sameFactory) {
            // 同厂：保存即完成，立即扣减源库存
            stockManager.confirmTransfer(transfer);
            transfer.setReceivedQty(transfer.getEffectiveQty());
            transfer.setTransferStatus(MaterialTransferScheduleStatus.ORDER_EFFECTIVE);
        } else {
            // 跨厂：待入调拨单，由调拨单确认后推进
            transfer.setReceivedQty(java.math.BigDecimal.ZERO);
            transfer.setTransferStatus(MaterialTransferScheduleStatus.ORDER_PENDING);
        }
        materialTransferScheduleRepository.save(transfer);

        return materialTransferConverter.toDto(transfer);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTransfer(Long id) {
        var transfer = materialTransferScheduleRepository.require(id);
        AssertionUtils.must(transfer.getTransferStatus() != MaterialTransferScheduleStatus.ORDER_EFFECTIVE, "已收料的调拨计划不能删除");
        AssertionUtils.must(transfer.getStockTransferOrder() == null, "请先从调拨单移除调拨计划，再删除");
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
    public Page<MaterialTransferDto> queryAvailableForTransferOrder(MaterialTransferQuery query, Pageable pageable) {
        var spec = buildTransferSpec(query.getSupplierId(), query.getBulkOrderId(), query.getBulkOrderNo(),
            query.getMaterialId(), query.getSourceFactoryId(), query.getTargetFactoryId(), true);
        return materialTransferScheduleRepository.findAll(spec, pageable).map(materialTransferConverter::toDto);
    }

    private org.springframework.data.jpa.domain.Specification<MaterialTransferSchedule> buildTransferSpec(Long supplierId, Long bulkOrderId, String bulkOrderNo,
                                                                                                   Long materialId, Long sourceFactoryId, Long targetFactoryId,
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
            .getSpec();
    }

}
