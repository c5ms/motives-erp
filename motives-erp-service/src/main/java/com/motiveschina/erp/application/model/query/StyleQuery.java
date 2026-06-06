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

    @Schema(description = "大货款号")
    private String bulkStyleNo;

    @Schema(description = "开发款号")
    private String devStyleNo;

    @Schema(description = "款名")
    private String styleName;

    @Schema(description = "品名（中）")
    private String productNameCn;

    @Schema(description = "品名（英）")
    private String productNameEn;

    @Schema(description = "款式季节")
    private String styleSeason;

    @Schema(description = "款式年份")
    private Integer styleYear;

    @Schema(description = "款式分类")
    private StyleCategory styleCategory;

    @Schema(description = "状态")
    private StyleStatus status;
}
