package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "客户简单信息")
public class CustomerVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "客户编码")
    private String code;

    @Schema(description = "客户名称")
    private String name;

    @Schema(description = "客户英文名称")
    private String nameEn;

    @Schema(description = "客户简称")
    private String shortName;

    @Schema(description = "所属国家")
    private String country;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "英文地址")
    private String addressEn;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "开发渠道")
    private String developmentChannel;

    @Schema(description = "其他开发渠道信息说明")
    private String developmentChannelRemark;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Schema(description = "自营品牌")
    private Boolean hasOwnBrand;

    @Schema(description = "自营品牌列举")
    private String ownBrands;

    @Schema(description = "公司类型")
    private String companyType;

    @Schema(description = "验货要求")
    private String inspectionRequirement;

    @Schema(description = "验厂要求")
    private String auditRequirement;

    @Schema(description = "具体验厂要求")
    private String auditRequirementDetail;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "账期天数")
    private Integer creditDays;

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

    @Schema(description = "是否投保")
    private Boolean isInsured;

    @Schema(description = "中信宝保险公司买方代码")
    private String insuranceBuyerCode;

    @Schema(description = "保险投保比例")
    private BigDecimal insuranceRatio;

    @Schema(description = "保险生效额度")
    private BigDecimal insuranceLimit;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private PartnerStatus status;
}

