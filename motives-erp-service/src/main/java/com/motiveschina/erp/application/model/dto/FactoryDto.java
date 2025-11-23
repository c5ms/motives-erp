package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工厂")
public class FactoryDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "加工厂名称不能为空")
    @Size(max = 100, message = "加工厂名称长度不能超过100个字符")
    @Schema(description = "加工厂名称")
    private String name;

    @Size(max = 100, message = "加工厂英文名称长度不能超过100个字符")
    @Schema(description = "加工厂英文名称")
    private String nameEn;

    @NotBlank(message = "加工厂简称不能为空")
    @Size(max = 100, message = "加工厂简称长度不能超过100个字符")
    @Schema(description = "加工厂简称")
    private String shortName;

    @Size(max = 500, message = "加工厂地址长度不能超过500个字符")
    @Schema(description = "加工厂地址")
    private String address;

    @Size(max = 500, message = "加工厂英文地址长度不能超过500个字符")
    @Schema(description = "加工厂英文地址")
    private String addressEn;

    @Size(max = 100, message = "所属国家长度不能超过100个字符")
    @Schema(description = "所属国家")
    private String country;

    @Size(max = 100, message = "所属地区长度不能超过100个字符")
    @Schema(description = "所属地区")
    private String region;

    @Size(max = 100, message = "法定代表人长度不能超过100个字符")
    @Schema(description = "法定代表人")
    private String legalRepresentative;

    @Size(max = 50, message = "电话长度不能超过50个字符")
    @Schema(description = "电话")
    private String phone;

    @Size(max = 50, message = "传真长度不能超过50个字符")
    @Schema(description = "传真")
    private String fax;

    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Schema(description = "邮箱")
    private String email;

    @Size(max = 100, message = "统一信用代码长度不能超过100个字符")
    @Schema(description = "统一信用代码")
    private String unifiedCode;

    @Size(max = 100, message = "付款方式长度不能超过100个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

    @Size(max = 100, message = "加工厂类别长度不能超过100个字符")
    @Schema(description = "加工厂类别")
    private String type;

    @Schema(description = "合作日期")
    private LocalDate cooperationDate;

    @Size(max = 2000, message = "备注长度不能超过2000个字符")
    @Schema(description = "备注")
    private String remark;

    @Size(max = 100, message = "开户银行长度不能超过100个字符")
    @Schema(description = "开户银行")
    private String bank;

    @Size(max = 100, message = "开户银行地址长度不能超过100个字符")
    @Schema(description = "开户银行地址")
    private String bankAddress;

    @Size(max = 100, message = "银行账号长度不能超过100个字符")
    @Schema(description = "银行账号")
    private String bankAccount;

    @Size(max = 20, message = "SWIFT码长度不能超过20个字符")
    @Schema(description = "SWIFT码")
    private String swiftCode;

    @Schema(description = "是否海外")
    private Boolean isOversea;

    @Schema(description = "进出口权")
    private Boolean importExportRight;

    @Schema(description = "付款账期")
    private String paymentTerm;

    @Schema(description = "加工厂状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PartnerStatus status;

    @Schema(description = "联系人列表")
    private List<FactoryContactDto> contacts;
}

