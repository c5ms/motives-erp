package com.motiveschina.erp.domain.common.partner;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "customer")
@FieldNameConstants
public class Customer extends AbstractDomainRoot {


    /**
     * 客户代码（核心唯一标识,由经营管理部分配）// 非空、唯一
     */
    @Column(name = "customer_code", nullable = false, unique = true, length = 64)
    private String customerCode;

    /**
     * 发展日期 yyyy-MM-dd
     */
    @Column(name = "development_date")
    private LocalDateTime developmentDate;

    /**
     * 客户名称 唯一性
     */
    @Column(name = "customer_name", length = 200)
    private String customerName;

    /**
     * 客户名称-英文 唯一性
     */
    @Column(name = "customer_name_en", length = 200)
    private String customerNameEn;

    /**
     * 客户简称
     */
    @Column(name = "short_name", length = 100)
    private String shortName;

    /**
     * 所属国家ID
     */
    @Column(name = "region_id")
    private Long regionId;

    /**
     * 所属国家名称
     */
    @Column(name = "region_name", length = 100)
    private String regionName;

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
    private LocalDateTime establishmentDate;


    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 支付方式 DDP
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
    @Column(name = "银行账号", length = 100)
    private String accountNumber;

    /**
     * 联行号
     */
    @Column(name = "联行号", length = 50)
    private String SwiftCode;

    /**
     * 银行地址
     */
    @Column(name = "银行地址", length = 500)
    private String bankAddress;

    /**
     * 是否投保
     */
    @Column(name = "is_insured")
    private Boolean isInsured;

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
    private BizDictStatus status = BizDictStatus.DRAFT;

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

    //todo 创建一对多的附件结构

}
