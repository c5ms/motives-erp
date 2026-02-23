package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SampleProductionReportConverter;
import com.motiveschina.erp.application.model.dto.SampleProductionReportDto;
import com.motiveschina.erp.application.service.manager.DevelopManager;
import com.motiveschina.erp.domain.develop.production.SampleProductionReport;
import com.motiveschina.erp.domain.develop.production.SampleProductionReportRepository;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SampleProductionReportService {

    private final SampleProductionReportRepository sampleProductionReportRepository;
    private final SampleProductionScheduleRepository sampleProductionScheduleRepository;
    private final DevelopManager developManager;
    private final SampleProductionReportConverter sampleProductionReportConverter;


    @Transactional(readOnly = true)
    public List<SampleProductionReportDto> listByScheduleId(Long scheduleId) {
        return sampleProductionReportRepository.findByScheduleId(scheduleId).stream()
            .map(sampleProductionReportConverter::toDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public SampleProductionReportDto save(SampleProductionReportDto dto) {
        var report = Optional.ofNullable(dto.getId())
            .map(sampleProductionReportRepository::require)
            .orElseGet(SampleProductionReport::new);
        var schedule = sampleProductionScheduleRepository.require(dto.getSampleProductionScheduleId());
        report.setSchedule(schedule);
        report.setReportDate(dto.getReportDate());
        report.setQuantity(dto.getQuantity());
        report.setRemark(dto.getRemark());
        report = sampleProductionReportRepository.save(report);
        developManager.syncProducedQuantity(schedule);
        return sampleProductionReportConverter.toDto(report);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var report = sampleProductionReportRepository.require(id);
        var schedule = report.getSchedule();
        sampleProductionReportRepository.delete(report);
        developManager.syncProducedQuantity(schedule);
    }
}
