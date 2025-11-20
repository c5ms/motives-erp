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
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "name_en", length = 100)
    private String nameEn;

    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName;

    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @Column(name = "address_en", length = 500)
    private String addressEn;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    @Column(name = "region", nullable = false, length = 100)
    private String region;

    @Column(name = "legal_representative", nullable = false, length = 100)
    private String legalRepresentative;

    @Column(name = "unified_code", nullable = false, length = 100)
    private String unifiedCode; // 统一信用代码

    @Column(name = "payment_method", nullable = false, length = 100)
    private String paymentMethod;

    @Column(name = "factory_type", nullable = false, length = 100)
    private String factoryType;

    @Column(name = "cooperation_date")
    private LocalDate cooperationDate;

    @Column(name = "remark", length = 2000)
    private String remark;

    @Column(name = "bank", nullable = false, length = 100)
    private String bank;

    @Column(name = "bank_address", nullable = false, length = 100)
    private String bankAddress;

    @Column(name = "bank_account", nullable = false, length = 100)
    private String bankAccount;

    @Column(name = "swift_code", nullable = false, length = 20)
    private String swiftCode;

    @Column(name = "is_oversea" , nullable = false)
    private Boolean isOversea;

    @Column(name = "import_export_right", nullable = false)
    private Boolean importExportRight;

    @Column(name = "payment_term", nullable = false)
    private Integer paymentTerm;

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
