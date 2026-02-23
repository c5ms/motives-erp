package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.order.SampleOrderRepository;
import com.motiveschina.erp.domain.develop.production.SampleProductionReport;
import com.motiveschina.erp.domain.develop.production.SampleProductionReportRepository;
import com.motiveschina.erp.domain.develop.production.SampleProductionSchedule;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 打样领域管理器，负责 SampleProductionSchedule 的生成、已生产数同步等。
 */
@Component
@RequiredArgsConstructor
public class DevelopManager {

    private final SampleProductionScheduleRepository sampleProductionScheduleRepository;
    private final SampleProductionReportRepository sampleProductionReportRepository;
    private final SampleOrderRepository sampleOrderRepository;

    /**
     * 打样单提交后确保存在排产（无则创建）。
     */
    public void planFor(SampleOrder order) {
        ensureScheduleFor(order);
    }

    /**
     * 确保打样单有排产，有则返回已有，无则创建并保存后返回。
     * 初始化时状态为待排产。
     */
    public SampleProductionSchedule ensureScheduleFor(SampleOrder order) {
        return sampleProductionScheduleRepository.findBySampleOrderId(order.getId()).orElseGet(() -> {
            var schedule = new SampleProductionSchedule();
            schedule.setSampleOrder(order);
            schedule.setRequiredDeliveryDate(order.getDeliveryDate());
            return sampleProductionScheduleRepository.save(schedule);
        });
    }

    /**
     * 排产，将状态更新为已排产，并更新打样单进度状态。
     */
    public void schedule(SampleProductionSchedule schedule) {
        schedule.schedule();
        sampleProductionScheduleRepository.save(schedule);
    }

    /**
     * 根据报产汇总同步排产已生产数，并同步到打样单。
     */
    public void syncProducedQuantity(SampleProductionSchedule schedule) {
        var total = sampleProductionReportRepository.findByScheduleId(schedule.getId()).stream()
            .map(SampleProductionReport::getQuantity)
            .filter(Objects::nonNull)
            .reduce(0, Integer::sum);
        schedule.setProducedQuantity(total);
        sampleProductionScheduleRepository.save(schedule);
        var order = schedule.getSampleOrder();
        if (order != null) {
            order.setProducedQuantity(total);
            sampleOrderRepository.save(order);
        }
    }
}
