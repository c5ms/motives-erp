package com.motiveschina.erp.domain.common.partner;

import com.google.common.collect.Lists;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Getter
@Setter
@Entity
@Table(name = "com_customer")
@FieldNameConstants
public class Customer extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");
    public static final ErrorCode DUPLICATED_CUSTOMER_CODE = SimpleErrorCode.of("DUPLICATED_CUSTOMER_CODE", "客户编码已存在");
    public final static ErrorCode DUPLICATED_CUSTOMER_NAME = SimpleErrorCode.of("DUPLICATED_CUSTOMER_NAME", "客户名称已存在");
    public final static ErrorCode DUPLICATED_CUSTOMER_SHORT_NAME = SimpleErrorCode.of("DUPLICATED_CUSTOMER_SHORT_NAME", "客户简称已存在");
    /**
     * 客户代码（核心唯一标识,由经营管理部分配）// 非空、唯一
     */
    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    /**
     * 发展日期 yyyy-MM-dd
     */
    @Column(name = "development_date")
    private LocalDate developmentDate;

    /**
     * 客户名称 唯一性
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * 客户名称-英文 唯一性
     */
    @Column(name = "name_en", length = 200)
    private String nameEn;

    /**
     * 客户简称
     */
    @Column(name = "short_name", nullable = false, length = 100)
    private String shortName;

    /**
     * 所属国家
     */
    @Column(name = "country", length = 100)
    private String country;

    /**
     * 地址
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 地址 -英文
     */
    @Column(name = "address_en", length = 500)
    private String addressEn;

    /**
     * 联系电话
     */
    @Column(name = "phone", length = 50)
    private String phone;

    /**
     * 电子邮件
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * 成立日期
     */
    @Column(name = "establishment_date")
    private LocalDate establishmentDate;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     *  结汇方式（如 电汇TT、信用证LC”）
     */
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    /**
     * 账期
     */
    @Column(name = "account_period")
    private Integer accountPeriod;

    /**
     * 付款条款
     */
    @Column(name = "payment_term", length = 100)
    private String paymentTerm;

    /**
     * 银行名称
     */
    @Column(name = "bank_name", length = 200)
    private String bankName;

    /**
     * 银行账号
     */
    @Column(name = "account_number", length = 100)
    private String accountNumber;

    /**
     * 银行国际代码
     */
    @Column(name = "swift_code", length = 50)
    private String swiftCode;

    /**
     * 银行地址
     */
    @Column(name = "bank_address", length = 500)
    private String bankAddress;

    /**
     * 是否投保
     */
    @Column(name = "is_insured")
    private Boolean isInsured= false;

    /**
     *  中信宝保险公司买方代码
     */
    @Column(name = "insurance_buyer_Code", length = 100)
    private String insuranceBuyerCode;

    /**
     * 保险投保比例
     */
    @Column(name = "insurance_ratio", precision = 10, scale = 2)
    private BigDecimal insuranceRatio;

    /**
     * 保险生效额度
     */
    @Column(name = "insurance_limit", precision = 20, scale = 2)
    private BigDecimal insuranceLimit;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT;

    /**
     * 停用时间
     */
    @Column(name = "disable_time")
    private LocalDateTime disableTime;

    /**
     * 联系人信息
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "customer")
    private List<CustomerContact> contacts = Lists.newArrayList();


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

    public Customer setContacts(List<CustomerContact> contacts) {
        this.contacts.clear();
        this.contacts.addAll(contacts);
        this.contacts.forEach(contact -> contact.setCustomer(this));
        return this;
    }

    public Optional<CustomerContact> findContact(Long id) {
        return contacts.stream().filter(contact -> contact.getId().equals(id)).findFirst();
    }

    //todo 创建一对多的附件结构

}
