package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentOutboundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "样衣出库单据")
public class SampleGarmentOutboundDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出库单号")
    private String no;

    @Schema(description = "状态")
    private SampleGarmentOutboundStatus status;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库信息", accessMode = Schema.AccessMode.READ_ONLY)
    private WarehouseVo warehouse;

    @Schema(description = "出库明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SampleGarmentOutboundItemDto> items;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "快递单号（多个用逗号分隔）")
    private String trackingNos;

    @Schema(description = "办结时间")
    private LocalDateTime completeTime;

    @Schema(description = "签收备注")
    private String confirmRemark;

    @Schema(description = "签收时间")
    private LocalDateTime confirmTime;
}