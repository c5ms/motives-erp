package com.motiveschina.erp.domain.purchase;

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
 * 一个采购任务
 */
@Entity
@Table(name = "purchase_task")
@Getter
@Setter
@FieldNameConstants
public class PurchaseTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
     * 用料清单ID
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
     * 采购数量
     */
    private PurchaseQuantity quantity = PurchaseQuantity.empty();

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private PurchaseTaskStatus status = PurchaseTaskStatus.PENDING;

    /**
     * 任务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50)
    private PurchaseTaskType type = PurchaseTaskType.OTHERS;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequirement> requirements = new ArrayList<>();

    public void setRequirements(List<MaterialRequirement> requirements) {
      this.requirements.clear();
      this.requirements.addAll(requirements);
      this.requirements.forEach(r -> r.setTask(this));
    }

    public void tidyQty() {
        var demandQty = this.requirements.stream()
            .map(MaterialRequirement::getDemandQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var acquiredQty = this.requirements.stream()
            .map(MaterialRequirement::getAcquiredQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var purchasableQty = this.requirements.stream()
            .map(MaterialRequirement::getPurchasableQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.quantity = PurchaseQuantity.of(demandQty, acquiredQty, purchasableQty);
    }

    public static PurchaseTask of(Material material) {
        var task = new PurchaseTask();
        task.material = material;
        task.category = material.getCategory();
        task.materialSubcategory = material.getSubcategory();
        task.status = PurchaseTaskStatus.PENDING;
        return task;
    }

    /**
     * 设置销售订单相关属性，设置后，这个采购任务会被标记为“为销售订单而采购”
     *
     * @param customer             客户
     * @param salesOrderMaterialId 用料清单ID
     * @return this
     */
    public PurchaseTask forSalesOrder(Customer customer, Long salesOrderMaterialId) {
        this.customer = customer;
        this.salesOrderMaterialId = salesOrderMaterialId;
        this.type = PurchaseTaskType.FOR_SALES_ORDER;
        return this;
    }
}
