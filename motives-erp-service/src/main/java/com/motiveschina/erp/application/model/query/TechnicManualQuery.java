package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.technic.TechnicManualStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "工艺书查询条件")
public class TechnicManualQuery {

    @Schema(description = "编号")
    private String no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态")
    private TechnicManualStatus status;

}
