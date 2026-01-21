package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物流公司")
public class LogisticsCompanyDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "物流公司名称不能为空")
    @Size(max = 200, message = "物流公司名称长度不能超过200个字符")
    @Schema(description = "物流公司名称")
    private String name;

    @Size(max = 200, message = "物流公司名称（英文）长度不能超过200个字符")
    @Schema(description = "物流公司名称（英文）")
    private String nameEn;

    @NotBlank(message = "物流公司简称不能为空")
    @Size(max = 100, message = "物流公司简称长度不能超过100个字符")
    @Schema(description = "物流公司简称")
    private String shortName;

    @Size(max = 100, message = "国家长度不能超过100个字符")
    @Schema(description = "国家")
    private String country;

    @Size(max = 100, message = "地区长度不能超过100个字符")
    @Schema(description = "地区")
    private String region;

    @Size(max = 100, message = "法人代表长度不能超过100个字符")
    @Schema(description = "法人代表")
    private String legalRepresentative;

    @Size(max = 20, message = "注册资本长度不能超过20个字符")
    @Schema(description = "注册资本")
    private String registeredCapital;

    @Size(max = 100, message = "统一信用代码长度不能超过100个字符")
    @Schema(description = "统一信用代码")
    private String unifiedCode;

    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "地址（英文）长度不能超过500个字符")
    @Schema(description = "地址（英文）")
    private String addressEn;

    @Size(max = 50, message = "电话长度不能超过50个字符")
    @Schema(description = "电话")
    private String phone;

    @Size(max = 50, message = "传真长度不能超过50个字符")
    @Schema(description = "传真")
    private String fax;

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 100, message = "联系人长度不能超过100个字符")
    @Schema(description = "联系人")
    private String contactName;

    @Size(max = 100, message = "联系电话长度不能超过100个字符")
    @Schema(description = "联系电话")
    private String contactPhone;

    @Size(max = 100, message = "联系人邮箱长度不能超过100个字符")
    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Size(max = 100, message = "付款账期长度不能超过100个字符")
    @Schema(description = "付款账期")
    private String paymentTerm;

    @Size(max = 100, message = "付款方式长度不能超过100个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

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

    @Size(max = 2000, message = "备注长度不能超过2000个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private PartnerStatus status;
}
