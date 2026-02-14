package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "供应商简单信息")
public class SupplierVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "供应商名称")
    private String name;

    @Schema(description = "供应商代码")
    private String code;

    @Schema(description = "供应商简称")
    private String shortName;
}
