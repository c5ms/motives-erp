package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderItemVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "生产物料需求明细")
public class ProductionMaterialRequestItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商")
    private SupplierVo supplier;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "采购需求数量")
    private BigDecimal purchaseDemandQty;

    @Schema(description = "大货单耗")
    private BigDecimal productionConsumption;

    @Schema(description = "采购单耗")
    private BigDecimal purchaseConsumption;

    @Schema(description = "大货订单明细ID")
    private Long bulkOrderItemId;

    @Schema(description = "大货订单明细")
    private BulkOrderItemVo bulkOrderItem;
}