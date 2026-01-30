package com.motiveschina.erp.domain.common.partner;

import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "com_supplier")
@FieldNameConstants
public class Supplier extends AbstractDomainRoot {
    public static final ErrorCode DUPLICATED_SUPPLIER_NAME = SimpleErrorCode.of("DUPLICATED_SUPPLIER_NAME", "供应商名称已存在");
    public static final ErrorCode DUPLICATED_SUPPLIER_SHORT_NAME = SimpleErrorCode.of("DUPLICATED_SUPPLIER_SHORT_NAME", "供应商简称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    /**
     * 供应商全称（审批流属性：供应商全称，示例：INDUSTRIA DE DISENO TEXTIL, S.A.）
     */
    @Column(name = "name", length = 200)
    private String name;

    /**
     * 供应商英文全称
     */
    @Column(name = "name_en", length = 200)
    private String nameEn;

    /**
     * 供应商简称（审批流属性：供应商简称，示例：INDITEX）
     */
    @Column(name = "short_name", length = 100)
    private String shortName;

    /**
     * 所在国家
     */
    @Column(name = "country", length = 100)
    private String country;

    /**
     * 地址（审批流属性：地址，示例：Avda.de la Diputacion-Edificio Inditex, 15143 ARTEIXO A CORUNA EXPANA）
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 英文地址
     */
    @Column(name = "address_en", length = 500)
    private String addressEn;

    /**
     * 开发渠道（审批流属性：开发渠道，示例：展会取得 / 原无锡易鑫纺织品有限公司更改公司名称（韩国设计师Richard介绍））
     */
    @Column(name = "development_channel", length = 500)
    private String developmentChannel;

    /**
     * 是否为面料供应商
     */
    @Column(name = "is_fabric")
    private Boolean isFabric = false;

    /**
     * 是否为辅料供应商
     */
    @Column(name = "is_accessory")
    private Boolean isAccessory = false;

    /**
     * 是否为大货供应商
     */
    @Column(name = "is_bulk")
    private Boolean isBulk = false;

    /**
     * 是否为样品供应商
     */
    @Column(name = "is_sample")
    private Boolean isSample = false;

    /**
     * 供应商性质（审批流属性：供应商性质，示例：贸易型）
     */
    @Column(name = "nature", length = 100)
    private String nature;

    /**
     * 法人代表（审批流属性：法人代表，示例：Óscar García Maceiras）
     */
    @Column(name = "legal_representative", length = 100)
    private String legalRepresentative;

    /**
     * 电话（审批流属性：电话，示例：+34 981 185 400）
     */
    @Column(name = "phone", length = 50)
    private String phone;

    /**
     * 税号（审批流属性：税号(TIN或其他纳税人识别号)，示例：A-15075062）
     */
    @Column(name = "tax_number", length = 100)
    private String taxNumber;

    /**
     * 注册日期（审批流属性：注册日期，示例：1985-06-12）
     */
    @Column(name = "register_date")
    private LocalDate registerDate;

    /**
     * 注册资本（万元）（审批流属性：注册资本（万元），示例：1000）
     */
    @Column(name = "registered_capital", precision = 18, scale = 8)
    private BigDecimal registeredCapital;

    /**
     * 年产能/销售额（万元）（审批流属性：年产能/销售额（万元），示例：1000000）
     */
    @Column(name = "annual_sales", precision = 18, scale = 8)
    private BigDecimal annualSales;

    /**
     * 公司人数（审批流属性：公司人数，示例：100000）
     */
    @Column(name = "employee_number")
    private Integer employeeNumber;

    /**
     * 联系人（审批流属性：联系人，示例：xiaowen Luo）
     */
    @Column(name = "contact_name", length = 100)
    private String contactName;

    /**
     * 联系电话（审批流属性：联系电话，示例：+34 981 185 400 | Ext: 80405）
     */
    @Column(name = "contact_phone", length = 100)
    private String contactPhone;

    /**
     * 联系人邮箱
     */
    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    /**
     * 公司简介及主营产品（审批流属性：公司简介及主营产品，示例：INDITEX集团，主营服装、家纺等）
     */
    @Column(name = "company_profile", length = 2000)
    private String companyProfile;

    /**
     * 合作的主要客户和品牌名称（审批流属性：合作的主要客户和品牌名称，示例：ZARA, PULL&BEAR, LEFTIES）
     */
    @Column(name = "major_customers", length = 500)
    private String majorCustomers;

    /**
     * GRS认证（审批流属性：GRS认证，示例：有）
     */
    @Column(name = "is_grs_certification")
    private Boolean isGrsCertification = false;

    /**
     * 是否海外
     */
    @Column(name = "is_oversea")
    private Boolean isOversea = false;

    /**
     * 付款方式（审批流属性：付款方式，示例：货到付款）
     */
    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    /**
     * 付款账期（审批流属性：付款账期）
     */
    @Column(name = "payment_term", length = 100)
    private String paymentTerm;

    /**
     * 结算币种（审批流属性：结算币种，示例：欧元）
     */
    @Column(name = "settlement_currency", length = 50)
    private String settlementCurrency;

    /**
     * 收款银行
     */
    @Column(name = "bank", length = 200)
    private String bank;

    /**
     * 收款行地址
     */
    @Column(name = "bank_address", length = 500)
    private String bankAddress;

    /**
     * 帐号
     */
    @Column(name = "bank_account", length = 100)
    private String bankAccount;

    /**
     * Swift Code
     */
    @Column(name = "swift_code", length = 50)
    private String swiftCode;

    /**
     * 是否需要预付定金（审批流属性：是否需要预付定金，示例：否）
     */
    @Column(name = "requires_advance_payment")
    private Boolean requiresAdvancePayment = false;

    /**
     * 备注
     */
    @Column(name = "remark", length = 2000)
    private String remark;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private PartnerStatus status = PartnerStatus.DRAFT;

    /**
     * 供应商代码（真实合作方相同的供应商,有其他信息不同,但code是相同的。统计时使用code进行统计）
     */
    @Column(name = "code", length = 50)
    private String code;

    public void enable() {
        this.status = PartnerStatus.ENABLED;
    }

    public void disable() {
        this.status = PartnerStatus.DISABLED;
    }

    public void submit() {
        this.status = PartnerStatus.ENABLED;
    }
}
