package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.domain.plan.production.ProductionPlanStatus;
import com.motiveschina.erp.domain.plan.production.ProductionPlanType;
import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产计划")
public class ProductionPlanDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "创建时间")
    private LocalDateTime createAt;

    @Schema(description = "更新时间")
    private LocalDateTime updateAt;

    @Schema(description = "销售订单ID")
    private Long orderId;

    @Schema(description = "销售订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "计划类型")
    private ProductionPlanType type;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus scheduleStatus;

    @Schema(description = "生产状态")
    private ProductionPlanStatus productionStatus;

    @Schema(description = "待排产")
    private Integer schedulePending;

    @Schema(description = "已排产")
    private Integer scheduleActual;

    @Schema(description = "待生产")
    private Integer productionPending;

    @Schema(description = "已生产")
    private Integer productionActual;

    @Valid
    @Schema(description = "生产需求列表")
    private List<ProductionRequirementDto> items;
}
