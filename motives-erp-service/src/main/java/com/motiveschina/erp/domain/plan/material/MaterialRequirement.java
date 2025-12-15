package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.mrp.MrpTracking;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料需求
 * <p>
 * SKU 级别的具体物料需求明细实体，继承对应 {@link  MaterialPlan} 的需求原因属性
 * <p>
 * 绑定具体业务场景信息（如大货订单号、BOM 明细、备料单编号等）
 * <p>
 * 明确物料的规格、颜色、尺码、需求量等核心要素，是采购人员创建采购单的直接依据。
 * </P>
 */
@Entity
@Table(name = "material_requirement")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
// 物料需求需要增加独立的单用量和损耗
public class MaterialRequirement implements MrpTracking {
    public static final ErrorCode NO_SUCH_MATERIAL_REQUIREMENT = SimpleErrorCode.of("NO_SUCH_MATERIAL_PLAN", "物料需求不存在");
    public static final ErrorCode ALREADY_CANCELED = SimpleErrorCode.of("ALREADY_CANCELED", "物料需求已撤销，不可再执行");
    public static final ErrorCode ALREADY_COMPLETED = SimpleErrorCode.of("ALREADY_COMPLETED", "物料需求已完成，不可再执行");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MaterialPlan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(name = "material_color")
    private String materialColor;

    @Column(name = "material_size")
    private String materialSize;

    @Embedded
    private MaterialQuantity quantity = MaterialQuantity.empty();

    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialFulfillment> fulfills = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialRequirementStatus status = MaterialRequirementStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no", nullable = false)
    private String styleNo;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    @Column(name = "sales_order_material_id", nullable = false)
    private Long salesOrderMaterialId;

    public static MaterialRequirement empty() {
        return new MaterialRequirement();
    }

    public static MaterialRequirement of(Material material, MaterialQuantity quantity, String materialColor, String materialSize) {
        var requirement = new MaterialRequirement();
        requirement.material = material;
        requirement.materialColor = materialColor;
        requirement.materialSize = materialSize;
        requirement.quantity = quantity;
        requirement.status = MaterialRequirementStatus.PENDING;
        return requirement;
    }

    public String key() {
        return getSalesOrderId() + "_" + getSalesOrderItemId() + "_" + getCustomer().getId() + "_" + getStyleNo();
    }

    public MaterialRequirement forSalesOrder(Long salesOrderId, Long salesOrderItemId) {
        this.salesOrderId = salesOrderId;
        this.salesOrderItemId = salesOrderItemId;
        return this;
    }

    public MaterialRequirement forCustomerStyle(Customer customer, String styleNo) {
        this.customer = customer;
        this.styleNo = styleNo;
        return this;
    }

    public void cancel() {
        setStatus(MaterialRequirementStatus.CANCELED);
    }

    public void updateFrom(MaterialRequirement newReq) {
        this.material = newReq.getMaterial();
        this.materialColor = newReq.getMaterialColor();
        this.materialSize = newReq.getMaterialSize();
        this.quantity = newReq.getQuantity();
        this.tidy();
    }

    public void addFulfill(MaterialFulfillment fulfill) {
        AssertionUtils.must(getStatus() != MaterialRequirementStatus.CANCELED, ALREADY_CANCELED);
        AssertionUtils.must(getStatus() != MaterialRequirementStatus.COMPLETED, ALREADY_COMPLETED);

        fulfill.setRequirement(this);
        fulfill.setSalesOrderMaterialId(this.getSalesOrderMaterialId());
        this.fulfills.add(fulfill);
        this.tidy();
    }

    private void tidy() {
        var acquiredQty = this.fulfills.stream().map(MaterialFulfillment::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = this.quantity.withAcquiredQty(acquiredQty);

        this.status = MaterialRequirementStatus.PENDING;
        if (this.quantity.hasAcquiredAll()) {
            this.status = MaterialRequirementStatus.COMPLETED;
        }
    }

    // todo 物料具体需求isActive解决了什么问题？
    public boolean isActive() {
        return this.status != MaterialRequirementStatus.CANCELED && this.quantity.isPositive();
    }

    public boolean isEmpty() {
        return this.material == null || !this.quantity.isPositive();
    }

    @Override
    public boolean isPendingAll() {
        return this.quantity.isPendingAll();
    }

    @Override
    public BigDecimal getDemandQty() {
        return this.quantity.getDemandQty();
    }

    @Override
    public BigDecimal getAcquiredQty() {
        return this.quantity.getAcquiredQty();
    }

    @Override
    public boolean isPendingAny() {
        return this.quantity.isPendingAny();
    }

    @Override
    public boolean hasAcquiredAll() {
        return this.quantity.hasAcquiredAll();
    }

    @Override
    public boolean hasAcquiredAny() {
        return this.quantity.hasAcquiredAny();
    }


}

