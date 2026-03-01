package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货报价单查询条件")
public class BulkQuotationQuery {

    @Schema(description = "编号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "季节")
    private String season;

    @Schema(description = "品名")
    private String productName;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "状态")
    private BulkQuotationStatus status;
}
