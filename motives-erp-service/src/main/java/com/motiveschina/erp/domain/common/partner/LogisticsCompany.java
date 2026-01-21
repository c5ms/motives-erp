package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@Entity
@Table(name = "com_logistics_company")
@FieldNameConstants
public class LogisticsCompany extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode DUPLICATE_NAME = SimpleErrorCode.of("DUPLICATE_NAME", "物流公司名称已存在");
    public static final ErrorCode DUPLICATE_SHORT_NAME = SimpleErrorCode.of("DUPLICATE_SHORT_NAME", "物流公司简称已存在");

    @Column(name = "name", length = 200)
    private String name;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "short_name", length = 100)
    private String shortName;

    @Column(name = "country", length = 100)
    private String country;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    @Column(name = "legal_representative", length = 100)
    private String legalRepresentative;

    @Column(name = "registered_capital", length = 20)
    private String registeredCapital;

    @Column(name = "unified_code", length = 100)
    private String unifiedCode;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "contact_name", length = 100)
    private String contactName;

    @Column(name = "contact_phone", length = 100)
    private String contactPhone;

    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    @Column(name = "payment_term", length = 100)
    private String paymentTerm;

    @Column(name = "settlement_currency", length = 50)
    private String settlementCurrency;

    @Column(name = "bank", length = 200)
    private String bank;

    @Column(name = "bank_address", length = 500)
    private String bankAddress;

    @Column(name = "bank_account", length = 100)
    private String bankAccount;

    @Column(name = "swift_code", length = 50)
    private String swiftCode;

    @Column(name = "remark", length = 2000)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT;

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
