package com.motiveschina.erp.domain.shipment.commission;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.TransportMode;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 运输委托单
 * 定位：领域层聚合根
 */
@Table(name = "transport_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class TransportOrder extends AbstractDomainRoot {

    // 单据编号，CY开头
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 出货账户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 运输方式
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_mode", length = 30)
    private TransportMode transportMode;

    // 状态
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TransportOrderStatus status = TransportOrderStatus.DRAFT;

    // 起运地地址
    @Column(name = "pickup_address", length = 500)
    private String pickupAddress;

    // 装货联系人
    @Column(name = "pickup_contact", length = 100)
    private String pickupContact;

    // 装货联系电话
    @Column(name = "pickup_contact_phone", length = 50)
    private String pickupContactPhone;

    // 通知人
    @Column(name = "notifier", length = 100)
    private String notifier;

    // 目的地地址
    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    // 到货联系人
    @Column(name = "delivery_contact", length = 100)
    private String deliveryContact;

    // 到货联系电话
    @Column(name = "delivery_contact_phone", length = 50)
    private String deliveryContactPhone;

    // 要求完成日期
    @Column(name = "required_completion_date")
    private LocalDate requiredCompletionDate;

    // 货物描述
    @Column(name = "goods_description", length = 1000)
    private String goodsDescription;

    // 数量
    @Column(name = "quantity")
    private Integer quantity;

    // 毛重
    @Column(name = "gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeight;

    // 体积
    @Column(name = "volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal volume;

    // 货值金额
    @Column(name = "goods_value", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal goodsValue;

    // 货值币种
    @Column(name = "goods_value_currency", length = 10)
    private String goodsValueCurrency;

    // 出运理由
    @Column(name = "transport_reason", length = 500)
    private String transportReason;

    // 费用承担方
    @Column(name = "fee_bearer", length = 100)
    private String feeBearer;

    // 费用明细
    @OneToMany(mappedBy = "transportOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransportFee> fees = new ArrayList<>();

    // 船务审核人
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    // 创建日期
    @Column(name = "created_date")
    private LocalDate createdDate;

    public boolean canDelete() {
        return this.status.isDraft();
    }

    public boolean canEdit() {
        return this.status.isDraft();
    }

    public void complete() {
        AssertionUtils.must(this.status.isDraft(), "只有草稿可完成");
        this.status = TransportOrderStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(this.status.isCompleted(), "只有已完成可撤销");
        this.status = TransportOrderStatus.DRAFT;
    }

    public void addFee(TransportFee fee) {
        if (!this.fees.contains(fee)) {
            this.fees.add(fee);
            fee.setTransportOrder(this);
        }
    }

    public void removeFee(Long feeId) {
        this.fees.removeIf(fee -> fee.hasTheSameId(feeId));
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.status == null) {
            this.status = TransportOrderStatus.DRAFT;
        }
    }
}
