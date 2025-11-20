package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.dictionary.BizDictStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "业务字典查询条件")
public class BizDictQuery {

    @Schema(description = "字典编码")
    private String dictionary;

    @Schema(description = "业务字典项编码")
    private String code;

    @Schema(description = "业务字典项标签")
    private String label;

    @Schema(description = "状态")
    private BizDictStatus status;
}

