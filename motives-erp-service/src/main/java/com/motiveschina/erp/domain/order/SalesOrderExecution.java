package com.motiveschina.erp.domain.order;

import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDateTime;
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
    @NotBlank
    @Column(name = "name", nullable = false, length = 50)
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
    private SalesOrderExecutionBudgetStatus budgetStatus = SalesOrderExecutionBudgetStatus.PENDING;

    /**
     * 物料需求计算状态
     */
    @Column(name = "mrp_status", nullable = false)
    private SalesOrderExecutionMrpStatus mrpStatus = SalesOrderExecutionMrpStatus.PENDING;

    /**
     * 物料需求生成时间
     */
    private LocalDateTime mrpGeneratedDate;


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
     * PO列表
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "customer_order_nos", columnDefinition = "JSON")
    private List<String> customerOrderNos = new ArrayList<>();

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

    public void close() {
        AssertionUtils.must(this.status == SalesOrderExecutionStatus.EFFECTIVE, SalesOrderExecution.INVALID_STATUS);
        this.status = SalesOrderExecutionStatus.CLOSED;
    }

    public void pendingMrp() {
        this.mrpStatus = SalesOrderExecutionMrpStatus.PENDING;
    }

    public void completeMrp() {
        this.mrpStatus = SalesOrderExecutionMrpStatus.  COMPLETED;
        this.mrpGeneratedDate = LocalDateTime.now();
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
        this.setCustomerOrderNos(
            orders.stream()
                .map(SalesOrder::getCustomerOrderNo)
                .distinct()
                .toList()
        );

        this.budgetStatus = this.getOrders().stream().allMatch(SalesOrder::isBudgetCompleted)
            ? SalesOrderExecutionBudgetStatus.COMPLETED
            : SalesOrderExecutionBudgetStatus.PENDING;
        if (this.getOrders().isEmpty()) {
            this.budgetStatus = SalesOrderExecutionBudgetStatus.PENDING;
        }
    }

    public void addOrders(List<SalesOrder> addedOrders) {
        for (SalesOrder addedOrder : addedOrders) {
            if (Objects.isNull(addedOrder.getExecutionId())) {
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
        return this.status == SalesOrderExecutionStatus.EFFECTIVE;
    }

    public void submitBudgets() {
        for (SalesOrder order : this.getOrders()) {
            if (!order.isBudgetCompleted()) {
                order.submitBudget();
            }
        }
    }
}
