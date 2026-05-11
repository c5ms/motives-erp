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
@Table(name = "sample_garment_inbound")
public class SampleGarmentInbound extends AbstractDomainRoot {

    @Column(name = "no")
    private String no;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private SampleGarmentInboundStatus status;

    @Column(name = "reason")
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @Column(name = "complete_user_id")
    private Long completeUserId;

    @OneToMany(mappedBy = SampleGarmentInboundItem.Fields.inbound, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SampleGarmentInboundItem> items = new ArrayList<>();

    public void addItem(SampleGarmentInboundItem item) {
        items.add(item);
        item.setInbound(this);
    }

    public void removeItem(SampleGarmentInboundItem item) {
        items.remove(item);
        item.setInbound(null);
    }

    public void submit() {
        this.status = SampleGarmentInboundStatus.SUBMITTED;
    }

    public void withdraw() {
        AssertionUtils.must(this.status == SampleGarmentInboundStatus.SUBMITTED, "只有已提交状态可撤回");
        this.status = SampleGarmentInboundStatus.DRAFT;
    }

    public void complete(Long userId) {
        this.status = SampleGarmentInboundStatus.EXECUTED;
        this.completeTime = LocalDateTime.now();
        this.completeUserId = userId;
    }

    public void close() {
        this.status = SampleGarmentInboundStatus.CLOSED;
    }
}
