package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.purchase.ApplicationCategory;
import com.motiveschina.erp.domain.purchase.SampleCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "调放样申请简化DTO(付款申请专用)")
public class PurchaseSampleApplicationSimpleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "申请单号")
    private String no;

    @Schema(description = "样品类别")
    private SampleCategory sampleCategory;

    @Schema(description = "申请类别")
    private ApplicationCategory applicationCategory;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "申请金额合计")
    private BigDecimal totalAmount;

    @Schema(description = "采购担当")
    private String purchaseManager;

    @Schema(description = "样料明细列表(只读)", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseSampleDetailDto> details;
}