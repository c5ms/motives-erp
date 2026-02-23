package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.SettlementRequestOrderFeeDetailType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "结算单扣补款明细")
public class SettlementRequestOrderFeeDetailDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "结算单ID")
    private Long settlementOrderId;

    @Schema(description = "结算单物料项ID")
    private Long settlementOrderItemId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "费用类型")
    private String name;

    @Schema(description = "扣补款类型")
    private SettlementRequestOrderFeeDetailType type;

    @Schema(description = "费用")
    private BigDecimal fee;

    @Schema(description = "备注")
    private String remark;
}
