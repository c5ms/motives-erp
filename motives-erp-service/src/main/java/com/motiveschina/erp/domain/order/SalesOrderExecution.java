package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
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
@Table(name = "sales_order_execution")
@Entity
@Getter
@Setter
@FieldNameConstants
public class SalesOrderExecution extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode EXECUTION_BUDGET_NOT_DONE = SimpleErrorCode.of("EXECUTION_BUDGET_NOT_DONE", "请完成相关订单的预算录入");

    /**
     * 对应客户
     */
    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    /**
     * 款号
     */
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 名称
     */
    @Column(name = "name", length = 50)
    private String name;

    /**
     * 订单状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SalesOrderExecutionStatus status = SalesOrderExecutionStatus.DRAFT;

    /**
     * 执行计划预算状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "budget_status", nullable = false, length = 20)
    private SalesOrderExecutionBudgetStatus budgetStatus = SalesOrderExecutionBudgetStatus.UNFINISHED;

    /**
     * 备注
     */
    @Column(name = "remark")
    private String remark;

    /**
     * 尺码组
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<String> sizes = new ArrayList<>();

    /**
     * 颜色组
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<String> colors = new ArrayList<>();

    /**
     * 物料清单
     */
    @OneToMany(mappedBy = "execution", cascade = CascadeType.ALL)
    @OrderBy("sortNum")
    private List<SalesOrderMaterial> materials = new ArrayList<>();

    /**
     * 相关订单
     */
    @JoinColumn(name = "execution_id")
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<SalesOrder> orders = new ArrayList<>();

    public void submit() {
        AssertionUtils.must(this.status == SalesOrderExecutionStatus.DRAFT, SalesOrderExecution.INVALID_STATUS);
        this.status = SalesOrderExecutionStatus.EFFECTIVE;
    }

    public Optional<SalesOrderMaterial> findMaterial(Long materialId) {
        return materials.stream()
            .filter(m -> Objects.equals(m.getId(), materialId))
            .findFirst();
    }

    public SalesOrderMaterial createNewMaterial() {
        var material = new SalesOrderMaterial();
        material.setExecution(this);
        materials.add(material);
        return material;
    }

    @PreUpdate
    @PrePersist
    public void tidyState() {
        this.setSizes(
            orders.stream()
                .flatMap(order -> order.getSizes().stream())
                .distinct()
                .toList()
        );
        this.setColors(
            orders.stream()
                .flatMap(order -> order.getColors().stream())
                .distinct()
                .toList()
        );

        this.budgetStatus = this.getOrders().stream()
            .allMatch(order -> order.getBudgetStatus() == SalesOrderBudgetStatus.EFFECTIVE) ?
            SalesOrderExecutionBudgetStatus.DONE :
            SalesOrderExecutionBudgetStatus.UNFINISHED;
        if (this.getOrders().isEmpty()) {
            this.budgetStatus = SalesOrderExecutionBudgetStatus.UNFINISHED;
        }
    }


    public void removeOrders(List<Long> orderIds) {
        orders.removeIf(order -> orderIds.contains(order.getId()));
    }

    public void addOrders(List<SalesOrder> addedOrders) {
        for (SalesOrder addedOrder : addedOrders) {
            if (Objects.isNull(addedOrder.getExecutionId())) {
                orders.add(addedOrder);
            }
        }
    }

    public Boolean isEffective() {
        return this.status == SalesOrderExecutionStatus.EFFECTIVE;
    }


    public void submitExecutionBudgets() {
        if (this.getOrders().isEmpty()) {
            return;
        }
        boolean allEffective = this.getOrders().stream()
            .allMatch(order -> order.getBudgetStatus() == SalesOrderBudgetStatus.DRAFT || order.getBudgetStatus() == SalesOrderBudgetStatus.EFFECTIVE);

        AssertionUtils.must(allEffective, SalesOrderExecution.EXECUTION_BUDGET_NOT_DONE);

        for (SalesOrder order : this.getOrders()) {
            order.setBudgetStatus(SalesOrderBudgetStatus.EFFECTIVE);
        }
    }
}
