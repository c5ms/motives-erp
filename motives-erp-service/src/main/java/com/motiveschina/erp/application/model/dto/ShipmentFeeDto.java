package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.application.model.vo.ForwarderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "出货单费用")
public class ShipmentFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Integer version;

    @Schema(description = "出货单ID")
    private Long shipmentOrderId;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "往来账户")
    private CompanyVo companyVo;

    @Schema(description = "货代ID")
    private Long forwarderId;

    @Schema(description = "货代")
    private ForwarderVo forwarderVo;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "实际金额")
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;
}
