package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.application.service.manager.ProductionManager;
import com.motiveschina.erp.domain.bulk.order.BulkOrderRepository;
import com.motiveschina.erp.domain.production.report.ProductionReport;
import com.motiveschina.erp.domain.production.report.ProductionReportRepository;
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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductionScheduleService {

    private final FactoryRepository factoryRepository;
    private final BulkOrderRepository bulkOrderRepository;
    private final ProductionScheduleRepository productionScheduleRepository;
    private final ProductionReportRepository productionReportRepository;
    private final ProductionManager productionManager;
    private final ProductionScheduleConverter productionScheduleConverter;

    @Transactional(readOnly = true)
    public Page<ProductionScheduleDto> query(ProductionScheduleQuery query, Pageable pageable) {
        var spec = Specifications.query(ProductionSchedule.class)
            .and(Objects.nonNull(query.getFactoryId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.factory).get("id"), query.getFactoryId()))
            .and(Objects.nonNull(query.getBulkOrderId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.bulkOrder).get("id"), query.getBulkOrderId()))
            .and(Objects.nonNull(query.getContractId()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.contract).get("id"), query.getContractId()))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ProductionSchedule.Fields.status), query.getStatus()))
            .getSpec();
        var page = productionScheduleRepository.findAll(spec, pageable);
        return page.map(productionScheduleConverter::toDto);
    }


    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(Long bulkOrderId, ProductionScheduleDto dto) {
        var order = bulkOrderRepository.require(bulkOrderId);
        var factory = factoryRepository.require(dto.getFactoryId());

        var isNew = dto.getId() == null;
        if (!isNew) {
            var existing = productionScheduleRepository.require(dto.getId());
            AssertionUtils.must(existing.getStockStatus() == CompleteStatus.PENDING, "该排产已进入核料流程，不允许修改");
        }
        if (isNew) {
            var existingSchedules = productionScheduleRepository.findByBulkOrderIdAndFactoryId(bulkOrderId, factory.getId());
            AssertionUtils.must(existingSchedules.isEmpty(), "该大货订单下已存在该工厂的排产记录，不能重复创建");
        }

        var schedule = Optional.ofNullable(dto.getId())
            .flatMap(productionScheduleRepository::findById)
            .orElseGet(() -> ProductionSchedule.create(order, factory,dto.getQuantity()))
            .setDeliveryDate(dto.getDeliveryDate())
            .setUnitPrice(dto.getUnitPrice())
            .setCurrency(dto.getCurrency());
        productionManager.createSchedule(schedule);
        return productionScheduleConverter.toDto(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "该排产已进入核料流程，不允许删除");
        List<ProductionReport> reports = productionReportRepository.findByScheduleId(id);
        AssertionUtils.must(schedule.getContract() == null && reports.isEmpty(), "已签合同或存在日报的排产记录不能删除");
        productionManager.deleteSchedule(schedule);
    }

    @Transactional(readOnly = true)
    public List<ProductionScheduleDto> listByBulkOrderId(Long bulkOrderId) {
        return productionScheduleRepository.findByBulkOrderId(bulkOrderId).stream()
            .map(productionScheduleConverter::toDto)
            .toList();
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
        if (command.getFirstWeekCapacity() != null) {
            schedule.setFirstWeekCapacity(command.getFirstWeekCapacity());
        }
        if (command.getSecondWeekCapacity() != null) {
            schedule.setSecondWeekCapacity(command.getSecondWeekCapacity());
        }
        return productionScheduleConverter.toDto(productionScheduleRepository.save(schedule));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto completeProduction(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "排产已进入核料流程，不允许操作生产进度");
        schedule.setIsCompleted( true);
        return productionScheduleConverter.toDto(productionScheduleRepository.save(schedule));
    }

    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto pendingProduction(Long id) {
        var schedule = productionScheduleRepository.require(id);
        AssertionUtils.must(schedule.getStockStatus() == CompleteStatus.PENDING, "排产已进入核料流程，不允许操作生产进度");
        schedule.setIsCompleted(false);
        return productionScheduleConverter.toDto(productionScheduleRepository.save(schedule));
    }

}
