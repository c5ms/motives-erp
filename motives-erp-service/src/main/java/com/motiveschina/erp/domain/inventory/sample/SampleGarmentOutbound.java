package com.motiveschina.erp.domain.inventory.sample;

import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_outbound")
public class SampleGarmentOutbound extends AbstractDomainRoot {

    @Column(name = "no")
    private String no;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private SampleGarmentOutboundStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(name = "reason")
    private String reason;

    @Column(name = "tracking_nos")
    private String trackingNos;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "complete_user_id")
    private Long completeUserId;

    @Column(name = "confirm_user_id")
    private Long confirmUserId;

    @Column(name = "confirm_remark")
    private String confirmRemark;

    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;

    @OneToMany(mappedBy = "outbound", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleGarmentOutboundItem> items = new ArrayList<>();

    public void submit() {
        this.status = SampleGarmentOutboundStatus.SUBMITTED;
    }

    public void withdraw() {
        AssertionUtils.must(this.status == SampleGarmentOutboundStatus.SUBMITTED, "只有已提交状态可撤回");
        this.status = SampleGarmentOutboundStatus.DRAFT;
    }

    public void complete(String trackingNos, Long userId) {
        AssertionUtils.must(this.status == SampleGarmentOutboundStatus.SUBMITTED, "只有已提交状态可办结");
        this.status = SampleGarmentOutboundStatus.EXECUTED;
        this.trackingNos = trackingNos;
        this.completeTime = LocalDateTime.now();
        this.completeUserId = userId;
    }

    public void confirm(String confirmRemark, Long userId) {
        AssertionUtils.must(this.status == SampleGarmentOutboundStatus.EXECUTED, "只有已执行状态可签收");
        this.status = SampleGarmentOutboundStatus.RECEIVED;
        this.confirmRemark = confirmRemark;
        this.confirmTime = LocalDateTime.now();
        this.confirmUserId = userId;
    }
}
