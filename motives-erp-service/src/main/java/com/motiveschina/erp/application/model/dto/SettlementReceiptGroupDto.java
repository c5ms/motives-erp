package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialPurchaseReceiptVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "按收料单分组的结算条目")
public class SettlementReceiptGroupDto {

    @Schema(description = "收料单信息")
    private MaterialPurchaseReceiptVo receipt;

    @Schema(description = "结算条目列表")
    private List<MaterialPurchaseReceiptItemDto> items;

    @Schema(description = "小计金额")
    private BigDecimal totalSettledAmount;
}