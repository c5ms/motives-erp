package com.motiveschina.erp.domain.shared.enums;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Embeddable
public class PartnerInfo {

    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type")
    private PartnerType type;

    @Column(name = "partner_id")
    private Long id;

    @Column(name = "partner_name")
    private String name;

    @Column(name = "partner_phone")
    private String phone;

    @Column(name = "partner_address")
    private String address;

}
