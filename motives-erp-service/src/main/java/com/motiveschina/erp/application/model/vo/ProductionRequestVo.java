package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "生产需求简单信息")
public class ProductionRequestVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "是否排产完成")
    private Boolean scheduleCompleted;

    @Schema(description = "是否生产完成")
    private Boolean productionCompleted;

    @Schema(description = "需求数量")
    private Integer demand;

    @Schema(description = "已排产")
    private Integer scheduled;

    @Schema(description = "已生产")
    private Integer produced;

    @Schema(description = "总费用")
    private BigDecimal totalAmount;
}
