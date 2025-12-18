package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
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
    private Long salesOrderId;

    @Schema(description = "销售订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "是否排产完成")
    private Boolean scheduleCompleted;

    @Schema(description = "是否生产完成")
    private Boolean productionCompleted;

    @Schema(description = "需求数量")
    private Integer demand;

    @Schema(description = "已排产")
    private Integer scheduled;

    @Schema(description = "已生产")
    private Integer produced;

    @Schema(description = "预计费用")
    private java.math.BigDecimal totalAmount;

    @Valid
    @Schema(description = "生产需求列表")
    private List<ProductionPlanItemDto> items;

    @Valid
    @Schema(description = "排产记录列表")
    private List<ProductionScheduleDto> schedules;
}
