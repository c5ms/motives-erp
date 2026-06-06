package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "供应商简单信息")
public class SupplierVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "供应商英文名称")
    private String nameEn;

    @Schema(description = "供应商代码")
    private String code;

    @Schema(description = "供应商简称")
    private String shortName;

    @Schema(description = "所在国家")
    private String country;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "英文地址")
    private String addressEn;

    @Schema(description = "开发渠道")
    private String developmentChannel;

    @Schema(description = "是否为面料供应商")
    private Boolean isFabric;

    @Schema(description = "是否为辅料供应商")
    private Boolean isAccessory;

    @Schema(description = "是否为大货供应商")
    private Boolean isBulk;

    @Schema(description = "是否为样品供应商")
    private Boolean isSample;

    @Schema(description = "供应商性质")
    private String nature;

    @Schema(description = "法人代表")
    private String legalRepresentative;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "税号")
    private String taxNumber;

    @Schema(description = "注册日期")
    private LocalDate registerDate;

    @Schema(description = "注册资本（万元）")
    private BigDecimal registeredCapital;

    @Schema(description = "年产能/销售额（万元）")
    private BigDecimal annualSales;

    @Schema(description = "公司人数")
    private Integer employeeNumber;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Schema(description = "公司简介及主营产品")
    private String companyProfile;

    @Schema(description = "合作的主要客户和品牌名称")
    private String majorCustomers;

    @Schema(description = "GRS认证")
    private Boolean isGrsCertification;

    @Schema(description = "地域")
    private Region region;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "付款账期")
    private String paymentTerm;

    @Schema(description = "结算币种")
    private String settlementCurrency;

    @Schema(description = "收款银行")
    private String bank;

    @Schema(description = "收款行地址")
    private String bankAddress;

    @Schema(description = "帐号")
    private String bankAccount;

    @Schema(description = "Swift Code")
    private String swiftCode;

    @Schema(description = "是否需要预付定金")
    private Boolean requiresAdvancePayment;

    @Schema(description = "预付比例（百分比，如30表示30%）")
    private BigDecimal advancePaymentRatio;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private PartnerStatus status;
}
