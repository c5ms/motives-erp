package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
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
@Schema(description = "物料调拨")
public class MaterialTransferDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求ID")
    private Long requestId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "库存ID")
    private Long inventoryId;

    @Schema(description = "调拨数量")
    private BigDecimal transferQty;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "收料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receivedQty;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "原库存工厂")
    private Long originalFactoryId;

    @Schema(description = "原库存工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo originalFactory;

    @Schema(description = "收料工厂ID")
    private Long receiveFactoryId;

    @Schema(description = "收料工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "备注")
    private String remark;

}
