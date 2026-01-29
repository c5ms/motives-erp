package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货出运明细")
public class BulkShipmentItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "大货出运单ID")
    private Long bulkShipmentId;

    @NotNull(message = "生产排产ID不能为空")
    @Schema(description = "生产排产ID")
    private Long productionScheduleId;

    @Schema(description = "生产排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "商标")
    private String trademark;

    @Schema(description = "毛重")
    private BigDecimal grossWeight;

    @Schema(description = "净重")
    private BigDecimal netWeight;

    @Schema(description = "箱数")
    private Integer boxes;

    @Schema(description = "长")
    private BigDecimal length;

    @Schema(description = "宽")
    private BigDecimal width;

    @Schema(description = "高")
    private BigDecimal height;

    @Schema(description = "体积")
    private BigDecimal volume;

    @Schema(description = "备注")
    private String remark;
}

