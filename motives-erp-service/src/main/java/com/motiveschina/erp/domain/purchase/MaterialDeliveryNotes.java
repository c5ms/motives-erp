package com.motiveschina.erp.domain.purchase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoType;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
 * 一个采购合同的物料什么时间，送到哪里
 *
 */
@Entity
@Table(name = "material_delivery_notes")
@Getter
@Setter
@FieldNameConstants
public class MaterialDeliveryNotes extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "送货通知单状态无效");

    /**
     * 采购单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_purchase_order_id", nullable = false)
    private MaterialPurchaseOrder materialPurchaseOrder;
    
    /**
     * 送货单号
     */
    @Column(name = "no", length = 50)
    private No no;

    /**
     * 送货目的地类型（工厂|仓库）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "destination_type", length = 20)
    private MaterialDeliveryDestinationType destinationType = MaterialDeliveryDestinationType.FACTORY;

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
     * 送货备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 送货单项
     */
    @OneToMany(mappedBy = "materialDeliveryNotes", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialDeliveryNotesItem> items = new ArrayList<>();

    /**
     * 送货进展（未发出|已发出|已签收）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_progress", length = 20)
    private MaterialDeliveryProgress deliveryProgress = MaterialDeliveryProgress.NOT_SENT;

    /**
     * 状态（草稿|提交）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialDeliveryNotesStatus status = MaterialDeliveryNotesStatus.DRAFT;

    public void init(){
        this.no = ServiceUtils.nextNo(NoType.MATERIAL_DELIVERY_NOTES);
    }

}