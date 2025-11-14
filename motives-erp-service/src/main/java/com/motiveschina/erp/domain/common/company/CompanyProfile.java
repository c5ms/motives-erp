package com.motiveschina.erp.domain.common.company;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "company_profile")
@Getter
@Setter
public class CompanyProfile extends AbstractDomainRoot {

    @Column(name = "name_cn", nullable = false, length = 200)
    private String nameCn;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "unified_code", length = 100)
    private String unifiedCode;

    @Column(name = "address_cn", nullable = false, length = 500)
    private String addressCn;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    @Column(name = "signing_location", length = 200)
    private String signingLocation;

    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "contact_person", nullable = false, length = 100)
    private String contactPerson;

    @Column(name = "website", length = 200)
    private String website;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "bank_name", length = 200)
    private String bankName;

    @Column(name = "bank_address", length = 500)
    private String bankAddress;

    @Column(name = "swift_code", length = 50)
    private String swiftCode;

    @Column(name = "bank_account", length = 100)
    private String bankAccount;

    @Column(name = "is_default")
    private Boolean isDefault;

    public void asDefault(){
        this.isDefault = true;
    }

    public void asNotDefault(){
        this.isDefault = false;
    }
}
