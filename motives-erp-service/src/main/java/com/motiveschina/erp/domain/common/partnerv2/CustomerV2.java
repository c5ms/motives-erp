package com.motiveschina.erp.domain.common.partnerv2;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "com_customer_v2")
@FieldNameConstants
public class CustomerV2 extends AbstractDomainRoot {

    public static final ErrorCode DUPLICATED_CUSTOMER_CODE = SimpleErrorCode.of("DUPLICATED_CUSTOMER_CODE", "客户编码已存在");
    public static final ErrorCode DUPLICATED_CUSTOMER_NAME = SimpleErrorCode.of("DUPLICATED_CUSTOMER_NAME", "客户名称已存在");
    public static final ErrorCode DUPLICATED_CUSTOMER_SHORT_NAME = SimpleErrorCode.of("DUPLICATED_CUSTOMER_SHORT_NAME", "客户简称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    /**
     * 客户编码（核心唯一标识,由经营管理部分配）
     */
    @Column(name = "code", unique = true, length = 64)
    private String code;

    /**
     * 客户全称（审批流属性：客户全称，示例：ROGER STUART CLOTHES,INC.）
     */
    @Column(name = "name", length = 200)
    private String name;

    /**
     * 客户英文全称
     */
    @Column(name = "name_en", length = 200)
    private String nameEn;

    /**
     * 客户简称（审批流属性：客户简称，示例：ROGER）
     */
    @Column(name = "short_name", length = 100)
    private String shortName;

    /**
     * 所属国家（审批流属性：所属国家，示例：UNITED STATES）
     */
    @Column(name = "country", length = 100)
    private String country;

    /**
     * 地址
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 英文地址（审批流属性：英文地址，示例：729 S.LOS ANGELES ST.,LOS ANGELES, CA 90014）
     */
    @Column(name = "address_en", length = 500)
    private String addressEn;

    /**
     * 客户电话（审批流属性：客户电话，示例：818.723.7902）
     */
    @Column(name = "phone", length = 50)
    private String phone;

    /**
     * 开发渠道（审批流属性：开发渠道，示例：其他）
     */
    @Column(name = "development_channel", length = 100)
    private String developmentChannel;

    /**
     * 其他开发渠道信息说明（审批流属性：其他开发渠道信息说明，示例：DAVID）
     */
    @Column(name = "development_channel_remark", length = 500)
    private String developmentChannelRemark;

    /**
     * 价格条款（审批流属性：价格条款，示例：LDP）
     */
    @Column(name = "incoterms", length = 50)
    private String incoterms;

    /**
     * 付款方式（审批流属性：付款方式，示例：TT 45 DAYS）
     */
    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    /**
     * 结算币种（审批流属性：结算币种，示例：美元）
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
     * 自营品牌（审批流属性：自营品牌，示例：有）
     */
    @Column(name = "has_own_brand")
    private Boolean hasOwnBrand = false;

    /**
     * 自营品牌列举（审批流属性：自营品牌列举，示例：ROGER STUART CLOTHES,INC.）
     */
    @Column(name = "own_brands", length = 500)
    private String ownBrands;

    /**
     * 公司类型（审批流属性：公司类型，示例：零售商）
     */
    @Column(name = "company_type", length = 100)
    private String companyType;

    /**
     * 验货要求（审批流属性：验货要求，示例：无）
     */
    @Column(name = "inspection_requirement", length = 200)
    private String inspectionRequirement;

    /**
     * 验厂要求（审批流属性：验厂要求，示例：质量验厂）
     */
    @Column(name = "audit_requirement", length = 200)
    private String auditRequirement;

    /**
     * 具体验厂要求（审批流属性：具体验厂要求，示例：无验厂要求）
     */
    @Column(name = "audit_requirement_detail", length = 500)
    private String auditRequirementDetail;

    /**
     * 联系人（审批流属性：联系人，示例：Shayna Keller）
     */
    @Column(name = "contact_name", length = 100)
    private String contactName;

    /**
     * 联系电话（审批流属性：电话，示例：818.723.7902）
     */
    @Column(name = "contact_phone", length = 100)
    private String contactPhone;

    /**
     * 联系人邮箱（审批流属性：E-Mail，示例：shayna@rogerstuartclothesla.com）
     */
    @Column(name = "contact_email", length = 100)
    private String contactEmail;

    /**
     * 是否投保
     */
    @Column(name = "is_insured")
    private Boolean isInsured = false;

    /**
     * 中信宝保险公司买方代码
     */
    @Column(name = "insurance_buyer_code", length = 100)
    private String insuranceBuyerCode;

    /**
     * 保险投保比例
     */
    @Column(name = "insurance_ratio", precision = 18, scale = 8)
    private BigDecimal insuranceRatio;

    /**
     * 保险生效额度
     */
    @Column(name = "insurance_limit", precision = 18, scale = 8)
    private BigDecimal insuranceLimit;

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
