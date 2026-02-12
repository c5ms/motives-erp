package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReceiptStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "生产收料单")
public class ProductionMaterialReceiptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @Schema(description = "工厂ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long factoryId;

    @Schema(description = "工厂信息", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo factory;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料类型")
    private MaterialCategory materialCategory;

    @Schema(description = "收料单编号")
    private No no;

    @Schema(description = "收料日期", required = true)
    private LocalDate receiveDate;

    @Schema(description = "收料人")
    private String receiver;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态")
    private ProductionMaterialReceiptStatus status;

    @Valid
    @Schema(description = "收料单条目列表")
    private List<ProductionMaterialReceiptItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
