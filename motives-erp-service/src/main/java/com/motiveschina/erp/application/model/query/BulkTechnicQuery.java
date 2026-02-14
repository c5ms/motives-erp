package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.technic.BulkTechnicStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货工艺书查询条件")
public class BulkTechnicQuery {

    @Schema(description = "编号")
    private String no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private BulkTechnicStatus status;

}
