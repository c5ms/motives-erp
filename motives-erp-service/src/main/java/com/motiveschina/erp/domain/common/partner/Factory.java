package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "factory")
@Getter
@Setter
public class Factory extends AbstractDomainRoot {

    public final static ErrorCode ERROR_FACTORY_NAME_EXISTS = SimpleErrorCode.of("ERROR_FACTORY_NAME_EXISTS", "加工厂名称已存在");
    public final static ErrorCode ERROR_FACTORY_SHORT_NAME_EXISTS = SimpleErrorCode.of("ERROR_FACTORY_SHORT_NAME_EXISTS", "加工厂简称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "只有草稿状态可以删除");

    @Column(name = "name", nullable = false, length = 100)
    private String name;// 加工厂名称

    @Column(name = "name_en", length = 100)
    private String nameEn;// 加工厂英文名称

    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName;// 加工厂简称

    @Column(name = "address", nullable = false, length = 500)
    private String address;// 加工厂地址

    @Column(name = "address_en", length = 500)
    private String addressEn;// 加工厂英文地址

    @Column(name = "country", nullable = false, length = 100)
    private String country;// 所属国家

    @Column(name = "region", nullable = false, length = 100)
    private String region;// 所属地区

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

    @Column(name = "payment_method", nullable = false, length = 100)
    private String paymentMethod;// 付款方式

    @Column(name = "type", nullable = false, length = 100)
    private String type;// 加工厂类别

    @Column(name = "cooperation_date")
    private LocalDate cooperationDate;// 合作日期

    @Column(name = "remark", length = 2000)
    private String remark;// 备注

    @Column(name = "bank", nullable = false, length = 100)
    private String bank;// 开户银行

    @Column(name = "bank_address", nullable = false, length = 100)
    private String bankAddress;// 开户银行地址

    @Column(name = "bank_account", nullable = false, length = 100)
    private String bankAccount;// 银行账号

    @Column(name = "swift_code", nullable = false, length = 20)
    private String swiftCode;// SWIFT码

    @Column(name = "is_oversea" , nullable = false)
    private Boolean isOversea;// 是否海外

    @Column(name = "import_export_right", nullable = false)
    private Boolean importExportRight;// 进出口权

    @Column(name = "payment_term", nullable = false)
    private Integer paymentTerm;// 付款账期

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT; // 加工厂状态

    // 关联实体
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "factory")
    private List<FactoryContact> contacts = new ArrayList<>();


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

    public Factory setContacts(List<FactoryContact> contacts) {
        this.contacts.clear();
        this.contacts.addAll(contacts);
        this.contacts.forEach(factoryContact -> factoryContact.setFactory(this));
        return this;
    }

    public Optional<FactoryContact> findContact(Long id) {
        return contacts.stream().filter(contact -> contact.getId().equals(id)).findFirst();
    }

}
