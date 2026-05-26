package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 出运单
 * 定位：领域层核心实体
 */
@Table(name = "shipment_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentOrder extends AbstractDomainRoot {

    // 用户输入 唯一编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 用户输入 装柜号
    @Column(name = "loading_no", length = 100)
    private String loadingNo;

    // 用户输入 客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 用户输入 收货工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    // 用户输入 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 用户输入 发票号（单个）
    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    // 用户输入 付款方式
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    // 用户输入 贸易术语
    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 20)
    private Incoterms incoterms;

    // 用户输入 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 用户关联 关联的出运订舱单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private ShipmentBooking booking;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentOrderStatus status = ShipmentOrderStatus.DRAFT;

    // 规则：只有草稿可删除
    public boolean canDelete() {
        return this.status == ShipmentOrderStatus.DRAFT;
    }

    // 规则：只有草稿可生效
    public void effect() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.DRAFT, "只有草稿可生效");
        this.status = ShipmentOrderStatus.EFFECTIVE;
    }

    // 规则：只有生效可出运
    public void ship() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.EFFECTIVE, "只有生效可出运");
        this.status = ShipmentOrderStatus.SHIPPED;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.goodType == null) {
            this.goodType = GoodType.BULK;
        }
        if (this.status == null) {
            this.status = ShipmentOrderStatus.DRAFT;
        }
    }
}