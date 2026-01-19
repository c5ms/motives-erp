package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.material.MaterialPreparationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "备料单查询条件")
public class MaterialPreparationQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "状态")
    private MaterialPreparationStatus status;
}


