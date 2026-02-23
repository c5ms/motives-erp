package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.material.BulkBomStatus;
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
@Schema(description = "大货物料清单简单信息")
public class BulkBomVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料清单编号")
    private OrderNo no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "状态")
    private BulkBomStatus status;

    @Schema(description = "备注")
    private String remark;
}

