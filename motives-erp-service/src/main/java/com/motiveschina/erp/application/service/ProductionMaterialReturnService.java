package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.converter.ProductionMaterialReturnConverter;
import com.motiveschina.erp.application.model.command.AddShipmentsCommand;
import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.MaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
import com.motiveschina.erp.application.model.vo.BulkShipmentSimpleVo;
import com.motiveschina.erp.application.manager.ProductionManager;
import com.motiveschina.erp.application.manager.StockManager;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.domain.material.request.MaterialRequestRepository;
import com.motiveschina.erp.domain.production.material.MaterialConsumptionRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnStatus;
import com.motiveschina.erp.domain.shipment.exp.BulkShipmentRepository;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionMaterialReturnService {

    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;
    private final MaterialConsumptionRepository materialConsumptionRepository;
    private final BulkShipmentRepository bulkShipmentRepository;
    private final FactoryRepository factoryRepository;
    private final ProductionMaterialReturnConverter productionMaterialReturnConverter;
    private final ProductionManager productionManager;
    private final StockManager stockManager;

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto create(CreateProductionMaterialReturnCommand command) {
        var factory = factoryRepository.require(command.getFactoryId());

        var returnDoc = new ProductionMaterialReturn();
        returnDoc.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_FACTORY_MATERIAL_RETURN));
        returnDoc.setFactory(factory);

        productionMaterialReturnRepository.save(returnDoc);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(readOnly = true)
    public Page<ProductionMaterialReturnDto> query(ProductionMaterialReturnQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionMaterialReturn.class)
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionMaterialReturn.Fields.status), query.getStatus()))
            .getSpec();
        var page = productionMaterialReturnRepository.findAll(spec, pageable);
        return page.map(productionMaterialReturnConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);

        productionManager.cancelMaterialReturn(returnDoc);

        productionMaterialReturnRepository.delete(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public void addShipments(AddShipmentsCommand command) {
        var returnDoc = productionMaterialReturnRepository.require(command.getReturnId());
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING, "只有待完成状态的核料单可添加走货");

        var shipments = bulkShipmentRepository.findAllById(command.getShipmentIds());
        AssertionUtils.must(shipments.size() == command.getShipmentIds().size(), "部分走货不存在");

        productionManager.addShipments(returnDoc, shipments);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeShipment(Long returnId, Long shipmentId) {
        var returnDoc = productionMaterialReturnRepository.require(returnId);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING, "只有待完成状态的核料单可移除走货");

        productionManager.removeShipment(returnDoc, shipmentId);
    }

    @Transactional(rollbackFor = Exception.class)
    public List<MaterialConsumptionDto> generateLines(Long returnId) {
        var returnDoc = productionMaterialReturnRepository.require(returnId);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING, "只有待完成状态的核料单可生成明细");

        productionManager.generateConsumptionLines(returnDoc);

        return getLines(returnId);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto updateItems(Long id, List<MaterialConsumptionDto> lineDtos) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING
            || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可修改明细");

        for (var dto : lineDtos) {
            if (dto.getId() == null) {
                continue;
            }
            var line = materialConsumptionRepository.findById(dto.getId()).orElse(null);
            if (line == null) {
                continue;
            }
            if (dto.getActualRemainQty() != null) {
                line.setActualRemainQty(dto.getActualRemainQty());
            }
            if (dto.getBusinessRemark() != null) {
                line.setBusinessRemark(dto.getBusinessRemark());
            }
            if (dto.getFactoryRemark() != null) {
                line.setFactoryRemark(dto.getFactoryRemark());
            }
            var historyConsumed = materialConsumptionRepository
                .findByMaterialRequest_IdAndReturnDoc_Status(line.getMaterialRequest().getId(), ProductionMaterialReturnStatus.COMPLETED)
                .stream()
                .map(c -> NumberUtil.nullToZero(c.getActualConsumeQty()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 公式：实际消耗量 = 收料数量 - 实际余量 - 历史已消耗
            // 规则：实际余量未填写时，暂不计算消耗量（等待填写）
            var receivedQty = NumberUtil.nullToZero(line.getReceivedQty());
            var actualRemainQty = NumberUtil.nullToZero(line.getActualRemainQty());
            line.setActualConsumeQty(
                NumberUtil.sub(receivedQty, actualRemainQty, historyConsumed).max(BigDecimal.ZERO));
        }
        materialConsumptionRepository.saveAll(
            materialConsumptionRepository.findByReturnDoc_Id(id)
        );

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto submit(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        AssertionUtils.must(returnDoc.getStatus() == ProductionMaterialReturnStatus.PENDING
            || returnDoc.getStatus() == ProductionMaterialReturnStatus.CANCELED, "只有待完成或已撤销状态的核料单可提交");

        var lines = materialConsumptionRepository.findByReturnDoc_Id(id);
        AssertionUtils.must(!lines.isEmpty(), "请先生成核料明细");
        boolean allLinesHaveRemainQty = lines.stream()
            .allMatch(line -> line.getActualRemainQty() != null);
        AssertionUtils.must(allLinesHaveRemainQty, "请填写所有物料的实际余量后再提交");

        for (var line : lines) {
            var historyConsumed = materialConsumptionRepository
                .findByMaterialRequest_IdAndReturnDoc_Status(line.getMaterialRequest().getId(), ProductionMaterialReturnStatus.COMPLETED)
                .stream()
                .map(c -> NumberUtil.nullToZero(c.getActualConsumeQty()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            // 公式：实际消耗量 = 收料数量 - 实际余量 - 历史已消耗
            var receivedQty = NumberUtil.nullToZero(line.getReceivedQty());
            var actualRemainQty = NumberUtil.nullToZero(line.getActualRemainQty());
            line.setActualConsumeQty(
                NumberUtil.sub(receivedQty, actualRemainQty, historyConsumed).max(BigDecimal.ZERO));
        }
        materialConsumptionRepository.saveAll(lines);

        returnDoc.setStatus(ProductionMaterialReturnStatus.COMPLETED);
        productionMaterialReturnRepository.save(returnDoc);

        productionManager.completeMaterialReturn(returnDoc);

        stockManager.processProductionReturn(returnDoc, lines);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto revoke(Long id) {
        var returnDoc = productionMaterialReturnRepository.require(id);
        returnDoc.setStatus(ProductionMaterialReturnStatus.CANCELED);
        productionMaterialReturnRepository.save(returnDoc);

        productionManager.revokeMaterialReturn(returnDoc);

        stockManager.revokeProductionReturn(returnDoc);

        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Transactional(readOnly = true)
    public Optional<ProductionMaterialReturnDto> getById(Long id) {
        return productionMaterialReturnRepository.findById(id).map(productionMaterialReturnConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<MaterialConsumptionDto> getLines(Long returnId) {
        return materialConsumptionRepository.findByReturnDoc_Id(returnId).stream()
            .map(productionMaterialReturnConverter::toConsumptionDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentSimpleVo> listAvailableShipments(Long factoryId) {
        return bulkShipmentRepository.findAvailableForMaterialReturn(factoryId).stream()
            .map(s -> new BulkShipmentSimpleVo()
                .setId(s.getId())
                .setShipDate(s.getShipDate())
                .setShipQuantity(s.getShipQuantity())
                .setStyleStyleNo(s.getStyle() != null ? s.getStyle().getBulkStyleNo() : null)
                .setCustomerShortName(s.getCustomer() != null ? s.getCustomer().getShortName() : null)
                .setCustomerId(s.getCustomer() != null ? s.getCustomer().getId() : null)
                .setFactoryShortName(s.getProductionSchedule() != null && s.getProductionSchedule().getFactory() != null
                    ? s.getProductionSchedule().getFactory().getShortName() : null)
                .setFactoryId(s.getProductionSchedule() != null && s.getProductionSchedule().getFactory() != null
                    ? s.getProductionSchedule().getFactory().getId() : null)
                .setBulkOrderNo(s.getBulkOrder() != null ? s.getBulkOrder().getNo().toString() : null))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<BulkShipmentSimpleVo> getLinkedShipments(Long returnId) {
        return bulkShipmentRepository.findByMaterialReturnId(returnId).stream()
            .map(s -> new BulkShipmentSimpleVo()
                .setId(s.getId())
                .setShipDate(s.getShipDate())
                .setShipQuantity(s.getShipQuantity())
                .setStyleStyleNo(s.getStyle() != null ? s.getStyle().getBulkStyleNo() : null)
                .setCustomerShortName(s.getCustomer() != null ? s.getCustomer().getShortName() : null)
                .setCustomerId(s.getCustomer() != null ? s.getCustomer().getId() : null)
                .setFactoryShortName(s.getProductionSchedule() != null && s.getProductionSchedule().getFactory() != null
                    ? s.getProductionSchedule().getFactory().getShortName() : null)
                .setFactoryId(s.getProductionSchedule() != null && s.getProductionSchedule().getFactory() != null
                    ? s.getProductionSchedule().getFactory().getId() : null)
                .setBulkOrderNo(s.getBulkOrder() != null ? s.getBulkOrder().getNo().toString() : null))
            .toList();
    }
}
