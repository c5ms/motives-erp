package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.WarehouseVo;
import com.motiveschina.erp.domain.core.model.SampleGarmentSource;
import com.motiveschina.erp.domain.sample.inbound.SampleGarmentInboundStatus;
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

    @Schema(description = "来源")
    private SampleGarmentSource source;

    @Schema(description = "状态")
    private SampleGarmentInboundStatus status;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库信息", accessMode = Schema.AccessMode.READ_ONLY)
    private WarehouseVo warehouse;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "入库明细列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<SampleGarmentInboundLineDto> lines;
}