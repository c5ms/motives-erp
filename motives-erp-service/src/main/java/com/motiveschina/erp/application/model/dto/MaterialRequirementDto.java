package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SalesOrderItemVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.domain.plan.material.MaterialConfig;
import com.motiveschina.erp.domain.plan.material.MaterialQuantity;
import com.motiveschina.erp.domain.plan.material.MaterialRequirementStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Embedded;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料需求")
public class MaterialRequirementDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料计划ID")
    private Long planId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Size(max = 50, message = "用料颜色长度不能超过50个字符")
    @Schema(description = "用料颜色", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialColor;

    @Size(max = 50, message = "用料尺码长度不能超过50个字符")
    @Schema(description = "用料尺码", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialSize;

    @NotNull(message = "用料损耗率不能为空")
    @Schema(description = "用料损耗率", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialLossRate;

    @NotNull(message = "用料消耗量不能为空")
    @Schema(description = "用料消耗量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialConsumption;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "已获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal pendingQty;

    @Schema(description = "状态")
    private MaterialRequirementStatus status;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @NotBlank(message = "款号不能为空")
    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号")
    private String styleNo;

    @NotNull(message = "销售订单ID不能为空")
    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @NotNull(message = "销售订单项ID不能为空")
    @Schema(description = "销售订单项ID")
    private Long salesOrderItemId;

    @NotNull(message = "销售订单项信息不能为空")
    @Schema(description = "销售订单项信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderItemVo salesOrderItem;
}

