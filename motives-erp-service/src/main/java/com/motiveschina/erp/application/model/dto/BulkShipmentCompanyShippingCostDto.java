package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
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
    private CostType costType;

    @Schema(description = "费用类型分类（仅物流费用有值：FREIGHT=运费/ORIGIN_PORT_FEE=启运港费用/DEST_PORT_FEE=目的港费用）")
    private CostType feeTypeCate;

    @Schema(description = "货物类型（仅物流费用有值：BULK=成衣/MATERIAL=物料）")
    private DeliveryGoodType goodType;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;
}
