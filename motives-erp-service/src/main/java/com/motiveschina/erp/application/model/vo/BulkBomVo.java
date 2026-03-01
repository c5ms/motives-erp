package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.material.BulkBomStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货物料清单简单信息")
public class BulkBomVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料清单编号")
    private OrderNo no;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息")
    private StyleVo style;

    @Schema(description = "状态")
    private BulkBomStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "需求数量")
    private java.math.BigDecimal demandQty;

    @Schema(description = "完成数量")
    private java.math.BigDecimal completedQty;
}

