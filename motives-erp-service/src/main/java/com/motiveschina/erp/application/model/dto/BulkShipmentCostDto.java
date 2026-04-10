package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.BulkShipmentCostAction;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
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

    private BigDecimal customsCost;

    private BigDecimal commissionCost;

    private BigDecimal totalCost;

    private BigDecimal materialCostUsd;

    private BigDecimal taxCostUsd;

    private BigDecimal processingCostUsd;

    private BigDecimal totalCostUsd;

    private BigDecimal unitCostUsd;

    private Integer totalShipQuantity;

    private BigDecimal unitCost;

    private String status;

    private List<CurrencyExchangeRateDto> exchangeRates;

    private List<BulkShipmentDto> shipments;

    @Schema(description = "出运费用明细")
    private List<BulkShipmentCostDetailDto> shippingCostDetails;

    private LocalDateTime createAt;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    @Schema(description = "操作权限", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkShipmentCostAction action;
}