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
import org.springframework.util.CollectionUtils;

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
    private ExecutionBudgetStatus budgetStatus = ExecutionBudgetStatus.UNFINISHED;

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
    void tidyState() {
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
    }

    public void updateBudgetStatus(List<SalesOrder> orderList) {
        if (CollectionUtils.isEmpty(orderList)) {
            this.budgetStatus = ExecutionBudgetStatus.DONE;
            return;
        }

        long noBudgetOrderCount = orderList.stream()
                .filter(item -> OrderBudgetStatus.NONE.equals(item.getOrderBudgetStatus()))
                .count();

        if (noBudgetOrderCount == 0) {
            this.budgetStatus = ExecutionBudgetStatus.DONE;
        } else if (noBudgetOrderCount == orderList.size()) {
            this.budgetStatus = ExecutionBudgetStatus.UNFINISHED;
        } else {
            this.budgetStatus = ExecutionBudgetStatus.PARTIALLY_DONE;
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
}
