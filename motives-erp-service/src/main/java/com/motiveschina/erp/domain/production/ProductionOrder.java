package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.clause.Clause;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Factory;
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
     * 我方公司抬头
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_profile_id")
    private CompanyProfile companyProfile;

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
     * 合同条款
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clause_id")
    private Clause clause;

    /**
     * 合同条款内容
     */
    @Lob
    @Column(name = "clause_content")
    private String clauseContent;

    /**
     * 签约地点
     */
    @Column(name = "signing_place", length = 50)
    private String signingPlace;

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
     * 加工费用
     */
    @Embedded
    private ProductionOrderFee fee = ProductionOrderFee.empty();

    /**
     * 总加工数量
     */
    @Column(name = "total_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalQuantity = BigDecimal.ZERO;

    /**
     * 加工合同
     */
    @OneToOne(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProductionContract contract;

    /**
     * 提交加工单
     * <p>
     * 将草稿状态的加工单提交，提交后生效。
     */
    public void submit() {
        AssertionUtils.must(this.status == ProductionOrderStatus.DRAFT, INVALID_STATUS);
        this.status = ProductionOrderStatus.SUBMITTED;
    }

    /**
     * 撤销加工单
     * <p>
     * 将已提交的加工单撤销回草稿状态。
     */
    public void revoke() {
        AssertionUtils.must(this.status == ProductionOrderStatus.SUBMITTED, INVALID_STATUS);
        this.status = ProductionOrderStatus.DRAFT;
    }

    /**
     * 重新计算加工总金额
     * <p>
     * 根据当前所有加工明细的数量和加工单价，汇总出加工总金额。
     */
    public void recalculateTotalAmount() {
        if (this.fee == null) {
            this.fee = ProductionOrderFee.empty();
        }
        var unitPrice = Objects.requireNonNullElse(this.fee.getUnitPrice(), BigDecimal.ZERO);
        var totalQuantity = calculateTotalQuantity();
        this.fee.setTotalAmount(unitPrice.multiply(totalQuantity));
    }

    /**
     * 计算并设置总加工数量
     * <p>
     * 根据所有加工明细的数量自动合计。
     */
    public BigDecimal calculateTotalQuantity() {
        if (this.items == null || this.items.isEmpty()) {
            this.totalQuantity = BigDecimal.ZERO;
            return this.totalQuantity;
        }
        var quantity = this.items.stream()
            .filter(Objects::nonNull)
            .flatMap(item -> item.getDetails() != null ? item.getDetails().stream() : java.util.stream.Stream.<ProductionOrderDetail>empty())
            .filter(Objects::nonNull)
            .map(ProductionOrderDetail::getQuantity)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalQuantity = quantity;
        return this.totalQuantity;
    }


}
