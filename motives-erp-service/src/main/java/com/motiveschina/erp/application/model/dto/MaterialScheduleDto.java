package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.application.model.vo.SupplierMaterialVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleContractStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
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
@Schema(description = "物料满足计划")
public class MaterialScheduleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求计划ID")
    private Long planId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "大货订单", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "满足数量")
    private BigDecimal quantity;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "单价币种")
    private String currency;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @Schema(description = "供应商物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialVo supplierMaterial;

    @Schema(description = "是否详情采购")
    private Boolean itemLevel;

    @Schema(description = "供应商物料颜色")
    private String supplierMaterialColor;

    @Schema(description = "供应商物料尺码")
    private String supplierMaterialSize;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "是否已签合同")
    private MaterialScheduleContractStatus contractStatus;

    @Schema(description = "物料分类")
    private MaterialCategory materialCategory;

    @Valid
    @Schema(description = "详细项目")
    private List<MaterialScheduleItemDto> items;
}
