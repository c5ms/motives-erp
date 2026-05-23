package com.motiveschina.erp.domain.shipment.order;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.ShipmentProgress;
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

import java.time.LocalDate;

@Table(name = "shipment_order")
@Entity
@Getter
@Setter
@FieldNameConstants
public class ShipmentOrder extends AbstractDomainRoot {

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "no", unique = true, length = 50)
    private OrderNo no;

    @Column(name = "loading_no", length = 100)
    private String loadingNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @Enumerated(EnumType.STRING)
    @Column(name = "good_type", length = 20)
    private GoodType goodType = GoodType.BULK;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    @Column(name = "shipper", length = 100)
    private String shipper;

    @Column(name = "consignee", length = 100)
    private String consignee;

    @Column(name = "consignee_address", length = 200)
    private String consigneeAddress;

    @Column(name = "notifier", length = 100)
    private String notifier;

    @Column(name = "loading_contact", length = 100)
    private String loadingContact;

    @Column(name = "remark", length = 1000)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentOrderStatus status = ShipmentOrderStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_progress", length = 20)
    private ShipmentProgress shipmentProgress = ShipmentProgress.PENDING;

    @Column(name = "container_type", length = 50)
    private String containerType;

    @Column(name = "container_quantity")
    private Integer containerQuantity;

    @Column(name = "transport_type", length = 50)
    private String transportType;

    @Column(name = "packing_description", length = 500)
    private String packingDescription;

    public boolean canDelete() {
        return this.status == ShipmentOrderStatus.DRAFT;
    }

    public void submit(String generatedInvoiceNo) {
        AssertionUtils.must(this.status == ShipmentOrderStatus.DRAFT, "仅草稿可提交");
        this.status = ShipmentOrderStatus.EFFECTIVE;
        if (this.goodType == GoodType.MATERIAL && generatedInvoiceNo != null) {
            this.invoiceNo = generatedInvoiceNo;
        }
    }

    public void revoke() {
        AssertionUtils.must(this.status == ShipmentOrderStatus.EFFECTIVE, "仅生效可撤销");
        this.status = ShipmentOrderStatus.DRAFT;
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
        if (this.shipmentProgress == null) {
            this.shipmentProgress = ShipmentProgress.PENDING;
        }
    }
}
