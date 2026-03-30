package com.motiveschina.erp.domain.material.receive;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@EqualsAndHashCode
public class MaterialPurchaseReceiptDelivery {

    @Column(name = "factory_id")
    private Long factoryId;

    @Column(name = "delivery_address", length = 200)
    private String deliveryAddress;

    @Column(name = "delivery_contact", length = 50)
    private String deliveryContact;

    @Column(name = "delivery_phone", length = 30)
    private String deliveryPhone;
}