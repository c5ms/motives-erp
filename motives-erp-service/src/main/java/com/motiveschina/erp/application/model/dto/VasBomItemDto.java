package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.vas.VasBomItemStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "VAS物料需求行")
public class VasBomItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "VAS清单ID")
    private Long vasBomId;

    @Schema(description = "SKU编码")
    private String skuCode;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "状态")
    private VasBomItemStatus status;

    @Schema(description = "用料名称")
    private String usageName;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "是否已采购", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean isPurchased;

    @Schema(description = "备注")
    private String remark;
}