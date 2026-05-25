package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.Region;
import com.motiveschina.erp.domain.sys.company.CompanyStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "公司抬头")
public class CompanyDto {
    @Schema(description = "ID")
    private Long id;

    @NotBlank(message = "公司中文名称不能为空")
    @Size(max = 200, message = "公司中文名称长度不能超过200个字符")
    @Schema(description = "公司中文名称")
    private String name;

    @NotBlank(message = "公司简称不能为空")
    @Size(max = 100, message = "公司简称长度不能超过100个字符")
    @Schema(description = "公司简称")
    private String shortName;

    @Size(max = 200, message = "公司英文名称长度不能超过200个字符")
    @Schema(description = "公司英文名称")
    private String nameEn;

    @Size(max = 100, message = "统一代码长度不能超过100个字符")
    @Schema(description = "统一代码")
    private String unifiedCode;

    @NotBlank(message = "中文地址不能为空")
    @Size(max = 500, message = "中文地址长度不能超过500个字符")
    @Schema(description = "中文地址")
    private String address;

    @Size(max = 500, message = "英文地址长度不能超过500个字符")
    @Schema(description = "英文地址")
    private String addressEn;

    @Size(max = 200, message = "签约地长度不能超过200个字符")
    @Schema(description = "签约地")
    private String signingLocation;

    @NotBlank(message = "电话不能为空")
    @Size(max = 50, message = "电话长度不能超过50个字符")
    @Schema(description = "电话")
    private String phone;

    @Size(max = 50, message = "传真长度不能超过50个字符")
    @Schema(description = "传真")
    private String fax;

    @NotBlank(message = "联系人不能为空")
    @Size(max = 100, message = "联系人长度不能超过100个字符")
    @Schema(description = "联系人")
    private String contactPerson;

    @Size(max = 100, message = "电子邮箱长度不能超过100个字符")
    @Schema(description = "电子邮箱")
    private String email;

    @Size(max = 200, message = "银行名称长度不能超过200个字符")
    @Schema(description = "银行名称")
    private String bankName;

    @Size(max = 500, message = "银行地址长度不能超过500个字符")
    @Schema(description = "银行地址")
    private String bankAddress;

    @Size(max = 50, message = "Swift code长度不能超过50个字符")
    @Schema(description = "Swift code")
    private String swiftCode;

    @Size(max = 100, message = "银行账号长度不能超过100个字符")
    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "是否默认")
    private Boolean isDefault;

    @Schema(description = "地域")
    private Region region;

    @Schema(description = "显示排序")
    private Integer displayOrder;

    @Schema(description = "状态")
    private CompanyStatus status;

    @Schema(description = "是否为关税承担方")
    private Boolean isTariffBearer;

    @Schema(description = "是否为佣金承担方")
    private Boolean isCommissionBearer;
}

