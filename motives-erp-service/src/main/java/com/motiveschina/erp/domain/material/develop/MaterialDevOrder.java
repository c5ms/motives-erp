package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.FetchType.LAZY;

@Entity
@Table(name = "material_dev_order")
@Getter
@Setter
@FieldNameConstants
public class MaterialDevOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Column(name = "season", length = 50)
    private String season;

    @Column(name = "sample_bom_id")
    private Long sampleBomId;

    @Column(name = "sample_order_id")
    private Long sampleOrderId;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialDevOrderStatus status = MaterialDevOrderStatus.DRAFT;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "materialDevOrder", cascade = ALL, orphanRemoval = true)
    private List<MaterialDevRequirement> requirements = new ArrayList<>();

    @OneToMany(mappedBy = "materialDevOrder", cascade = ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<MaterialDevDetail> details = new ArrayList<>();

    public MaterialDevRequirement createRequirement() {
        var req = new MaterialDevRequirement();
        req.setMaterialDevOrder(this);
        this.requirements.add(req);
        return req;
    }

    public MaterialDevDetail createDetail() {
        var detail = new MaterialDevDetail();
        detail.setMaterialDevOrder(this);
        this.details.add(detail);
        return detail;
    }

    public Optional<MaterialDevRequirement> findRequirement(Long requirementId) {
        if (requirementId == null) {
            return Optional.empty();
        }
        return requirements.stream()
            .filter(r -> Objects.equals(r.getId(), requirementId))
            .findFirst();
    }

    public Optional<MaterialDevDetail> findDetail(Long detailId) {
        if (detailId == null) {
            return Optional.empty();
        }
        return details.stream()
            .filter(d -> Objects.equals(d.getId(), detailId))
            .findFirst();
    }

    public List<MaterialDevRequirement> removeRequirements(List<Long> requirementIds) {
        var removed = requirements.stream()
            .filter(r -> requirementIds != null && requirementIds.contains(r.getId()))
            .toList();
        this.requirements.removeAll(removed);
        return removed;
    }

    public List<MaterialDevDetail> removeDetails(List<Long> detailIds) {
        var removed = details.stream()
            .filter(d -> detailIds != null && detailIds.contains(d.getId()))
            .toList();
        this.details.removeAll(removed);
        return removed;
    }

    public boolean canDelete() {
        return status == MaterialDevOrderStatus.DRAFT;
    }

    // 规则：提交时不再自动生成采购明细，由采购人员在待办/开发中状态手动填写
    public void submit() {
        this.status = MaterialDevOrderStatus.PENDING;
    }

    public void startProcess(LocalDateTime acceptedAt) {
        this.status = MaterialDevOrderStatus.ONGOING;
        this.acceptedAt = acceptedAt;
    }

    public void completeProcess(LocalDateTime completedAt) {
        this.status = MaterialDevOrderStatus.COMPLETED;
        this.completedAt = completedAt;
    }

    // 规则：PENDING状态可撤回到DRAFT
    public void withdrawToDraft() {
        AssertionUtils.must(this.status == MaterialDevOrderStatus.PENDING, "仅待办可撤回");
        this.status = MaterialDevOrderStatus.DRAFT;
    }

    // 规则：COMPLETED状态可撤回到ONGOING
    public void withdrawToOngoing() {
        AssertionUtils.must(this.status == MaterialDevOrderStatus.COMPLETED, "仅已完成可撤回");
        this.status = MaterialDevOrderStatus.ONGOING;
    }
}
