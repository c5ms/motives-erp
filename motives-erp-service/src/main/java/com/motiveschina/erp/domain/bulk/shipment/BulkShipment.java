package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.shipment.TransportType;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.jpa.StringListConverter;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Table(name = "bulk_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipment extends AbstractDomainRoot {

    /**
     * 编号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private No no;

    /**
     * 客户信息
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 发票号
     */
    @Column(name = "invoice_no", length = 50)
    private String invoiceNo;

    /**
     * 品名
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "product_names", columnDefinition = "JSON")
    private List<String> productNames = new ArrayList<>();

    /**
     * 款号
     */
    @Convert(converter = StringListConverter.class)
    @Column(name = "style_nos", columnDefinition = "JSON")
    private List<String> styleNos = new ArrayList<>();


    /**
     * 总件数
     */
    @Column(name = "quantity")
    private Integer quantity;

    /**
     * 总毛重
     */
    @Column(name = "gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal grossWeight;

    /**
     * 总净重
     */
    @Column(name = "net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal netWeight;

    /**
     * 实际走货船期
     */
    @Column(name = "actual_ship_date")
    private LocalDate actualShipDate;

    /**
     * 付款方式
     */
    // todo 是指成衣和客户的付款方式，一个出运单中涉及的多个订单的付款方式是统一的
    @Column(name = "payment_method", length = 20)
    private String paymentMethod;

    /**
     * 运输类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type", length = 30)
    private TransportType transportType;

    /**
     * 价格条款（如FOB、CIF）
     */
    @Column(name = "incoterms", length = 50)
    private String incoterms;


    /**
     * 总金额
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    /**
     * 币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 备注
     */
    @Column(name = "remark", length = 1000)
    private String remark;

    /**
     * 走货项目
     */
    @OneToMany(mappedBy = "bulkShipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkShipmentItem> items = new ArrayList<>();

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BulkShipmentStatus status = BulkShipmentStatus.DRAFT;

    /**
     * 核料状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "material_remain_status", length = 50)
    private BulkShipmentMaterialRemainStatus materialRemainStatus = BulkShipmentMaterialRemainStatus.PENDING;

    /**
     * 货运状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", length = 50)
    private BulkShipmentDeliveryStatus deliveryStatus = BulkShipmentDeliveryStatus.PENDING;

    /**
     * 货运单ID（受理后由物流协调写入）
     */
    @Column(name = "delivery_order_id")
    private Long deliveryOrderId;

    public void submit() {
        AssertionUtils.must(this.status == BulkShipmentStatus.DRAFT, "大货出运单状态无效");
        AssertionUtils.must(isCompleted(), "出运单信息不完整，无法提交");
        this.status = BulkShipmentStatus.EFFECTIVE;
    }

    public void revoke() {
        AssertionUtils.must(this.status == BulkShipmentStatus.EFFECTIVE, "大货出运单状态无效");
        this.status = BulkShipmentStatus.DRAFT;
    }

    public boolean isCompleted() {
        return this.customer != null && this.items != null && !this.items.isEmpty();
    }

    public boolean canDelete() {
        return this.status == BulkShipmentStatus.DRAFT;
    }


}
