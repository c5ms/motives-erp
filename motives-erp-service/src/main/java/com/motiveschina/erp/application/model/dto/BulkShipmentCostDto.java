package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.BulkShipmentCostAction;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "走货成本单")
public class BulkShipmentCostDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "编号")
    private String no;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    private BigDecimal materialCost;

    private BigDecimal processingCost;

    private BigDecimal shippingCost;

    private BigDecimal commissionCost1;

    private BigDecimal commissionCost2;

    @Schema(description = "佣金比例1（百分比，如5表示5%）")
    private BigDecimal commissionRate1;

    @Schema(description = "佣金比例2（百分比，如5表示5%）")
    private BigDecimal commissionRate2;

    private BigDecimal totalCost;

    private BigDecimal materialCostUsd;

    @Schema(description = "加工成本（美元）汇总")
    private BigDecimal processingCostUsd;

    private BigDecimal taxCostUsd;

    private BigDecimal totalCostUsd;

    @Schema(description = "美金成本合计（不含税）= 物料(扣税) + 加工(扣税) + 出运")
    private BigDecimal coreCostUsd;

    @Schema(description = "出口报关日期")
    private LocalDate customsDeclarationDate;

    @Schema(description = "其他杂费（美元）")
    private BigDecimal otherCost;

    @Schema(description = "物料出口费用(USD)，自动汇总，分摊到出货单")
    private BigDecimal materialExportCostUsd;

    @Schema(description = "收汇金额（美元）")
    private BigDecimal foreignExchangeAmount;

    @Schema(description = "利润（美元）")
    private BigDecimal profit;

    @Schema(description = "利润率（%）")
    private BigDecimal profitRate;

    private Integer totalShipQuantity;

    private String status;

    private List<CurrencyExchangeRateDto> exchangeRates;

    private List<BulkShipmentDto> shipments;

    @Schema(description = "出运费用明细")
    private List<BulkShipmentCostDetailDto> shippingCostDetails;

    @Schema(description = "关联其他费用明细")
    private List<OtherFeeSimpleDto> otherFeeDetails;

    private LocalDateTime createAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentCostAction action;
}