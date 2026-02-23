package com.motiveschina.erp.domain.develop.production;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

import static jakarta.persistence.FetchType.LAZY;

/**
 * 打样报产：某时间做出了多少件，加备注
 */
@Entity
@Table(name = "sample_production_report")
@Getter
@Setter
@FieldNameConstants
public class SampleProductionReport extends AbstractDomainRoot {

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_production_schedule_id", nullable = false)
    private SampleProductionSchedule schedule;

    @Column(name = "report_date")
    private LocalDate reportDate;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "remark", length = 2000)
    private String remark;
}
