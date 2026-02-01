package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.material.develop.MaterialDevApplyStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Collections;
import java.util.List;

@Data
@Schema(description = "物料开发申请查询条件")
public class MaterialDevApplyQuery {


    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

}
