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
@Schema(description = "物料价格")
public class MaterialPriceDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @NotNull(message = "价格不能为空")
    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "是否启用", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean enabled;

    @Schema(description = "启用日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate enabledDate;

    @Schema(description = "登记日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate registerDate;
}

