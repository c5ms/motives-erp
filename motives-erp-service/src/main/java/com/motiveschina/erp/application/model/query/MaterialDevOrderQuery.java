package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "物料开发单查询条件")
public class MaterialDevOrderQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "物料类别")
    private MaterialCategory category;

    @Schema(description = "状态")
    private MaterialDevOrderStatus status;

    @Schema(description = "状态列表（多选）")
    private List<MaterialDevOrderStatus> statusIn;

    @Schema(description = "款号")
    private String styleNo;
}
