package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "factory")
@Getter
@Setter
@FieldNameConstants
public class Factory extends AbstractDomainRoot {

    public final static ErrorCode ERROR_FACTORY_NAME_EXISTS = SimpleErrorCode.of("ERROR_FACTORY_NAME_EXISTS", "加工厂名称已存在");

    @Column(name = "factory_code", nullable = false, length = 20)
    private String factoryCode;

    @Column(name = "factory_name", nullable = false, length = 100)
    private String factoryName;

    @Column(name = "factory_name_en", length = 100)
    private String factoryNameEn;

    @Column(name = "factory_short_name", nullable = false, length = 100)
    private String factoryShortName;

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

    @Column(name = "tax_no", nullable = false, length = 100)
    private String taxNo;

    @Column(name = "payment_method", nullable = false, length = 100)
    private String paymentMethod;

    @Column(name = "rmb_bank", length = 100)
    private String rmbBank;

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

    @Column(name = "main_products", length = 500)
    private String mainProducts;

    @Column(name = "main_customer", length = 500)
    private String mainCustomer;

    @Column(name = "monthly_production", length = 100)
    private String monthlyProduction;


    @Column(name = "is_disabled")
    private Boolean isDisabled;

    @Column(name = "disabled_date")
    private LocalDateTime disabledDate;


    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BizDictStatus status = BizDictStatus.DRAFT; // 加工厂状态

    // 关联实体
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "factory")
    private List<FactoryContact> contacts = new ArrayList<>();


    public void submit() {
        this.status = BizDictStatus.ENABLED;
    }


    public void disable() {
        this.isDisabled = true;
        this.disabledDate = LocalDateTime.now();
    }

    public void enable() {
        this.isDisabled = false;
        this.disabledDate = null;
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
