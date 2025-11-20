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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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

    @NotBlank(message = "供应商名称不能为空")
    @Size(max = 200, message = "供应商名称长度不能超过200个字符")
    @Schema(description = "供应商名称")
    private String name;

    @Size(max = 200, message = "供应商英文名称长度不能超过200个字符")
    @Schema(description = "供应商英文名称")
    private String nameEn;

    @NotBlank(message = "供应商简称不能为空")
    @Size(max = 100, message = "供应商简称长度不能超过100个字符")
    @Schema(description = "供应商简称")
    private String shortName;

    @NotNull(message = "是否面料供应商不能为空")
    @Schema(description = "是否面料供应商")
    private Boolean isFabric;

    @NotNull(message = "是否辅料供应商不能为空")
    @Schema(description = "是否辅料供应商")
    private Boolean isAccessory;

    @NotBlank(message = "所属国家不能为空")
    @Size(max = 100, message = "所属国家长度不能超过100个字符")
    @Schema(description = "所属国家")
    private String country;

    @NotBlank(message = "所属地区不能为空")
    @Size(max = 200, message = "所属地区长度不能超过200个字符")
    @Schema(description = "所属地区")
    private String region;

    @NotBlank(message = "供应商类别不能为空")
    @Size(max = 10, message = "供应商类别长度不能超过10个字符")
    @Schema(description = "供应商类别")
    private String category;

    @NotBlank(message = "供应商来源不能为空")
    @Size(max = 10, message = "供应商来源长度不能超过10个字符")
    @Schema(description = "供应商来源")
    private String source;

    @NotBlank(message = "供应商性质不能为空")
    @Size(max = 10, message = "供应商性质长度不能超过10个字符")
    @Schema(description = "供应商性质")
    private String nature;

    @NotBlank(message = "法定代表人不能为空")
    @Size(max = 100, message = "法定代表人长度不能超过100个字符")
    @Schema(description = "法定代表人")
    private String legalRepresentative;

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

    @NotBlank(message = "统一信用代码不能为空")
    @Size(max = 100, message = "统一信用代码长度不能超过100个字符")
    @Schema(description = "统一信用代码")
    private String unifiedCode;

    @NotBlank(message = "供应商地址不能为空")
    @Size(max = 500, message = "供应商地址长度不能超过500个字符")
    @Schema(description = "供应商地址")
    private String address;

    @Size(max = 500, message = "供应商英文地址长度不能超过500个字符")
    @Schema(description = "供应商英文地址")
    private String addressEn;

    @NotNull(message = "注册日期不能为空")
    @Schema(description = "注册日期")
    private LocalDateTime registerDate;

    @NotNull(message = "注册资金不能为空")
    @Schema(description = "注册资金")
    private BigDecimal registeredCapital;

    @NotNull(message = "年销售额不能为空")
    @Schema(description = "年销售额")
    private BigDecimal annualSales;

    @NotNull(message = "员工人数不能为空")
    @Schema(description = "员工人数")
    private Integer employeeNumber;

    @Schema(description = "公司面积")
    private BigDecimal companyArea;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @NotNull(message = "是否GRS认证不能为空")
    @Schema(description = "是否GRS认证")
    private Boolean isGrsCertification;

    @NotNull(message = "是否海外不能为空")
    @Schema(description = "是否海外")
    private Boolean isOversea;

    @NotBlank(message = "付款方式不能为空")
    @Size(max = 200, message = "付款方式长度不能超过200个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

    @NotBlank(message = "SWIFT码不能为空")
    @Size(max = 20, message = "SWIFT码长度不能超过20个字符")
    @Schema(description = "SWIFT码")
    private String swiftCode;

    @Schema(description = "供应商状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PartnerStatus status;

    @Schema(description = "联系人列表")
    private List<SupplierContactDto> contacts;
}

