package com.motiveschina.erp.domain.common.partnerv2;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
@Setter
@Entity
@Table(name = "com_factory_v2")
@FieldNameConstants
public class FactoryV2 extends AbstractDomainRoot {

    public static final ErrorCode DUPLICATED_FACTORY_NAME = SimpleErrorCode.of("DUPLICATED_FACTORY_NAME", "加工厂名称已存在");
    public static final ErrorCode DUPLICATED_FACTORY_SHORT_NAME = SimpleErrorCode.of("DUPLICATED_FACTORY_SHORT_NAME", "加工厂简称已存在");
    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    /**
     * 工厂全称（审批流属性：工厂全称，示例：大连欣顺服装有限公司）
     */
    @Column(name = "name", length = 200)
    private String name;

    /**
     * 工厂英文全称（审批流属性：工厂英文全称，示例：Dalian Xinshun Garments Co., Ltd）
     */
    @Column(name = "name_en", length = 200)
    private String nameEn;

    /**
     * 工厂地址（审批流属性：工厂地址，示例：辽宁省大连市普兰店区皮口街道海北路东段 4-1号）
     */
    @Column(name = "address", length = 500)
    private String address;

    /**
     * 工厂英文地址（审批流属性：工厂英文地址，示例：NO.4-1,Haibei Road East,Pikou Street,Pulandian District,Dalian,Liaoning Province）
     */
    @Column(name = "address_en", length = 500)
    private String addressEn;

    /**
     * 工厂简称（审批流属性：工厂简称，示例：欣顺）
     */
    @Column(name = "short_name", length = 100)
    private String shortName;

    /**
     * 付款账期（审批流属性：付款账期，示例：发货后一个月结款）
     */
    @Column(name = "payment_term", length = 100)
    private String paymentTerm;

    /**
     * 付款方式（审批流属性：付款方式）
     */
    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    /**
     * 结算币种
     */
    @Column(name = "settlement_currency", length = 50)
    private String settlementCurrency;

    /**
     * 生产规模（审批流属性：生产规模（每月产能），示例：3万-4万）
     */
    @Column(name = "monthly_capacity", length = 100)
    private String monthlyCapacity;

    /**
     * 员工人数（审批流属性：员工人数（人），示例：180）
     */
    @Column(name = "employee_number")
    private Integer employeeNumber;

    /**
     * 工厂电话（审批流属性：工厂电话，示例：15004257838）
     */
    @Column(name = "phone", length = 50)
    private String phone;

    /**
     * 进出口权（审批流属性：进出口权，示例：有）
     */
    @Column(name = "has_import_export_right")
    private Boolean hasImportExportRight = false;

    /**
     * 厂房（审批流属性：厂房，示例：租用）
     */
    @Column(name = "factory_type", length = 50)
    private String factoryType;

    /**
     * 工厂面积（审批流属性：工厂面积（平方米），示例：4666）
     */
    @Column(name = "factory_area", precision = 18, scale = 8)
    private BigDecimal factoryArea;

    /**
     * 主要客户和品牌名称（审批流属性：主要客户和品牌名称，示例：蒙迪夫 北宸 依佰佳）
     */
    @Column(name = "major_customers", length = 500)
    private String majorCustomers;

    /**
     * 主要产品类型（审批流属性：主要产品类型，示例：羽绒服 ，防寒服，防风衣）
     */
    @Column(name = "main_product_types", length = 500)
    private String mainProductTypes;

    /**
     * 验厂资格有效期（审批流属性：验厂资格有效期，示例：无）
     */
    @Column(name = "audit_qualification_expiry", length = 200)
    private String auditQualificationExpiry;

    /**
     * 所在国家（审批流属性：所在国家，示例：中国）
     */
    @Column(name = "country", length = 100)
    private String country;

    /**
     * 是否海外
     */
    @Column(name = "is_oversea")
    private Boolean isOversea = false;

    /**
     * 加工贸易手册（审批流属性：加工贸易手册，示例：可以办理）
     */
    @Column(name = "can_process_trade_manual")
    private Boolean canProcessTradeManual = false;

    /**
     * 样品工厂（审批流属性：样品工厂，示例：否）
     */
    @Column(name = "is_sample_factory")
    private Boolean isSampleFactory = false;

    /**
     * 是否可接受开具全额成衣发票（审批流属性：是否可接受开具全额成衣发票，示例：是）
     */
    @Column(name = "can_accept_full_garment_invoice")
    private Boolean canAcceptFullGarmentInvoice = false;

    /**
     * 全额成衣发票情况说明（审批流属性：是否可接受开具全额成衣发票选择否的情况说明，示例：不接受或需要额外费用等）
     */
    @Column(name = "full_garment_invoice_remark", length = 500)
    private String fullGarmentInvoiceRemark;

    /**
     * 法人代表（审批流属性：法人代表，示例：张广秀）
     */
    @Column(name = "legal_representative", length = 100)
    private String legalRepresentative;

    /**
     * 税号（审批流属性：税号(TIN或其他纳税人识别号)，示例：91210282MACD7E8M8E）
     */
    @Column(name = "tax_number", length = 100)
    private String taxNumber;

    /**
     * 法人代表电话（审批流属性：法人代表电话（手机），示例：13940815131）
     */
    @Column(name = "legal_representative_phone", length = 50)
    private String legalRepresentativePhone;

    /**
     * 生产联系人（审批流属性：生产联系人，示例：于金涛）
     */
    @Column(name = "production_contact", length = 100)
    private String productionContact;

    /**
     * 生产联系人电话（审批流属性：生产联系人电话（手机），示例：13591717838）
     */
    @Column(name = "production_contact_phone", length = 50)
    private String productionContactPhone;

    /**
     * 生产联系人邮箱（审批流属性：生产联系人邮箱，示例：13591717838@163.com）
     */
    @Column(name = "production_contact_email", length = 100)
    private String productionContactEmail;

    /**
     * 仓库联系人（审批流属性：仓库联系人，示例：张春美）
     */
    @Column(name = "warehouse_contact", length = 100)
    private String warehouseContact;

    /**
     * 仓库联系人电话（审批流属性：仓库联系人电话（手机），示例：13942671385）
     */
    @Column(name = "warehouse_contact_phone", length = 50)
    private String warehouseContactPhone;

    /**
     * 仓库联系人邮箱（审批流属性：仓库联系人邮箱，示例：13942671385@163.com）
     */
    @Column(name = "warehouse_contact_email", length = 100)
    private String warehouseContactEmail;

    /**
     * 备注（审批流属性：备注，示例：原百和工厂 更名为 欣顺）
     */
    @Column(name = "remark", length = 2000)
    private String remark;

    /**
     * 新工厂评估结果（审批流属性：新工厂评估结果，示例：允许试单）
     */
    @Column(name = "evaluation_result", length = 200)
    private String evaluationResult;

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
