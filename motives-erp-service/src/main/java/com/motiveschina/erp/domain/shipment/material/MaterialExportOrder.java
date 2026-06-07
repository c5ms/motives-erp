package com.motiveschina.erp.domain.shipment.material;

import com.motiveschina.erp.domain.core.model.BookingProgress;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.core.model.ConsigneeType;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.commission.ShipmentBooking;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;

@Table(name = "material_export_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialExportOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "loading_no", length = 100)
    private String loadingNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "buyer_type", length = 20)
    private BuyerType buyerType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_customer_id")
    private Customer buyerCustomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id")
    private Company buyerCompany;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_factory_id")
    private Factory buyerFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_customer_id")
    private Customer finalCustomer;

    @Enumerated(EnumType.STRING)
    @Column(name = "consignee_type", length = 20)
    private ConsigneeType consigneeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_customer_id")
    private Customer consigneeCustomer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "consignee_factory_id")
    private Factory consigneeFactory;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_mode", length = 30)
    private MaterialExportBiz biz;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 20)
    private Incoterms incoterms;

    @Column(name = "transport_type", length = 50)
    private String transportType;

    @Column(name = "shipment_date")
    private LocalDate shipmentDate;

    @Column(name = "remark", length = 1000)
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private ShipmentBooking booking;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialExportOrderStatus status = MaterialExportOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_progress", length = 20)
    private BookingProgress bookingProgress = BookingProgress.NONE;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_progress", length = 20)
    private ExportProgress exportProgress = ExportProgress.NONE;

    public void complete() {
        AssertionUtils.must(this.status == MaterialExportOrderStatus.DRAFT, "只有草稿可完成");
        this.status = MaterialExportOrderStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(this.status == MaterialExportOrderStatus.COMPLETED, "只有已完成可撤销");
        this.status = MaterialExportOrderStatus.DRAFT;
    }

    public boolean canDelete() {
        if (this.status != MaterialExportOrderStatus.DRAFT) return false;
        if (this.booking != null) return false;
        return true;
    }

    public boolean canEditGoods() {
        // 规则：提交订舱后不可编辑装箱明细，退单后恢复
        if (this.status != MaterialExportOrderStatus.DRAFT) return false;
        if (this.booking != null && !this.booking.getStatus().isRejected()) return false;
        return true;
    }

    // 规则：提交报关后不可编辑物料出货，退单后恢复
    public boolean canEditMaterialExports() {
        return this.exportProgress == ExportProgress.NONE || this.exportProgress == ExportProgress.REJECTED;
    }

    public boolean canActivateBooking() {
        return this.booking != null && this.booking.getStatus().isRejected();
    }

    public boolean canActivateExport() {
        return this.exportProgress == ExportProgress.REJECTED;
    }

    public void updateExportProgress(ExportProgress exportProgress) {
        this.exportProgress = exportProgress;
    }

    // 规则：物料外销时最终客户为空；生产用料出口时最终客户必填
    public void validateFinalCustomer() {
        if (this.biz == MaterialExportBiz.MATERIAL_EXPORT_FOR_SALE) {
            AssertionUtils.must(this.finalCustomer == null, "物料外销时最终客户应为空");
        } else {
            AssertionUtils.must(this.finalCustomer != null, "最终客户必填");
        }
    }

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

    public void updateBookingProgress() {
        this.bookingProgress = calculateBookingProgress();
    }

    private BookingProgress calculateBookingProgress() {
        if (this.booking == null) return BookingProgress.NONE;
        return switch (this.booking.getStatus()) {
            case PENDING -> BookingProgress.PENDING;
            case WAREHOUSING -> BookingProgress.WAREHOUSE_ARRANGING;
            case WAREHOUSED -> BookingProgress.WAREHOUSED;
            case COMPLETED -> BookingProgress.COMPLETED;
            case REJECTED -> BookingProgress.NONE;
        };
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.status == null) {
            this.status = MaterialExportOrderStatus.DRAFT;
        }
    }
}
