package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.SampleProductionScheduleCommand;
import com.motiveschina.erp.application.model.dto.SampleProductionScheduleDto;
import com.motiveschina.erp.application.model.query.SampleProductionScheduleQuery;
import com.motiveschina.erp.application.service.manager.DevelopManager;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.domain.develop.production.SampleProductionSchedule;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleRepository;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleStatus;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SampleProductionScheduleService {

    private final SampleProductionScheduleRepository sampleProductionScheduleRepository;
    private final SampleOrderRepository sampleOrderRepository;
    private final FactoryRepository factoryRepository;
    private final DevelopManager developManager;
    private final SampleProductionScheduleConverter sampleProductionScheduleConverter;

    @Transactional(readOnly = true)
    public Optional<SampleProductionScheduleDto> getById(Long id) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(id);
        schedule.filter(s -> s.getSampleOrder() != null).ifPresent(s ->
            sampleOrderRepository.findByIdWithItems(s.getSampleOrder().getId()));
        return schedule.map(sampleProductionScheduleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SampleProductionScheduleDto> query(SampleProductionScheduleQuery query, Pageable pageable) {
        var spec = Specifications.query(SampleProductionSchedule.class)
            .and(Objects.nonNull(query.getFactoryId()), (r, q, b) -> b.equal(r.get("factory").get("id"), query.getFactoryId()))
            .and(StringUtils.isNotBlank(query.getNo()), (r, q, b) -> b.like(r.get("sampleOrder").get("no").as(String.class), "%" + query.getNo() + "%"))
            .and(Objects.nonNull(query.getCustomerId()), (r, q, b) -> b.equal(r.get("sampleOrder").get("customer").get("id"), query.getCustomerId()))
            .and(StringUtils.isNotBlank(query.getStyleNo()), (r, q, b) -> b.or(
                b.like(r.get("sampleOrder").get("style").get("customerStyleNo").as(String.class), "%" + query.getStyleNo() + "%"),
                b.like(r.get("sampleOrder").get("style").get("styleName").as(String.class), "%" + query.getStyleNo() + "%")
            ))
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(SampleProductionSchedule.Fields.status), query.getStatus()))
            .getSpec();
        return sampleProductionScheduleRepository.findAll(spec, pageable).map(sampleProductionScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto schedule(SampleProductionScheduleCommand command) {
        var order = sampleOrderRepository.require(command.getSampleOrderId());
        var schedule = sampleProductionScheduleRepository.findBySampleOrderId(order.getId())
            .orElseGet(() -> developManager.ensureScheduleFor(order));

        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.PENDING, "只有待排产状态才能排产");

        schedule.setFactory(command.getFactoryId() != null ? factoryRepository.require(command.getFactoryId()) : null);
        schedule.setRequiredDeliveryDate(command.getRequiredDeliveryDate());
        developManager.schedule(schedule);

        return sampleProductionScheduleConverter.toDto(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto complete(Long scheduleId) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(scheduleId)
            .orElseThrow(() -> BusinessException.of("排产记录不存在"));
        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.SCHEDULED, "只有已排产状态才能完成");
        schedule.complete();
        return sampleProductionScheduleConverter.toDto(sampleProductionScheduleRepository.save(schedule));
    }
}
