package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shared.model.InvoiceType;
import com.motiveschina.erp.domain.shared.model.SettlementMethod;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "物料开发单明细")
public class MaterialSampleOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "开发需求")
    private String devRequirement;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "样衣件数")
    private Integer sampleQty;

    @Schema(description = "单耗")
    private BigDecimal unitConsumption;

    @Schema(description = "使用单位")
    private String useUnit;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "申请数量")
    private BigDecimal applyQty;

    @Schema(description = "样衣类别")
    private String sampleCategory;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料品号")
    private String materialCode;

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

    @Schema(description = "样品费", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal sampleFee;

    @Schema(description = "小批量上机费")
    private BigDecimal pilotRunFee;

    @Schema(description = "版费")
    private BigDecimal plateFee;

    @Schema(description = "其他费用")
    private BigDecimal otherFee;

    @Schema(description = "节省金额")
    private BigDecimal savedAmount;

    @Schema(description = "样品费总计", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal sampleFeeTotal;

    @Schema(description = "样品费申请额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal sampleFeeApplyAmount;

    @Schema(description = "备注")
    private String remark;
}
