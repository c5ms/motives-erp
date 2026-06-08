package com.motiveschina.erp.domain.shipment.brokerage;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipment;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.shipment.material.MaterialExportOrder;
import com.motiveschina.erp.domain.shipment.bulk.BulkShipmentOrder;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import com.motiveschina.erp.framework.utils.AmountUtil;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 出口单
 * <p>
 * 业务定位：负责公司出口业务的单据
 */
@Table(name = "export_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ExportOrder extends AbstractDomainRoot {

    // ====== 公共信息 ======

    // 委托编号
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    // 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 价格条款（FOB、CIF等），创建时必填，提交后不可修改
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    // 关联出货单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_order_id")
    private BulkShipmentOrder bulkShipmentOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_export_order_id")
    private MaterialExportOrder materialExportOrder;

    // 相关发票（来自走货计划汇总）
    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    // 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // ====== 报关补充信息 ======

    // 买方类型
    @Enumerated(EnumType.STRING)
    @Column(name = "buyer_type", length = 20)
    private BuyerType buyerType;

    // 买方客户（当 buyerType=CUSTOMER）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_customer_id")
    private Customer buyerCustomer;

    // 买方主体（当 buyerType=COMPANY）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id")
    private Company buyerCompany;

    // 买方工厂（当 buyerType=FACTORY）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_factory_id")
    private Factory buyerFactory;

    // 最终客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_customer_id")
    private Customer finalCustomer;

    // 卖方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Company seller;

    // submit时判定 用于账目生成和查询过滤
    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

    // 申报地海关（4位海关代码）
    @Column(name = "custom_master", length = 4)
    private String customMaster;

    // 进出境海关（4位海关代码）
    @Column(name = "ie_custom", length = 4)
    private String ieCustom;

    // 启运国（出口场景：货物启运国，6位国家代码）
    @Column(name = "departure_country", length = 6)
    private String departureCountry;

    // 目的国（出口场景：货物运抵国，6位国家代码）
    @Column(name = "destination_country", length = 6)
    private String destinationCountry;

    // 贸易国（贸易发生地，6位国家代码）
    @Column(name = "trade_country", length = 6)
    private String tradeCountry;

    // 监管方式（海关监管方式代码，如0110一般贸易）
    @Column(name = "trade_mode", length = 100)
    private String tradeMode;

    // 征免性质（征免性质代码，如101一般征税）
    @Column(name = "exemption_nature", length = 100)
    private String exemptionNature;

    // 出口日期（货物报关出运的日期）
    @Column(name = "export_date")
    private LocalDate exportDate;

    // 总毛重
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 总净重
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 总纸箱数
    @Column(name = "total_boxes")
    private Integer totalCarton;

    // 总体积
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 总价值（来自走货计划总价汇总）
    @Column(name = "total_value", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalValue;

    // ====== 系统字段 ======

    // 报关单文件 ID
    @Column(name = "customs_file_id")
    private Long customsFileId;

    // 报关单生成时间
    @Column(name = "customs_generated_at")
    private LocalDate customsGeneratedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ExportOrderStatus status = ExportOrderStatus.PENDING;




    public void update(Collection<BulkShipment> bulkShipments) {
        if (bulkShipments == null || bulkShipments.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = null;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            return;
        }
        this.totalGrossWeight = bulkShipments.stream()
            .map(BulkShipment::getTotalGrossWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = bulkShipments.stream()
            .map(BulkShipment::getTotalNetWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = bulkShipments.stream()
            .mapToInt(s -> s.getCartonQuantity() != null ? s.getCartonQuantity() : 0)
            .sum();
        this.totalVolume = bulkShipments.stream()
            .map(BulkShipment::getTotalVolume)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = bulkShipments.stream()
            .map(BulkShipment::getTotalAmount)
            .filter(java.util.Objects::nonNull)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.invoiceNos = bulkShipments.stream()
            .map(BulkShipment::getInvoiceNo)
            .filter(java.util.Objects::nonNull)
            .toList();
    }

    public void updateFromMaterialExports(Collection<MaterialExport> materialExports) {
        if (materialExports == null || materialExports.isEmpty()) {
            this.totalGrossWeight = BigDecimal.ZERO;
            this.totalNetWeight = BigDecimal.ZERO;
            this.totalCarton = null;
            this.totalVolume = BigDecimal.ZERO;
            this.totalValue = BigDecimal.ZERO;
            this.invoiceNos = new ArrayList<>();
            return;
        }
        this.totalGrossWeight = materialExports.stream()
            .map(MaterialExport::getTotalGrossWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalNetWeight = materialExports.stream()
            .map(MaterialExport::getTotalNetWeight)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalCarton = null;
        this.totalVolume = materialExports.stream()
            .map(MaterialExport::getTotalVolume)
            .filter(java.util.Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalValue = materialExports.stream()
            .map(MaterialExport::getTotalAmount)
            .filter(java.util.Objects::nonNull)
            .map(AmountUtil::roundMoney)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.invoiceNos = new ArrayList<>();
    }

    public boolean canDelete() {
        return !this.status.isCompleted();
    }

    public boolean canEditWarehouseFields() {
        return this.status.isPending();
    }

    public void complete() {
        AssertionUtils.must(this.status.isPending(), "仅待处理可完成");
        this.status = ExportOrderStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(this.status.isCompleted(), "只有已完成可撤销");
        this.status = ExportOrderStatus.PENDING;
    }

    public boolean canRevoke() {
        return this.status.isCompleted();
    }

    public void determineBusinessMode() {
        var seller = this.seller;
        var shipmentOrder = this.bulkShipmentOrder;

            if (this.goodType == GoodType.MATERIAL) {
                    // 物料类型：国内卖方 + 国外买方
                    var buyerCompany = this.buyerCompany;
                    if (seller != null && seller.isDomestic() && buyerCompany != null && buyerCompany.isOverseas()) {
                        this.businessMode = BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION;
                        return;
                    }
                    this.businessMode = BusinessMode.MATERIAL_EXPORT_FOR_SALE;
                    return;
                } else {
            // 成衣类型：根据卖方地域区分
            boolean sellerOverseas = seller != null && Boolean.TRUE.equals(seller.getIsOverseas());
            this.businessMode = sellerOverseas ? BusinessMode.OVERSEAS_BULK_DELIVERY : BusinessMode.DOMESTIC_BULK_EXPORT;
            return;
        }
    }

    public boolean isPending() {
        return this.status.isPending();
    }

    public boolean isCompleted() {
        return this.status.isCompleted();
    }

    // 规则：退单 → CANCELLED，保留关联的出货单链接
    public void cancel() {
        AssertionUtils.must(!this.status.isCompleted() && !this.status.isRejected(), "已完成或已退单不可重复退单");
        this.status = ExportOrderStatus.REJECTED;
    }

    // 规则：激活 → PENDING，关联的出货单自动重锁
    public void activate() {
        AssertionUtils.must(this.status.isRejected(), "只有已退单可激活");
        this.status = ExportOrderStatus.PENDING;
    }

    public boolean canCancel() {
        return !this.status.isCompleted() && !this.status.isRejected();
    }

    public boolean canActivate() {
        return this.status.isRejected();
    }
}
