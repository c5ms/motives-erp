package com.motiveschina.erp.domain.purchase;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.shared.no.No;
import com.motiveschina.erp.domain.shared.no.NoJpaConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_shipment")
@Getter
@Setter
@FieldNameConstants
public class PurchaseShipment extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_contract_id", nullable = false)
    private PurchaseContract purchaseContract;

    @Convert(converter = NoJpaConverter.class)
    @Column(name = "no", length = 50)
    private No no;

    @Enumerated(EnumType.STRING)
    @Column(name = "destination_type", length = 20)
    private PurchaseShipmentDestination destinationType = PurchaseShipmentDestination.FACTORY;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id", nullable = false)
    private Factory factory;

    @Column(name = "consignee", length = 100)
    private String consignee;

    @Column(name = "shipment_date")
    private LocalDate shipmentDate;

    @Column(name = "address", length = 200)
    private String address;

    @Column(name = "tel", length = 30)
    private String tel;

    @Column(name = "contact", length = 50)
    private String contact;

    @Column(name = "remark", length = 500)
    private String remark;

    @OneToMany(mappedBy = "purchaseShipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseShipmentItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_progress", length = 20)
    private PurchaseShipmentProgress progress = PurchaseShipmentProgress.NOT_SENT;

}

