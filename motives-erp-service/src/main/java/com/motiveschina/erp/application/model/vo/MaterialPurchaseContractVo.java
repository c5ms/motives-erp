package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchasePurpose;
import com.motiveschina.erp.domain.shared.model.SettlementStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "采购合同简单信息")
public class MaterialPurchaseContractVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "合同编号")
    private OrderNo no;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "公司抬头ID")
    private Long companyId;

    @Schema(description = "公司抬头")
    private CompanyVo company;

    @Schema(description = "状态")
    private MaterialPurchaseContractStatus status;

    @Schema(description = "结算状态", accessMode = Schema.AccessMode.READ_ONLY)
    private SettlementStatus settlementStatus;

    @Schema(description = "合同条款内容")
    private String clauseContent;

    @Schema(description = "签约地点")
    private String signingPlace;

    @Schema(description = "签订日期")
    private LocalDate signingDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "物料类别")
    private MaterialCategory materialCategory;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @Schema(description = "采购目的")
    private MaterialPurchasePurpose purpose;

    @Schema(description = "合同账期")
    private String paymentTerm;

    @Schema(description = "价格条款")
    private String incoterms;

    @Schema(description = "对色光源")
    private String lightSource;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "采购金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseAmount;

    @Schema(description = "本合同下已付款预付款单剩余可抵扣合计（来源于付款申请）")
    private BigDecimal advanceRemainingPoolAmount;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

