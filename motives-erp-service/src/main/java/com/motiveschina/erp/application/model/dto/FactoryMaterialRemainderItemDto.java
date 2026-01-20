package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产核料条目")
public class FactoryMaterialRemainderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "库存ID")
    private Long inventoryId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "收料数量")
    private BigDecimal receiveQty;

    @Schema(description = "生产使用数量")
    private BigDecimal consumeQty;

    @Schema(description = "余料数量")
    private BigDecimal remainQty;

    @Schema(description = "实际库存基本单位数量")
    private BigDecimal actualBaseUnitQty;

    @Schema(description = "实际库存采购单位数量")
    private BigDecimal actualPurchaseUnitQty;

    @Schema(description = "业务情况说明")
    private String businessDescription;

    @Schema(description = "工厂情况说明")
    private String factoryDescription;
}
