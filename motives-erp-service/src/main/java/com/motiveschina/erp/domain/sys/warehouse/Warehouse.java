package com.motiveschina.erp.domain.sys.warehouse;

import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "sys_warehouse")
@FieldNameConstants
public class Warehouse extends AbstractDomainRoot {

    @Column(name = "name", length = 200)
    private String name;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "short_name", length = 100)
    private String shortName;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "contact_phone", length = 50)
    private String contactPhone;

    @Column(name = "remark", length = 2000)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private WarehouseType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarder_id")
    private Forwarder forwarder;

    public void enable() {
        this.status = PartnerStatus.ENABLED;
    }

    public void disable() {
        this.status = PartnerStatus.DISABLED;
    }

    public void submit() {
        this.status = PartnerStatus.ENABLED;
    }
}
