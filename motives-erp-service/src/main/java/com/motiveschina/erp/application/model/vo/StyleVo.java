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

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "款式名称")
    private String styleName;

    @Schema(description = "款式描述")
    private String styleDescription;
}

