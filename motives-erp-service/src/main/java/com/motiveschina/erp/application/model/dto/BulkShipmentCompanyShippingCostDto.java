package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostFeeType;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerType;
import com.motiveschina.erp.domain.shared.model.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "各公司成本明细")
public class BulkShipmentCompanyShippingCostDto {

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "成本类型（FABRIC=面料/ACCESSORY=辅料/PROCESSING=加工费/SHIPPING=船务费）")
    private ShipmentCostLedgerType costType;

    @Schema(description = "费用细类（仅SHIPPING类型有值：FREIGHT=运费/ORIGIN_PORT_FEE=启运港费用/DEST_PORT_FEE=目的港费用）")
    private ShipmentCostFeeType feeTypeCate;

    @Schema(description = "货物类型（仅SHIPPING类型有值：BULK=成衣/MATERIAL=物料）")
    private DeliveryGoodType goodType;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;
}
