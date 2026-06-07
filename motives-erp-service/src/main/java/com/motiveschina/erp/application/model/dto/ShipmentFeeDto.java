package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import com.motiveschina.erp.domain.core.model.FeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "订舱费用")
public class ShipmentFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "订舱ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkShipmentOrderId;

    @Schema(description = "订舱单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bookingId;

    @Schema(description = "货代ID")
    private Long forwarderId;

    @Schema(description = "货代公司", accessMode = Schema.AccessMode.READ_ONLY)
    private ForwarderVo forwarderVo;

    @Schema(description = "往来账户ID", required = true)
    private Long companyId;

    @Schema(description = "往来账户", accessMode = Schema.AccessMode.READ_ONLY)
    private CompanyVo companyVo;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "实际金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;
}