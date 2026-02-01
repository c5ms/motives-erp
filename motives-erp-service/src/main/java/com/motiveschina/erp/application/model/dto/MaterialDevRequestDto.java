package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialDevApplyVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.develop.MaterialDevRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料开发需求")
public class MaterialDevRequestDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "申请ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long applyId;

    @Schema(description = "申请完整信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialDevApplyVo applyVo;

    @Schema(description = "物料类型", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory category;

    @Schema(description = "客户ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款号", accessMode = Schema.AccessMode.READ_ONLY)
    private String styleNo;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialDevRequestStatus status;

    @Schema(description = "开发开始时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime developmentStartDate;

    @Schema(description = "开发完成时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime developmentCompletedDate;

    @Schema(description = "完成物料ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long completedMaterialId;

    @Schema(description = "完成物料", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo completedMaterial;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
