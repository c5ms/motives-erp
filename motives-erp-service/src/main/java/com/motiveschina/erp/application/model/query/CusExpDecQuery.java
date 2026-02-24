package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.customs.export.CusExpDecStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "报关受理查询")
public class CusExpDecQuery {

    @Schema(description = "报关受理编号")
    private String no;

    @Schema(description = "公司ID")
    private Long companyId;

    @Schema(description = "状态")
    private CusExpDecStatus status;

    @Schema(description = "创建开始日期")
    private LocalDate createAtStart;

    @Schema(description = "创建结束日期")
    private LocalDate createAtEnd;
}
