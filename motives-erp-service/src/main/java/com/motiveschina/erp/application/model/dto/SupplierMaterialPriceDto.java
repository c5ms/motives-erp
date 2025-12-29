package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
@Schema(description = "供应商物料价格")
public class SupplierMaterialPriceDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "供应商物料ID")
    private Long supplierMaterialId;

    @NotNull(message = "价格不能为空")
    @Schema(description = "价格")
    private BigDecimal price;

    @Size(max = 20, message = "币种长度不能超过20个字符")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "是否启用", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean enabled;

    @Schema(description = "启用日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate enabledDate;

    @Schema(description = "登记日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate registerDate;
}

