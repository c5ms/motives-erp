package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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

    @NotBlank(message = "地址不能为空")
    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "地址（英文）长度不能超过500个字符")
    @Schema(description = "地址（英文）")
    private String addressEn;

    @NotBlank(message = "电话不能为空")
    @Size(max = 50, message = "电话长度不能超过50个字符")
    @Schema(description = "电话")
    private String phone;

    @Size(max = 50, message = "传真长度不能超过50个字符")
    @Schema(description = "传真")
    private String fax;

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 200, message = "开户行长度不能超过200个字符")
    @Schema(description = "开户行")
    private String bankName;

    @Size(max = 500, message = "银行地址长度不能超过500个字符")
    @Schema(description = "银行地址")
    private String bankAddress;

    @Size(max = 50, message = "SwiftCode长度不能超过50个字符")
    @Schema(description = "SwiftCode")
    private String swiftCode;

    @Size(max = 100, message = "银行账户长度不能超过100个字符")
    @Schema(description = "银行账户")
    private String bankAccount;

    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    @Schema(description = "备注")
    private String remark;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态")
    private PartnerStatus status;

    @Schema(description = "联系人列表")
    private List<LogisticsCompanyContactDto> contacts;
}

