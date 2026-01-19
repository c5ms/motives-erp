package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.application.model.vo.MaterialVo;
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
@Schema(description = "大货预算物料")
public class BulkBudgetMaterialDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "规格说明")
    private String specification;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "幅宽(m)")
    private String width;

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "物料分类")
    private String type;

    @Schema(description = "物料描述")
    private String name;

    @Schema(description = "单耗（每个订单单位需要的物料数量）")
    private BigDecimal consumption;

    @Schema(description = "损耗(%)")
    private BigDecimal lossRate;

    @Schema(description = "单价（物料的单价，默认从物料获取，可以修改）")
    private BigDecimal unitPrice;

    @Schema(description = "排序")
    private Integer sortNum;

    @Schema(description = "适用订单ID列表")
    private List<Long> orderIds;

    @Schema(description = "预算金额（根据单耗、单价和适用订单数量计算得出）")
    private BigDecimal amount;
}

