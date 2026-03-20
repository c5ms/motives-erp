package com.motiveschina.erp.domain.material.purchase;

import com.motiveschina.erp.domain.customs.sas.SasNptsEmlHead;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Table(name = "material_purchase_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialPurchaseShipment extends AbstractDomainRoot {

    // 出运委托ID
    @Column(name = "delivery_request_id", nullable = false)
    private Long deliveryRequestId;

    // 采购计划
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_schedule_id", nullable = false)
    private MaterialPurchaseSchedule purchaseSchedule;

    // 采购合同
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    // 大货订单ID
    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    // 所属客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 关联款式
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 物料
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 供应商
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 海关编码
    @Column(name = "hs_code", length = 30)
    private String hsCode;

    // 送仓编号，系统自动生成
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "warehouse_no", length = 32)
    private OrderNo warehouseNo;

    // 出运数量
    @Column(name = "ship_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shipQuantity = BigDecimal.ZERO;

    // 总毛重
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 总净重
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 总体积
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 总金额
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    // 是否已到仓
    @Column(name = "is_stocked", nullable = false)
    private Boolean isStocked = false;

    // 加贸手册
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    // 手册项号
    @Column(name = "eml_item_no")
    private Integer emlItemNo;

    // 供应商自报关
    @Column(name = "supplier_customs", nullable = false)
    private Boolean supplierCustoms = false;

    // 分票标注
    @Column(name = "spilt_label")
    private String splitLabel;

    // 价格条款（如 FOB、CIF）
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 品牌
    @Column(name = "brand", length = 100)
    private String brand;

    // 境内货源地
    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    // 项号
    @Column(name = "item_no")
    private Integer itemNo;

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (purchaseSchedule == null || shipQuantity == null || shipQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            totalAmount = null;
            return;
        }
        var schedule = purchaseSchedule;
        if (schedule.getUnitPrice() != null) {
            totalAmount = schedule.getUnitPrice().multiply(shipQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            totalAmount = null;
        }
    }
}
