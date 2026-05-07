package com.motiveschina.erp.domain.develop.production;

import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "sample_production_schedule")
@Getter
@Setter
@FieldNameConstants
public class SampleProductionSchedule extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id", unique = true)
    private SampleOrder sampleOrder;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @Column(name = "required_delivery_date")
    private LocalDate requiredDeliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private SampleProductionScheduleStatus status = SampleProductionScheduleStatus.PENDING;

    @Column(name = "produced_quantity")
    private Integer producedQuantity = 0;

    @OneToMany(mappedBy = "schedule", cascade = ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<SampleProductionReport> reports = new ArrayList<>();

    public void schedule() {
        this.status = SampleProductionScheduleStatus.SCHEDULED;
    }

    public void startReceiving() {
        this.status = SampleProductionScheduleStatus.RECEIVING;
    }

    public void confirmReceive() {
        this.status = SampleProductionScheduleStatus.RECEIVED;
    }

    public void startProduction() {
        this.status = SampleProductionScheduleStatus.IN_PRODUCTION;
    }

    public void qualityCheck() {
        this.status = SampleProductionScheduleStatus.QUALITY_CHECK;
    }

    public void complete() {
        this.status = SampleProductionScheduleStatus.COMPLETED;
    }
}
