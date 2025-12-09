package com.motiveschina.erp.domain.plan;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料需求
 * <p>
 * SKU 级别的具体物料需求明细实体，继承对应 {@link  MaterialRequest} 的需求原因属性
 * <p>
 * 绑定具体业务场景信息（如大货订单号、BOM 明细、备料单编号等）
 * <p>
 * 明确物料的规格、颜色、尺码、需求量等核心要素，是采购人员创建采购单的直接依据。
 * </P>
 */
@Entity
@Table(name = "material_requirement")
@Getter
@Setter
@FieldNameConstants
public class MaterialRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private MaterialRequest request;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    @Column(name = "sales_order_material_id", nullable = false)
    private Long salesOrderMaterialId;

    @Column(name = "sales_order_execution_id", nullable = false)
    private Long salesOrderExecutionId;

    @Column(name = "customer_order_no", nullable = false)
    private String customerOrderNo;

    @Column(name = "customer_order_item_no", nullable = false)
    private String customerOrderItemNo;

    // 物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    // 物料类型
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false, length = 20)
    private MaterialCategory materialCategory;

    // 关联客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // 需求款号
    @Column(name = "style_no", nullable = false)
    private String styleNo;

    // 用料颜色
    @Column(name = "color")
    private String color;

    // 用料尺码
    @Column(name = "size_id")
    private String size;

    /**
     * 需求数量
     */
    private MaterialRequirementQuantity quantity = MaterialRequirementQuantity.empty();

    // 满足情况
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialFulfillment> fulfills = new ArrayList<>();

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialRequirementStatus status = MaterialRequirementStatus.PENDING;

    public void tidyQty() {
        var acquiredQty = this.fulfills.stream().map(MaterialFulfillment::getQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = this.quantity.withAcquiredQty(acquiredQty);
    }

    public void addFulfill(MaterialFulfillment fulfill) {
        fulfill.setRequirement(this);
        this.fulfills.add(fulfill);
        this.tidyQty();
    }
}
