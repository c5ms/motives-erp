package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SasNptsEmlImgVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "进口申报条目")
public class MaterialImportEntryDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "电子手册料件ID")
    private Long emlImgId;

    @Schema(description = "手册编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String emlNo;

    @Schema(description = "汇总保税数量")
    private BigDecimal bondedQty;

    @Schema(description = "申报币种")
    private String currency;

    @Schema(description = "申报单价（系统反算）")
    private BigDecimal unitPrice;

    @Schema(description = "申报总价（用户可输入）")
    private BigDecimal totalAmount;

    @Schema(description = "商品信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SasNptsEmlImgVo emlImgVo;

    @Schema(description = "申报总价", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal dclTotalAmt;
}