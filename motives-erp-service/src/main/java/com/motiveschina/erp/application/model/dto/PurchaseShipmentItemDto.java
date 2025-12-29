package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.PurchaseContractItemVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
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
@Schema(description = "采购送货单明细项")
public class PurchaseShipmentItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "送货单ID")
    private Long purchaseShipmentId;

    @Schema(description = "采购合同项ID")
    private Long purchaseContractItemId;

    @Schema(description = "采购合同项信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseContractItemVo purchaseContractItem;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "发货数量")
    private BigDecimal qty;

    @Schema(description = "备注")
    private String remark;
}

