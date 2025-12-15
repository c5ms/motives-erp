package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.order.SalesOrderPlanBudgetStatus;
import com.motiveschina.erp.domain.order.SalesOrderPlanMaterialStatus;
import com.motiveschina.erp.domain.order.SalesOrderPlanProductionStatus;
import com.motiveschina.erp.domain.order.SalesOrderPlanStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "订单执行计划")
public class SalesOrderPlanDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "跟单计划编号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息")
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "名称")
    @NotBlank
    private String name;

    @Schema(description = "订单状态")
    private SalesOrderPlanStatus status;

    @Schema(description = "预算状态", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderPlanBudgetStatus budgetStatus;

    @Schema(description = "物料计划状态", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderPlanMaterialStatus materialPlanStatus;

    @Schema(description = "生产计划状态", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderPlanProductionStatus productionPlanStatus;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "尺码组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> sizes;

    @Schema(description = "颜色组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> colors;

    @Schema(description = "客户订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private List<String> customerOrderNos;

    @Schema(description = "待处理物料数量", accessMode = Schema.AccessMode.READ_ONLY)
    @Builder.Default
    private Integer materialDemandCount = 0;

    @Schema(description = "待完成物料数量", accessMode = Schema.AccessMode.READ_ONLY)
    @Builder.Default
    private Integer materialCompletedCount = 0;

    @Schema(description = "面料清单")
    private List<SalesOrderMaterialDto> fabrics;

    @Schema(description = "辅料清单")
    private List<SalesOrderMaterialDto> accessories;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
