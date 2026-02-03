package com.motiveschina.erp.domain.bulk.shipment;

import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.model.PartnerInfo;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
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

@Table(name = "bulk_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipment extends AbstractDomainRoot {

    /**
     * 出运单编号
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
     * 分类
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private BulkShipmentCategory category = BulkShipmentCategory.BULK;

    /**
     * 品名（中文）
     */
    @Column(name = "product_name_cn", length = 100)
    private String productNameCn;

    /**
     * 品名（英文）
     */
    @Column(name = "product_name_en", length = 200)
    private String productNameEn;

    // todo 明确每个角色是哪个方（我司、工厂、供应商、客户）
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="type", column=@Column(name = "shipper_type")),
        @AttributeOverride(name="id", column=@Column(name = "shipper_id")),
        @AttributeOverride(name="name", column=@Column(name = "shipper_name")),
        @AttributeOverride(name="phone", column=@Column(name = "shipper_phone")),
        @AttributeOverride(name="address", column=@Column(name = "shipper_address"))
    })
    private PartnerInfo shipper;

    /**
     * 收货人
     */
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="type", column=@Column(name = "consignee_type")),
        @AttributeOverride(name="id", column=@Column(name = "consignee_id")),
        @AttributeOverride(name="name", column=@Column(name = "consignee_name")),
        @AttributeOverride(name="phone", column=@Column(name = "consignee_phone")),
        @AttributeOverride(name="address", column=@Column(name = "consignee_address"))
    })
    private PartnerInfo consignee;

    /**
     * 通知人
     */
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="type", column=@Column(name = "notifier_type")),
        @AttributeOverride(name="id", column=@Column(name = "notifier_id")),
        @AttributeOverride(name="name", column=@Column(name = "notifier_name")),
        @AttributeOverride(name="phone", column=@Column(name = "notifier_phone")),
        @AttributeOverride(name="address", column=@Column(name = "notifier_address"))
    })
    private PartnerInfo notifier;

    /**
     * 起运地
     */
    @Column(name = "origin_port", length = 100)
    private String originPort;

    /**
     * 目的港
     */

    @Column(name = "destination_port", length = 100)
    private String destinationPort;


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
     * 抵运日期
     */
    @Column(name = "arrival_date")
    private LocalDate arrivalDate;

    /**
     * 到仓日期
     */
    @Column(name = "departure_date")
    private LocalDate departureDate;

    /**
     * 总箱数
     */
    @Column(name = "total_boxes")
    private Integer totalBoxes;

    /**
     * 体积
     */
    @Column(name = "volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal volume;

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
    private BulkShipmentTransportType transportType;

    /**
     * 价格条款（如FOB、CIF）
     */
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    /**
     * 是否分票报关
     */
    // todo 主要含义是指我司是否需要和供应商/工厂 分开报关（一个出运单涉及的多个订单一起报关，不是分发票进行报关）
    // todo 如果是合票报关 是谁发起 在哪里能确认
    @Column(name = "is_split_declaration")
    private Boolean isSplitDeclaration;

    /**
     * 是否合票出单
     */
    // todo 需要看业务对客户暴露的合法工厂来进行合票出单（例如一共5个工厂，业务只向客户暴露合法工厂3个，那剩下的两个工厂需要按那三个合法工厂合票暴露给客户）
    // todo 这里的票是指什么
    @Column(name = "is_combined_bill")
    private Boolean isCombinedBill;

    /**
     * 装箱时间
     */
    @Column(name = "packing_date")
    private LocalDate packingDate;

    /**
     * 集装箱规格
     */
    @Column(name = "packing_type", length = 100)
    private String packingType;

    /**
     * 集装箱数量
     */
    @Column(name = "packing_quantity")
    private Integer packingQuantity;

    /**
     * 货物装箱方式
     */
    @Column(name = "packing_method", length = 100)
    private String packingMethod;

    /**
     * 货物包装方式
     */
    @Column(name = "packing_packing", length = 100)
    private String packingPacking;


    /**
     * 装货联系人
     */
    @Column(name = "loading_contact", length = 100)
    private String loadingContact;

    /**
     * 装货联系电话
     */
    @Column(name = "loading_phone", length = 20)
    private String loadingPhone;

    /**
     * 费用承担方
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "cost_bearer", length = 50)
    private BulkShipmentRole costBearer;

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
     * 出运项目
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
