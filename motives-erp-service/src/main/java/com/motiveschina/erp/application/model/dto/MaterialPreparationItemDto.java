package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "备料单明细")
public class MaterialPreparationItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料类型", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory category;

    @NotNull(message = "物料不能为空")
    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量")
    private java.math.BigDecimal quantity;

    @Schema(description = "备注")
    private String remark;
}


