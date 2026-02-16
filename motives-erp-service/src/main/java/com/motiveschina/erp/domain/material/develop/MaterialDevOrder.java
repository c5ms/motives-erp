package com.motiveschina.erp.domain.material.develop;

import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "material_dev_order")
@Getter
@Setter
@FieldNameConstants
@NamedEntityGraph(name = MaterialDevOrder.GRAPH_WITH_DETAILS, attributeNodes = {
    @NamedAttributeNode("requirements"),
    @NamedAttributeNode("customer")
})
public class MaterialDevOrder extends AbstractDomainRoot {

    public static final String GRAPH_WITH_DETAILS = "MaterialDevOrder.withDetails";

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no", length = 100)
    private String styleNo;

    @Column(name = "season", length = 50)
    private String season;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialDevOrderStatus status = MaterialDevOrderStatus.DRAFT;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "materialDevOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialDevRequirement> requirements = new ArrayList<>();

    @OneToMany(mappedBy = "materialDevOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialDevRecord> records = new ArrayList<>();

    public MaterialDevRequirement createRequirement() {
        var req = new MaterialDevRequirement();
        req.setMaterialDevOrder(this);
        this.requirements.add(req);
        return req;
    }

    public MaterialDevRecord createRecord() {
        var record = new MaterialDevRecord();
        record.setMaterialDevOrder(this);
        this.records.add(record);
        return record;
    }

    public Optional<MaterialDevRequirement> findRequirement(Long requirementId) {
        if (requirementId == null) {
            return Optional.empty();
        }
        return requirements.stream()
            .filter(r -> Objects.equals(r.getId(), requirementId))
            .findFirst();
    }

    public Optional<MaterialDevRecord> findRecord(Long recordId) {
        if (recordId == null) {
            return Optional.empty();
        }
        return records.stream()
            .filter(r -> Objects.equals(r.getId(), recordId))
            .findFirst();
    }

    public List<MaterialDevRequirement> removeRequirements(List<Long> requirementIds) {
        var removed = requirements.stream()
            .filter(r -> requirementIds != null && requirementIds.contains(r.getId()))
            .toList();
        this.requirements.removeAll(removed);
        return removed;
    }

    public List<MaterialDevRecord> removeRecords(List<Long> recordIds) {
        var removed = records.stream()
            .filter(r -> recordIds != null && recordIds.contains(r.getId()))
            .toList();
        this.records.removeAll(removed);
        return removed;
    }

    public boolean canDelete() {
        return status == MaterialDevOrderStatus.DRAFT;
    }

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
}
