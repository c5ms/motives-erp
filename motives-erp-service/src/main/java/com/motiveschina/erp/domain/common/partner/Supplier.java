package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "supplier")
@Getter
@Setter
public class Supplier extends AbstractDomainRoot {
    public final static ErrorCode ERROR_SUPPLIER_NAME_EXISTS = SimpleErrorCode.of("ERROR_SUPPLIER_NAME_EXISTS", "供应商名称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "name_en", length = 200)
    private String nameEn;

    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName;

    @Column(name = "type", nullable = false, length = 10)
    private String type;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    @Column(name = "region", nullable = false, length = 200)
    private String region;

    @Column(name = "category", nullable = false, length = 10)
    private String category;

    @Column(name = "source", nullable = false, length = 10)
    private String source;

    @Column(name = "nature", nullable = false, length = 10)
    private String nature;

    @Column(name = "legal_representative", nullable = false, length = 100)
    private String legalRepresentative;

    @Column(name = "unified_code", nullable = false, length = 100)
    private String unifiedCode; // 统一信用代码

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

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "grs_certification", nullable = false, length = 200)
    private String grsCertification;

    @Column(name = "is_grs_certification" , nullable = false)
    private Boolean isGrsCertification;

    @Column(name = "is_oversea" , nullable = false)
    private Boolean isOversea;

    @Column(name = "payment_method", nullable = false, length = 200)
    private String paymentMethod;

    @Column(name = "swift_code", nullable = false, length = 20)
    private String swiftCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT; // 供应商状态


    // 关联实体
    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupplierContact> contacts = new ArrayList<>();


    public Supplier setContacts(List<SupplierContact> contacts) {
        this.contacts.clear();
        this.contacts.addAll(contacts);
        this.contacts.forEach(contact -> contact.setSupplier(this));
        return this;
    }

    public Optional<SupplierContact> findContact(Long id) {
        return contacts.stream().filter(contact -> contact.getId().equals(id)).findFirst();
    }

    public void enable() {
        AssertionUtils.must(this.status == PartnerStatus.DISABLED, INVALID_STATUS);
        this.status = PartnerStatus.ENABLED;
    }

    public void disable() {
        AssertionUtils.must(this.status == PartnerStatus.ENABLED, INVALID_STATUS);
        this.status = PartnerStatus.DISABLED;
    }

    public void submit() {
        AssertionUtils.must(this.status == PartnerStatus.DRAFT, INVALID_STATUS);
        this.status = PartnerStatus.ENABLED;
    }
}
