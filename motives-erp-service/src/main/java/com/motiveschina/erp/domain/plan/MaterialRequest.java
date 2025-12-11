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
 * 物料请求
 * <p>
 * 描述了一个物料的整体需求情况，明确需原因（如大货生产、备料、销售卖料等）以及物料要求。
 * <p>
 * 包含多个 {@link MaterialRequirement} 表达了这个物料需求的详细来源
 * </P>
 *
 */
@Entity
@Table(name = "material_request")
@Getter
@Setter
@FieldNameConstants
public class MaterialRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ============================= 物料信息 ==============================

    /**
     * 类型 面料、辅料
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", nullable = false)
    private MaterialCategory category;

    /**
     * 物料分类
     */
    @Column(name = "material_subcategory", nullable = false)
    private String materialSubcategory;

    /**
     * 物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    /**
     * 需求数量
     */
    private MaterialRequirementQuantity quantity = MaterialRequirementQuantity.empty();

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private MaterialRequestStatus status = MaterialRequestStatus.PENDING;

    // ============================= 订单信息 ==============================

    // ============================= 销售订单信息 ==============================

    /**
     * 用料
     */
    @Column(name = "sales_order_material_id")
    private Long salesOrderMaterialId;

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 用料清单ID
     */
    @Column(name = "styleNo")
    private String styleNo;

    /**
     * 用料清单ID
     */
    @Column(name = "sales_order_material_id")
    private Long salesOrderMaterialId;


    /**
     * 需求数量
     */
    private MaterialRequirementQuantity quantity = MaterialRequirementQuantity.empty();

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private MaterialRequestStatus status = MaterialRequestStatus.PENDING;

    /**
     * 任务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50)
    private MaterialRequestType type = MaterialRequestType.OTHERS;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequirement> requirements = new ArrayList<>();

    public void setRequirements(List<MaterialRequirement> requirements) {
        this.requirements.clear();
        this.requirements.addAll(requirements);
        this.requirements.forEach(r -> r.setRequest(this));
    }

    public void tidyQty() {
        var demandQty = this.requirements.stream().map(MaterialRequirement::getQuantity).map(MaterialRequirementQuantity::getDemandQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        var acquiredQty = this.requirements.stream().map(MaterialRequirement::getQuantity).map(MaterialRequirementQuantity::getAcquiredQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        var pendingQty = this.requirements.stream().map(MaterialRequirement::getQuantity).map(MaterialRequirementQuantity::getPendingQty).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = MaterialRequirementQuantity.of(demandQty, acquiredQty, pendingQty);
    }

    public static MaterialRequest of(Material material) {
        var task = new MaterialRequest();
        task.material = material;
        task.category = material.getCategory();
        task.materialSubcategory = material.getSubcategory();
        task.status = MaterialRequestStatus.PENDING;
        return task;
    }

    /**
     * 设置销售订单相关属性，设置后，这个采购任务会被标记为“为销售订单而采购”
     *
     * @param customer             客户
     * @param salesOrderMaterialId 用料清单ID
     * @return this
     */
    public MaterialRequest forSalesOrder(Customer customer, Long salesOrderMaterialId) {
        this.customer = customer;
        this.salesOrderMaterialId = salesOrderMaterialId;
        this.type = MaterialRequestType.FOR_SALES_ORDER;
        return this;
    }
}
