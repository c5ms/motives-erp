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

    @NotBlank(message = "工厂全称不能为空")
    @Size(max = 200, message = "工厂全称长度不能超过200个字符")
    @Schema(description = "工厂全称")
    private String name;

    @Size(max = 200, message = "工厂英文全称长度不能超过200个字符")
    @Schema(description = "工厂英文全称")
    private String nameEn;

    @NotBlank(message = "工厂简称不能为空")
    @Size(max = 100, message = "工厂简称长度不能超过100个字符")
    @Schema(description = "工厂简称")
    private String shortName;

    @NotBlank(message = "工厂代码不能为空")
    @Size(max = 50, message = "工厂代码长度不能超过50个字符")
    @Schema(description = "工厂代码")
    private String code;

    @Size(max = 500, message = "工厂地址长度不能超过500个字符")
    @Schema(description = "工厂地址")
    private String address;

    @Size(max = 500, message = "工厂英文地址长度不能超过500个字符")
    @Schema(description = "工厂英文地址")
    private String addressEn;

    @Size(max = 100, message = "付款账期长度不能超过100个字符")
    @Schema(description = "付款账期")
    private String paymentTerm;

    @Size(max = 100, message = "付款方式长度不能超过100个字符")
    @Schema(description = "付款方式")
    private String paymentMethod;

    @Size(max = 50, message = "结算币种长度不能超过50个字符")
    @Schema(description = "结算币种")
    private String settlementCurrency;

    @Size(max = 100, message = "生产规模（每月产能）长度不能超过100个字符")
    @Schema(description = "生产规模（每月产能）")
    private String monthlyCapacity;

    @Schema(description = "员工人数（人）")
    private Integer employeeNumber;

    @Size(max = 50, message = "工厂电话长度不能超过50个字符")
    @Schema(description = "工厂电话")
    private String phone;

    @Schema(description = "进出口权")
    private Boolean hasImportExportRight;

    @Size(max = 50, message = "厂房长度不能超过50个字符")
    @Schema(description = "厂房")
    private String factoryType;

    @Schema(description = "工厂面积（平方米）")
    private BigDecimal factoryArea;

    @Size(max = 500, message = "主要客户和品牌名称长度不能超过500个字符")
    @Schema(description = "主要客户和品牌名称")
    private String majorCustomers;

    @Size(max = 500, message = "主要产品类型长度不能超过500个字符")
    @Schema(description = "主要产品类型")
    private String mainProductTypes;

    @Size(max = 200, message = "验厂资格有效期长度不能超过200个字符")
    @Schema(description = "验厂资格有效期")
    private String auditQualificationExpiry;

    @Size(max = 100, message = "所在国家长度不能超过100个字符")
    @Schema(description = "所在国家")
    private String country;

    @Schema(description = "是否海外")
    private Boolean isOversea;

    @Schema(description = "加工贸易手册")
    private Boolean canProcessTradeManual;

    @Schema(description = "样品工厂")
    private Boolean isSampleFactory;

    @Schema(description = "是否可接受开具全额成衣发票")
    private Boolean canAcceptFullGarmentInvoice;

    @Size(max = 500, message = "全额成衣发票情况说明长度不能超过500个字符")
    @Schema(description = "全额成衣发票情况说明")
    private String fullGarmentInvoiceRemark;

    @Size(max = 100, message = "法人代表长度不能超过100个字符")
    @Schema(description = "法人代表")
    private String legalRepresentative;

    @Size(max = 100, message = "税号长度不能超过100个字符")
    @Schema(description = "税号(TIN或其他纳税人识别号)")
    private String taxNumber;

    @Size(max = 50, message = "法人代表电话长度不能超过50个字符")
    @Schema(description = "法人代表电话（手机）")
    private String legalRepresentativePhone;

    @Size(max = 100, message = "生产联系人长度不能超过100个字符")
    @Schema(description = "生产联系人")
    private String productionContact;

    @Size(max = 50, message = "生产联系人电话长度不能超过50个字符")
    @Schema(description = "生产联系人电话（手机）")
    private String productionContactPhone;

    @Size(max = 100, message = "生产联系人邮箱长度不能超过100个字符")
    @Schema(description = "生产联系人邮箱")
    private String productionContactEmail;

    @Size(max = 100, message = "仓库联系人长度不能超过100个字符")
    @Schema(description = "仓库联系人")
    private String warehouseContact;

    @Size(max = 50, message = "仓库联系人电话长度不能超过50个字符")
    @Schema(description = "仓库联系人电话（手机）")
    private String warehouseContactPhone;

    @Size(max = 100, message = "仓库联系人邮箱长度不能超过100个字符")
    @Schema(description = "仓库联系人邮箱")
    private String warehouseContactEmail;

    @Size(max = 2000, message = "备注长度不能超过2000个字符")
    @Schema(description = "备注")
    private String remark;

    @Size(max = 200, message = "新工厂评估结果长度不能超过200个字符")
    @Schema(description = "新工厂评估结果")
    private String evaluationResult;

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

    @Schema(description = "加工厂状态", accessMode = Schema.AccessMode.READ_ONLY)
    private PartnerStatus status;
}
