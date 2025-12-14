package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.style.StyleStatus;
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

    @Schema(description = "状态")
    private StyleStatus status;
}
