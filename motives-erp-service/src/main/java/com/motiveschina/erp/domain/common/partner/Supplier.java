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
@Table(name = "com_supplier")
@Getter
@Setter
public class Supplier extends AbstractDomainRoot {
    public final static ErrorCode ERROR_SUPPLIER_NAME_EXISTS = SimpleErrorCode.of("ERROR_SUPPLIER_NAME_EXISTS", "供应商名称已存在");
    public final static ErrorCode ERROR_SUPPLIER_SHORT_NAME_EXISTS = SimpleErrorCode.of("ERROR_SUPPLIER_SHORT_NAME_EXISTS", "供应商简称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "name", nullable = false, length = 200)
    private String name;// 供应商名称

    @Column(name = "name_en", length = 200)
    private String nameEn;// 供应商英文名称

    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName;// 供应商简称

    @Column(name = "is_fabric" )
    private Boolean isFabric;// 供应商是否为面料供应商

    @Column(name = "is_accessory" )
    private Boolean isAccessory;// 供应商是否为辅料供应商

    @Column(name = "country", length = 100)
    private String country;// 所属国家

    @Column(name = "region", length = 200)
    private String region;// 所属地区

    @Column(name = "category", length = 10)
    private String category;// 供应商类别

    @Column(name = "source", length = 10)
    private String source; // 供应商来源

    @Column(name = "nature", length = 10)
    private String nature;// 供应商性质

    @Column(name = "legal_representative", length = 100)
    private String legalRepresentative;// 法定代表人

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "fax", length = 50)
    private String fax;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "unified_code", length = 100)
    private String unifiedCode; // 统一信用代码

    @Column(name = "address", length = 500)
    private String address;// 供应商地址

    @Column(name = "address_en", length = 500)
    private String addressEn;// 供应商英文地址

    @Column(name = "register_date")
    private LocalDate registerDate;// 注册日期

    @Column(name = "registered_capital")
    private BigDecimal registeredCapital;// 注册资金

    @Column(name = "annual_sales")
    private BigDecimal annualSales;// 年销售额

    @Column(name = "employee_number")
    private Integer employeeNumber;// 员工人数

    @Column(name = "company_area")
    private BigDecimal companyArea;// 公司面积

    @Column(name = "remark", length = 500)
    private String remark;// 备注

    @Column(name = "is_grs_certification")
    private Boolean isGrsCertification = false;// 是否GRS认证

    @Column(name = "is_oversea")
    private Boolean isOversea = false;// 是否海外

    @Column(name = "payment_method", length = 200)
    private String paymentMethod;// 付款方式

    @Column(name = "swift_code", length = 20)
    private String swiftCode;// SWIFT码

    @Column(name = "bank_name", length = 200)
    private String bankName; // 开户行

    @Column(name = "bank_account", length = 100)
    private String bankAccount; // 银行账户

    @Column(name = "bank_address", length = 500)
    private String bankAddress; // 银行地址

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
