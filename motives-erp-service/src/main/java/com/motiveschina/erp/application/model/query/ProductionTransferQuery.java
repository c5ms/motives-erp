package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.transfer.ProductionTransferStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "调厂申请查询条件")
public class ProductionTransferQuery {

    @Schema(description = "申请单号（模糊）")
    private String no;

    @Schema(description = "状态")
    private ProductionTransferStatus status;

    @Schema(description = "原排产 ID")
    private Long fromScheduleId;
}
