package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.domain.material.develop.MaterialDevOrderStatus;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物料开发单")
public class MaterialDevOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "开发单号", accessMode = Schema.AccessMode.READ_ONLY)
    private OrderNo no;

    @Schema(description = "物料类别")
    private MaterialCategory category;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "款季")
    private String season;

    @Schema(description = "来源 BOM ID")
    private Long sampleBomId;

    @Schema(description = "来源打样单 ID")
    private Long sampleOrderId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialDevOrderStatus status;

    @Schema(description = "受理时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime acceptedAt;

    @Schema(description = "办结时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime completedAt;


    @Valid
    @Schema(description = "开发需求列表")
    private List<MaterialDevRequirementDto> requirements;

    @Valid
    @Schema(description = "调放样明细列表")
    private List<MaterialDevDetailDto> details;
}
