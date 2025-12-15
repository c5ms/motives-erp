package com.motiveschina.erp.domain.purchase;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

/**
 * 送货通知单
 *
 * 一个采购合同的物料什么时间，送多少，送到哪里
 *
 */
@Entity
@Table(name = "delivery_notes")
@Getter
@Setter
@FieldNameConstants
public class DeliveryNotes extends AbstractDomainRoot {

    /**
     * 采购单
     */
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id", nullable = false)
    private MaterialPurchaseOrder materialPurchaseOrder;

    /**
     * 采购合同号
     */
    @Convert(converter = NoJpaConverter.class)
    @Column(name = "purchase_contract_no", length = 50)
    private No purchaseContractNo;

    /**
     * 送货批次号
     */
    @Column(name = "lot_no", length = 50)
    private String lotNo;

    /**
     * 送货类型（工厂|仓库）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", length = 20)
    private DeliveryNotesTypeStatus deliveryType;

    /**
     * 工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    //TODO: 仓库

    /**
     * 收货方
     */
    @Column(name = "consignee", length = 100)
    private String consignee;

    /**
     * 到货日期
     */
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    /**
     * 地址
     */
    @Column(name = "address", length = 200)
    private String address;

    /**
     * 电话
     */
    @Column(name = "tel", length = 30)
    private String tel;

    /**
     * 联系人
     */
    @Column(name = "contact", length = 50)
    private String contact;

    /**
     * 供应商物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    /**
     * 品名
     */
    @Column(name = "supplier_product_no", length = 100)
    private String supplierProductNo;

    /**
     * 颜色
     */
    @Column(name = "color", length = 50)
    private String color;

    /**
     * 规格
     */
    @Column(name = "specification", length = 100)
    private String specification;

    /**
     * 成份
     */
    @Column(name = "composition", length = 100)
    private String composition;

    /**
     * 基本数量
     */
    @Column(name = "base_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal baseQty = BigDecimal.ZERO;

    /**
     * 基本单位
     */
    @Column(name = "base_unit", length = 20)
    private String baseUnit;

    /**
     * 发货数量
     */
    @Column(name = "qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal qty = BigDecimal.ZERO;

    /**
     * 采购单位
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * 转换比率
     */
    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 送货状态（未发出|已发出|已签收）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", length = 20)
    private DeliveryNotesDeliveryStatus deliveryStatus = DeliveryNotesDeliveryStatus.NOT_SENT;

    /**
     * 状态（草稿|提交）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private DeliveryNotesStatus status = DeliveryNotesStatus.DRAFT;

}