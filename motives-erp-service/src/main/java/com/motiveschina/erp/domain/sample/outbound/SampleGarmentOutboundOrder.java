package com.motiveschina.erp.domain.sample.outbound;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.sys.warehouse.Warehouse;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "sample_garment_outbound_order")
public class SampleGarmentOutboundOrder extends AbstractDomainRoot {

    @Column(name = "no")
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SampleGarmentOutboundStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(name = "reason")
    private String reason;

    @Column(name = "tracking_nos")
    private String trackingNos;

    @Column(name = "confirm_remark")
    private String confirmRemark;

    @OneToMany(mappedBy = SampleGarmentOutboundLine.Fields.order, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleGarmentOutboundLine> lines = new ArrayList<>();

    public void addLine(SampleGarmentOutboundLine line) {
        lines.add(line);
        line.setOrder(this);
    }

    public void removeLine(SampleGarmentOutboundLine line) {
        lines.remove(line);
        line.setOrder(null);
    }

    public void submit() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.DRAFT || status == SampleGarmentOutboundStatus.REJECTED, "只有草稿或已拒绝状态可提交");
        AssertionUtils.must(CollectionUtils.isNotEmpty(lines), "出库单必须有明细");
        for (SampleGarmentOutboundLine line : lines) {
            AssertionUtils.must(line.getQty() != null && line.getQty() > 0, "出库数量必须大于0");
        }
        this.status = SampleGarmentOutboundStatus.SUBMITTED;
    }

    public void withdraw() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.SUBMITTED, "只有已提交状态可撤回");
        this.status = SampleGarmentOutboundStatus.DRAFT;
    }

    public void approve() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.SUBMITTED, "只有已提交状态可审核");
        this.status = SampleGarmentOutboundStatus.APPROVED;
    }

    public void reject() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.SUBMITTED, "只有已提交状态可审核拒绝");
        this.status = SampleGarmentOutboundStatus.REJECTED;
    }

    public void complete() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.APPROVED, "只有已审核通过状态可办结");
        this.status = SampleGarmentOutboundStatus.EXECUTED;
    }

    public void receive() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.EXECUTED, "只有已办结状态可签收");
        this.status = SampleGarmentOutboundStatus.RECEIVED;
    }

    public void close() {
        AssertionUtils.must(status == SampleGarmentOutboundStatus.DRAFT || status == SampleGarmentOutboundStatus.SUBMITTED, "只有草稿或已提交状态可关闭");
        this.status = SampleGarmentOutboundStatus.CLOSED;
    }
}