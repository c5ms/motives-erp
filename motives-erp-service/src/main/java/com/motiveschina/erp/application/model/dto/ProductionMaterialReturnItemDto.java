package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "生产核料单明细")
public class ProductionMaterialReturnItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "库存 v2 Stock ID")
    private Long stockId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "领料数量")
    private BigDecimal receivedQty;

    @Schema(description = "理论消耗数量")
    private BigDecimal expectedConsumeQty;

    @Schema(description = "理论余料数量")
    private BigDecimal expectedRemainQty;

    @Schema(description = "实际剩余数量")
    private BigDecimal actualRemainQty;

    @Schema(description = "实际消耗数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal actualConsumeQty;

    @Schema(description = "业务备注")
    private String businessRemark;

    @Schema(description = "工厂备注")
    private String factoryRemark;
}
