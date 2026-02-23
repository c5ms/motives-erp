package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "加工合同项附加费用")
public class ProductionContractItemFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "大货订单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkOrderId;

    @Schema(description = "加工合同ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long productionContractId;

    @Schema(description = "加工合同项ID")
    private Long productionContractItemId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "费用金额")
    @NotNull
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String bulkOrderNo;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;
}
