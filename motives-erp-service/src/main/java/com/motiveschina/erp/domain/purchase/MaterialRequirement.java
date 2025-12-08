package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料需求，表示为了某个订单能够正常生产而需要的物料以及数量
 */
@Entity
@Table(name = "purchase_requirement")
@Getter
@Setter
@FieldNameConstants
public class MaterialRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private PurchaseTask task;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @Column(name = "order_material_id", nullable = false)
    private Long orderMaterialId;

    @Column(name = "execution_id", nullable = false)
    private Long executionId;

    @Column(name = "customer_order_no", nullable = false)
    private String customerOrderNo;

    @Column(name = "customer_order_item_no", nullable = false)
    private String customerOrderItemNo;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "order_no")
    private No orderNo;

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

    // 需求数量
    @Column(name = "demand_qty", nullable = false, precision = 22, scale = 4)
    private BigDecimal demandQty = BigDecimal.valueOf(0);

    // 已获取数量
    @Column(name = "acquired_qty", nullable = false, precision = 22, scale = 4)
    private BigDecimal acquiredQty = BigDecimal.valueOf(0);

    // 可采数量
    @Column(name = "purchasable_qty", nullable = false, precision = 22, scale = 4)
    private BigDecimal purchasableQty = BigDecimal.valueOf(0);

    // 满足情况
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialFulfill> fulfills = new ArrayList<>();

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialRequirementStatus status = MaterialRequirementStatus.PENDING;

    public void cancel() {
        setStatus(MaterialRequirementStatus.CANCELED);
    }

    // todo 分析下，什么情况下，物料需求算是已经采购过？
    public boolean isPurchased() {
        return this.getAcquiredQty().compareTo(BigDecimal.ZERO) > 0;
    }
}
