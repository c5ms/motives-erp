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
@Schema(description = "款式简单信息")
public class StyleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "客户款号")
    private String customerStyleNo;

    @Schema(description = "款式名称")
    private String styleName;

    @Schema(description = "款式季节")
    private String styleSeason;

    @Schema(description = "款式年份")
    private Integer styleYear;
}
