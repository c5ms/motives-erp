package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "评论查询条件")
public class CommentQuery {

    @Schema(description = "业务单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNo;
}
