package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.GoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "报关单预览DTO")
public class CustomsAcceptancePreviewDto {

    @Schema(description = "货物类型")
    private GoodType goodType;

    @Schema(description = "分组发票号")
    private String groupInvoiceNo;

    @Schema(description = "分组分票标注")
    private String groupSplitLabel;

    @Schema(description = "EML单号ID")
    private Long groupEmlHeadId;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "报关单表头预览")
    private CusDeclareHeadDto head;

    @Schema(description = "报关单表体预览")
    private List<CusDeclareGoodDto> goods;
}
