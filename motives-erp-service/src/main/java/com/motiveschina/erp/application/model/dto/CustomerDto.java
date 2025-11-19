package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.motiveschina.erp.domain.dictionary.BizDictStatus;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "客户")
public class CustomerDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @NotBlank(message = "客户编码不能为空")
    @Size(max = 64, message = "客户编码长度不能超过64个字符")
    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "发展日期")
    private LocalDate developmentDate;

    @NotBlank(message = "客户名称不能为空")
    @Size(max = 200, message = "客户名称长度不能超过200个字符")
    @Schema(description = "客户名称")
    private String customerName;

    @Size(max = 200, message = "客户英文名称长度不能超过200个字符")
    @Schema(description = "客户英文名称")
    private String customerNameEn;

    @Size(max = 100, message = "客户简称长度不能超过100个字符")
    @Schema(description = "客户简称")
    private String shortName;

    @Schema(description = "所属国家ID")
    private Long regionId;

    @Size(max = 100, message = "所属国家名称长度不能超过100个字符")
    @Schema(description = "所属国家名称")
    private String regionName;

    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Schema(description = "地址")
    private String address;

    @Size(max = 500, message = "英文地址长度不能超过500个字符")
    @Schema(description = "英文地址")
    private String addressEn;

    @Size(max = 50, message = "联系电话长度不能超过50个字符")
    @Schema(description = "联系电话")
    private String phone;

    @Size(max = 100, message = "电子邮件长度不能超过100个字符")
    @Schema(description = "电子邮件")
    private String email;

    @Schema(description = "成立日期")
    private LocalDate establishmentDate;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Size(max = 50, message = "支付方式长度不能超过50个字符")
    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "账期")
    private Integer accountPeriod;

    @Size(max = 100, message = "付款条款长度不能超过100个字符")
    @Schema(description = "付款条款")
    private String paymentTerm;

    @Size(max = 200, message = "银行名称长度不能超过200个字符")
    @Schema(description = "银行名称")
    private String bankName;

    @Size(max = 100, message = "银行账号长度不能超过100个字符")
    @Schema(description = "银行账号")
    private String accountNumber;

    @Size(max = 50, message = "联行号长度不能超过50个字符")
    @Schema(description = "联行号")
    private String swiftCode;

    @Size(max = 500, message = "银行地址长度不能超过500个字符")
    @Schema(description = "银行地址")
    private String bankAddress;

    @Schema(description = "是否投保")
    private Boolean isInsured;

    @Size(max = 100, message = "保险买方代码长度不能超过100个字符")
    @Schema(description = "保险买方代码")
    private String insuranceBuyerCode;

    @Schema(description = "保险投保比例")
    private BigDecimal insuranceRatio;

    @Schema(description = "保险额度")
    private BigDecimal insuranceLimit;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态")
    @Builder.Default
    private BizDictStatus status = BizDictStatus.DRAFT;

    @Schema(description = "停用时间")
    private LocalDateTime disableTime;

    @Valid
    @Schema(description = "联系人信息")
    private List<CustomerContactDto> contacts;
}


