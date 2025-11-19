package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "供应商")
public class SupplierDto {

    @Schema(description = "ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "供应商编码不能为空")
    @Size(max = 20, message = "供应商编码长度不能超过20个字符")
    @Schema(description = "供应商编码")
    private String supplierCode;

    @NotBlank(message = "供应商名称不能为空")
    @Size(max = 200, message = "供应商名称长度不能超过200个字符")
    @Schema(description = "供应商名称")
    private String supplierName;

    @Size(max = 200, message = "供应商英文名称长度不能超过200个字符")
    @Schema(description = "供应商英文名称")
    private String supplierNameEn;

    @NotBlank(message = "供应商简称不能为空")
    @Size(max = 100, message = "供应商简称长度不能超过100个字符")
    @Schema(description = "供应商简称")
    private String supplierShortName;

    @NotBlank(message = "供应商类型不能为空")
    @Size(max = 10, message = "供应商类型长度不能超过10个字符")
    @Schema(description = "供应商类型")
    private String supplierType;

    @NotBlank(message = "所属地区不能为空")
    @Size(max = 200, message = "所属地区长度不能超过200个字符")
    @Schema(description = "所属地区")
    private String region;

    @NotBlank(message = "供应商分类不能为空")
    @Size(max = 10, message = "供应商分类长度不能超过10个字符")
    @Schema(description = "供应商分类")
    private String supplierCategory;

    @NotBlank(message = "供应商来源不能为空")
    @Size(max = 10, message = "供应商来源长度不能超过10个字符")
    @Schema(description = "供应商来源")
    private String supplierSource;

    @NotBlank(message = "供应商性质不能为空")
    @Size(max = 10, message = "供应商性质长度不能超过10个字符")
    @Schema(description = "供应商性质")
    private String supplierNature;

    @NotBlank(message = "法人代表不能为空")
    @Size(max = 100, message = "法人代表长度不能超过100个字符")
    @Schema(description = "法人代表")
    private String legalRepresentative;

    @NotBlank(message = "联系电话不能为空")
    @Size(max = 50, message = "联系电话长度不能超过50个字符")
    @Schema(description = "联系电话")
    private String phone;

    @NotBlank(message = "税号不能为空")
    @Size(max = 100, message = "税号长度不能超过100个字符")
    @Schema(description = "税号")
    private String taxNo;

    @Size(max = 50, message = "传真长度不能超过50个字符")
    @Schema(description = "传真")
    private String fax;

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Schema(description = "邮箱")
    private String email;

    @NotBlank(message = "地址不能为空")
    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "英文地址长度不能超过500个字符")
    @Schema(description = "英文地址")
    private String addressEn;

    @NotNull(message = "注册日期不能为空")
    @Schema(description = "注册日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registerDate;

    @NotNull(message = "注册资本不能为空")
    @Schema(description = "注册资本")
    private BigDecimal registeredCapital;

    @NotNull(message = "年销售额不能为空")
    @Schema(description = "年销售额")
    private BigDecimal annualSales;

    @NotNull(message = "员工数量不能为空")
    @Schema(description = "员工数量")
    private Integer employeeNumber;

    @Schema(description = "厂房面积")
    private BigDecimal companyArea;

    @NotBlank(message = "公司简介不能为空")
    @Size(max = 2000, message = "公司简介长度不能超过2000个字符")
    @Schema(description = "公司简介")
    private String companyProfile;

    @NotBlank(message = "主要客户不能为空")
    @Size(max = 2000, message = "主要客户长度不能超过2000个字符")
    @Schema(description = "主要客户")
    private String cooperationMainCustomer;

    @Size(max = 2000, message = "设备情况长度不能超过2000个字符")
    @Schema(description = "设备情况")
    private String ownedEquipment;

    @NotBlank(message = "GRS认证不能为空")
    @Size(max = 200, message = "GRS认证长度不能超过200个字符")
    @Schema(description = "GRS认证")
    private String grsCertification;

    @NotBlank(message = "付款方式不能为空")
    @Size(max = 200, message = "付款方式长度不能超过200个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

    @NotBlank(message = "Swift-Code不能为空")
    @Size(max = 20, message = "Swift-Code长度不能超过20个字符")
    @Schema(description = "Swift-Code")
    private String swiftCode;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BizDictStatus status;

    @Schema(description = "是否停用", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isDisabled;

    @Schema(description = "停用时间", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime disabledDate;

    @Valid
    @Builder.Default
    @Schema(description = "联系人列表")
    private List<SupplierContactDto> contacts = new ArrayList<>();

}

