package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "BOM")
public class BulkBomGroupDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "物料清单 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bomId;

    @Schema(description = "客户 ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long customerId;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @Schema(description = "按订单配置")
    private Boolean configByOrder;

    @Schema(description = "按颜色配置")
    private Boolean configByColor;

    @Schema(description = "按尺码配置")
    private Boolean configBySize;

    @Schema(description = "分用量")
    private Boolean isConsumptionSeparated;

    @Schema(description = "是否默认BOM", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isDefault;

    @Schema(description = "SKU列表", accessMode = Schema.AccessMode.READ_ONLY)
    private List<BulkBomSkuDto> skus;

    @Schema(description = "物料数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer materialCount;

    @Schema(description = "物料清单")
    private List<BulkMaterialDto> materials;
}
