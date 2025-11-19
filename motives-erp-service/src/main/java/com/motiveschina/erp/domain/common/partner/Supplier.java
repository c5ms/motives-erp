package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.domain.shared.enums.PartnerStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "supplier")
@Getter
@Setter
@FieldNameConstants
public class Supplier extends AbstractDomainRoot {
    public final static ErrorCode ERROR_SUPPLIER_NAME_EXISTS = SimpleErrorCode.of("ERROR_SUPPLIER_NAME_EXISTS", "供应商名称已存在");


    @Column(name = "supplier_code", nullable = false, length = 20)
    private String supplierCode;

    @Column(name = "supplier_name", nullable = false, length = 200)
    private String supplierName;

    @Column(name = "supplier_name_en", length = 200)
    private String supplierNameEn;

    @Column(name = "supplier_short_name", nullable = false, length = 100)
    private String supplierShortName;

    @Column(name = "supplier_type", nullable = false, length = 10)
    private String supplierType;

    @Column(name = "region", nullable = false, length = 200)
    private String region;

    @Column(name = "supplier_category", nullable = false, length = 10)
    private String supplierCategory;

    @Column(name = "supplier_source", nullable = false, length = 10)
    private String supplierSource;

    @Column(name = "supplier_nature", nullable = false, length = 10)
    private String supplierNature;

    @Column(name = "legal_representative", nullable = false, length = 100)
    private String legalRepresentative;

    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @Column(name = "tax_no", nullable = false, length = 100)
    private String taxNo;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    @Column(name = "register_date", nullable = false)
    private LocalDateTime registerDate;

    @Column(name = "registered_capital", nullable = false)
    private BigDecimal registeredCapital;

    @Column(name = "annual_sales", nullable = false)
    private BigDecimal annualSales;

    @Column(name = "employee_number", nullable = false)
    private Integer employeeNumber;

    @Column(name = "company_area")
    private BigDecimal companyArea;

    // 关联实体
    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupplierContact> contacts = new ArrayList<>();

    @Column(name = "company_profile", nullable = false, length = 2000)
    private String companyProfile;

    @Column(name = "cooperation_main_customer", nullable = false, length = 2000)
    private String cooperationMainCustomer;

    @Column(name = "owned_equipment", length = 2000)
    private String ownedEquipment;

    @Column(name = "grs_certification", nullable = false, length = 200)
    private String grsCertification;

    @Column(name = "payment_method", nullable = false, length = 200)
    private String paymentMethod;

    @Column(name = "swift_code", nullable = false, length = 20)
    private String swiftCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT; // 供应商状态

    @Column(name = "is_disabled")
    private Boolean isDisabled;

    @Column(name = "disabled_date")
    private LocalDateTime disabledDate;
    public void disable() {
        this.isDisabled = true;
        this.disabledDate = LocalDateTime.now();
    }

    public void enable() {
        this.isDisabled = false;
        this.disabledDate = null;
    }

    public Supplier setContacts(List<SupplierContact> contacts) {
        this.contacts.clear();
        this.contacts.addAll(contacts);
        this.contacts.forEach(contact -> contact.setSupplier(this));
        return this;
    }

    public Optional<SupplierContact> findContact(Long id) {
        return contacts.stream().filter(contact -> contact.getId().equals(id)).findFirst();
    }

    public void submit() {
        this.status = PartnerStatus.ENABLED;
    }
}
