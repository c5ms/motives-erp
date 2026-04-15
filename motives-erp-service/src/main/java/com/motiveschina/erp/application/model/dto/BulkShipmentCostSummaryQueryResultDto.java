package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "走货成本统计查询结果")
public class BulkShipmentCostSummaryQueryResultDto {

    @Schema(description = "分页数据")
    private Page<BulkShipmentCostSummaryItemDto> page;

    @Schema(description = "所有公司列表（用于动态生成报表列头）")
    private List<String> companyNames;
}