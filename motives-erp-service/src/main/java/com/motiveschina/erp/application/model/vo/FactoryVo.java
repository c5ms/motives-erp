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
@Schema(description = "工厂简单信息")
public class FactoryVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "工厂名称")
    private String name;

    @Schema(description = "工厂编码")
    private String code;

    @Schema(description = "工厂简称")
    private String shortName;
}
