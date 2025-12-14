package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanStatus;
import com.motiveschina.erp.domain.plan.delivery.DeliveryPlanType;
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
@Schema(description = "出货计划")
public class DeliveryPlanDto {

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
    private DeliveryPlanType type;

    @Schema(description = "计划状态")
    private DeliveryPlanStatus status;

    @Schema(description = "待出货")
    private Integer deliveryPending;

    @Schema(description = "已出货")
    private Integer deliveryActual;

    @Valid
    @Schema(description = "出货需求列表")
    private List<DeliveryRequirementDto> items;
}
