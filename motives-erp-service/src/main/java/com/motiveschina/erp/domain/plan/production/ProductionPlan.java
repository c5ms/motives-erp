package com.motiveschina.erp.domain.plan.production;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "production_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionPlan extends AbstractDomainRoot {

    /**
     * 销售订单
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 汇总数量
     */
    private ProductionQuantity quantity = ProductionQuantity.empty();

    /**
     * 生产需求列表
     */
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionPlanItem> items = new ArrayList<>();

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 款号
     */
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 是否排产完成
     */
    private Boolean scheduleCompleted = false;

    /**
     * 是否生产完成
     */
    private Boolean productionCompleted = false;


}
