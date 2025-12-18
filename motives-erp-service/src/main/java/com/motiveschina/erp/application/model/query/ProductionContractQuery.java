package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.ProductionContractStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "加工合同查询条件")
public class ProductionContractQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "排产计划ID")
    private Long scheduleId;

    @Schema(description = "状态")
    private ProductionContractStatus status;

    @Schema(description = "合同编号")
    private String no;
}
