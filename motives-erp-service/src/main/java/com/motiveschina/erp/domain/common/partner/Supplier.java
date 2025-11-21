package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "supplier")
@Getter
@Setter
public class Supplier extends AbstractDomainRoot {
    public final static ErrorCode ERROR_SUPPLIER_NAME_EXISTS = SimpleErrorCode.of("ERROR_SUPPLIER_NAME_EXISTS", "供应商名称已存在");
    public final static ErrorCode ERROR_SUPPLIER_SHORT_NAME_EXISTS = SimpleErrorCode.of("ERROR_SUPPLIER_SHORT_NAME_EXISTS", "供应商简称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "只有草稿状态可以删除");

    @Column(name = "name", nullable = false, length = 200)
    private String name;// 供应商名称

    @Column(name = "name_en", length = 200)
    private String nameEn;// 供应商英文名称

    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName;// 供应商简称

    @Column(name = "is_fabric" , nullable = false)
    private Boolean isFabric;// 供应商是否为面料供应商

    @Column(name = "is_accessory" , nullable = false)
    private Boolean isAccessory;// 供应商是否为辅料供应商

    @Column(name = "country", nullable = false, length = 100)
    private String country;// 所属国家

    @Column(name = "region", nullable = false, length = 200)
    private String region;// 所属地区

    @Column(name = "category", nullable = false, length = 10)
    private String category;// 供应商类别

    @Column(name = "source", nullable = false, length = 10)
    private String source; // 供应商来源

    @Column(name = "nature", nullable = false, length = 10)
    private String nature;// 供应商性质

    @Column(name = "legal_representative", nullable = false, length = 100)
    private String legalRepresentative;// 法定代表人

    @Column(name = "phone", nullable = false, length = 50)
    private String phone;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "unified_code", nullable = false, length = 100)
    private String unifiedCode; // 统一信用代码

    @Column(name = "address", nullable = false, length = 500)
    private String address;// 供应商地址

    @Column(name = "address_en", length = 500)
    private String addressEn;// 供应商英文地址

    @Column(name = "register_date", nullable = false)
    private LocalDate registerDate;// 注册日期

    @Column(name = "registered_capital", nullable = false)
    private BigDecimal registeredCapital;// 注册资金

    @Column(name = "annual_sales", nullable = false)
    private BigDecimal annualSales;// 年销售额

    @Column(name = "employee_number", nullable = false)
    private Integer employeeNumber;// 员工人数

    @Column(name = "company_area")
    private BigDecimal companyArea;// 公司面积

    @Column(name = "remark", length = 500)
    private String remark;// 备注

    @Column(name = "is_grs_certification" , nullable = false)
    private Boolean isGrsCertification;// 是否GRS认证

    @Column(name = "is_oversea" , nullable = false)
    private Boolean isOversea;// 是否海外

    @Column(name = "payment_method", nullable = false, length = 200)
    private String paymentMethod;// 付款方式

    @Column(name = "swift_code", nullable = false, length = 20)
    private String swiftCode;// SWIFT码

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
