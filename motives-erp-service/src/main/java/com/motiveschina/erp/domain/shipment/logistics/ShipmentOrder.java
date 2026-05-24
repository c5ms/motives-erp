package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.CustomsType;
import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "customs_type", length = 30)
    private CustomsType customsType = CustomsType.EXPORT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sellers_id")
    private Company sellers;

    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @OneToMany(mappedBy = "shipmentOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShipmentFee> fees = new ArrayList<>();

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

    @Column(name = "container_type", length = 50)
    private String containerType;

    @Column(name = "container_quantity")
    private Integer containerQuantity;

    @Column(name = "transport_type", length = 50)
    private String transportType;

    @Column(name = "packing_description", length = 500)
    private String packingDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    public boolean canDelete() {
        return this.status == ShipmentOrderStatus.DRAFT;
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
    }
}
