package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.core.model.StyleCategory;
import com.motiveschina.erp.domain.sys.style.StyleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "款式查询条件")
public class StyleQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "款式名称")
    private String styleName;

    @Schema(description = "款式季节")
    private String styleSeason;

    @Schema(description = "款式年份")
    private Integer styleYear;

    @Schema(description = "款式分类")
    private StyleCategory styleCategory;

    @Schema(description = "状态")
    private StyleStatus status;
}
