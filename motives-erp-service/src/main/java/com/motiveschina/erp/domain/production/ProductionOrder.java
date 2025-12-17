package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.production.ProductionContractStatus;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 加工单
 * <p>
 * 用于处理加工业务，将生产计划中的生产需求转化为具体的加工任务。
 * 加工单创建后为草稿状态，提交后生效。
 */
@Entity
@Table(name = "production_order")
@Getter
@Setter
@FieldNameConstants
public class ProductionOrder extends AbstractDomainRoot {
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "加工单状态无效");

    /**
     * 编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 加工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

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
     * 加工模式
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "production_mode", nullable = false, length = 20)
    private ProductionMode productionMode;

    /**
     * 加工单类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ProductionOrderType type = ProductionOrderType.SALES_ORDER;

    /**
     * 交期
     */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductionOrderStatus status = ProductionOrderStatus.DRAFT;

    /**
     * 加工项
     */
    @OneToMany(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionOrderItem> items = new ArrayList<>();

    /**
     * 总加工数量
     */
    @Column(name = "total_quantity")
    private Integer totalQuantity = 0;

    /**
     * 加工合同
     */
    @OneToOne(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductionContract contract=new ProductionContract();

    /**
     * 提交加工单
     * <p>
     * 将草稿状态的加工单提交，提交后生效。
     */
    public void submit() {
        AssertionUtils.must(this.status == ProductionOrderStatus.DRAFT, INVALID_STATUS);
        this.status = ProductionOrderStatus.EFFECTIVE;
    }

    /**
     * 撤销加工单
     * <p>
     * 将已生效的加工单撤销回草稿状态。
     */
    public void revoke() {
        AssertionUtils.must(this.status == ProductionOrderStatus.EFFECTIVE, INVALID_STATUS);
        if (this.contract != null && this.contract.getStatus() == ProductionContractStatus.EFFECTIVE) {
            throw new IllegalStateException("已提交合同的加工单不能撤销");
        }
        this.status = ProductionOrderStatus.DRAFT;
    }

    /**
     * 重新计算加工总金额
     * <p>
     * 根据当前所有加工明细的数量和加工单价，汇总出加工总金额。
     */
    public void recalculateTotalAmount() {
        if (this.contract == null) {
            return;
        }
        var unitPrice = Objects.requireNonNullElse(this.contract.getUnitPrice(), BigDecimal.ZERO);
        var totalQuantity = calculateTotalQuantity();
        this.contract.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(totalQuantity)));
    }

    /**
     * 计算并设置总加工数量
     * <p>
     * 根据所有加工明细的数量自动合计。
     */
    public Integer calculateTotalQuantity() {
        if (this.items == null || this.items.isEmpty()) {
            this.totalQuantity = 0;
            return this.totalQuantity;
        }
        var quantity = this.items.stream()
            .filter(Objects::nonNull)
            .flatMap(item -> item.getDetails() != null ? item.getDetails().stream() : java.util.stream.Stream.<ProductionOrderDetail>empty())
            .filter(Objects::nonNull)
            .map(ProductionOrderDetail::getQuantity)
            .filter(Objects::nonNull)
            .mapToInt(Integer::intValue)
            .sum();
        this.totalQuantity = quantity;
        return this.totalQuantity;
    }


}
