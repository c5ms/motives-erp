package com.motiveschina.erp.domain.sample.inbound;

import com.motiveschina.erp.domain.core.model.SampleGarmentSource;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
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
@Table(name = "sample_garment_inbound_order")
public class SampleGarmentInboundOrder extends AbstractDomainRoot {

    @Column(name = "no")
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "source")
    private SampleGarmentSource source;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(name = "remark")
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SampleGarmentInboundStatus status;

    @OneToMany(mappedBy = SampleGarmentInboundLine.Fields.order, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleGarmentInboundLine> lines = new ArrayList<>();

    public void addLine(SampleGarmentInboundLine line) {
        lines.add(line);
        line.setOrder(this);
    }

    public void removeLine(SampleGarmentInboundLine line) {
        lines.remove(line);
        line.setOrder(null);
    }

    public void submit() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.DRAFT || status == SampleGarmentInboundStatus.REJECTED, "只有草稿或已拒绝状态可提交");
        AssertionUtils.must(CollectionUtils.isNotEmpty(lines), "入库单必须有明细");
        for (SampleGarmentInboundLine line : lines) {
            AssertionUtils.must(line.getQty() != null && line.getQty() > 0, "入库数量必须大于0");
        }
        this.status = SampleGarmentInboundStatus.SUBMITTED;
    }

    public void withdraw() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.SUBMITTED, "只有已提交状态可撤回");
        this.status = SampleGarmentInboundStatus.DRAFT;
    }

    public void approve() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.SUBMITTED, "只有已提交状态可审核");
        this.status = SampleGarmentInboundStatus.APPROVED;
    }

    public void reject() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.SUBMITTED, "只有已提交状态可审核拒绝");
        this.status = SampleGarmentInboundStatus.REJECTED;
    }

    public void complete() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.APPROVED, "只有已审核通过状态可办结");
        this.status = SampleGarmentInboundStatus.EXECUTED;
    }

    public void cancelComplete() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.EXECUTED, "只有已办结状态可撤销办结");
        this.status = SampleGarmentInboundStatus.APPROVED;
    }

    public void close() {
        AssertionUtils.must(status == SampleGarmentInboundStatus.DRAFT || status == SampleGarmentInboundStatus.SUBMITTED, "只有草稿或已提交状态可关闭");
        this.status = SampleGarmentInboundStatus.CLOSED;
    }
}
