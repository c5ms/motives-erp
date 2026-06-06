package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@Schema(description = "物料消耗明细")
public class MaterialConsumptionDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求ID")
    private Long materialRequestId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "用途")
    private String purpose;

    @Schema(description = "到料数量快照")
    private BigDecimal receivedQty;

    @Schema(description = "理论消耗")
    private BigDecimal expectedConsumeQty;

    @Schema(description = "理论余料")
    private BigDecimal expectedRemainQty;

    @Schema(description = "实际余料")
    private BigDecimal actualRemainQty;

    @Schema(description = "实际消耗")
    private BigDecimal actualConsumeQty;

    @Schema(description = "业务备注")
    private String businessRemark;

    @Schema(description = "工厂备注")
    private String factoryRemark;

    @Schema(description = "大货单耗")
    private BigDecimal productionConsumption;
}
