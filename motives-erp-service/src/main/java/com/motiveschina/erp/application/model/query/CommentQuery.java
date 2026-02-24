package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.comment.CommentBusinessType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "评论查询条件")
public class CommentQuery {

    @Schema(description = "业务类型：BULK_ORDER=大货订单 DELIVERY=出运", requiredMode = Schema.RequiredMode.REQUIRED)
    private CommentBusinessType businessType;

    @Schema(description = "业务ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long businessId;
}
