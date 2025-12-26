package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购合同项")
public class PurchaseContractItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "物料计划ID")
    private Long scheduleId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "到料日期")
    private LocalDate deliveryDate;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "采购单价")
    private BigDecimal price;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;

    @Schema(description = "不含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmount;

    @Schema(description = "税额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal taxAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraFeeAmount;

    @Schema(description = "附加费用", accessMode = Schema.AccessMode.READ_ONLY)
    private List<PurchaseContractItemFeeDto> fees;
}

