package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.bulk.cost.FeeTypeCate;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "各公司船务费明细")
public class BulkShipmentCompanyShippingCostDto {

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "费用类型类别（运费/启运港费用/目的港费用）")
    private FeeTypeCate feeTypeCate;

    @Schema(description = "货物类型（BULK=成衣/MATERIAL=物料）")
    private DeliveryGoodType goodType;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;
}