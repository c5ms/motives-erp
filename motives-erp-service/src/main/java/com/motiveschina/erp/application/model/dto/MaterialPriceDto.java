package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.material.price.MaterialPriceStatus;
import com.motiveschina.erp.domain.material.price.MaterialPriceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料价格")
public class MaterialPriceDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @NotNull(message = "物料不能为空")
    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @NotNull(message = "价格类型不能为空")
    @Schema(description = "价格类型")
    private MaterialPriceType priceType;

    @Schema(description = "客户ID（独占价必填）")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0", message = "价格必须大于0")
    @Schema(description = "含税单价")
    private BigDecimal price;

    @NotNull(message = "币种不能为空")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPriceStatus status;

    @Schema(description = "是否禁用")
    private Boolean disabled;

    @Schema(description = "备注")
    private String remark;
}