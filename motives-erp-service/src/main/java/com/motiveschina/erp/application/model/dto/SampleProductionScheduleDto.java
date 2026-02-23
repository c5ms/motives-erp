package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SampleOrderVo;
import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "打样排产")
public class SampleProductionScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "打样单ID")
    private Long sampleOrderId;

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "加工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "要求交期")
    private LocalDate requiredDeliveryDate;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private SampleProductionScheduleStatus status;

    @Schema(description = "产出数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer producedQuantity;

    @Schema(description = "打样单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SampleOrderVo sampleOrder;

    @Schema(description = "报产列表")
    private List<SampleProductionReportDto> reports;
}
