package com.motiveschina.erp.domain.shipment.logistics;

import com.motiveschina.erp.domain.core.model.FeeAllocationMethod;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.core.model.Incoterms;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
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

    @Type(JsonType.class)
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    private List<String> invoiceNos = new ArrayList<>();

    @OneToMany(mappedBy = "shipmentOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShipmentFee> fees = new ArrayList<>();

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "product_name", length = 200)
    private String productName;

    @Column(name = "product_name_en", length = 200)
    private String productNameEn;

    @Column(name = "port_of_loading", length = 100)
    private String portOfLoading;

    @Column(name = "port_of_destination", length = 100)
    private String portOfDestination;

    @Column(name = "consignee", length = 100)
    private String consignee;

    @Column(name = "consignee_en", length = 100)
    private String consigneeEn;

    @Column(name = "consignee_address", length = 200)
    private String consigneeAddress;

    @Column(name = "notifier", length = 100)
    private String notifier;

    @Column(name = "loading_contact", length = 100)
    private String loadingContact;

    @Column(name = "warehouse_date")
    private LocalDate warehouseDate;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "incoterms", length = 20)
    private Incoterms incoterms;

    @Column(name = "packing_date")
    private LocalDate packingDate;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_allocation_method", length = 30)
    private FeeAllocationMethod feeAllocationMethod = FeeAllocationMethod.VOLUME;

    @Column(name = "total_estimated_qty")
    private Integer totalEstimatedQty;

    @Column(name = "total_estimated_weight", precision = 18, scale = 4)
    private BigDecimal totalEstimatedWeight;

    @Column(name = "total_estimated_volume", precision = 18, scale = 4)
    private BigDecimal totalEstimatedVolume;

    @Column(name = "total_actual_qty")
    private Integer totalActualQty;

    @Column(name = "total_actual_weight", precision = 18, scale = 4)
    private BigDecimal totalActualWeight;

    @Column(name = "total_actual_volume", precision = 18, scale = 4)
    private BigDecimal totalActualVolume;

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