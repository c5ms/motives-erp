package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.BookingProgress;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.sinosure.Sinosure;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;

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

    // 用户输入 卖方/出货账户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // 用户输入 买方类型
    @Enumerated(EnumType.STRING)
    @Column(name = "buyer_type", length = 20)
    private BuyerType buyerType;

    // 用户输入 买方客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_customer_id")
    private Customer buyerCustomer;

    // 用户输入 买方主体
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id")
    private Company buyerCompany;

    // 用户输入 买方工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_factory_id")
    private Factory buyerFactory;

    // 用户输入 最终客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_customer_id")
    private Customer finalCustomer;

    // 用户输入 收货方类型
    @Enumerated(EnumType.STRING)
    @Column(name = "consignee_type", length = 20)
    private ConsigneeType consigneeType;

    // 用户输入 收货方客户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_customer_id")
    private Customer consigneeCustomer;

    // 用户输入 收货方工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_factory_id")
    private Factory consigneeFactory;

    // 用户输入 货物类型
    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    // 用户输入 出货线路
    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private BusinessMode businessMode;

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

    // 用户输入 运输方式
    @Column(name = "transport_type", length = 50)
    private String transportType;

    // 用户输入 出货日期（货物从工厂/仓库发出的日期）
    @Column(name = "export_date")
    private LocalDate shipmentDate;

    // 用户输入 备注
    @Column(name = "remark", length = 1000)
    private String remark;

    // 用户关联 关联的出运订舱单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private ShipmentBooking booking;

    // 系统关联 关联的出口险单据
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sinosure_id")
    private Sinosure sinosure;

    // 状态机控制 只能通过方法修改
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentOrderStatus status = ShipmentOrderStatus.PROCESSING;

    // 订舱进展 由订舱单状态同步
    @Enumerated(EnumType.STRING)
    @Column(name = "booking_progress", length = 20)
    private BookingProgress bookingProgress = BookingProgress.NONE;

    // 出口进展 由出口单状态同步
    @Enumerated(EnumType.STRING)
    @Column(name = "export_progress", length = 20)
    private ExportProgress exportProgress = ExportProgress.NONE;

    // 规则：只有草稿或出货中且未关联出口单和订舱单可删除
    public boolean canDelete() {
        if (this.status == ShipmentOrderStatus.COMPLETED) {
            return false;
        }
        if (this.booking != null) {
            return false;
        }
        if (this.exportProgress != ExportProgress.NONE) {
            return false;
        }
        return true;
    }

    // 规则：只有出货中可完成
    public void complete() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.PROCESSING, "只有出货中可完成");
        this.status = ShipmentOrderStatus.COMPLETED;
    }

    // 规则：只有已完成可撤销
    public void revoke() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.COMPLETED, "只有已完成可撤销");
        this.status = ShipmentOrderStatus.PROCESSING;
    }

    // 规则：出货中且订舱未完成可编辑货物明细
    public boolean canEditGoods() {
        if (this.status != ShipmentOrderStatus.PROCESSING) {
            return false;
        }
        if (this.bookingProgress == BookingProgress.COMPLETED) {
            return false;
        }
        return true;
    }

    // 规则：买方类型校验
    public void validateBuyer() {
        AssertionUtils.must(this.buyerType != null, "买方类型必填");
        if (this.buyerType == BuyerType.CUSTOMER) {
            AssertionUtils.must(this.buyerCustomer != null, "买方客户必填");
            AssertionUtils.must(this.buyerCompany == null && this.buyerFactory == null, "买方只能选择客户");
        } else if (this.buyerType == BuyerType.COMPANY) {
            AssertionUtils.must(this.buyerCompany != null, "买方主体必填");
            AssertionUtils.must(this.company != this.buyerCompany, "卖方不能等于买方");
            AssertionUtils.must(this.buyerCustomer == null && this.buyerFactory == null, "买方只能选择主体");
        } else if (this.buyerType == BuyerType.FACTORY) {
            AssertionUtils.must(this.buyerFactory != null, "买方工厂必填");
            AssertionUtils.must(this.buyerCustomer == null && this.buyerCompany == null, "买方只能选择工厂");
        }
    }

    // 规则：收货方类型校验
    public void validateConsignee() {
        AssertionUtils.must(this.consigneeType != null, "收货方类型必填");
        if (this.consigneeType == ConsigneeType.CUSTOMER) {
            AssertionUtils.must(this.consigneeCustomer != null, "收货方客户必填");
            AssertionUtils.must(this.consigneeFactory == null, "收货方只能选择客户");
        } else if (this.consigneeType == ConsigneeType.FACTORY) {
            AssertionUtils.must(this.consigneeFactory != null, "收货方工厂必填");
            AssertionUtils.must(this.consigneeCustomer == null, "收货方只能选择工厂");
        }
    }

    // 规则：最终客户校验
    public void validateFinalCustomer() {
        if (this.businessMode == BusinessMode.MATERIAL_EXPORT_FOR_SALE) {
            AssertionUtils.must(this.finalCustomer == null, "物料外销时最终客户应为空");
        } else {
            AssertionUtils.must(this.finalCustomer != null, "最终客户必填");
        }
    }

    // 规则：更新订舱进展
    public void updateBookingProgress() {
        this.bookingProgress = calculateBookingProgress();
    }

    // 规则：计算订舱进展
    private BookingProgress calculateBookingProgress() {
        if (this.booking == null) {
            return BookingProgress.NONE;
        }
        return switch (this.booking.getStatus()) {
            case PENDING -> BookingProgress.PENDING;
            case WAREHOUSING -> BookingProgress.WAREHOUSE_ARRANGING;
            case WAREHOUSED -> BookingProgress.WAREHOUSED;
            case COMPLETED -> BookingProgress.COMPLETED;
        };
    }

    // 规则：更新出口进展
    public void updateExportProgress(ExportProgress exportProgress) {
        this.exportProgress = exportProgress;
    }

    // 规则：成衣出货时，从走货计划汇总发票号（用/分隔）
    public void updateInvoiceNoFromBulkShipments(List<BulkShipment> bulkShipments) {
        if (this.goodType != GoodType.BULK) {
            return; // 物料出货保持手动输入
        }
        this.invoiceNo = bulkShipments.stream()
            .map(BulkShipment::getInvoiceNo)
            .filter(StringUtils::isNotBlank)
            .distinct()
            .collect(Collectors.joining("/"));
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.goodType == null) {
            this.goodType = GoodType.BULK;
        }
        if (this.status == null) {
            this.status = ShipmentOrderStatus.PROCESSING;
        }
    }
}