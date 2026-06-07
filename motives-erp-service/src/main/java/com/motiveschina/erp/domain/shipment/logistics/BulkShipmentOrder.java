package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.BookingProgress;
import com.motiveschina.erp.domain.core.model.ExportProgress;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.shipment.exp.BulkShipment;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.shipment.sinosure.Sinosure;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 成衣走货单
 * 定位：领域层核心实体，承载着大货走货的执行责任
 */
@Table(name = "bulk_shipment_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkShipmentOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "loading_no", length = 100)
    private String loadingNo;

    // 出货账户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // 国外买方（有→国内出口，无→国外走货）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_company_id")
    private Company overseasBuyerCompany;

    // 客户 / 最终收货方
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "final_customer_id")
    private Customer customer;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 20)
    private Incoterms incoterms;

    @Column(name = "transport_type", length = 50)
    private String transportType;

    @Column(name = "export_date")
    private LocalDate shipmentDate;

    @Column(name = "remark", length = 1000)
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private ShipmentBooking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sinosure_id")
    private Sinosure sinosure;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BulkShipmentOrderStatus status = BulkShipmentOrderStatus.PROCESSING;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_progress", length = 20)
    private BookingProgress bookingProgress = BookingProgress.NONE;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_progress", length = 20)
    private ExportProgress exportProgress = ExportProgress.NONE;

    // 规则：由 overseasBuyerCompany 有无推导出货模式
    public BulkShipmentBiz deriveBiz() {
        return overseasBuyerCompany != null
            ? BulkShipmentBiz.DOMESTIC_BULK_EXPORT
            : BulkShipmentBiz.OVERSEAS_BULK_DELIVERY;
    }

    public boolean canDelete() {
        if (this.status == BulkShipmentOrderStatus.COMPLETED) return false;
        if (this.booking != null) return false;
        if (this.exportProgress != ExportProgress.NONE) return false;
        return true;
    }

    // 规则：提交出运委托或报关委托后不可编辑，必须两者都退单才能恢复编辑
    public boolean canEdit() {
        if (this.status != BulkShipmentOrderStatus.PROCESSING) return false;
        // 规则：booking 不为空且未退单时锁定
        if (this.booking != null && !this.booking.getStatus().isCancelled()) return false;
        // 规则：exportProgress 不为 NONE 且不为 CANCELLED 时锁定（CANCELLED 表示已退单，允许编辑）
        if (this.exportProgress != ExportProgress.NONE && this.exportProgress != ExportProgress.CANCELLED) return false;
        return true;
    }

    public boolean canActivateBooking() {
        return this.booking != null && this.booking.getStatus().isCancelled();
    }

    public boolean canActivateExport() {
        return this.exportProgress == ExportProgress.CANCELLED;
    }

    public void complete() {
        AssertionUtils.must(this.status == BulkShipmentOrderStatus.PROCESSING, "只有出货中可完成");
        this.status = BulkShipmentOrderStatus.COMPLETED;
    }

    public void revoke() {
        AssertionUtils.must(this.status == BulkShipmentOrderStatus.COMPLETED, "只有已完成可撤销");
        this.status = BulkShipmentOrderStatus.PROCESSING;
    }

    public void validate() {
        AssertionUtils.must(this.company != null, "出货账户必填");
        AssertionUtils.must(this.customer != null, "客户必填");
        if (this.overseasBuyerCompany != null) {
            AssertionUtils.must(this.company != this.overseasBuyerCompany, "卖方不能等于买方");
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
            case CANCELLED -> BookingProgress.NONE;
        };
    }

    public void updateExportProgress(ExportProgress exportProgress) {
        this.exportProgress = exportProgress;
    }

    public void updateInvoiceNoFromBulkShipments(List<BulkShipment> bulkShipments) {
        this.invoiceNo = bulkShipments.stream()
            .map(BulkShipment::getInvoiceNo)
            .filter(StringUtils::isNotBlank)
            .distinct()
            .collect(Collectors.joining("/"));
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        if (this.status == null) {
            this.status = BulkShipmentOrderStatus.PROCESSING;
        }
    }
}
