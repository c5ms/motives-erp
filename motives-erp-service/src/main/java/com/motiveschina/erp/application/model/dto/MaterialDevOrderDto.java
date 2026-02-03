package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderStatus;
import com.motiveschina.erp.domain.shared.no.No;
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
@Schema(description = "物料开发单")
public class MaterialDevOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "开发单号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "物料类别")
    private MaterialCategory category;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "款季")
    private String season;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialDevOrderStatus status;

    @Schema(description = "受理时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime acceptedAt;

    @Schema(description = "办结时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime completedAt;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Valid
    @Schema(description = "开发需求列表")
    private List<MaterialDevRequirementDto> requirements;

    @Valid
    @Schema(description = "采购记录列表")
    private List<MaterialDevRecordDto> records;
}
