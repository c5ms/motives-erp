package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCompanyCost.CostType;
import com.motiveschina.erp.domain.bulk.cost.FeeTypeCate;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "出货单各主体费用明细")
public class BulkShipmentCompanyCostDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出货单ID")
    private Long shipmentId;

    @Schema(description = "往来账户ID")
    private Long companyId;

    @Schema(description = "往来账户名称")
    private String companyName;

    @Schema(description = "是否国外公司")
    private Boolean isOverseas;

    @Schema(description = "费用类型")
    private CostType costType;

    @Schema(description = "金额(原币)")
    private BigDecimal amount;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;

    @Schema(description = "去税金额(人民币)")
    private BigDecimal amountRmbWithoutTax;

    @Schema(description = "含税金额(人民币)")
    private BigDecimal amountRmbWithTax;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "费用类型类别（运费/启运港费用/目的港费用）")
    private FeeTypeCate feeTypeCate;

    @Schema(description = "货物类型（BULK=成衣/MATERIAL=物料）")
    private DeliveryGoodType goodType;

    @Schema(description = "买方公司ID")
    private Long buyerId;

    @Schema(description = "买方公司名称")
    private String buyerName;

    @Schema(description = "报关金额(USD)")
    private BigDecimal customsAmount;

    @Schema(description = "利润金额(USD)")
    private BigDecimal profitAmount;

    @Schema(description = "利润率(%)")
    private BigDecimal profitRate;
}