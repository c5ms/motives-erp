package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.develop.MaterialDevApplyStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料开发申请")
public class MaterialDevApplyDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "开发申请单号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory category;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "需求描述")
    private String description;

    @Schema(description = "开发款号")
    private String styleNo;

    @Schema(description = "业务部门要求的交期")
    private LocalDate requiredDeliveryDate;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialDevApplyStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "开发完成的物料档案ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long completedMaterialId;

    @Schema(description = "开发完成的物料档案", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo completedMaterial;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
