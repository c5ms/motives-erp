package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "客户")
public class CustomerDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @NotBlank(message = "客户编码不能为空")
    @Size(max = 64, message = "客户编码长度不能超过64个字符")
    @Schema(description = "客户编码")
    private String code;

    @NotBlank(message = "客户全称不能为空")
    @Size(max = 200, message = "客户全称长度不能超过200个字符")
    @Schema(description = "客户全称")
    private String name;

    @Size(max = 200, message = "客户英文全称长度不能超过200个字符")
    @Schema(description = "客户英文全称")
    private String nameEn;

    @NotBlank(message = "客户简称不能为空")
    @Size(max = 100, message = "客户简称长度不能超过100个字符")
    @Schema(description = "客户简称")
    private String shortName;

    @Size(max = 100, message = "所属国家长度不能超过100个字符")
    @Schema(description = "所属国家")
    private String country;

    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "英文地址长度不能超过500个字符")
    @Schema(description = "英文地址")
    private String addressEn;

    @Size(max = 50, message = "客户电话长度不能超过50个字符")
    @Schema(description = "客户电话")
    private String phone;

    @Size(max = 100, message = "开发渠道长度不能超过100个字符")
    @Schema(description = "开发渠道")
    private String developmentChannel;

    @Size(max = 500, message = "其他开发渠道信息说明长度不能超过500个字符")
    @Schema(description = "其他开发渠道信息说明")
    private String developmentChannelRemark;

    @Size(max = 50, message = "价格条款长度不能超过50个字符")
    @Schema(description = "价格条款")
    private String incoterms;

    @Size(max = 100, message = "付款方式长度不能超过100个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "账期天数")
    private Integer creditDays;

    @Size(max = 50, message = "结算币种长度不能超过50个字符")
    @Schema(description = "结算币种")
    private String settlementCurrency;

    @Size(max = 200, message = "收款银行长度不能超过200个字符")
    @Schema(description = "收款银行")
    private String bank;

    @Size(max = 500, message = "收款行地址长度不能超过500个字符")
    @Schema(description = "收款行地址")
    private String bankAddress;

    @Size(max = 100, message = "帐号长度不能超过100个字符")
    @Schema(description = "帐号")
    private String bankAccount;

    @Size(max = 50, message = "Swift Code长度不能超过50个字符")
    @Schema(description = "Swift Code")
    private String swiftCode;

    @Schema(description = "自营品牌")
    private Boolean hasOwnBrand;

    @Size(max = 500, message = "自营品牌列举长度不能超过500个字符")
    @Schema(description = "自营品牌列举")
    private String ownBrands;

    @Size(max = 100, message = "公司类型长度不能超过100个字符")
    @Schema(description = "公司类型")
    private String companyType;

    @Size(max = 200, message = "验货要求长度不能超过200个字符")
    @Schema(description = "验货要求")
    private String inspectionRequirement;

    @Size(max = 200, message = "验厂要求长度不能超过200个字符")
    @Schema(description = "验厂要求")
    private String auditRequirement;

    @Size(max = 500, message = "具体验厂要求长度不能超过500个字符")
    @Schema(description = "具体验厂要求")
    private String auditRequirementDetail;

    @Size(max = 100, message = "联系人长度不能超过100个字符")
    @Schema(description = "联系人")
    private String contactName;

    @Size(max = 100, message = "联系电话长度不能超过100个字符")
    @Schema(description = "联系电话")
    private String contactPhone;

    @Size(max = 100, message = "联系人邮箱长度不能超过100个字符")
    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Schema(description = "是否投保")
    private Boolean isInsured;

    @Size(max = 100, message = "中信宝保险公司买方代码长度不能超过100个字符")
    @Schema(description = "中信宝保险公司买方代码")
    private String insuranceBuyerCode;

    @Schema(description = "保险投保比例")
    private BigDecimal insuranceRatio;

    @Schema(description = "保险生效额度")
    private BigDecimal insuranceLimit;

    @Size(max = 2000, message = "备注长度不能超过2000个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "客户状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PartnerStatus status;
}
