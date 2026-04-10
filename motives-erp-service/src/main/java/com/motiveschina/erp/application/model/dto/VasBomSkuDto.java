package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "VAS BOM SKU")
public class VasBomSkuDto {

    @Schema(description = "订单号")
    private String po;

    @Schema(description = "颜色")
    private String garmentColor;

    @Schema(description = "尺码")
    private String garmentSize;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "关联的BulkOrderItem ID列表")
    private List<Long> bulkOrderItemIds;

    @Schema(description = "SKU编码")
    private String code;

    @Schema(description = "已配置物料")
    private List<ConfiguredMaterial> configuredMaterials;

    @Data
    public static class ConfiguredMaterial {
        private Long vasBomItemId;
        private Long materialId;
        private MaterialVo material;
        private VasBomItemStatus status;
        private String usageName;
        private Integer quantity;
        private Boolean isPurchased;
        private String remark;
    }
}

