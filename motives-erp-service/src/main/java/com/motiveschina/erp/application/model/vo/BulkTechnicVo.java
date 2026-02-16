package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.technic.BulkTechnicStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货工艺书简单信息")
public class BulkTechnicVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "编号")
    private OrderNo no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private BulkTechnicStatus status;
}
