package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "供应商")
public class SupplierDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "供应商全称不能为空")
    @Size(max = 200, message = "供应商全称长度不能超过200个字符")
    @Schema(description = "供应商全称")
    private String name;

    @NotBlank(message = "供应商代码不能为空")
    @Size(max = 50, message = "供应商代码长度不能超过50个字符")
    @Schema(description = "供应商代码")
    private String code;

    @Size(max = 200, message = "供应商英文全称长度不能超过200个字符")
    @Schema(description = "供应商英文全称")
    private String nameEn;

    @NotBlank(message = "供应商简称不能为空")
    @Size(max = 100, message = "供应商简称长度不能超过100个字符")
    @Schema(description = "供应商简称")
    private String shortName;

    @Size(max = 500, message = "开发渠道长度不能超过500个字符")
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

    @Schema(description = "是否需要预付定金")
    private Boolean requiresAdvancePayment;

    @Size(max = 100, message = "供应商性质长度不能超过100个字符")
    @Schema(description = "供应商性质")
    private String nature;

    @Size(max = 100, message = "法人代表长度不能超过100个字符")
    @Schema(description = "法人代表")
    private String legalRepresentative;

    @Size(max = 50, message = "电话长度不能超过50个字符")
    @Schema(description = "电话")
    private String phone;

    @Size(max = 100, message = "税号长度不能超过100个字符")
    @Schema(description = "税号(TIN或其他纳税人识别号)")
    private String taxNumber;

    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "英文地址长度不能超过500个字符")
    @Schema(description = "英文地址")
    private String addressEn;

    @Schema(description = "注册日期")
    private LocalDate registerDate;

    @Schema(description = "注册资本（万元）")
    private BigDecimal registeredCapital;

    @Schema(description = "年产能/销售额（万元）")
    private BigDecimal annualSales;

    @Schema(description = "公司人数")
    private Integer employeeNumber;

    @Size(max = 100, message = "联系人长度不能超过100个字符")
    @Schema(description = "联系人")
    private String contactName;

    @Size(max = 100, message = "联系电话长度不能超过100个字符")
    @Schema(description = "联系电话")
    private String contactPhone;

    @Size(max = 100, message = "联系人邮箱长度不能超过100个字符")
    @Schema(description = "联系人邮箱")
    private String contactEmail;

    @Size(max = 2000, message = "公司简介及主营产品长度不能超过2000个字符")
    @Schema(description = "公司简介及主营产品")
    private String companyProfile;

    @Size(max = 500, message = "合作的主要客户和品牌名称长度不能超过500个字符")
    @Schema(description = "合作的主要客户和品牌名称")
    private String majorCustomers;

    @Schema(description = "GRS认证")
    private Boolean isGrsCertification;

    @Size(max = 100, message = "付款方式长度不能超过100个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

    @Size(max = 100, message = "付款账期长度不能超过100个字符")
    @Schema(description = "付款账期")
    private String paymentTerm;

    @Size(max = 50, message = "结算币种长度不能超过50个字符")
    @Schema(description = "结算币种")
    private String settlementCurrency;

    @Size(max = 100, message = "所在国家长度不能超过100个字符")
    @Schema(description = "所在国家")
    private String country;

    @Schema(description = "是否海外")
    private Boolean isOversea;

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

    @Schema(description = "供应商状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PartnerStatus status;
}
