package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.plan.MaterialRequirement;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "purchase_order")
@Getter
@Setter
@FieldNameConstants
public class PurchaseOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "采购单状态无效");
    public static final ErrorCode INVALID_MATERIAL_CATEGORY = SimpleErrorCode.of("INVALID_MATERIAL_CATEGORY", "采购单物料类型无效");
    public static final ErrorCode MATERIAL_REQUIREMENT_EXISTS = SimpleErrorCode.of("MATERIAL_REQUIREMENT_EXISTS", "物料需求已经存在");

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "order_no", unique = true, length = 50)
    private No no;

    // 物料类型：每个采购单只能选择一种物料类型来采购
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private PurchaseOrderItemType type = PurchaseOrderItemType.CUSTOMER_SPECIFIED;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PurchaseOrderStatus status = PurchaseOrderStatus.DRAFT;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private com.motiveschina.erp.domain.common.partner.Customer customer;

    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    @Column(name = "remark", length = 500)
    private String remark;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    public void submit() {
        AssertionUtils.must(this.status == PurchaseOrderStatus.DRAFT, INVALID_STATUS);
        this.status = PurchaseOrderStatus.SUBMITTED;
    }

    public Optional<PurchaseOrderItem> findItemForRequirement(Long requirementId) {
        return this.items.stream()
            .filter(i -> Objects.equals(requirementId, i.getRequirement().getId()))
            .findFirst();
    }

    public void addNewItem(MaterialRequirement requirement) {
        AssertionUtils.must(requirement.getMaterialCategory() == this.materialCategory, INVALID_MATERIAL_CATEGORY);
        AssertionUtils.must(this.findItemForRequirement(requirement.getId()).isEmpty(), MATERIAL_REQUIREMENT_EXISTS);

        var item = new PurchaseOrderItem();
        item.setPurchaseOrder(this);
        item.setMaterial(requirement.getMaterial());
        item.setRequirement(requirement);
        item.setType(this.type);
        this.items.add(item);
    }

    public void removeItems(List<Long> requirementIds) {
        this.items.removeIf(item -> requirementIds.contains(item.getRequirement().getId()));
    }
}
