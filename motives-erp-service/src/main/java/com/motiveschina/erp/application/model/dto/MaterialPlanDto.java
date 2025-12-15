package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SalesOrderMaterialVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.domain.plan.material.MaterialPlanStatus;
import com.motiveschina.erp.domain.plan.material.MaterialPlanType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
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
@Schema(description = "物料计划")
public class MaterialPlanDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "已获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal pendingQty;

    @Schema(description = "状态")
    private MaterialPlanStatus status;

    @Schema(description = "用料ID")
    private Long salesOrderMaterialId;

    @Schema(description = "用料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderMaterialVo salesOrderMaterial;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "计划类型")
    private MaterialPlanType type;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "销售订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Valid
    @Schema(description = "需求明细")
    private List<MaterialRequirementDto> requirements;
}

