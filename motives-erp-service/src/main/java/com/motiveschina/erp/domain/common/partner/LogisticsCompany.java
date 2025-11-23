package com.motiveschina.erp.domain.common.partner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Entity
@Table(name = "logistics_company")
@Getter
@Setter
@FieldNameConstants
public class LogisticsCompany extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode DUPLICATE_NAME = SimpleErrorCode.of("DUPLICATE_NAME", "物流公司名称已存在");
    public static final ErrorCode DUPLICATE_SHORT_NAME = SimpleErrorCode.of("DUPLICATE_SHORT_NAME", "物流公司简称已存在");

    @Column(name = "name", nullable = false, length = 200)
    private String name; // 物流公司名称

    @Column(name = "name_en", length = 200)
    private String nameEn; // 物流公司名称（英文）

    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName; // 物流公司简称

    @Column(name = "country", length = 100)
    private String country; // 国家

    @Column(name = "region", length = 100)
    private String region; // 地区

    @Column(name = "legal_representative", length = 100)
    private String legalRepresentative; // 法人代表

    @Column(name = "registered_capital", length = 20)
    private String registeredCapital; // 注册资本

    @Column(name = "unified_code", length = 100)
    private String unifiedCode; // 统一信用代码

    @Column(name = "address", length = 500)
    private String address; // 地址

    @Column(name = "address_en", length = 500)
    private String addressEn; // 地址（英文）

    @Column(name = "phone", length = 50)
    private String phone; // 电话

    @Column(name = "fax", length = 50)
    private String fax; // 传真

    @Column(name = "email", length = 100)
    private String email; // 邮箱

    @Column(name = "bank_name", length = 200)
    private String bankName; // 开户行

    @Column(name = "bank_address", length = 500)
    private String bankAddress; // 银行地址

    @Column(name = "swift_code", length = 50)
    private String swiftCode; // SwiftCode

    @Column(name = "bank_account", length = 100)
    private String bankAccount; // 银行账户

    @Column(name = "remark", length = 1000)
    private String remark; // 备注

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT; // 默认草稿

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "logisticsCompany")
    private List<LogisticsCompanyContact> contacts = new ArrayList<>(); // 联系人列表



    public LogisticsCompany setContacts(List<LogisticsCompanyContact> contacts) {
        this.contacts.clear();
        this.contacts.addAll(contacts);
        this.contacts.forEach(contact -> contact.setLogisticsCompany(this));
        return this;
    }

    public Optional<LogisticsCompanyContact> findContact(Long id) {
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
