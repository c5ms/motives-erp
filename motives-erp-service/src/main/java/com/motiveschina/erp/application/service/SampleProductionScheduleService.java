package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.SampleProductionScheduleCommand;
import com.motiveschina.erp.application.model.dto.SampleProductionScheduleDto;
import com.motiveschina.erp.application.model.query.SampleProductionScheduleQuery;
import com.motiveschina.erp.application.manager.SampleManager;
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
    private final SampleManager sampleManager;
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
            .and(Objects.nonNull(query.getStatus()), (r, q, b) -> b.equal(r.get(SampleProductionSchedule.Fields.status), query.getStatus()))
            .getSpec();
        return sampleProductionScheduleRepository.findAll(spec, pageable).map(sampleProductionScheduleConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto schedule(SampleProductionScheduleCommand command) {
        var order = sampleOrderRepository.require(command.getSampleOrderId());
        var schedule = sampleProductionScheduleRepository.findBySampleOrderId(order.getId())
            .orElseGet(() -> sampleManager.ensureScheduleFor(order));

        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.PENDING, "只有待排产状态才能排产");

        schedule.setFactory(command.getFactoryId() != null ? factoryRepository.require(command.getFactoryId()) : null);
        schedule.setRequiredDeliveryDate(command.getRequiredDeliveryDate());
        sampleManager.schedule(schedule);

        return sampleProductionScheduleConverter.toDto(schedule);
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto complete(Long scheduleId) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(scheduleId)
            .orElseThrow(() -> BusinessException.of("排产记录不存在"));
        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.QUALITY_CHECK, "只有质检中状态才能完成");
        schedule.complete();
        return sampleProductionScheduleConverter.toDto(sampleProductionScheduleRepository.save(schedule));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto startReceiving(Long scheduleId) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(scheduleId)
            .orElseThrow(() -> BusinessException.of("排产记录不存在"));
        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.SCHEDULED, "只有已排产状态才能开始收料");
        schedule.startReceiving();
        return sampleProductionScheduleConverter.toDto(sampleProductionScheduleRepository.save(schedule));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto confirmReceive(Long scheduleId) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(scheduleId)
            .orElseThrow(() -> BusinessException.of("排产记录不存在"));
        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.RECEIVING, "只有收料中状态才能确认收料");
        schedule.confirmReceive();
        return sampleProductionScheduleConverter.toDto(sampleProductionScheduleRepository.save(schedule));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto startProduction(Long scheduleId) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(scheduleId)
            .orElseThrow(() -> BusinessException.of("排产记录不存在"));
        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.RECEIVED, "只有已收料状态才能开始生产");
        schedule.startProduction();
        return sampleProductionScheduleConverter.toDto(sampleProductionScheduleRepository.save(schedule));
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionScheduleDto qualityCheck(Long scheduleId) {
        var schedule = sampleProductionScheduleRepository.findByIdWithOrderAndReports(scheduleId)
            .orElseThrow(() -> BusinessException.of("排产记录不存在"));
        AssertionUtils.must(schedule.getStatus() == SampleProductionScheduleStatus.IN_PRODUCTION, "只有生产中状态才能质检");
        schedule.qualityCheck();
        return sampleProductionScheduleConverter.toDto(sampleProductionScheduleRepository.save(schedule));
    }
}
