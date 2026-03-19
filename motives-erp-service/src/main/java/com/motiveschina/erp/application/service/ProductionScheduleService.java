package com.motiveschina.erp.application.service;

import cn.hutool.core.util.StrUtil;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHeadRepository;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionScheduleService {

    private final FactoryRepository factoryRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionScheduleConverter productionScheduleConverter;

    private final BulkOrderRepository bulkOrderRepository;
    private final SasNptsEmlHeadRepository sasNptsEmlHeadRepository;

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
            .getSpec();
        var page = productionScheduleRepository.findAll(spec, pageable);
        return page.map(productionScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(Long bulkOrderId, ProductionScheduleDto dto) {
        var schedule = productionScheduleRepository.require(dto.getId());
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已进入核料流程，不允许修改");

        var factory = factoryRepository.require(dto.getFactoryId());
        schedule.setFactory(factory);
        schedule.setDeliveryDate(dto.getDeliveryDate());
        schedule.setUnitPrice(dto.getUnitPrice());
        schedule.setCurrency(dto.getCurrency());
        schedule.setScheduleQty(dto.getScheduleQty());
        schedule.setEmlHead(Optional.ofNullable(dto.getEmlHeadId()).map(sasNptsEmlHeadRepository::require).orElse(null));
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder != null) {
            bulkOrder.setProductionStatus(CompleteStatus.COMPLETED);
            bulkOrderRepository.save(bulkOrder);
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
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已进入核料流程，不允许取消");
        schedule.setFactory(null);
        schedule.setDeliveryDate(null);
        schedule.setUnitPrice(null);
        schedule.setCurrency(null);
        schedule.setScheduleQty(null);
        schedule.setEmlHead(null);
        schedule.tidy();
        productionScheduleRepository.save(schedule);

        var bulkOrder = schedule.getBulkOrder();
        if (bulkOrder != null) {
            bulkOrder.setProductionStatus(CompleteStatus.PENDING);
            bulkOrderRepository.save(bulkOrder);
        }

        return productionScheduleConverter.toDto(schedule);
    }

}
