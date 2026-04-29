package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.application.model.dto.MonthlyTaxRateCountryDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 税率配置维护结果。
 * <p>
 * 包含保存的税率配置和受影响的出运委托信息。
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "税率配置维护结果")
public class TaxRateMaintainResult {

    @Schema(description = "保存的税率配置")
    private MonthlyTaxRateCountryDto taxRate;

    @Schema(description = "是否需要确认（存在已生效的受影响委托）")
    private Boolean needConfirm;

    @Schema(description = "提示消息")
    private String message;

    @Schema(description = "重新计算的草稿委托数量")
    private Integer draftRecalculatedCount;

    @Schema(description = "受影响的已生效委托编号列表")
    private List<String> affectedEffectiveRequests;
}