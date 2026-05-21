package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.sample.outbound.SampleGarmentOutboundStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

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

    @Schema(description = "出库原因")
    private String reason;

    @Schema(description = "物流单号")
    private String trackingNos;

    @Schema(description = "签收备注")
    private String confirmRemark;

    @Schema(description = "出库明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SampleGarmentOutboundLineDto> lines;
}