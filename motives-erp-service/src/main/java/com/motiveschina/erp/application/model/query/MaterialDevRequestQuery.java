package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.develop.MaterialDevRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
@Schema(description = "物料开发需求查询条件")
public class MaterialDevRequestQuery {

    @Schema(description = "申请单号")
    private String applyNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "状态（NOT_COMPLETED=未完成，或具体状态名）")
    private String status;

}
