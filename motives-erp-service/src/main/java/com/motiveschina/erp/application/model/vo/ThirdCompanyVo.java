package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "三方公司简单信息")
public class ThirdCompanyVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "三方公司名称")
    private String name;

    @Schema(description = "三方公司名称（英文）")
    private String nameEn;

    @Schema(description = "三方公司简称")
    private String shortName;

    @Schema(description = "国家")
    private String country;

    @Schema(description = "地区")
    private String region;

    @Schema(description = "法人代表")
    private String legalRepresentative;

    @Schema(description = "统一信用代码")
    private String unifiedCode;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "地址（英文）")
    private String addressEn;

    @Schema(description = "电话")
    private String phone;

    @Schema(description = "传真")
    private String fax;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Schema(description = "付款账期")
    private String paymentTerm;

    @Schema(description = "付款方式")
    private String paymentMethod;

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

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private PartnerStatus status;
}

