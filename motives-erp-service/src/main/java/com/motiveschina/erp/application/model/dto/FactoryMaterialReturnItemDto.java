package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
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
@Schema(description = "工厂核料单条目")
public class FactoryMaterialReturnItemDto {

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

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "大货物料ID")
    private Long bulkMaterialId;

    @Schema(description = "当前库存数量")
    private BigDecimal currentStockQty;

    @Schema(description = "生产使用数量")
    private BigDecimal productionUseQty;

    @Schema(description = "余料数量")
    private BigDecimal remainderQty;

    @Schema(description = "实际库存数量")
    private BigDecimal actualStockQty;

    @Schema(description = "余料占比")
    private BigDecimal remainderRatio;

    @Schema(description = "备注")
    private String remark;
}
