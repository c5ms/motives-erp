package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanBudgetStatus;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanMaterialStatus;
import com.motiveschina.erp.domain.bulk.bom.BulkPlanStatus;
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
public class BulkPlanDto {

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
    private BulkPlanStatus status;

    @Schema(description = "预算状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkPlanBudgetStatus budgetStatus;

    @Schema(description = "物料计划状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkPlanMaterialStatus materialPlanStatus;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "按订单配置")
    private Boolean configByOrder;

    @Schema(description = "按颜色配置")
    private Boolean configByColor;

    @Schema(description = "按尺码配置")
    private Boolean configBySize;

    @Schema(description = "分用量")
    private Boolean isConsumptionSeparated;

    @Schema(description = "尺码组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanSizeDto> sizes;

    @Schema(description = "颜色组", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanColorDto> colors;

    @Schema(description = "客户订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanCustomerOrderNoDto> customerOrderNos;

    @Schema(description = "SKU列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkPlanSkuDto> skus;

    @Schema(description = "待处理物料数量", accessMode = Schema.AccessMode.READ_ONLY)
    @Builder.Default
    private Integer materialDemandCount = 0;

    @Schema(description = "待完成物料数量", accessMode = Schema.AccessMode.READ_ONLY)
    @Builder.Default
    private Integer materialCompletedCount = 0;

    @Schema(description = "物料清单")
    private List<BulkMaterialDto> materials;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
