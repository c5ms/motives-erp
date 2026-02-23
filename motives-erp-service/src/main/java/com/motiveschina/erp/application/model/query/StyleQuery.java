package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.style.StyleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "款式查询条件")
public class StyleQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户款号")
    private String customerStyleNo;

    @Schema(description = "款式名称")
    private String styleName;

    @Schema(description = "款式季节")
    private String styleSeason;

    @Schema(description = "款式年份")
    private Integer styleYear;

    @Schema(description = "状态")
    private StyleStatus status;
}
