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
 * 订单执行计划：用于管理一组大货订单的执行，会为其创建物料清单，预算。
 */
@Table(name = "sales_order_plan")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderPlan extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode NO_SUCH_ORDER = SimpleErrorCode.of("NO_SUCH_ORDER", "计划中无此订单");

    /**
     * 跟单计划编号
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
    private SalesOrderPlanStatus status = SalesOrderPlanStatus.DRAFT;

    /**
     * 执行进度
     */
    @Embedded
    private SalesOrderPlanProgress progress = SalesOrderPlanProgress.empty();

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
    private List<SalesOrderMaterial> materials = new ArrayList<>();

    /**
     * 相关订单
     */
    @JoinColumn(name = "plan_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<SalesOrder> orders = new ArrayList<>();

    public void submit() {
        AssertionUtils.must(this.status == SalesOrderPlanStatus.DRAFT, SalesOrderPlan.INVALID_STATUS);
        this.status = SalesOrderPlanStatus.EFFECTIVE;
    }

    public void close() {
        AssertionUtils.must(this.status == SalesOrderPlanStatus.EFFECTIVE, SalesOrderPlan.INVALID_STATUS);
        this.status = SalesOrderPlanStatus.CLOSED;
    }

    public void submitMaterialPlan() {
        this.mustBeEffective();
        this.progress.submitMaterialPlan();
    }

    public void submitProductionPlan() {
        this.mustBeEffective();
        this.progress.submitProductionPlan();
    }

    public void pendingProductionPlan(){
        this.progress.pendingProductionPlan();
    }

    public void pendingMaterialPlan(){
        this.progress.pendingMaterialPlan();
    }

    public Optional<SalesOrderMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> Objects.equals(m.getId(), materialId))
            .findFirst();
    }

    public SalesOrderMaterial createNewMaterial() {
        var material = new SalesOrderMaterial();
        material.setPlan(this);
        materials.add(material);
        return material;
    }

    @PreUpdate
    @PrePersist
    public void tidyState() {
        var allBudgetCompleted = this.getOrders().stream().allMatch(SalesOrder::isBudgetCompleted);
        var hasBudgetDraft = this.getOrders().stream().anyMatch(order ->
            order.getBudgetStatus() != null &&
            order.getBudgetStatus() == com.motiveschina.erp.domain.order.SalesOrderBudgetStatus.DRAFT
        );
        this.progress.updateBudgetStatus(allBudgetCompleted, hasBudgetDraft);
    }

    public void addOrders(List<SalesOrder> addedOrders) {
        for (SalesOrder addedOrder : addedOrders) {
            if (Objects.isNull(addedOrder.getPlanId())) {
                orders.add(addedOrder);
            }
        }
    }

    public void removeOrders(List<Long> orderIds) {
        orders.removeIf(order -> orderIds.contains(order.getId()));
    }

    public Optional<SalesOrder> findOrder(Long salesOrderId) {
        return orders.stream()
            .filter(order -> Objects.equals(order.getId(), salesOrderId))
            .findFirst();
    }

    public boolean isEffective() {
        return this.status == SalesOrderPlanStatus.EFFECTIVE;
    }

    public void submitBudgets() {
        for (SalesOrder order : this.getOrders()) {
            if (!order.isBudgetCompleted()) {
                order.submitBudget();
            }
        }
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
            .map(SalesOrder::getCustomerOrderNo)
            .distinct()
            .toList();
    }

    private void mustBeEffective() {
        AssertionUtils.must(this.isEffective(), INVALID_STATUS.message("计划未生效，不可执行此操作"));
    }
}
