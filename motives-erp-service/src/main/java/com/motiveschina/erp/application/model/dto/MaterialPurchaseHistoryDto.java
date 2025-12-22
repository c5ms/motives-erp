package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购历史")
public class MaterialPurchaseHistoryDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "采购数量")
    private BigDecimal quantity;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "合同编号")
    private No contractNo;

    @Schema(description = "自定义合同号")
    private String customContractNo;

    @Schema(description = "采购日期")
    private LocalDate purchaseDate;
}
