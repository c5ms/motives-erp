package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentInboundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "样衣入库单据")
public class SampleGarmentInboundDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "入库单号")
    private String no;

    @Schema(description = "状态")
    private SampleGarmentInboundStatus status;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库信息", accessMode = Schema.AccessMode.READ_ONLY)
    private WarehouseVo warehouse;

    @Schema(description = "原因")
    private String reason;

    @Schema(description = "入库明细列表")
    private List<SampleGarmentInboundItemDto> items;

    @Schema(description = "办结时间", accessMode = Schema.AccessMode.READ_ONLY)
    private java.time.LocalDateTime completeTime;

    @Schema(description = "办结人ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long completeUserId;
}