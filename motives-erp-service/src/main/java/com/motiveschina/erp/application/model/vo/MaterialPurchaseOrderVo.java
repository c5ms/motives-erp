package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderPurpose;
import com.motiveschina.erp.domain.material.order.MaterialPurchaseOrderStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购单简单信息")
public class MaterialPurchaseOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购单号")
    private OrderNo no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "季节")
    private String season;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "采购目的")
    private MaterialPurchaseOrderPurpose purpose;

    @Schema(description = "状态")
    private MaterialPurchaseOrderStatus status;
}
