package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.purchase.ApplicationCategory;
import com.motiveschina.erp.domain.purchase.InvoiceType;
import com.motiveschina.erp.domain.purchase.SettlementMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "样料明细")
public class PurchaseSampleDetailDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "申请单ID")
    private Long applicationId;

    @Schema(description = "开发需求")
    private String devRequirement;

    @Schema(description = "款号/品号")
    private String styleNo;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "样衣件数")
    private Integer samplePieceCount;

    @Schema(description = "样品单耗")
    private BigDecimal sampleConsumption;

    @Schema(description = "单耗单位")
    private String consumptionUnit;

    @Schema(description = "需求数量")
    private BigDecimal demandQuantity;

    @Schema(description = "申请数量")
    private BigDecimal applicationQuantity;

    @Schema(description = "开发/放样类别")
    private ApplicationCategory category;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料品号")
    private String materialNo;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "结算方式")
    private SettlementMethod settlementMethod;

    @Schema(description = "开票类型")
    private InvoiceType invoiceType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "大货单价")
    private BigDecimal bulkUnitPrice;

    @Schema(description = "样品单价")
    private BigDecimal sampleUnitPrice;

    @Schema(description = "样品费")
    private BigDecimal sampleFee;

    @Schema(description = "小批量上机费")
    private BigDecimal smallBatchMachineFee;

    @Schema(description = "染色小缸费")
    private BigDecimal dyeingSmallVatFee;

    @Schema(description = "版费")
    private BigDecimal patternFee;

    @Schema(description = "其它费用")
    private BigDecimal otherFee;

    @Schema(description = "其它费用说明")
    private String otherFeeDescription;

    @Schema(description = "样品费总计")
    private BigDecimal sampleFeeTotal;

    @Schema(description = "样品费申请总额")
    private BigDecimal sampleFeeApplicationAmount;

    @Schema(description = "节省金额")
    private BigDecimal savedAmount;

    @Schema(description = "备注")
    private String remark;
}