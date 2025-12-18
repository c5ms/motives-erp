package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "排产记录")
public class ProductionScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "生产计划ID")
    private Long planId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "总排产数量")
    private BigDecimal quantity;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus status;

    @Valid
    @Schema(description = "排产明细列表")
    private List<ProductionScheduleItemDto> items;
}
