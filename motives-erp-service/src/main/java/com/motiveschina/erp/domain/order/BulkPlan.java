package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 大货执行计划：用于管理一组大货订单的执行，会为其创建物料清单，预算。
 */
@Table(name = "bulk_plan")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkPlan extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode NO_SUCH_ORDER = SimpleErrorCode.of("NO_SUCH_ORDER", "计划中无此订单");

    /**
     * 计划编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 对应客户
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
     * 名称
     */
    @NotBlank
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BulkPlanStatus status = BulkPlanStatus.DRAFT;


    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private BulkPlanBudgetStatus budgetStatus = BulkPlanBudgetStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_plan_status", nullable = false, length = 20)
    private BulkPlanMaterialStatus materialPlanStatus = BulkPlanMaterialStatus.PENDING;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 物料清单
     */
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL)
    @OrderBy("sortNum")
    private List<BulkMaterial> materials = new ArrayList<>();

    /**
     * 相关订单
     */
    @JoinColumn(name = "bulk_plan_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<BulkOrder> orders = new ArrayList<>();

    public void submit() {
        AssertionUtils.must(this.status == BulkPlanStatus.DRAFT, BulkPlan.INVALID_STATUS);
        this.status = BulkPlanStatus.EFFECTIVE;
    }

    public void close() {
        AssertionUtils.must(this.status == BulkPlanStatus.EFFECTIVE, BulkPlan.INVALID_STATUS);
        this.status = BulkPlanStatus.CLOSED;
    }

    public void reopen() {
        AssertionUtils.must(this.status == BulkPlanStatus.CLOSED, BulkPlan.INVALID_STATUS);
        this.status = BulkPlanStatus.EFFECTIVE;
    }

    public void submitMaterials() {
        this.materialPlanStatus = BulkPlanMaterialStatus.SUBMITTED;
    }

    public void pendingMaterialsSubmission() {
        this.materialPlanStatus = BulkPlanMaterialStatus.PENDING;
    }

    public void tidyBudgetStatus() {
        var allBudgetCompleted = this.getOrders().stream().allMatch(BulkOrder::isBudgetCompleted);
        var hasBudgetDraft = this.getOrders().stream().anyMatch(order ->
            order.getBudgetStatus() != null &&
            order.getBudgetStatus() == BulkOrderBudgetStatus.DRAFT
        );
        if (allBudgetCompleted) {
            this.budgetStatus = BulkPlanBudgetStatus.COMPLETED;
        } else if (hasBudgetDraft) {
            this.budgetStatus = BulkPlanBudgetStatus.ONGOING;
        } else {
            this.budgetStatus = BulkPlanBudgetStatus.PENDING;
        }
    }

    public Optional<BulkMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> m.hasTheSameId(materialId))
            .findFirst();
    }

    public BulkMaterial createNewMaterial() {
        var material = new BulkMaterial();
        material.setPlan(this);
        materials.add(material);
        return material;
    }

    public void boundOrders(List<BulkOrder> orders) {
        for (BulkOrder addedOrder : orders) {
            if (Objects.isNull(addedOrder.getBulkPlanId())) {
                this.orders.add(addedOrder);
            }
        }
    }

    public void unboundOrder(Long orderId) {
        orders.removeIf(order -> Objects.equals(order.getId(), orderId));
    }

    public Optional<BulkOrder> findBoundOrder(Long bulkOrderId) {
        return orders.stream()
            .filter(order -> Objects.equals(order.getId(), bulkOrderId))
            .findFirst();
    }

    public boolean isEffective() {
        return this.status == BulkPlanStatus.EFFECTIVE;
    }

    public void submitBudgets() {
        for (BulkOrder order : this.getOrders()) {
            if (!order.isBudgetCompleted()) {
                order.submitBudget();
            }
        }
        this.tidyBudgetStatus();
    }

    public List<String> getSizes() {
        return orders.stream()
            .flatMap(order -> order.getSizes().stream())
            .distinct()
            .toList();
    }

    public List<String> getColors() {
        return orders.stream()
            .flatMap(order -> order.getColors().stream())
            .distinct()
            .toList();
    }

    public List<String> getCustomerOrderNos() {
        return orders.stream()
            .map(BulkOrder::getCustomerOrderNo)
            .distinct()
            .toList();
    }

}
