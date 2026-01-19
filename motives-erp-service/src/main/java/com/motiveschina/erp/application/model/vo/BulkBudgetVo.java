package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货预算简单信息")
public class BulkBudgetVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "预算编号")
    private No no;
}
