package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "采购收料单查询条件")
public class MaterialPurchaseReceiptQuery {

    @Schema(description = "收料单编号")
    private OrderNo no;

    @Schema(description = "关键词，匹配收料单编号或供应商简称")
    private String keyword;

    @Schema(description = "收料日期开始")
    private LocalDate receiveDateStart;

    @Schema(description = "收料日期结束")
    private LocalDate receiveDateEnd;

    @Schema(description = "状态")
    private MaterialPurchaseReceiptStatus status;

    @Schema(description = "大货订单号")
    private String bulkOrderNo;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "供应商 ID")
    private Long supplierId;
}
