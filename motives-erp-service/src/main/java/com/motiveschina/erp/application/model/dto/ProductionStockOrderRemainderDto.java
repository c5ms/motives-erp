package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产核料计划(排产项)")
public class ProductionStockOrderRemainderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "生产排产ID")
    private Long productionScheduleId;

    @Schema(description = "生产排产信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo productionSchedule;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "本次出运数量（来源于大货出运明细）")
    private Integer shipmentQty;

}
