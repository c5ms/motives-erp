package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialPriceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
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

    @Schema(description = "特价")
    private Boolean specialPrice;

    @Schema(description = "客户独享标记")
    private Boolean exclusive;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPriceStatus status;

    @Schema(description = "启用日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate enabledDate;

    @Schema(description = "登记日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate registerDate;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;
}

