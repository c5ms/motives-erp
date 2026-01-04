package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.application.model.dto.BomMaterialColorDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialSizeDto;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.BulkMaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "订单物料简单信息")
public class BulkMaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "物料类型")
    private String type;

    @Schema(description = "状态")
    private BulkMaterialStatus status;

    @Schema(description = "物料ID")
    private Long  materialId;

    @Schema(description = "单用量")
    private BigDecimal consumption;

    @Schema(description = "损耗")
    private BigDecimal lossRate;

    @Schema(description = "统配颜色")
    private String color;

    @Schema(description = "统配尺码")
    private String size;

    @Schema(description = "是否分色")
    private Boolean isColorSeparated;

    @Schema(description = "是否分码")
    private Boolean isSizeSeparated;

    @Schema(description = "是否分用量")
    private Boolean isConsumptionSeparated;

//    @Schema(description = "物料分色明细")
//    private List<BomMaterialColorDto> colors;
//
//    @Schema(description = "物料分码明细")
//    private List<BulkMaterialSizeDto> sizes;
//
//    @Schema(description = "物料分用量明细")
//    private List<BulkMaterialConsumptionDto> consumptions;

}

